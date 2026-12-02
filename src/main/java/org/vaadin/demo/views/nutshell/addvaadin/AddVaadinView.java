package org.vaadin.demo.views.nutshell.addvaadin;

import org.vaadin.demo.views.nutshell.helloworld.HelloWorldView;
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
 * Static slide: the minimal way to add Vaadin to an existing (Spring Boot) Java project, i.e. the two
 * dependencies in the pom.xml. Built like the Takeaways slide as a 16:9 slide that scales as a whole;
 * see add-vaadin.css.
 */
@Route("vaadin-in-a-nutshell/add-vaadin")
@PageTitle("Add Vaadin")
@Menu(order = 1)
@StyleSheet("views/add-vaadin.css")
public class AddVaadinView extends Div {

    private static final String VERSION = "25.3.7";

    public AddVaadinView() {
        addClassName("add-vaadin-view");

        var code = styled(new Div(
                styled(new Span("pom.xml"), "file-name"),
                styled(new Div(
                        line(0, tag("<dependency>")),
                        line(1, tag("<groupId>"), text("com.vaadin"), tag("</groupId>")),
                        line(1, tag("<artifactId>"), text("vaadin-spring-boot-starter"), tag("</artifactId>")),
                        line(1, tag("<version>"), text(VERSION), tag("</version>")),
                        line(0, tag("</dependency>")),
                        line(0, tag("<dependency>")),
                        line(1, tag("<groupId>"), text("com.vaadin"), tag("</groupId>")),
                        line(1, tag("<artifactId>"), text("vaadin-dev"), tag("</artifactId>")),
                        line(1, tag("<version>"), text(VERSION), tag("</version>")),
                        line(1, tag("<optional>"), text("true"), tag("</optional>")),
                        line(0, tag("</dependency>"))), "code")), "code-card");

        add(styled(new Div(
                styled(new Span("Vaadin in a Nutshell"), "eyebrow"),
                new H1("Add Vaadin to your Java project"),
                styled(new Span("Minimal approach"), "tag"),
                code,
                note(1, "card-1", "vaadin-spring-boot-starter",
                        "Vaadin Flow, the components", "and the Spring Boot integration"),
                note(2, "card-2", "vaadin-dev",
                        "Dev tools like hot reload,", "optional: not in production"),
                NextSlide.linkTo(styled(new Image("images/vaadin-logo-black.svg", "Vaadin"), "logo"),
                        HelloWorldView.class)), "slide"));
    }

    /** One line of XML, indented by four spaces per level. */
    private static Div line(int indent, Span... parts) {
        var line = new Div();
        line.add(new Span("    ".repeat(indent)));
        line.add(parts);
        return line;
    }

    private static Span tag(String tag) {
        return styled(new Span(tag), "xml-tag");
    }

    private static Span text(String text) {
        return styled(new Span(text), "xml-text");
    }

    /** A card explaining one dependency; the text lines break exactly as given. */
    private static Div note(int number, String className, String artifactId, String... textLines) {
        var text = new Div();
        for (var textLine : textLines) {
            text.add(new Span(textLine));
        }
        var card = styled(new Div(
                styled(new Div(), "bar"),
                styled(new Span("%02d".formatted(number)), "number"),
                styled(new Span(artifactId), "artifact"),
                styled(text, "text")), "card");
        card.addClassName(className);
        return card;
    }

    private static <T extends HasStyle> T styled(T component, String className) {
        component.addClassName(className);
        return component;
    }
}
