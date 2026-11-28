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

import java.util.EnumMap;
import java.util.Map;

/**
 * Showcase: using AI to operate the UI. One tab per use case; the selected tab is part of the URL
 * ({@code /ai-ui/receipt}), so the assistant in the first tab can navigate between them and every
 * tab can be deep-linked during the talk.
 */
@Route("ai-ui/:tab?")
@PageTitle("AI-Driven UI")
@Menu(order = 3, icon = LineAwesomeIconUrl.ROBOT_SOLID)
@StyleSheet("views/ai-ui.css")
public class AiUiView extends VerticalLayout implements BeforeEnterObserver {

    private final TabSheet tabSheet = new TabSheet();
    private final Map<AiTab, Tab> tabs = new EnumMap<>(AiTab.class);

    public AiUiView(LlmProviders llmProviders, ExpenseRepository expenseRepository,
                    ComplianceService complianceService, ExpenseDatabaseProvider expenseDatabase,
                    OpenAiResponsesChatModel chatModel) {
        addClassName("ai-ui-view");
        setSizeFull();

        addTab(AiTab.NAVASSISTANT, new AssistantTab(llmProviders, this::select));
        addTab(AiTab.FORMFILLER, new FormFillerTab(chatModel));
        addTab(AiTab.COMPLIANCE, new ComplianceTab(complianceService, expenseRepository));
        addTab(AiTab.AIFORMFILLER, new ReceiptTab(llmProviders, expenseRepository));
        addTab(AiTab.AIGRID, new AiGridTab(llmProviders, expenseDatabase));
        addTab(AiTab.AICHART, new AiChartTab(llmProviders, expenseDatabase));

        // Keep the URL in sync with the selected tab without a server round-trip navigation.
        tabSheet.addSelectedChangeListener(event -> tabFor(event.getSelectedTab()).ifPresent(tab ->
                getUI().ifPresent(ui -> ui.getPage().getHistory().replaceState(null, "ai-ui/" + tab.id()))));

        tabSheet.setSizeFull();
        add(tabSheet);
    }

    private void addTab(AiTab aiTab, Component content) {
        tabs.put(aiTab, tabSheet.add(aiTab.title(), content));
    }

    /** Selects the given tab; must be called with the UI lock held. */
    public void select(AiTab tab) {
        tabSheet.setSelectedTab(tabs.get(tab));
    }

    private java.util.Optional<AiTab> tabFor(Tab tab) {
        return tabs.entrySet().stream().filter(e -> e.getValue().equals(tab)).map(Map.Entry::getKey).findFirst();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.getRouteParameters().get("tab").flatMap(AiTab::fromId).ifPresent(this::select);
    }
}
