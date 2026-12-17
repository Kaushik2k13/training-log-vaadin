package se.kaa.traininglog.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.TextFieldVariant;
import com.vaadin.flow.data.value.ValueChangeMode;

import java.util.function.BiFunction;
import java.util.function.Consumer;

/** "− [ value ] +" with a small label above, like the kg / sets / reps fields on the page. */
class StepperField extends Div {

    private final TextField input = new TextField();
    private final Span label = new Span();

    StepperField(String labelText, String value, BiFunction<String, Integer, String> step, Consumer<String> onChange) {
        addClassName("field");
        label.setText(labelText);

        input.setValue(value == null ? "" : value);
        input.addThemeVariants(TextFieldVariant.LUMO_SMALL, TextFieldVariant.LUMO_ALIGN_CENTER);
        input.setValueChangeMode(ValueChangeMode.LAZY);
        input.setValueChangeTimeout(500);
        Ui.aria(input, labelText);
        input.addValueChangeListener(e -> {
            if (e.isFromClient()) onChange.accept(e.getValue());
        });

        Button minus = new Button("−", e -> apply(step.apply(input.getValue(), -1), onChange));
        Ui.aria(minus, "Less " + labelText);
        Button plus = new Button("+", e -> apply(step.apply(input.getValue(), 1), onChange));
        Ui.aria(plus, "More " + labelText);

        Div stepper = new Div(minus, input, plus);
        stepper.addClassName("stepper");
        add(label, stepper);
    }

    private void apply(String v, Consumer<String> onChange) {
        input.setValue(v);
        onChange.accept(v);
    }

    void setInputMode(String mode) {
        input.getElement().setAttribute("inputmode", mode);
    }
}
