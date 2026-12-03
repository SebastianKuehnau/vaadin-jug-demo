package org.vaadin.demo.views.aiui.toolcallingexamples.tabs;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.vaadin.demo.views.aiui.structuredoutputexamples.tabs.TaskBar;

import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

/** 1. The AI operates the UI itself through a tool, called in the background. */
public class ToolCallingTab extends VerticalLayout {



    private final ComboBox<Integer> resultCombo = new ComboBox<>(
            "Result", IntStream.rangeClosed(1, 100).boxed().toList());

    private final TextArea explanationArea = new TextArea("Explanation");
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
                resultCombo, explanationArea);
    }

    //focus
    private static final String SYSTEM_PROMPT = """
        Always use tools to put the result and an explanation into the UI.
        """;

    private void ask(String task) {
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

    @Tool(description = "set explanation to user")
    public void setExplanation(@ToolParam(description = "String with explanation") String explanationString) {
        getUI().ifPresent(ui -> ui.access(() ->
                explanationArea.setValue(explanationString)));
    }
}
