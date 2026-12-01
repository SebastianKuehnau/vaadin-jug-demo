package org.vaadin.demo.views.aiui.draiv;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.AnchorTarget;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Points to Matti Tahvonen's web-speech-demo: the same screen, three ways to talk to it (OS dictation,
 * the Web Speech API and a gpt-realtime conversation driving the UI through draiv). It runs as its own
 * app on port 8087; this view links to the running app and to the repository.
 */
@Route("ai-ui/draiv/lets-talk")
@PageTitle("Let's Talk")
@Menu(order = 2)
@StyleSheet("views/lets-talk.css")
public class LetsTalkView extends VerticalLayout {

    private static final String REPOSITORY = "https://github.com/mstahv/web-speech-demo";
    private static final String APP_URL = "http://localhost:8087/";

    public LetsTalkView() {
        addClassName("lets-talk-view");

        var openApp = new Anchor(APP_URL, "Open the app (localhost:8087)", AnchorTarget.BLANK);
        openApp.addClassName("lets-talk-primary");
        var repository = new Anchor(REPOSITORY, "Source on GitHub", AnchorTarget.BLANK);

        var screenshot = new Anchor(APP_URL, new Image("images/lets-talk.png", "Screenshot of the web-speech-demo"));
        screenshot.setTarget(AnchorTarget.BLANK);
        screenshot.addClassName("lets-talk-screenshot");

        add(new Paragraph("The same screen, three ways to talk to it: the operating system's dictation, the Web "
                        + "Speech API, and a gpt-realtime conversation that drives the screen through draiv."),
                new HorizontalLayout(openApp, repository),
                screenshot,
                new Paragraph("Try it yourself: clone the repository and start it with"),
                new Pre("OPENAI_API_KEY=… mvn spring-boot:run        # http://localhost:8087/"));
    }
}
