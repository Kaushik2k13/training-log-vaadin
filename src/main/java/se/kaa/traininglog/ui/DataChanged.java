package se.kaa.traininglog.ui;

import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.shared.Registration;

/** Fired on the UI after a session is saved or deleted, so the week header refreshes. */
public class DataChanged extends ComponentEvent<UI> {

    public DataChanged(UI source) {
        super(source, false);
    }

    public static void fire() {
        UI ui = UI.getCurrent();
        if (ui != null) ComponentUtil.fireEvent(ui, new DataChanged(ui));
    }

    public static Registration listen(UI ui, Runnable action) {
        return ComponentUtil.addListener(ui, DataChanged.class, e -> action.run());
    }
}
