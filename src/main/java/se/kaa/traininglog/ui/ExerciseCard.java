package se.kaa.traininglog.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.AnchorTarget;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import se.kaa.traininglog.logic.Steppers;
import se.kaa.traininglog.logic.Text;
import se.kaa.traininglog.plan.PlanItem;
import se.kaa.traininglog.service.ChecklistService;
import se.kaa.traininglog.service.ChecklistService.Field;
import se.kaa.traininglog.service.ChecklistService.ItemState;
import se.kaa.traininglog.service.TrainingService.LastSeen;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** One exercise: round tick, name and target, kg/sets/reps steppers, "last time" and the reasoning. */
class ExerciseCard extends Div {

    interface Actions {
        void changed();          // a tick or value changed: update progress and the save button

        void swap(PlanItem item);

        void remove(PlanItem item);
    }

    private final int day;
    private final PlanItem item;
    private final ChecklistService checklist;
    private final Actions actions;
    private final Button tick = new Button(VaadinIcon.CHECK.create());
    private final Div summary = new Div();
    private ItemState state;

    ExerciseCard(int day, PlanItem item, ItemState state, LastSeen last, boolean hasAlternatives,
                 ChecklistService checklist, Actions actions) {
        this.day = day;
        this.item = item;
        this.state = state;
        this.checklist = checklist;
        this.actions = actions;
        addClassName("ex");

        tick.addClassName("tick");
        tick.getElement().setAttribute("role", "checkbox");
        Ui.aria(tick, "Mark " + item.name() + " done");
        tick.addClickListener(e -> toggleDone());

        String shownName = state.alt().isEmpty() ? item.name() : state.alt();
        Span name = new Span(shownName);
        name.addClassName("ex-name");
        Div head = new Div(name);
        head.addClassName("ex-head");
        if (!Text.isBlank(item.target()) && state.alt().isEmpty()) {
            Span chip = new Span(item.target());
            chip.addClassNames("chip", "num");
            head.add(chip);
        }
        head.addClickListener(e -> toggleOpen());

        Div body = new Div(head);
        body.addClassName("ex-body");
        if (!state.alt().isEmpty()) {
            Span altNote = new Span("Swapped from " + item.name() + " for today");
            altNote.addClassName("ex-alt");
            body.add(altNote);
        }

        summary.addClassNames("ex-sum", "num");

        StepperField kg = new StepperField(state.each() ? "kg each" : "kg", state.weight(), Steppers::stepKg,
                v -> update(Field.WEIGHT, v));
        kg.setInputMode("decimal");
        StepperField sets = new StepperField("sets", state.sets(), Steppers::stepInt, v -> update(Field.SETS, v));
        sets.setInputMode("numeric");
        StepperField reps = new StepperField("reps", state.reps(), Steppers::stepReps, v -> update(Field.REPS, v));
        Div fields = new Div(kg, sets, reps);
        fields.addClassName("fields");

        Button more = new Button(lastText(last), e -> toggleOpen());
        more.addClassName("ex-more");
        more.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);

        Div detail = new Div();
        detail.addClassName("ex-detail");
        if (last.trail().size() > 1) detail.add(Ui.text("Weights so far: " + String.join(" → ", last.trail()) + " kg"));
        if (last.hits() > 0) detail.add(Ui.text("Logged " + last.hits() + (last.hits() == 1 ? " time" : " times")));
        Div why = Ui.text(item.why());
        why.addClassName("why");
        detail.add(why);

        Div buttons = new Div();
        buttons.addClassName("ex-actions");
        if (hasAlternatives) {
            Button swap = new Button(state.alt().isEmpty() ? "Swap" : "Change swap", VaadinIcon.EXCHANGE.create(),
                    e -> actions.swap(item));
            swap.addThemeVariants(ButtonVariant.LUMO_SMALL);
            buttons.add(swap);
        }
        String q = URLEncoder.encode(shownName + " exercise proper form", StandardCharsets.UTF_8);
        Anchor video = new Anchor("https://www.youtube.com/results?search_query=" + q, "Watch a video ↗", AnchorTarget.BLANK);
        video.getElement().setAttribute("rel", "noopener");
        buttons.add(video);
        if (item.isCustom()) {
            Button remove = new Button("Remove from this day", e -> actions.remove(item));
            remove.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            buttons.add(remove);
        }
        detail.add(buttons);

        body.add(summary, fields, more, detail);
        add(tick, body);
        paintDone();
    }

    private static String lastText(LastSeen last) {
        if (!last.seen()) return "Not in your log yet";
        String sr = last.latestLine().setsByReps();
        return "Last time: " + last.latestLine().getName() + (sr.isEmpty() ? "" : " · " + sr)
                + " (" + Dates.shortDate(last.latestSession().getDate()) + ")";
    }

    private void toggleDone() {
        boolean done = !state.done();
        checklist.setDone(day, item, done);
        state = new ItemState(done, state.alt(), state.weight(), state.sets(), state.reps(), state.each(), state.base());
        removeClassName("open");
        paintDone();
        actions.changed();
    }

    private void update(Field field, String value) {
        checklist.setField(day, item, field, value);
        String v = Text.orEmpty(value).trim();
        state = switch (field) {
            case WEIGHT -> new ItemState(state.done(), state.alt(), v.replace(',', '.'), state.sets(), state.reps(), state.each(), state.base());
            case SETS -> new ItemState(state.done(), state.alt(), state.weight(), v, state.reps(), state.each(), state.base());
            case REPS -> new ItemState(state.done(), state.alt(), state.weight(), state.sets(), v, state.each(), state.base());
        };
        summary.setText(state.summary());
    }

    private void toggleOpen() {
        setClassName("open", !hasClassName("open"));
    }

    private void paintDone() {
        setClassName("done", state.done());
        tick.getElement().setAttribute("aria-checked", String.valueOf(state.done()));
        summary.setText(state.summary());
    }
}
