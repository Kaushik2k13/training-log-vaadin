package se.kaa.traininglog.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.TextFieldVariant;
import se.kaa.traininglog.domain.ExerciseLine;
import se.kaa.traininglog.logic.ExerciseLineParser;
import se.kaa.traininglog.service.TrainingService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Log a session by hand: pick a date, name it, paste a list or fill rows. */
class ManualLogDialog extends Dialog {

    private final Div rows = new Div();
    private record Row(Div row, TextField name, TextField sets, TextField reps) {
    }

    private final List<Row> fields = new ArrayList<>();

    ManualLogDialog(LocalDate initialDate, TrainingService training, Consumer<LocalDate> onSaved) {
        setHeaderTitle("Log a session");
        Button close = new Button("×", e -> close());
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        Ui.aria(close, "Close");
        getHeader().add(close);
        setWidth("min(560px, 96vw)");

        DatePicker date = new DatePicker("Date", initialDate);
        date.setLocale(Dates.EN);
        date.setWidthFull();
        TextField name = new TextField("Session name");
        name.setPlaceholder("e.g. Arms + Shoulders + Back");
        name.setWidthFull();
        TextArea paste = new TextArea("Paste a list (one exercise per line)");
        paste.setPlaceholder("Leg press 3x12\nLeg curl 3x10");
        paste.setWidthFull();
        Button parse = new Button("Turn the list into rows", e -> {
            List<ExerciseLineParser.Parsed> parsed = ExerciseLineParser.parseAll(paste.getValue());
            if (parsed.isEmpty()) {
                Toast.show("Paste a list of exercises first");
                return;
            }
            rows.removeAll();
            fields.clear();
            parsed.forEach(p -> addRow(p.name(), p.sets(), p.reps()));
            paste.clear();
            Toast.show("Added " + parsed.size() + (parsed.size() == 1 ? " row" : " rows") + ". Check the sets and reps.");
        });
        parse.setWidthFull();

        rows.addClassName("cards");
        rows.getStyle().set("gap", "6px");
        for (int i = 0; i < 3; i++) addRow("", "", "");
        Button addRow = new Button("+ Add a row", e -> addRow("", "", ""));
        addRow.addClassName("addbtn");

        TextField notes = new TextField("Notes (optional)");
        notes.setWidthFull();

        Button quick = new Button("Just mark I went", e -> {
            if (date.getValue() == null) { date.setInvalid(true); return; }
            training.logManual(date.getValue(), name.getValue().isBlank() ? "Gym" : name.getValue(), notes.getValue(), List.of());
            done(date.getValue(), "Marked as a training day", onSaved);
        });
        Button save = new Button("Save session", e -> {
            if (date.getValue() == null) { date.setInvalid(true); return; }
            if (name.getValue().isBlank()) {
                name.setInvalid(true);
                name.setErrorMessage("Add a session name");
                name.focus();
                return;
            }
            List<ExerciseLine> lines = fields.stream()
                    .filter(f -> f.row().getParent().isPresent() && !f.name().getValue().isBlank())
                    .map(f -> new ExerciseLine(f.name().getValue().trim(), f.sets().getValue().trim(), f.reps().getValue().trim()))
                    .toList();
            if (lines.isEmpty()) {
                Toast.show("Add at least one exercise, or use “Just mark I went”");
                return;
            }
            training.logManual(date.getValue(), name.getValue(), notes.getValue(), lines);
            done(date.getValue(), "Session saved", onSaved);
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Div buttons = new Div(quick, save);
        buttons.addClassName("btn-row");

        Div form = new Div(date, name, paste, parse, rows, addRow, notes, buttons);
        form.addClassName("view");
        add(form);
        name.focus();
    }

    private void addRow(String n, String s, String r) {
        TextField name = small(n, "Exercise (add kg in the name)");
        TextField sets = small(s, "sets");
        sets.getElement().setAttribute("inputmode", "numeric");
        TextField reps = small(r, "reps");
        Div row = new Div();
        Button rm = new Button("×", e -> rows.remove(row));
        rm.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        Ui.aria(rm, "Remove row");
        row.add(name, sets, reps, rm);
        row.addClassName("frow");
        rows.add(row);
        fields.add(new Row(row, name, sets, reps));
    }

    private static TextField small(String value, String placeholder) {
        TextField f = new TextField();
        f.setValue(value == null ? "" : value);
        f.setPlaceholder(placeholder);
        Ui.aria(f, placeholder);
        f.addThemeVariants(TextFieldVariant.LUMO_SMALL);
        f.setWidthFull();
        return f;
    }

    private void done(LocalDate date, String message, Consumer<LocalDate> onSaved) {
        DataChanged.fire();
        Toast.show(message);
        close();
        onSaved.accept(date);
    }
}
