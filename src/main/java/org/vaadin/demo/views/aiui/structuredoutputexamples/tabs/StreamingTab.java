package org.vaadin.demo.views.aiui.structuredoutputexamples.tabs;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;

/** 4. The answer token by token, while the model is still writing. */
public class StreamingTab extends VerticalLayout {

    private final TextArea resultArea = new TextArea("Result");
    private final ChatClient chatClient;

    public StreamingTab(OpenAiResponsesChatModel chatModel) {
        chatClient = ChatClient.create(chatModel);
        resultArea.setWidth("30em");
        resultArea.setHeight("20em");

        add(new Html("""
                <p class="call-explanation">
                    <code>stream().content()</code>
                    delivers the answer token by token;
                    each token is appended to the text area.
                </p>
                """),
                new TaskBar(this::ask),
                resultArea);
    }

    private void ask(String task) { //focus
        var ui = UI.getCurrent();
        resultArea.clear();
        chatClient.prompt()
                .user(task)
                .stream()
                .content()
                .subscribe(token -> ui.access(() ->
                        resultArea.setValue(
                                resultArea.getValue() + token)));
    }
}
