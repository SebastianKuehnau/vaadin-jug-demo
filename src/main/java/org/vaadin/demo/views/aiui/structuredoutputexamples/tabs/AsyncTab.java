package org.vaadin.demo.views.aiui.structuredoutputexamples.tabs;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;

import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

/** 3. The same call in the background, so the UI stays responsive. */
public class AsyncTab extends VerticalLayout {

    private final IntegerField resultField = new IntegerField("Result");
    private final ComboBox<Integer> resultCombo = new ComboBox<>(
            "Result", IntStream.rangeClosed(1, 100).boxed().toList());
    private final ChatClient chatClient;

    public AsyncTab(OpenAiResponsesChatModel chatModel) {
        chatClient = ChatClient.create(chatModel);

        resultField.setStepButtonsVisible(true);

        add(new Html("""
                <p class="call-explanation">
                    <code>CompletableFuture.supplyAsync()</code>
                    calls the model in the background;
                    <code>ui.access()</code> updates the UI
                    when it answers.
                </p>
                """),
                new TaskBar(this::ask),
                new HorizontalLayout(resultField, resultCombo));
    }

    private void ask(String task) { //focus
        var ui = UI.getCurrent();
        CompletableFuture
                .supplyAsync(() -> chatClient.prompt()
                        .system("calculate the user prompt")
                        .user(task)
                        .call()
                        .entity(Integer.class))
                .thenAccept(number -> ui.access(() -> {
                    resultField.setValue(number);
                    resultCombo.setValue(number);
                }));
    }
}
