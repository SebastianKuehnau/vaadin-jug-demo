package org.vaadin.demo.views.helloaidrivenui;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

/**
 * The smallest possible AI-driven UI: the AI answers as text, as a number, or selects the value
 * in the UI itself through a tool. Switch between the variants in {@link #ask()}.
 * Variant 4 streams the answer token by token into the text area.
 */
@Route("hello-ai-driven-ui")
@PageTitle("Hello AI-Driven UI")
@Menu(order = 2, icon = LineAwesomeIconUrl.MAGIC_SOLID)
public class HelloAiDrivenUiView extends VerticalLayout {

    private final TextField taskField = new TextField("Task");
    private final TextField resultField = new TextField("Result");
    private final ComboBox<Integer> resultCombo = new ComboBox<>("",
            IntStream.rangeClosed(1, 100).boxed().toList());
    private final TextArea resultArea = new TextArea("");
    private final ChatClient chatClient;

    public HelloAiDrivenUiView(OpenAiResponsesChatModel chatModel) {
        chatClient = ChatClient.create(chatModel);

        taskField.setValue("What is 7 times 6?");
        taskField.setWidth("30em");
        resultArea.setWidth("30em");
        resultArea.setHeight("30em");

        var askButton = new Button("Ask AI", _ -> ask());
        askButton.addThemeVariants(ButtonVariant.PRIMARY);
        askButton.addClickShortcut(Key.ENTER);

        var taskRow = new HorizontalLayout(taskField, askButton);
        taskRow.setAlignItems(Alignment.BASELINE);

        var resultRow = new HorizontalLayout(resultField, resultCombo, resultArea);
        resultRow.setAlignItems(Alignment.BASELINE);

        add(taskRow, resultRow);
    }

    private void ask() {
        var SYSTEM_PROMPT = "calculate the user prompt";

        // 1. Answer as text
        resultField.setValue(chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(taskField.getValue())
                .call().content());

        // 2. Answer as number
        Integer number = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(taskField.getValue())
                .call()
                .entity(Integer.class);
        resultField.setValue(String.valueOf(number));
        resultCombo.setValue(number);

        // 3. The AI selects the value itself
//        var ui = UI.getCurrent();
//        CompletableFuture.supplyAsync(() -> chatClient.prompt().system(SYSTEM_PROMPT)
//                        .user(taskField.getValue()).call().entity(Integer.class))
//                .thenAccept(r -> ui.access(() -> {
//                    resultField.setValue(String.valueOf(r));
//                    resultCombo.setValue(r);
//                }));

        // 4. Stream the answer token by token
//        var ui = UI.getCurrent();
//        resultArea.clear();
//        chatClient.prompt().user(taskField.getValue()).stream().content()
//                .subscribe(token ->
//                        ui.access(() -> resultArea.setValue(resultArea.getValue() + token)));
    }
}
