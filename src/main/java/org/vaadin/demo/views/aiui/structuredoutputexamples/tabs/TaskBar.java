package org.vaadin.demo.views.aiui.structuredoutputexamples.tabs;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextField;

import java.util.function.Consumer;

/**
 * The task field with the "Ask AI" button, shared by all tabs,
 * so each tab only shows its AI call.
 */
public class TaskBar extends HorizontalLayout {

    public TaskBar(Consumer<String> onAsk) {
        var task = new TextField("Task");
        task.setValue("What is 7 times 6?");
        task.setWidth("30em");

        var ask = new Button("Ask AI",
                _ -> onAsk.accept(task.getValue()));
        ask.addThemeVariants(ButtonVariant.PRIMARY);
        ask.addClickShortcut(Key.ENTER);

        setAlignItems(Alignment.BASELINE);
        add(task, ask);
    }
}
