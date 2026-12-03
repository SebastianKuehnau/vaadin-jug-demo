package org.vaadin.demo.views.aiui.principles;

import static org.vaadin.demo.views.aiui.principles.SlideParts.*;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Static slide from the talk: how a Vaadin app talks to an LLM (through an AI framework) and the two
 * ways to use it, structured output and tool calling. A 16:9 slide that scales as a whole; see
 * ai-principles.css.
 */
@Route("ai-ui/how-does-it-connect")
@PageTitle("How Does It Connect?")
@Menu(order = 1)
@StyleSheet("views/ai-principles.css")
public class HowDoesItConnectView extends Div {

    public HowDoesItConnectView() {
        addClassNames("ai-principles-view", "connect-slide");

        var framework = styled(new Div(
                styled(new Span("AI framework"), "framework-label"),
                styled(new Span("Spring AI"), "chip", "chip--spring"),
                styled(new Span("LangChain4j"), "chip", "chip--langchain4j"),
                styled(new Span("Koog · Kotlin"), "chip", "chip--koog"),
                styled(new Span("Same principle, different API"), "framework-caption")), "framework");

        add(slide(StructuredOutputView.class, "Framework & approaches", "Connect your Vaadin app to an AI",
                box("box--app", "Vaadin app", "your Java code"),
                arrow("arrow--right", "connect-arrow-1"),
                arrow("arrow--left", "connect-arrow-2"),
                framework,
                arrow("arrow--right", "connect-arrow-3"),
                arrow("arrow--left", "connect-arrow-4"),
                box("box--llm", "LLM", "OpenAI, Claude,", "Ollama, …"),
                card(1, "Ask & get a result", "→ STRUCTURED OUTPUT",
                        "You ask, the AI returns a concrete result", "(text, number, JSON). Your code acts on it."),
                card(2, "Let the AI decide", "→ TOOL CALLING (@Tool)",
                        "You describe what the app can do, the AI", "picks which methods to call on its own.")));
    }

    private static Div card(int number, String title, String approach, String... textLines) {
        var card = styled(new Div(
                styled(new Div(), "bar"),
                styled(new Span("%02d".formatted(number)), "number"),
                styled(new Span(title), "card-title"),
                styled(lines(textLines), "card-text"),
                styled(new Span(approach), "card-approach")), "card");
        card.addClassName("card-" + number);
        return card;
    }
}
