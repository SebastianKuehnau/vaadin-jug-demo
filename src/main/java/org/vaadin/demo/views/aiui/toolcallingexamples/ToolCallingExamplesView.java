package org.vaadin.demo.views.aiui.toolcallingexamples;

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
import org.vaadin.demo.views.aiui.principles.ToolCallingView;
import org.vaadin.demo.views.aiui.toolcallingexamples.tabs.ToolCallingTab;
import org.vaadin.demo.views.shared.sourcecode.HasSourceCode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The AI operates the UI itself: one tab per tool calling example (so far one), built like
 * Structured Output Examples. The selected tab is part of the URL
 * ({@code /ai-ui/tool-calling/examples/tools}); the source code panel shows the selected tab's code.
 */
@Route("ai-ui/tool-calling/examples/:tab?")
@PageTitle("Tool Calling Examples")
// Nested below the Tool Calling slide in the side menu.
@Menu(title = "Examples", order = 1, parent = ToolCallingView.class)
@StyleSheet("views/structured-output-examples.css")
public class ToolCallingExamplesView extends VerticalLayout implements BeforeEnterObserver, HasSourceCode {

    private final TabSheet tabSheet = new TabSheet();
    private final Map<String, Tab> tabs = new HashMap<>();

    public ToolCallingExamplesView(OpenAiResponsesChatModel chatModel) {
        addTab("tools", "1. Tool Calling", new ToolCallingTab(chatModel));

        // Keep the URL and the source code panel in sync with the selected tab.
        tabSheet.addSelectedChangeListener(event -> {
            event.getSelectedTab().getId().ifPresent(id -> getUI().ifPresent(ui -> ui.getPage().getHistory()
                    .replaceState(null, "ai-ui/tool-calling/examples/" + id)));
            HasSourceCode.sourceChanged(this);
        });

        tabSheet.setSizeFull();
        setSizeFull();
        add(tabSheet);
    }

    private void addTab(String id, String title, Component content) {
        var tab = new Tab(title);
        // The id is the URL segment; set it before adding, TabSheet links the content by it.
        tab.setId(id);
        tabs.put(id, tabSheet.add(tab, content));
    }

    @Override
    public boolean sourceButtonAlwaysVisible() {
        return true;
    }

    @Override
    public List<Class<?>> sourceClasses() {
        return List.of(tabSheet.getSelectedTab().getId().map(tabs::get)
                .map(tabSheet::getComponent).map(Object::getClass).orElse(getClass()));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.getRouteParameters().get("tab").map(tabs::get).ifPresent(tabSheet::setSelectedTab);
    }
}
