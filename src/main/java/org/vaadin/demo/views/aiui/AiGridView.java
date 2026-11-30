package org.vaadin.demo.views.aiui;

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
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.vaadin.demo.views.aiui.services.ExpenseDatabaseProvider;
import org.vaadin.demo.views.aiui.services.LlmProviders;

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

        Grid<AiDataRow> grid = new Grid<>();
        grid.setSizeFull();
        grid.setEmptyStateText("Ask for a table of expenses — the AI writes the query and builds the columns.");

        Paragraph aiNote = new Paragraph();
        aiNote.addClassName("ai-note");
        MessageInput messageInput = new MessageInput();
        messageInput.setWidthFull();

        AiOrchestrator orchestrator = AiOrchestrator
                .builder(llmProviders.create(), SYSTEM_PROMPT.formatted(LocalDate.now()))
                .withInput(messageInput)
                .withController(new GridAiController(grid, expenseDatabase))
                .withRequestListener(event -> aiNote.setText("Working on: " + event.getUserMessage()))
                .withResponseListener(event -> getUI().ifPresent(ui -> ui.access(() -> aiNote.setText(
                        event.getError().map(e -> "AI request failed: " + e.getMessage())
                                .orElse(event.getResponse())))))
                .build();

        add(new PromptSuggestions(orchestrator::prompt,
                        "Top 10 most expensive expenses of the last 3 months",
                        "Total per employee and category, grouped under Employee",
                        "All rejected expenses with their description",
                        "Hotel nights in Vienna, Zurich or Graz"),
                messageInput, aiNote, grid);
    }
}
