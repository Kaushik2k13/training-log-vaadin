package se.kaa.traininglog.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import se.kaa.traininglog.domain.ChecklistEntry;
import se.kaa.traininglog.domain.TrainingSession;
import se.kaa.traininglog.logic.Text;
import se.kaa.traininglog.plan.PlanDay;
import se.kaa.traininglog.plan.PlanGroup;
import se.kaa.traininglog.plan.PlanItem;
import se.kaa.traininglog.service.ChecklistService;
import se.kaa.traininglog.service.TrainingService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Tick-as-you-go checklist for Day 1 and Day 2, plus a bouldering tab. */
@Route(value = "", layout = MainLayout.class)
@RouteAlias(value = "workout", layout = MainLayout.class)
@PageTitle("Workout · Training Log")
public class WorkoutView extends Div {

    private static final int BOULDER = -1;

    private final ChecklistService checklist;
    private final TrainingService training;

    private int tab;
    private boolean addOpen;

    private final Div seg = new Div();
    private final Div body = new Div();
    private final Div cta = new Div();
    private final Button saveButton = new Button();
    private ProgressBar bar;
    private Span barText;

    public WorkoutView(ChecklistService checklist, TrainingService training) {
        this.checklist = checklist;
        this.training = training;
        this.tab = checklist.defaultDay();
        addClassName("view");

        seg.addClassName("seg");
        body.addClassName("view");
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> save());
        Div ctaWrap = new Div(saveButton);
        ctaWrap.addClassName("wrap");
        cta.add(ctaWrap);
        cta.addClassName("cta");

        add(seg, body, cta);
        render();
    }

    private void render() {
        renderTabs();
        body.removeAll();
        if (tab == BOULDER) renderBouldering();
        else renderDay(tab);
        updateCta();
    }

    private void renderTabs() {
        seg.removeAll();
        List<PlanDay> days = checklist.days();
        for (int i = 0; i < days.size(); i++) seg.add(tabButton(days.get(i).shortLabel(), i));
        seg.add(tabButton("Bouldering", BOULDER));
    }

    private Button tabButton(String label, int id) {
        Button b = new Button(label, e -> {
            tab = id;
            addOpen = false;
            render();
        });
        b.getElement().setAttribute("role", "tab");
        b.getElement().setAttribute("aria-selected", String.valueOf(tab == id));
        if (tab == id) b.addClassName("sel");
        return b;
    }

    private void renderDay(int day) {
        PlanDay plan = checklist.day(day);
        List<TrainingSession> history = training.all();
        Map<String, ChecklistEntry> todays = checklist.todaysEntries(day);

        H2 title = new H2(plan.sessionName());
        Paragraph sub = new Paragraph(Text.orEmpty(plan.sub()));
        bar = new ProgressBar(0, 1, 0);
        barText = new Span();
        barText.addClassName("num");
        Div progress = new Div(bar, barText);
        progress.addClassName("progress");
        Div head = new Div(title, sub, progress);
        head.addClassName("day-head");
        body.add(head);

        ExerciseCard.Actions actions = new ExerciseCard.Actions() {
            @Override
            public void changed() {
                updateProgress(day);
            }

            @Override
            public void swap(PlanItem item) {
                openSwap(day, item);
            }

            @Override
            public void remove(PlanItem item) {
                checklist.removeCustom(day, item);
                Toast.show("Removed " + item.name());
                render();
            }
        };

        for (PlanGroup g : checklist.groups(day)) {
            Div label = Ui.text(g.label());
            label.addClassName("group-label");
            Div cards = new Div();
            cards.addClassName("cards");
            for (PlanItem it : g.items()) {
                ChecklistService.ItemState st = checklist.state(day, it, todays, history);
                String alt = st.alt();
                TrainingService.LastSeen last = TrainingService.lastFor(
                        alt.isEmpty() ? it.historyPattern() : Text.startsWith(alt), history);
                cards.add(new ExerciseCard(day, it, st, last, !checklist.alternativesFor(it).isEmpty(), checklist, actions));
            }
            body.add(label, cards);
        }

        body.add(addOpen ? addBox(day, plan) : addButton());

        Paragraph reset = new Paragraph("Ticks reset on a new day.");
        reset.addClassName("note");
        Button clear = new Button("Clear today's ticks", e -> {
            checklist.clearToday(day);
            Toast.show("Ticks cleared");
            render();
        });
        clear.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_CONTRAST);
        Div foot = new Div(reset, clear);
        foot.addClassName("foot");
        body.add(foot);
        updateProgress(day);
    }

    private Button addButton() {
        Button add = new Button("+ Add another exercise", e -> {
            addOpen = true;
            render();
        });
        add.addClassName("addbtn");
        return add;
    }

    private Div addBox(int day, PlanDay plan) {
        TextField name = new TextField("Exercise name");
        name.setPlaceholder("e.g. Cable fly");
        name.setWidthFull();
        TextField kg = new TextField("kg");
        kg.setPlaceholder("optional");
        TextField sets = new TextField("sets");
        sets.setValue("3");
        TextField reps = new TextField("reps");
        reps.setValue("12");
        Div row = new Div(kg, sets, reps);
        row.addClassName("row3");

        Button cancel = new Button("Cancel", e -> {
            addOpen = false;
            render();
        });
        Button save = new Button("Add to " + plan.shortLabel(), e -> {
            String n = name.getValue().trim();
            if (n.isEmpty()) {
                name.setInvalid(true);
                name.setErrorMessage("Give the exercise a name");
                name.focus();
                return;
            }
            checklist.addCustom(day, n, kg.getValue(), sets.getValue(), reps.getValue());
            addOpen = false;
            Toast.show("Added " + n);
            render();
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Div buttons = new Div(cancel, save);
        buttons.addClassName("btn-row");
        Paragraph note = new Paragraph("It stays in this day's list until you remove it, and it is ticked as done for today.");
        note.addClassName("note");

        Div box = new Div(name, row, buttons, note);
        box.addClassName("addbox");
        name.focus();
        return box;
    }

    private void openSwap(int day, PlanItem item) {
        List<TrainingSession> history = training.all();
        String current = checklist.state(day, item, checklist.todaysEntries(day), history).alt();
        new SwapDialog(item, current, checklist.alternativesFor(item), history, alt -> {
            checklist.swap(day, item, alt);
            Toast.show(alt == null ? "Back to " + item.name() : "Swapped to " + alt);
            render();
        }).open();
    }

    private void renderBouldering() {
        Optional<TrainingSession> todays = training.boulderingToday();
        Optional<TrainingSession> last = training.lastBouldering();
        H2 title = new H2("Bouldering");
        Paragraph sub = new Paragraph(last.map(s -> "Last climb: " + Dates.shortDate(s.getDate())).orElse("No climbs in your log yet"));
        Div head = new Div(title, sub);
        head.addClassName("day-head");

        TextField notes = new TextField("Notes (optional)");
        notes.setPlaceholder("e.g. 1.5 hours, skin held up");
        notes.setWidthFull();
        todays.ifPresent(s -> notes.setValue(s.getNotes()));
        Button save = new Button(todays.isPresent() ? "Update today’s climb" : "Mark today as bouldering", e -> {
            training.saveBouldering(notes.getValue());
            DataChanged.fire();
            Toast.show("Bouldering logged for today");
            render();
        });
        save.addClassName("amber-btn");
        Paragraph tip = new Paragraph("Stop when your fingertips feel hot or tender. A shorter session with whole skin beats a flapper.");
        tip.addClassName("note");
        Div panel = new Div(new H3(todays.isPresent() ? "Logged for today" : "Log today’s climb"), notes, save, tip);
        panel.addClassName("panel");
        body.add(head, panel);
    }

    private void updateProgress(int day) {
        int total = checklist.items(day).size(), n = checklist.doneCount(day);
        if (bar != null) bar.setValue(total == 0 ? 0 : (double) n / total);
        if (barText != null) barText.setText(n + " of " + total + " done");
        updateCta();
    }

    private void updateCta() {
        boolean show = false;
        if (tab != BOULDER) {
            int n = checklist.doneCount(tab);
            if (n > 0) {
                show = true;
                String label = checklist.day(tab).shortLabel();
                saveButton.setText((training.checklistSessionExists(tab) ? "Update today’s " : "Save ") + label
                        + " · " + n + (n == 1 ? " exercise" : " exercises"));
            }
        }
        cta.setVisible(show);
    }

    private void save() {
        if (tab == BOULDER) return;
        int n = checklist.saveSession(tab);
        if (n == 0) {
            Toast.show("Tick the exercises you did first");
            return;
        }
        DataChanged.fire();
        Toast.show("Saved " + n + (n == 1 ? " exercise" : " exercises") + " for today");
        updateCta();
    }
}
