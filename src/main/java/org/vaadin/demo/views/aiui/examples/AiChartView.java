package org.vaadin.demo.views.aiui.examples;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.ai.chart.ChartAiController;
import com.vaadin.flow.component.ai.orchestrator.AiOrchestrator;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.vaadin.demo.views.aiui.shared.ExamplesButton;
import org.vaadin.demo.views.aiui.shared.ExpenseDatabaseProvider;
import org.vaadin.demo.views.aiui.shared.LlmProviders;

import java.time.LocalDate;

/**
 * Use case 6: AI-generated chart. {@link ChartAiController} lets the LLM write one SQL query per
 * series and the Highcharts configuration; both are applied together at the end of the turn.
 */
@Route("ai-ui/examples/ai-chart")
@PageTitle("AI Chart *")
@Menu(order = 6)
@StyleSheet("views/ai-ui.css")
public class AiChartView extends VerticalLayout {

    private static final String SYSTEM_PROMPT = """
            You build charts of the company's expense claims for the user. Today is %s.
            Always give the chart a title and axis titles. Follow-up requests modify the current \
            chart. After updating the chart, reply with one short sentence describing it.

            Currencies: AMOUNT is in the currency of the CURRENCY column (mostly EUR, some CHF, \
            USD, CZK). Never sum amounts of different currencies. Unless the user asks about \
            other currencies, only chart EUR claims (WHERE CURRENCY = 'EUR'), label amounts as \
            EUR and say "EUR claims only" in the subtitle. If the user asks for all currencies, \
            use CURRENCY as the series instead.

            Time axis: bucket dates as text labels on a category axis, never as dates or \
            timestamps, and order them chronologically:
            - month: TO_CHAR(EXPENSE_DATE, 'YYYY-MM'), e.g. 2026-02
            - quarter: TO_CHAR(EXPENSE_DATE, 'YYYY-"Q"Q'), e.g. 2026-Q1
            """;

    public AiChartView(LlmProviders llmProviders, ExpenseDatabaseProvider expenseDatabase) {
        addClassName("ai-chart-view");
        setSizeFull();

        var chart = new Chart();
        chart.setSizeFull();

        var aiNote = new Paragraph("Ask for a chart — the AI writes the queries and the chart configuration.");
        aiNote.addClassName("ai-note");
        var messageInput = new MessageInput();
        // Fills the rest of the row next to the examples button, without overflowing it.
        messageInput.setMinWidth("0");

        var orchestrator = AiOrchestrator
                .builder(llmProviders.create(), SYSTEM_PROMPT.formatted(LocalDate.now()))
                .withInput(messageInput)
                .withController(new ChartAiController(chart, expenseDatabase))
                .withRequestListener(event -> aiNote.setText("Working on: " + event.getUserMessage()))
                .withResponseListener(event -> getUI().ifPresent(ui -> ui.access(() -> aiNote.setText(
                        event.getError().map(e -> "AI request failed: " + e.getMessage())
                                .orElse(event.getResponse())))))
                .build();

        var examples = new ExamplesButton(ExamplesButton.fillInto(messageInput),
                "Monthly expenses as a column chart, stacked by category",
                "Share of each category as a pie chart",
                "Compare departments per quarter",
                "Make it a line chart and add a legend");
        var inputRow = new HorizontalLayout(examples, messageInput);
        inputRow.setWidthFull();
        inputRow.setAlignItems(Alignment.CENTER);
        inputRow.expand(messageInput);

        add(inputRow, aiNote, chart);
    }
}
