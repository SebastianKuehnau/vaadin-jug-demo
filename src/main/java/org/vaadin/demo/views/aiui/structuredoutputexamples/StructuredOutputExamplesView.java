package org.vaadin.demo.views.aiui.structuredoutputexamples;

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
import org.vaadin.demo.views.aiui.principles.StructuredOutputView;
import org.vaadin.demo.views.aiui.structuredoutputexamples.tabs.AsyncTab;
import org.vaadin.demo.views.aiui.structuredoutputexamples.tabs.JsonTab;
import org.vaadin.demo.views.aiui.structuredoutputexamples.tabs.NumberTab;
import org.vaadin.demo.views.aiui.structuredoutputexamples.tabs.StreamingTab;
import org.vaadin.demo.views.aiui.structuredoutputexamples.tabs.TextTab;
import org.vaadin.demo.views.shared.sourcecode.HasSourceCode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The smallest possible AI-driven UI, one tab per way to get an answer from the AI: text, a Java type,
 * in the background, streamed, and as enforced JSON. The selected tab is part of the URL
 * ({@code /ai-ui/structured-output/examples/json}); the source code panel shows the selected tab's code.
 * Tool calling has its own view, {@code ToolCallingExamplesView}.
 */
@Route("ai-ui/structured-output/examples/:tab?")
@PageTitle("Structured Output Examples")
// Nested below the Structured Output slide in the side menu.
@Menu(title = "Examples", order = 1, parent = StructuredOutputView.class)
@StyleSheet("views/structured-output-examples.css")
public class StructuredOutputExamplesView extends VerticalLayout implements BeforeEnterObserver, HasSourceCode {

    private final TabSheet tabSheet = new TabSheet();
    private final Map<String, Tab> tabs = new HashMap<>();

    public StructuredOutputExamplesView(OpenAiResponsesChatModel chatModel) {
        addTab("text", "1. Text", new TextTab(chatModel));
        addTab("number", "2. Number", new NumberTab(chatModel));
        addTab("async", "3. Async", new AsyncTab(chatModel));
        addTab("streaming", "4. Streaming", new StreamingTab(chatModel));
        addTab("json", "5. JSON", new JsonTab(chatModel));

        // Keep the URL and the source code panel in sync with the selected tab.
        tabSheet.addSelectedChangeListener(event -> {
            event.getSelectedTab().getId().ifPresent(id -> getUI().ifPresent(ui -> ui.getPage().getHistory()
                    .replaceState(null, "ai-ui/structured-output/examples/" + id)));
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
