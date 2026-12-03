package org.vaadin.demo.views.aiui.draiv;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.vaadin.demo.views.aiui.draiv.customeraifilter.CustomerAiFilterView;

/**
 * Menu group for the draiv demos: the views under {@code /ai-ui/draiv/...} are nested below this entry
 * (their logical route parent is derived from the URL). This view only forwards to the first one.
 */
@Route("ai-ui/draiv")
@PageTitle("Draiv")
@Menu(order = 7)
public class DraivView extends Div implements BeforeEnterObserver {

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.forwardTo(CustomerAiFilterView.class);
    }
}
