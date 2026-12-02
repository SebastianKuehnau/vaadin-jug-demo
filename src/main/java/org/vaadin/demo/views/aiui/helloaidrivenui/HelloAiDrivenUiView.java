package org.vaadin.demo.views.aiui.helloaidrivenui;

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
import org.vaadin.demo.views.aiui.AiUiView;
import org.vaadin.demo.views.aiui.helloaidrivenui.tabs.AsyncTab;
import org.vaadin.demo.views.aiui.helloaidrivenui.tabs.JsonTab;
import org.vaadin.demo.views.aiui.helloaidrivenui.tabs.NumberTab;
import org.vaadin.demo.views.aiui.helloaidrivenui.tabs.StreamingTab;
import org.vaadin.demo.views.aiui.helloaidrivenui.tabs.TextTab;
import org.vaadin.demo.views.aiui.helloaidrivenui.tabs.ToolCallingTab;
import org.vaadin.demo.views.shared.sourcecode.HasSourceCode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The smallest possible AI-driven UI, one tab per way to call the AI: text, a Java type, in the
 * background, through a tool, streamed, and as a JSON record. The selected tab is part of the URL
 * ({@code /ai-ui/hello-ai-driven-ui/tools}); the source code panel shows the selected tab's code.
 */
@Route("ai-ui/hello-ai-driven-ui/:tab?")
@PageTitle("Hello AI-Driven UI (code)")
@Menu(order = 4, parent = AiUiView.class)
@StyleSheet("views/hello-ai-driven-ui.css")
public class HelloAiDrivenUiView extends VerticalLayout implements BeforeEnterObserver, HasSourceCode {

    private final TabSheet tabSheet = new TabSheet();
    private final Map<String, Tab> tabs = new HashMap<>();

    public HelloAiDrivenUiView(OpenAiResponsesChatModel chatModel) {
        addTab("text", "1. Text", new TextTab(chatModel));
        addTab("number", "2. Number", new NumberTab(chatModel));
        addTab("async", "3. Async", new AsyncTab(chatModel));
        addTab("tools", "4. Tool Calling", new ToolCallingTab(chatModel));
        addTab("streaming", "5. Streaming", new StreamingTab(chatModel));
        addTab("json", "6. JSON", new JsonTab(chatModel));

        // Keep the URL and the source code panel in sync with the selected tab.
        tabSheet.addSelectedChangeListener(event -> {
            event.getSelectedTab().getId().ifPresent(id -> getUI().ifPresent(ui -> ui.getPage().getHistory()
                    .replaceState(null, "ai-ui/hello-ai-driven-ui/" + id)));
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
