package se.kaa.traininglog.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.kaa.traininglog.domain.ExerciseLine;
import se.kaa.traininglog.domain.TrainingSession;
import se.kaa.traininglog.domain.TrainingSession.Source;
import se.kaa.traininglog.domain.TrainingSessionRepository;
import se.kaa.traininglog.logic.Text;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TrainingService {

    public static final String CHECKLIST_NOTE = "Logged from the checklist";

    private final TrainingSessionRepository sessions;
    private final Today today;

    public TrainingService(TrainingSessionRepository sessions, Today today) {
        this.sessions = sessions;
        this.today = today;
    }

    /** Newest first. */
    public List<TrainingSession> all() {
        return sessions.findAllByOrderByDateDescIdDesc();
    }

    public List<TrainingSession> on(LocalDate date) {
        return sessions.findByDate(date);
    }

    public List<TrainingSession> between(LocalDate from, LocalDate to) {
        return sessions.findByDateBetweenOrderByDateAsc(from, to);
    }

    public Optional<TrainingSession> find(String id) {
        return sessions.findById(id);
    }

    public List<TrainingSession> search(String query) {
        String q = Text.orEmpty(query).trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return all();
        return all().stream().filter(s -> s.getName().toLowerCase(Locale.ROOT).contains(q)
                || s.getNotes().toLowerCase(Locale.ROOT).contains(q)
                || s.getExercises().stream().anyMatch(x -> x.getName().toLowerCase(Locale.ROOT).contains(q))).toList();
    }

    public Set<LocalDate> gymDays() {
        return all().stream().filter(s -> !s.isBouldering()).map(TrainingSession::getDate).collect(Collectors.toSet());
    }

    public Set<LocalDate> boulderDays() {
        return all().stream().filter(TrainingSession::isBouldering).map(TrainingSession::getDate).collect(Collectors.toSet());
    }

    /** What the history says about one exercise: how often, the latest time, and the last few weights. */
    public record LastSeen(int hits, TrainingSession latestSession, ExerciseLine latestLine, List<String> trail) {
        public boolean seen() {
            return latestLine != null;
        }
    }

    public LastSeen lastFor(Pattern key) {
        return lastFor(key, all());
    }

    public static LastSeen lastFor(Pattern key, List<TrainingSession> newestFirst) {
        int hits = 0;
        TrainingSession latestSession = null;
        ExerciseLine latestLine = null;
        List<String> weightsNewestFirst = new ArrayList<>();
        for (TrainingSession s : newestFirst) {
            Optional<ExerciseLine> m = s.getExercises().stream().filter(x -> key.matcher(x.getName()).find()).findFirst();
            if (m.isEmpty()) continue;
            hits++;
            if (latestLine == null) {
                latestSession = s;
                latestLine = m.get();
            }
            String w = Text.weightKg(m.get().getName());
            if (w != null) weightsNewestFirst.add(w);
        }
        Collections.reverse(weightsNewestFirst);
        List<String> trail = new ArrayList<>();
        for (String w : weightsNewestFirst) if (trail.isEmpty() || !trail.getLast().equals(w)) trail.add(w);
        if (trail.size() > 4) trail = new ArrayList<>(trail.subList(trail.size() - 4, trail.size()));
        return new LastSeen(hits, latestSession, latestLine, trail);
    }

    /** Most recent date a session with this name was logged, or null. */
    public LocalDate lastDateOf(String sessionName) {
        return all().stream().filter(s -> s.getName().equals(sessionName)).map(TrainingSession::getDate).findFirst().orElse(null);
    }

    public static String checklistId(LocalDate date, int dayIndex) {
        return "chk-" + date + "-day" + (dayIndex + 1);
    }

    @Transactional
    public TrainingSession saveChecklistSession(int dayIndex, String sessionName, List<ExerciseLine> lines) {
        LocalDate date = today.get();
        String id = checklistId(date, dayIndex);
        TrainingSession s = sessions.findById(id).orElse(null);
        if (s == null) {
            s = new TrainingSession(id, date, sessionName, CHECKLIST_NOTE, Source.CHECKLIST, lines);
        } else {
            s.replaceExercises(lines);
        }
        return sessions.save(s);
    }

    public boolean checklistSessionExists(int dayIndex) {
        return sessions.existsById(checklistId(today.get(), dayIndex));
    }

    @Transactional
    public TrainingSession saveBouldering(String notes) {
        LocalDate date = today.get();
        String id = "chk-" + date + "-boulder";
        TrainingSession s = sessions.findById(id)
                .orElseGet(() -> new TrainingSession(id, date, "Bouldering", "", Source.CHECKLIST, List.of()));
        s.setNotes(Text.orEmpty(notes).trim());
        return sessions.save(s);
    }

    public Optional<TrainingSession> boulderingToday() {
        return on(today.get()).stream().filter(TrainingSession::isBouldering).findFirst();
    }

    public Optional<TrainingSession> lastBouldering() {
        return all().stream().filter(TrainingSession::isBouldering).findFirst();
    }

    @Transactional
    public TrainingSession logManual(LocalDate date, String name, String notes, List<ExerciseLine> lines) {
        String id = "e-" + UUID.randomUUID();
        return sessions.save(new TrainingSession(id, date, Text.isBlank(name) ? "Gym" : name.trim(), notes, Source.MANUAL, lines));
    }

    /** Seed sessions came from the original page's log and are kept read-only here, as there. */
    public boolean canDelete(TrainingSession s) {
        return s.getSource() != Source.SEED;
    }

    @Transactional
    public void delete(TrainingSession s) {
        if (!canDelete(s)) throw new IllegalStateException("Seed sessions are read-only");
        sessions.deleteById(s.getId());
    }
}
