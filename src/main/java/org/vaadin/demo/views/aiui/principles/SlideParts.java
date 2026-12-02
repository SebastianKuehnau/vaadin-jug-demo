package org.vaadin.demo.views.aiui.principles;

import org.vaadin.demo.views.shared.NextSlide;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasStyle;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;

/** Building blocks shared by the three principle slides; positions and sizes live in ai-principles.css. */
final class SlideParts {

    private SlideParts() {
    }

    /**
     * The 16:9 slide with eyebrow, heading and Vaadin logo; {@code content} goes in between. The logo
     * opens {@code next}.
     */
    static Div slide(Class<? extends Component> next, String eyebrow, String heading, Component... content) {
        var slide = styled(new Div(styled(new Span(eyebrow), "eyebrow"), new H1(heading)), "slide");
        slide.add(content);
        slide.add(NextSlide.linkTo(styled(new Image("images/vaadin-logo-black.svg", "Vaadin"), "logo"), next));
        return slide;
    }

    /** "STRUCTURED OUTPUT · one round trip, …" above the diagram. */
    static Div section(String name, String description) {
        return styled(new Div(styled(new Span(name), "section-name"), new Span("  ·  " + description)), "section");
    }

    /** A rounded box with a bold title and lines below, e.g. "Vaadin app" or "LLM". */
    static Div box(String className, String title, String... textLines) {
        return styled(new Div(styled(new Span(title), "box-title"), lines(textLines)), "box", className);
    }

    /** An arrow; its position, direction and weight come from the given CSS classes. */
    static Div arrow(String... classNames) {
        return styled(new Div(), "arrow", classNames);
    }

    /** One block per line, so the line breaks never depend on the font or the width. */
    static Div lines(String... lines) {
        var div = new Div();
        for (var line : lines) {
            div.add(new Span(line));
        }
        return styled(div, "lines");
    }

    static <T extends HasStyle> T styled(T component, String className, String... more) {
        component.addClassName(className);
        component.addClassNames(more);
        return component;
    }
}
