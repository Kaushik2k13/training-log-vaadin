package se.kaa.traininglog.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.kaa.traininglog.domain.ChecklistEntry;
import se.kaa.traininglog.domain.ChecklistEntryRepository;
import se.kaa.traininglog.domain.CustomExercise;
import se.kaa.traininglog.domain.CustomExerciseRepository;
import se.kaa.traininglog.domain.ExerciseLine;
import se.kaa.traininglog.domain.TrainingSession;
import se.kaa.traininglog.logic.Text;
import se.kaa.traininglog.plan.Alternative;
import se.kaa.traininglog.plan.PlanCatalog;
import se.kaa.traininglog.plan.PlanDay;
import se.kaa.traininglog.plan.PlanGroup;
import se.kaa.traininglog.plan.PlanItem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Today's tick-as-you-go checklist for Day 1 / Day 2, mirroring the page's behaviour. */
@Service
@Transactional(readOnly = true)
public class ChecklistService {

    public enum Field { WEIGHT, SETS, REPS }

    /** What a card shows right now: planned or swapped exercise, with today's edits over the defaults. */
    public record ItemState(boolean done, String alt, String weight, String sets, String reps, boolean each, String base) {

        public String summary() {
            List<String> parts = new ArrayList<>();
            if (!Text.isBlank(weight)) parts.add(weight + " kg" + (each ? " each" : ""));
            if (!Text.isBlank(sets) && !Text.isBlank(reps)) parts.add(sets + " × " + reps);
            else if (!Text.isBlank(reps)) parts.add(reps);
            else if (!Text.isBlank(sets)) parts.add(sets + " sets");
            return parts.isEmpty() ? "Done" : String.join(" · ", parts);
        }

        public ExerciseLine toLine() {
            return new ExerciseLine(Text.loggedName(base, weight, each), sets, reps);
        }
    }

    private final PlanCatalog plan;
    private final ChecklistEntryRepository entries;
    private final CustomExerciseRepository customs;
    private final TrainingService training;
    private final Today today;

    public ChecklistService(PlanCatalog plan, ChecklistEntryRepository entries, CustomExerciseRepository customs,
                            TrainingService training, Today today) {
        this.plan = plan;
        this.entries = entries;
        this.customs = customs;
        this.training = training;
        this.today = today;
    }

    public List<PlanDay> days() {
        return plan.days();
    }

    public PlanDay day(int index) {
        return plan.day(index);
    }

    public List<Alternative> alternativesFor(PlanItem item) {
        return plan.alternativesFor(item);
    }

    /** The day's plan groups plus an "Added by you" group when there are custom exercises. */
    public List<PlanGroup> groups(int day) {
        List<PlanGroup> groups = new ArrayList<>(plan.day(day).groups());
        List<PlanItem> mine = customs.findByDayIndexOrderByIdAsc(day).stream()
                .map(c -> PlanItem.custom(c.getId(), c.getName(), c.getWeight(), c.getSets(), c.getReps())).toList();
        if (!mine.isEmpty()) groups.add(new PlanGroup("Added by you", mine));
        return groups;
    }

    public List<PlanItem> items(int day) {
        return groups(day).stream().flatMap(g -> g.items().stream()).toList();
    }

    public Map<String, ChecklistEntry> todaysEntries(int day) {
        return entries.findByDayIndexAndDate(day, today.get()).stream()
                .collect(Collectors.toMap(ChecklistEntry::getItemKey, Function.identity(), (a, b) -> a));
    }

    public ItemState state(int day, PlanItem item, Map<String, ChecklistEntry> todays, List<TrainingSession> history) {
        ChecklistEntry cur = todays.get(item.checklistKey());
        Optional<Alternative> alt = cur == null || cur.getAlt() == null ? Optional.empty() : plan.alternative(item, cur.getAlt());
        String w, sets, reps, base;
        boolean each;
        if (alt.isPresent()) {
            // A swap starts from whatever you last lifted on that alternative.
            TrainingService.LastSeen last = TrainingService.lastFor(Text.startsWith(alt.get().name()), history);
            Text.Weight lw = last.seen() ? Text.weightIn(last.latestLine().getName()) : Text.Weight.NONE;
            w = lw.kg();
            each = lw.each();
            base = alt.get().name();
            sets = Text.orEmpty(alt.get().sets());
            reps = Text.orEmpty(alt.get().reps());
        } else {
            Text.Weight dw = item.defaultWeight();
            w = dw.kg();
            each = dw.each();
            base = item.baseName();
            sets = Text.orEmpty(item.sets());
            reps = Text.orEmpty(item.reps());
        }
        if (cur != null) {
            if (cur.getWeight() != null) w = cur.getWeight();
            if (cur.getSets() != null) sets = cur.getSets();
            if (cur.getReps() != null) reps = cur.getReps();
        }
        return new ItemState(cur != null && cur.isDone(), alt.map(Alternative::name).orElse(""), w, sets, reps, each, base);
    }

    public int doneCount(int day) {
        Map<String, ChecklistEntry> todays = todaysEntries(day);
        return (int) items(day).stream().map(it -> todays.get(it.checklistKey()))
                .filter(e -> e != null && e.isDone()).count();
    }

    private ChecklistEntry entry(int day, PlanItem item) {
        LocalDate d = today.get();
        return entries.findByDayIndexAndDateAndItemKey(day, d, item.checklistKey())
                .orElseGet(() -> new ChecklistEntry(day, d, item.checklistKey()));
    }

    @Transactional
    public void setDone(int day, PlanItem item, boolean done) {
        ChecklistEntry e = entry(day, item);
        e.setDone(done);
        entries.save(e);
    }

    @Transactional
    public void setField(int day, PlanItem item, Field field, String value) {
        ChecklistEntry e = entry(day, item);
        String v = Text.orEmpty(value).trim();
        switch (field) {
            case WEIGHT -> e.setWeight(v.replace(',', '.'));
            case SETS -> e.setSets(v);
            case REPS -> e.setReps(v);
        }
        entries.save(e);
    }

    /** Pick an alternative for today (null/blank = back to the planned exercise). The plan itself is unchanged. */
    @Transactional
    public void swap(int day, PlanItem item, String alternativeName) {
        ChecklistEntry e = entry(day, item);
        e.swapTo(alternativeName);
        entries.save(e);
    }

    @Transactional
    public void clearToday(int day) {
        entries.clearDay(day, today.get());
    }

    @Transactional
    public CustomExercise addCustom(int day, String name, String kg, String sets, String reps) {
        CustomExercise c = customs.save(new CustomExercise(day, name.trim(), Text.orEmpty(kg).trim().replace(',', '.'),
                Text.orEmpty(sets).trim(), Text.orEmpty(reps).trim()));
        ChecklistEntry e = new ChecklistEntry(day, today.get(), "c-" + c.getId());
        e.setDone(true);
        entries.save(e);
        return c;
    }

    @Transactional
    public void removeCustom(int day, PlanItem item) {
        if (!item.isCustom()) return;
        customs.deleteById(item.customId());
        entries.findByDayIndexAndDateAndItemKey(day, today.get(), item.checklistKey()).ifPresent(entries::delete);
    }

    /** Writes (or rewrites) today's session for this day from the ticked cards. Returns the number saved. */
    @Transactional
    public int saveSession(int day) {
        Map<String, ChecklistEntry> todays = todaysEntries(day);
        List<TrainingSession> history = training.all();
        List<ExerciseLine> lines = items(day).stream()
                .map(it -> state(day, it, todays, history))
                .filter(ItemState::done)
                .map(ItemState::toLine)
                .toList();
        if (lines.isEmpty()) return 0;
        training.saveChecklistSession(day, plan.day(day).sessionName(), lines);
        return lines.size();
    }

    /** Opens on a day with ticks today; otherwise the day that was done longest ago. */
    public int defaultDay() {
        for (int d = 0; d < plan.days().size(); d++) if (doneCount(d) > 0) return d;
        LocalDate l0 = training.lastDateOf(plan.day(0).sessionName());
        LocalDate l1 = plan.days().size() > 1 ? training.lastDateOf(plan.day(1).sessionName()) : null;
        if (l0 == null) return 0;
        if (l1 == null) return 1;
        return l0.isAfter(l1) ? 1 : 0;
    }
}
