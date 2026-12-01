package org.vaadin.demo.views.aiui.helloaidrivenui.tabs;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;
import org.springframework.ai.tool.annotation.Tool;

import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

/** 4. The AI operates the UI itself through a tool, called in the background. */
public class ToolCallingTab extends VerticalLayout {

    private static final String SYSTEM_PROMPT = """
            Always use the tool to put the result into the UI.
            """;

    private final ComboBox<Integer> resultCombo = new ComboBox<>(
            "Result", IntStream.rangeClosed(1, 100).boxed().toList());
    private final ChatClient chatClient;

    public ToolCallingTab(OpenAiResponsesChatModel chatModel) {
        chatClient = ChatClient.create(chatModel);

        add(new Html("""
                <p class="call-explanation">
                    <code>tools(this)</code> lets the model call
                    the <code>@Tool</code> method
                    <code>selectResult()</code>,
                    which sets the combo box itself;
                    in the background, so the tool updates
                    the UI via <code>ui.access()</code>.
                </p>
                """),
                new TaskBar(this::ask),
                resultCombo);
    }

    private void ask(String task) { //focus
        CompletableFuture.runAsync(() -> chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(task)
                .tools(this)
                .call()
                .content());
    }

    @Tool(description = "Selects the result in the combo box")
    public void selectResult(int value) {
        getUI().ifPresent(ui -> ui.access(() ->
                resultCombo.setValue(value)));
    }
}
