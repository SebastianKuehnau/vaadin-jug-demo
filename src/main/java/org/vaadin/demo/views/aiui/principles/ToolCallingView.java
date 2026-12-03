package org.vaadin.demo.views.aiui.principles;

import org.vaadin.demo.views.aiui.toolcallingexamples.ToolCallingExamplesView;
import static org.vaadin.demo.views.aiui.principles.SlideParts.*;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Static slide from the talk: tool calling in several round trips, the model decides each step; the
 * arrows get heavier as the conversation grows. See ai-principles.css.
 */
@Route("ai-ui/tool-calling")
@PageTitle("Tool Calling")
@Menu(order = 4)
@StyleSheet("views/ai-principles.css")
public class ToolCallingView extends Div {

    public ToolCallingView() {
        addClassNames("ai-principles-view", "tools-slide");

        var slide = slide(ToolCallingExamplesView.class, "How does AI talk to Vaadin?", "The AI calls your Java",
                section("Tool calling", "several small round trips, the model decides each step"),
                box("box--app", "Vaadin app", "runs each @Tool method,", "updates the UI"),
                box("box--llm", "LLM", "picks the next tool or", "answers"));
        String[] labels = {"prompt + tool list", "tool call 1", "result 1", "tool call 2", "result 2", "final answer"};
        for (int i = 0; i < labels.length; i++) {
            var step = "tc-step-" + (i + 1);
            slide.add(styled(new Span(labels[i]), "arrow-label", step),
                    arrow(i % 2 == 0 ? "arrow--right" : "arrow--left", step));
        }
        add(slide);
    }
}
