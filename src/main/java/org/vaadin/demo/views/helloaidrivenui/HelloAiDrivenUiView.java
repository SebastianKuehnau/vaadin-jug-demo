package org.vaadin.demo.views.helloaidrivenui;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;
import org.springframework.ai.tool.annotation.Tool;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

/**
 * The smallest possible AI-driven UI: the AI answers as text, as a number, or selects the value
 * in the UI itself through a tool. Switch between the variants in {@link #ask()}.
 */
@Route("hello-ai-driven-ui")
@PageTitle("Hello AI-Driven UI")
@Menu(order = 2.5, icon = LineAwesomeIconUrl.MAGIC_SOLID)
public class HelloAiDrivenUiView extends VerticalLayout {

    private final TextField task = new TextField("Task");
    private final TextField result = new TextField("Result");
    private final ComboBox<Integer> resultCombo = new ComboBox<>("",
            IntStream.rangeClosed(1, 100).boxed().toList());
    private final ChatClient chatClient;

    public HelloAiDrivenUiView(OpenAiResponsesChatModel chatModel) {
        chatClient = ChatClient.create(chatModel);

        task.setValue("What is 7 times 6?");

        var askButton = new Button("Ask AI", _ -> ask());
        askButton.addThemeVariants(ButtonVariant.PRIMARY);
        askButton.addClickShortcut(Key.ENTER);

        var taskRow = new HorizontalLayout(task, askButton);
        taskRow.setAlignItems(Alignment.BASELINE);

        var resultRow = new HorizontalLayout(result, resultCombo);
        resultRow.setAlignItems(Alignment.BASELINE);

        add(taskRow, resultRow);
    }

    private void ask() {
        var SYSTEM_PROMPT = "calculate the user prompt";

        // 1. Answer as text
        result.setValue(chatClient.prompt().system(SYSTEM_PROMPT).user(task.getValue()).call().content());

        // 2. Answer as number
//        Integer number = chatClient.prompt().system(SYSTEM_PROMPT).user(task.getValue()).call().entity(Integer.class);
//        result.setValue(String.valueOf(number));
//        resultCombo.setValue(number);

        // 3. The AI selects the value itself
//        var ui = UI.getCurrent();
//        CompletableFuture.supplyAsync(() -> chatClient.prompt().system(SYSTEM_PROMPT)
//                        .user(task.getValue()).call().entity(Integer.class))
//                .thenAccept(r -> ui.access(() -> {
//                    result.setValue(String.valueOf(r));
//                    resultCombo.setValue(r);
//                }));
    }
}
