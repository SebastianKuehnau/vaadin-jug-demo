package org.vaadin.demo.views.aiui.principles;

import org.vaadin.demo.views.aiui.structuredoutputexamples.StructuredOutputExamplesView;
import static org.vaadin.demo.views.aiui.principles.SlideParts.*;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Static slide from the talk: structured output in one round trip, and the two places the JSON schema
 * can live (A: in the prompt text, e.g. {@code entity(Integer.class)}; B: as an API parameter the
 * provider enforces, {@code EntityParamSpec::useProviderStructuredOutput}). See ai-principles.css.
 */
@Route("ai-ui/structured-output")
@PageTitle("Structured Output")
@Menu(order = 2)
@StyleSheet("views/ai-principles.css")
public class StructuredOutputView extends Div {

    public StructuredOutputView() {
        addClassNames("ai-principles-view", "structured-slide");

        add(slide(StructuredOutputExamplesView.class, "How does AI talk to Vaadin?", "The AI returns data",
                section("Structured output", "one round trip, large messages"),
                box("box--app", "Vaadin app", "validates the JSON, updates", "the UI"),
                box("box--llm", "LLM", "answers once"),
                styled(new Span("prompt + JSON schema (A or B)"), "arrow-label", "so-label-1"),
                arrow("arrow--right", "so-arrow-1"),
                variant("so-variant-a", "A · Schema in the prompt",
                        "Part of the prompt text: the model should follow it."),
                variant("so-variant-b", "B · Schema as API parameter",
                        "Sent next to the prompt: the provider enforces it."),
                arrow("arrow--left", "so-arrow-2"),
                styled(new Div(new Span("complete JSON result, shaped by the schema"),
                        styled(new Span("A: should match  ·  B: always matches"), "arrow-label-small")),
                        "arrow-label", "so-label-2")));
    }

    private static Div variant(String className, String label, String text) {
        return styled(new Div(styled(new Span(label), "variant-label"), new Span(text)), "variant", className);
    }
}
