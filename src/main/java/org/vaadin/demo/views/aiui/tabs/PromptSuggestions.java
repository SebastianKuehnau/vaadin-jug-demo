package org.vaadin.demo.views.aiui.tabs;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;

import java.util.function.Consumer;

/** A row of example prompts; clicking one sends it — handy on stage instead of typing. */
class PromptSuggestions extends FlexLayout {

    PromptSuggestions(Consumer<String> onPrompt, String... prompts) {
        addClassName("prompt-suggestions");
        setFlexWrap(FlexWrap.WRAP);
        setAlignItems(Alignment.BASELINE);
        add(new Span("Try:"));
        for (String prompt : prompts) {
            Button button = new Button(prompt, _ -> onPrompt.accept(prompt));
            button.addThemeVariants(ButtonVariant.SMALL, ButtonVariant.TERTIARY);
            add(button);
        }
    }
}
