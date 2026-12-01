package org.vaadin.demo.views.aiui.examples;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;
import org.vaadin.demo.data.Expense;
import org.vaadin.demo.views.aiui.shared.ExamplesButton;

import java.time.LocalDate;

/**
 * Form filler with plain Vaadin and Spring AI (no commercial AI components): the user pastes or
 * types free text, Spring AI's structured output turns it into an {@link Expense} and the
 * {@link ExpenseForm}'s Binder shows it.
 */
@Route("ai-ui/examples/form-filler")
@PageTitle("Form Filler")
@Menu(order = 2)
@StyleSheet("views/ai-ui.css")
public class FormFillerView extends FlexLayout {

    private static final String SYSTEM_PROMPT = """
            Extract an expense claim from the user's text. Today is %s.
            Fill only values the text supports, use null for everything else (never an empty string). Do not invent values.
            Amount is the gross total including VAT; VAT only if the text states it.
            Description: one factual English sentence with the business purpose.
            """;

    private final ExpenseForm form = new ExpenseForm();
    private final TextArea input = new TextArea("Your text");
    private final ChatClient chatClient;

    public FormFillerView(OpenAiResponsesChatModel chatModel) {
        chatClient = ChatClient.create(chatModel);
        addClassName("form-filler-view");
        setFlexWrap(FlexWrap.WRAP);
        setSizeFull();

        // Left: free text in, button out.
        input.setPlaceholder("E.g. paste an e-mail or describe the expense…");
        input.setWidthFull();
        input.setMinRows(8);
        var fillButton = new Button("Fill form", _ -> fill());
        fillButton.addThemeVariants(ButtonVariant.PRIMARY);
        var examples = new ExamplesButton(input::setValue,
                "Taxi from Vienna airport to the hotel on 12.11., 38,50 € incl. 10% VAT, paid cash",
                "Lunch with a customer at Figlmüller yesterday, 86 EUR on the company card",
                "Anna bought a JetBrains licence for 249 USD");
        var textColumn = new VerticalLayout(new H3("1. Text"), examples.labelRowFor(input), input, fillButton);
        textColumn.addClassName("receipt-column");
        textColumn.setWidth(null);

        // Right: the expense form.
        var clearButton = new Button("Clear", _ -> form.getBinder().readBean(new Expense()));
        var formColumn = new VerticalLayout(new H3("2. Expense"), form, clearButton);
        formColumn.addClassName("form-column");
        formColumn.setWidth(null);

        add(textColumn, formColumn);
    }

    private void fill() {
        var expense = chatClient.prompt()
                .system(SYSTEM_PROMPT.formatted(LocalDate.now()))
                .user(input.getValue())
                .call()
                .entity(Expense.class);

        form.getBinder().readBean(expense);
    }
}
