package org.vaadin.demo.views.aiui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;
import org.vaadin.demo.views.aiui.services.ComplianceService;
import org.vaadin.demo.views.aiui.services.ExpenseDatabaseProvider;
import org.vaadin.demo.views.aiui.services.LlmProviders;
import org.vaadin.demo.repository.ExpenseRepository;
import org.vaadin.demo.views.aiui.tabs.*;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.HashMap;
import java.util.Map;

/**
 * Showcase: using AI to operate the UI. One tab per use case; the selected tab is part of the URL
 * ({@code /ai-ui/ai-chart}), so the assistant in the first tab can navigate between them and every
 * tab can be deep-linked during the talk.
 */
@Route("ai-ui/:tab?")
@PageTitle("AI-Driven UI")
@Menu(order = 3, icon = LineAwesomeIconUrl.ROBOT_SOLID)
@StyleSheet("views/ai-ui.css")
public class AiUiView extends VerticalLayout implements BeforeEnterObserver {

    private final TabSheet tabSheet = new TabSheet();
    private final Map<String, Tab> tabs = new HashMap<>();

    public AiUiView(LlmProviders llmProviders, ExpenseRepository expenseRepository,
                    ComplianceService complianceService, ExpenseDatabaseProvider expenseDatabase,
                    OpenAiResponsesChatModel chatModel) {
        addClassName("ai-ui-view");
        setSizeFull();

        addTab("nav-assistant", "Navigation-Assistant", new NavAssistantTab(chatModel));
        addTab("form-filler", "Form Filler", new FormFillerTab(chatModel));
        addTab("compliance", "Compliance Check", new ComplianceTab(complianceService, expenseRepository));
        addTab("ai-form-filler", "AI Form Filler *", new ReceiptTab(llmProviders, expenseRepository));
        addTab("ai-grid", "AI Grid *", new AiGridTab(llmProviders, expenseDatabase));
        addTab("ai-chart", "AI Chart *", new AiChartTab(llmProviders, expenseDatabase));

        // Keep the URL in sync with the selected tab without a server round-trip navigation.
        tabSheet.addSelectedChangeListener(event -> event.getSelectedTab().getId().ifPresent(id ->
                getUI().ifPresent(ui -> ui.getPage().getHistory().replaceState(null, "ai-ui/" + id))));

        tabSheet.setSizeFull();
        add(tabSheet);
    }

    private void addTab(String id, String title, Component content) {
        Tab tab = new Tab(title);
        // The id is the URL segment (/ai-ui/<id>); set it before adding, TabSheet links the content by it.
        tab.setId(id);
        tabs.put(id, tabSheet.add(tab, content));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.getRouteParameters().get("tab").map(tabs::get).ifPresent(tabSheet::setSelectedTab);
    }
}
