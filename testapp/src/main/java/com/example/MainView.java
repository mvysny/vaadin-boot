package com.example;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

/**
 * The app's root view, served at {@code /}.
 */
@Route("")
public class MainView extends VerticalLayout {
    /** Shows a greeting and a button that pops a notification when clicked. */
    public MainView() {
        add(new H3("Yay, your Vaadin app is running!"));
        add(new Button("Click me", e -> Notification.show("Clicked!")));
    }
}
