package org.vaadin.demo.views.aiui.structuredoutputexamples.tabs;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;

import java.util.stream.IntStream;

/** 2. The answer as a Java type (structured output). */
public class NumberTab extends VerticalLayout {

    private final IntegerField resultField = new IntegerField("Result");
    private final ComboBox<Integer> resultCombo = new ComboBox<>(
            "Result", IntStream.rangeClosed(1, 100).boxed().toList());
    private final ChatClient chatClient;

    public NumberTab(OpenAiResponsesChatModel chatModel) {
        chatClient = ChatClient.create(chatModel);

        resultField.setStepButtonsVisible(true);

        add(new Html("""
                <p class="call-explanation">
                    <code>call().entity(Integer.class)</code>
                    asks the model for JSON and maps it
                    to a Java type.
                </p>
                """),
                new TaskBar(this::ask),
                new HorizontalLayout(resultField, resultCombo));
    }

    private void ask(String task) { // focus
        var number = chatClient.prompt()
                .system("calculate the user prompt")
                .user(task)
                .call()
                .entity(Integer.class);
        resultField.setValue(number);
        resultCombo.setValue(number);
    }
}
