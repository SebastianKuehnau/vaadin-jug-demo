package org.vaadin.demo.views.thankyou;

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
import org.vaadin.lineawesome.LineAwesomeIconUrl;

/** Static closing slide of the talk: questions, contact and the repository of this demo (with a QR code). */
@Route("thank-you")
@PageTitle("Thank you")
@Menu(order = 10, icon = LineAwesomeIconUrl.HAND_PEACE)
@StyleSheet("views/thank-you.css")
public class ThankYouView extends Div {

    private static final String REPOSITORY = "https://github.com/SebastianKuehnau/vaadin-jug-demo/tree/2026-12-JUGVIE";

    public ThankYouView() {
        addClassName("thank-you-view");

        // One line per path segment, as on the slide.
        var repository = new Anchor(REPOSITORY, new Span("github.com/"), new Span("SebastianKuehnau/"),
                new Span("vaadin-jug-demo/"), new Span("tree/2026-12-JUGVIE"));
        repository.setTarget(AnchorTarget.BLANK);

        var links = styled(new Div(
                styled(new Anchor("mailto:seb@vaadin.com", "seb@vaadin.com"), "contact"),
                styled(repository, "contact")), "links");
        var qrCode = new Anchor(REPOSITORY, new Image("images/thank-you-qr.svg", "QR code of the repository"));
        qrCode.setTarget(AnchorTarget.BLANK);
        qrCode.addClassName("qr-code");

        var text = styled(new Div(
                styled(new Span("Questions?"), "questions"),
                new H1("Thank you for your attention!"),
                styled(new Div(links, qrCode), "footer")), "text");

        add(text, styled(new Image("images/thank-you-deer.png", ""), "deer"));
    }

    private static <T extends HasStyle> T styled(T component, String className) {
        component.addClassName(className);
        return component;
    }
}
