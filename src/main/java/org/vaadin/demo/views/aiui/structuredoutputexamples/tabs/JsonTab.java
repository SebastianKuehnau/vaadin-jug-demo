package org.vaadin.demo.views.aiui.structuredoutputexamples.tabs;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.EntityParamSpec;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;

import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

/** 5. Enforced JSON: the API makes the model answer in the record. */
public class JsonTab extends VerticalLayout {

    private final ComboBox<Integer> resultCombo = new ComboBox<>(
            "Result", IntStream.rangeClosed(1, 100).boxed().toList());
    private final TextArea explanation = new TextArea("Explanation");
    private final ChatClient chatClient;

    public JsonTab(OpenAiResponsesChatModel chatModel) {
        chatClient = ChatClient.create(chatModel);
        explanation.setWidth("30em");

        add(new Html("""
                <p class="call-explanation">
                    <code>useProviderStructuredOutput</code>
                    sends the record as JSON schema to the API,
                    which forces the model to answer exactly
                    in it; <code>entity()</code> maps the JSON
                    back to the record.
                </p>
                """),
                new TaskBar(this::ask),
                resultCombo, explanation);
    }

    //focus
    /** The JSON format; annotations add meta information. */
    record CalculationResult(
            int result,
            @JsonPropertyDescription("One short sentence explaining it")
            String explanation) {
    }

    private void ask(String task) {
        var ui = UI.getCurrent();
        CompletableFuture.supplyAsync(() -> calculate(task))
                .thenAccept(calculation -> ui.access(() -> {
                    resultCombo.setValue(calculation.result());
                    explanation.setValue(calculation.explanation());
                }));
    }

    private CalculationResult calculate(String task) {
        return chatClient.prompt()
                .system("calculate the user prompt")
                .user(task)
                .call()
                .entity(CalculationResult.class,
                        EntityParamSpec::useProviderStructuredOutput);
    }
}
