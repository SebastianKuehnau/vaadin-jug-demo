package org.vaadin.demo.views.aiui.examples;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.ai.grid.AiDataRow;
import com.vaadin.flow.component.ai.grid.GridAiController;
import com.vaadin.flow.component.ai.orchestrator.AiOrchestrator;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.vaadin.demo.views.aiui.shared.ExamplesButton;
import org.vaadin.demo.views.aiui.shared.ExpenseDatabaseProvider;
import org.vaadin.demo.views.aiui.shared.LlmProviders;

import java.time.LocalDate;

/**
 * Use case 5: AI-generated grid. {@link GridAiController} lets the LLM inspect the schema and
 * write the SQL behind the grid; columns, renderers and lazy loading are generated. The
 * {@link ExpenseDatabaseProvider} restricts it to the read-only EXPENSE table.
 */
@Route("ai-ui/examples/ai-grid")
@PageTitle("AI Grid *")
@Menu(order = 5)
@StyleSheet("views/ai-ui.css")
public class AiGridView extends VerticalLayout {

    private static final String SYSTEM_PROMPT = """
            You build tables of the company's expense claims for the user. Today is %s.
            Use clear column headers and sort the most relevant rows first. Amounts are in the \
            currency of the CURRENCY column: show it next to amounts, and when summing across \
            rows group by currency or restrict to EUR. After updating the grid, reply with one \
            short sentence describing it.
            """;

    public AiGridView(LlmProviders llmProviders, ExpenseDatabaseProvider expenseDatabase) {
        addClassName("ai-grid-view");
        setSizeFull();

        var grid = new Grid<AiDataRow>();
        grid.setSizeFull();
        grid.setEmptyStateText("Ask for a table of expenses — the AI writes the query and builds the columns.");

        var aiNote = new Paragraph();
        aiNote.addClassName("ai-note");
        var messageInput = new MessageInput();
        // Fills the rest of the row next to the examples button, without overflowing it.
        messageInput.setMinWidth("0");

        var orchestrator = AiOrchestrator
                .builder(llmProviders.create(), SYSTEM_PROMPT.formatted(LocalDate.now()))
                .withInput(messageInput)
                .withController(new GridAiController(grid, expenseDatabase))
                .withRequestListener(event -> aiNote.setText("Working on: " + event.getUserMessage()))
                .withResponseListener(event -> getUI().ifPresent(ui -> ui.access(() -> aiNote.setText(
                        event.getError().map(e -> "AI request failed: " + e.getMessage())
                                .orElse(event.getResponse())))))
                .build();

        var examples = new ExamplesButton(ExamplesButton.fillInto(messageInput),
                "Top 10 most expensive expenses of the last 3 months",
                "Total per employee and category, grouped under Employee",
                "All rejected expenses with their description",
                "Hotel nights in Vienna, Zurich or Graz");
        var inputRow = new HorizontalLayout(examples, messageInput);
        inputRow.setWidthFull();
        inputRow.setAlignItems(Alignment.CENTER);
        inputRow.expand(messageInput);

        add(inputRow, aiNote, grid);
    }
}
