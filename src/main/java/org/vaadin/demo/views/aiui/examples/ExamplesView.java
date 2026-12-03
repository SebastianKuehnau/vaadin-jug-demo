package org.vaadin.demo.views.aiui.examples;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Menu group for the AI-driven UI examples: the views under {@code /ai-ui/examples/...} are nested
 * below this entry (their logical route parent is derived from the URL). This view only forwards
 * to the first one.
 */
@Route("ai-ui/examples")
@PageTitle("Better UX Examples")
@Menu(order = 4)
public class ExamplesView extends Div implements BeforeEnterObserver {

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.forwardTo(NavAssistantView.class);
    }
}
