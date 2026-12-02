package org.vaadin.demo.views.aiui.draiv;

import org.vaadin.demo.views.takeaways.TakeawaysView;
import org.vaadin.demo.views.shared.NextSlide;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasStyle;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.AnchorTarget;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Static explainer (a slide from the talk): Marc Englund's Vaadin Create 2026 talk introducing draiv.
 * The talk card is rebuilt from components (only the video thumbnail is an image), so it stays sharp.
 */
@Route("ai-ui/draiv/more-examples")
@PageTitle("More Examples")
@Menu(order = 3)
@StyleSheet("views/more-examples.css")
public class MoreExamplesView extends Div {

    private static final String TALK_URL = "https://vaadin.com/vaadin-create-2026";
    private static final String TITLE = "Introducing Draiv: Your GUI as an A(gent)I(nterface)";

    public MoreExamplesView() {
        addClassName("more-examples-view");

        var text = styled(new Div(
                styled(new Span("More examples"), "eyebrow"),
                new H1("Draiv: your GUI as an agent interface"),
                styled(new Span("Marc Englund"), "speaker"),
                styled(new Span("Vaadin Create 2026"), "event"),
                styled(new Anchor(TALK_URL, "vaadin.com/vaadin-create-2026", AnchorTarget.BLANK), "talk-link")),
                "text");

        add(text, talkCard(), NextSlide.linkTo(styled(new Image("images/vaadin-logo-black.svg", "Vaadin"), "logo"),
                TakeawaysView.class));
    }

    /** The talk as shown on vaadin.com/vaadin-create-2026. */
    private static Component talkCard() {
        var description = styled(new Span("Draiv is a working name for an experiment that lets AI agents use "
                + "Vaadin apps through a lightweight scripting language and a text-based view of the UI component "
                + "tree."), "talk-card__description");
        var body = styled(new Div(
                styled(new Span(TITLE), "talk-card__title"),
                description,
                styled(new Div(styled(new Span("Marc Englund"), "talk-card__speaker"),
                        styled(new Span("Product Strategist, Vaadin"), "talk-card__role")), "talk-card__person"),
                styled(new Span("Sign in to watch videos"), "talk-card__watch")), "talk-card__body");

        var card = new Anchor(TALK_URL, new Image("images/draiv-create-2026-thumbnail.jpg", TITLE), body);
        card.setTarget(AnchorTarget.BLANK);
        card.addClassName("talk-card");
        return card;
    }

    private static <T extends HasStyle> T styled(T component, String className) {
        component.addClassName(className);
        return component;
    }
}
