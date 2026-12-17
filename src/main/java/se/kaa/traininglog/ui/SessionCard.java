package se.kaa.traininglog.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.dom.Element;
import se.kaa.traininglog.domain.ExerciseLine;
import se.kaa.traininglog.domain.TrainingSession;
import se.kaa.traininglog.service.TrainingService;

/** A logged session in History and Month: date box and name, opens to the exercise list. */
class SessionCard extends Details {

    SessionCard(TrainingSession s, TrainingService training, boolean opened, Runnable afterDelete) {
        addClassName("sess");
        setOpened(opened);

        Div date = new Div();
        date.addClassName("datebox");
        if (s.isBouldering()) date.addClassName("boulder");
        Element b = new Element("b");
        b.setText(String.valueOf(s.getDate().getDayOfMonth()));
        b.getClassList().add("num");
        Element m = new Element("span");
        m.setText(Dates.monthShort(s.getDate()));
        date.getElement().appendChild(b, m);

        int n = s.getExercises().size();
        String meta = n > 0 ? n + (n == 1 ? " exercise" : " exercises") : (s.isBouldering() ? "Climbing day" : "Marked as a gym day");
        Div t = new Div();
        t.addClassName("sess-t");
        Element strong = new Element("strong");
        strong.setText(s.getName());
        Element small = new Element("small");
        small.setText(Dates.weekday(s.getDate()) + " · " + meta);
        t.getElement().appendChild(strong, small);

        Div summary = new Div(date, t);
        summary.addClassName("sess-sum");
        setSummary(summary);

        for (ExerciseLine x : s.getExercises()) {
            Div line = new Div(new Span(x.getName()), new Span(x.setsByReps()));
            line.addClassName("exline");
            add(line);
        }
        if (!s.getNotes().isBlank()) {
            Div note = Ui.text(s.getNotes());
            note.addClassName("sess-note");
            add(note);
        }

        if (training.canDelete(s)) {
            Button del = new Button("Delete this session", e -> {
                ConfirmDialog confirm = new ConfirmDialog("Delete this session?",
                        s.getName() + " on " + Dates.shortDate(s.getDate()) + " will be removed.",
                        "Delete", ev -> {
                    training.delete(s);
                    DataChanged.fire();
                    Toast.show("Session deleted");
                    afterDelete.run();
                });
                confirm.setConfirmButtonTheme("error primary");
                confirm.setCancelable(true);
                confirm.open();
            });
            del.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            del.getStyle().set("margin-top", "10px");
            add(del);
        } else {
            Paragraph p = new Paragraph("Copied from the original Training Log page. Kept read-only here.");
            p.addClassName("note");
            p.getStyle().set("padding-top", "10px");
            add(p);
        }
    }
}
