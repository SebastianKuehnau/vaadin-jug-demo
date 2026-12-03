package org.vaadin.demo.views.aiui.structuredoutputexamples.tabs;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;

/** 1. The answer as text. */
public class TextTab extends VerticalLayout {

    private final TextField resultField = new TextField("Result");
    private final ChatClient chatClient;

    public TextTab(OpenAiResponsesChatModel chatModel) {
        chatClient = ChatClient.create(chatModel);

        add(new Html("""
                <p class="call-explanation">
                    <code>call().content()</code>
                    waits for the model and returns its answer
                    as a String.
                </p>
                """),
                new TaskBar(this::ask),
                resultField);
    }

    private void ask(String task) {
        var answer = chatClient.prompt()
                .system("calculate the user prompt")
                .user(task)
                .call()
                .content();
        resultField.setValue(answer);
    }
}
