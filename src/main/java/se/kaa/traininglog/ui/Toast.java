package se.kaa.traininglog.ui;

import com.vaadin.flow.component.notification.Notification;

final class Toast {

    private Toast() {
    }

    static void show(String message) {
        Notification n = Notification.show(message, 2200, Notification.Position.BOTTOM_CENTER);
        n.addThemeName("contrast");
    }
}
