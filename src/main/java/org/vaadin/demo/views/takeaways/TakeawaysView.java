package org.vaadin.demo.views.takeaways;

import org.vaadin.demo.views.thankyou.ThankYouView;
import org.vaadin.demo.views.shared.NextSlide;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasStyle;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

/**
 * Static wrap-up slide of the talk (five takeaway cards). Rebuilt as a 16:9 slide that scales as a
 * whole, so layout and line breaks stay the same at any window size; see takeaways.css.
 */
@Route("takeaways")
@PageTitle("Takeaways")
@Menu(order = 9, icon = LineAwesomeIconUrl.CLIPBOARD_CHECK_SOLID)
@StyleSheet("views/takeaways.css")
public class TakeawaysView extends Div {

    public TakeawaysView() {
        addClassName("takeaways-view");

        var approaches = styled(new Div(
                approach("Structured output", "Clear-cut result. Fast and", "controlled, but one step only."),
                styled(new Div(), "divider"),
                approach("Tool calling", "Model decides. Flexible and", "multi-step, but less control.")),
                "approaches");

        add(styled(new Div(
                styled(new Span("Wrap-up"), "eyebrow"),
                new H1("Takeaways"),
                card(1, approaches, "Pick the right approach, know its trade-offs"),
                card(2, null, "Give the AI only the", "information it needs"),
                card(3, null, "Be precise in rules and", "prompts"),
                card(4, null, "Keep the UI responsive", "and show loading", "processes to the user"),
                card(5, null, "Confirm before", "executing"),
                NextSlide.linkTo(styled(new Image("images/vaadin-logo-black.svg", "Vaadin"), "logo"),
                        ThankYouView.class)), "slide"));
    }

    /** A takeaway card; the title lines break exactly as on the slide, whatever the font. */
    private static Div card(int number, Component extra, String... titleLines) {
        var card = styled(new Div(
                styled(new Div(), "bar"),
                styled(new Span("%02d".formatted(number)), "number"),
                styled(lines(titleLines), "title")), "card");
        card.addClassName("card-" + number);
        if (extra != null) {
            card.add(extra);
        }
        return card;
    }

    private static Div approach(String name, String... textLines) {
        return styled(new Div(styled(new Span(name), "name"), styled(lines(textLines), "text")), "approach");
    }

    /** One block per line, so the line breaks never depend on the font or the width. */
    private static Div lines(String... lines) {
        var div = new Div();
        for (var line : lines) {
            div.add(new Span(line));
        }
        return div;
    }

    private static <T extends HasStyle> T styled(T component, String className) {
        component.addClassName(className);
        return component;
    }
}
