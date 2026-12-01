package org.vaadin.demo.views.aiui.callaiprinciples;

import com.vaadin.flow.component.HasStyle;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Static explainer (taken from the talk's slides): the two ways an AI talks to a Vaadin app —
 * structured output (one round trip, complete JSON result) and tool calling (several round trips,
 * the model decides each step).
 */
@Route("ai-ui/call-ai-principles")
@PageTitle("Call AI Principles")
@Menu(order = 1)
@StyleSheet("views/call-ai-principles.css")
public class CallAiPrinciplesView extends Div {

    public CallAiPrinciplesView() {
        addClassName("call-ai-principles-view");

        add(styled(new Span("How does AI talk to Vaadin?"), "eyebrow"),
                new H1("The AI returns data or calls your Java"),

                section("Tool calling", "several small round trips, the model decides each step"),
                diagram(true,
                        box("Vaadin app", "runs each @Tool method, updates the UI", "app"),
                        styled(new Div(arrow("prompt + tool list", "right", "w1"),
                                arrow("tool call 1", "left", "w2"),
                                arrow("result 1", "right", "w2"),
                                arrow("tool call 2", "left", "w3"),
                                arrow("result 2", "right", "w3"),
                                arrow("final answer", "left", "w3", "final")), "arrows"),
                        box("LLM", "picks the next tool or answers", "llm")),

                styled(new Div(), "divider"),

                section("Structured output", "one round trip, large messages"),
                diagram(false,
                        box("Vaadin app", "validates the JSON, updates the UI", "app"),
                        styled(new Div(arrow("prompt + JSON schema", "right", "big", "w5"),
                                arrow("complete JSON result", "left", "big", "w6")), "arrows"),
                        box("LLM", "answers once", "llm")),

                styled(new Div(styled(new Span("Rule of thumb"), "rule-of-thumb__label"),
                        new UnorderedList(
                                new ListItem(new Span("AI acting on its own in the UI → "), highlight("tool calling")),
                                new ListItem(new Span("a clear-cut result (filter, rating, form values) → "),
                                        highlight("structured output")))),
                        "rule-of-thumb"));
    }

    private static Div section(String name, String description) {
        var title = new Div(new Span(name), new Span(" · "), new Span(description));
        title.addClassName("section-title");
        return title;
    }

    private static Div diagram(boolean toolCalling, Div app, Div arrows, Div llm) {
        var diagram = new Div(app, arrows, llm);
        diagram.addClassNames("diagram", toolCalling ? "diagram--tools" : "diagram--structured");
        return diagram;
    }

    private static Div box(String title, String text, String variant) {
        var box = new Div(new Span(title), new Span(text));
        box.addClassNames("box", "box--" + variant);
        return box;
    }

    /** An arrow with a label; variants like "w3" set the line weight (see call-ai-principles.css). */
    private static Div arrow(String label, String direction, String... variants) {
        var arrow = new Div(new Span(label), new Div());
        arrow.addClassNames("arrow", "arrow--" + direction);
        for (var variant : variants) {
            arrow.addClassName("arrow--" + variant);
        }
        return arrow;
    }

    private static Span highlight(String text) {
        return styled(new Span(text), "highlight");
    }

    private static <T extends HasStyle> T styled(T component, String className) {
        component.addClassName(className);
        return component;
    }
}
