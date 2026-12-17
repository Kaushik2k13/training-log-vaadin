package se.kaa.traininglog.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;

final class Ui {

    private Ui() {
    }

    /** A div holding plain text, with optional class names. */
    static Div text(String text, String... classNames) {
        Div d = new Div();
        d.setText(text);
        if (classNames.length > 0) d.addClassNames(classNames);
        return d;
    }

    static <T extends Component> T aria(T c, String label) {
        c.getElement().setAttribute("aria-label", label);
        return c;
    }
}
