package org.vaadin.demo.views.nutshell.whatisvaadin;

import org.vaadin.demo.views.nutshell.addvaadin.AddVaadinView;
import org.vaadin.demo.views.shared.NextSlide;
import com.vaadin.flow.component.HasStyle;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Static slide from the talk: what Vaadin is, in six features. Built like the Takeaways slide as a
 * 16:9 slide that scales as a whole, so layout and line breaks stay the same; see what-is-vaadin.css.
 */
@Route("vaadin-in-a-nutshell/what-is-vaadin")
@PageTitle("What is Vaadin?")
@Menu(order = 0)
@StyleSheet("views/what-is-vaadin.css")
public class WhatIsVaadinView extends Div {

    public WhatIsVaadinView() {
        addClassName("what-is-vaadin-view");

        add(styled(new Div(
                styled(new Span("What is Vaadin?"), "eyebrow"),
                new H1("Full-stack web apps in pure Java"),
                feature("components", "55+ UI components",
                        "Buttons, forms, data grids", "and charts, ready for", "business apps."),
                feature("web-stack", "Modern web stack",
                        "Web Components, npm and", "Vite under the hood,", "managed for you."),
                feature("java-only", "Java only",
                        "Write the whole UI in Java:", "no HTML, CSS or JavaScript", "required.*"),
                feature("secure", "Secure by default",
                        "UI state and logic stay on the", "server. CSRF and XSS", "protection built in."),
                feature("ecosystem", "Java ecosystem",
                        "Runs with Spring Boot or", "Jakarta EE and ships as a", "JAR or WAR."),
                feature("agent", "Agent ready",
                        "MCP server and skills give", "coding agents current Vaadin", "knowledge."),
                styled(new Span("* HTML, CSS and JavaScript remain available when you need them."), "footnote"),
                NextSlide.linkTo(styled(new Image("images/vaadin-logo-black.svg", "Vaadin"), "logo"),
                        AddVaadinView.class)), "slide"));
    }

    /** One feature: blue icon tile, label and a description whose lines break exactly as on the slide. */
    private static Div feature(String name, String label, String... textLines) {
        var text = new Div();
        for (var line : textLines) {
            text.add(new Span(line));
        }
        var feature = styled(new Div(
                styled(new Div(new Image("images/what-is-vaadin/" + name + ".png", "")), "icon"),
                styled(new Span(label), "label"),
                styled(text, "text")), "feature");
        feature.addClassName("feature--" + name);
        return feature;
    }

    private static <T extends HasStyle> T styled(T component, String className) {
        component.addClassName(className);
        return component;
    }
}
