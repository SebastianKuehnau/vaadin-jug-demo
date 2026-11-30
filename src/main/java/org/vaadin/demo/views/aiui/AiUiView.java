package org.vaadin.demo.views.aiui;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.vaadin.demo.views.aiui.callaiprinciples.CallAiPrinciplesView;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

/**
 * Showcase: using AI to operate the UI. One view per use case under {@code /ai-ui/...}; Vaadin nests
 * them in the menu below this entry (their logical route parent is derived from the URL).
 * This view itself only forwards to the first use case.
 */
@Route("ai-ui")
@PageTitle("AI-Driven UI")
@Menu(order = 3, icon = LineAwesomeIconUrl.ROBOT_SOLID)
public class AiUiView extends Div implements BeforeEnterObserver {

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.forwardTo(CallAiPrinciplesView.class);
    }
}
