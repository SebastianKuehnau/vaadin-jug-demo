package org.vaadin.demo.views.nutshell;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.vaadin.demo.views.nutshell.whatisvaadin.WhatIsVaadinView;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

/**
 * Menu group for the Vaadin basics (What is Vaadin?, Add Vaadin, Hello World, Customer List): the views under
 * {@code /vaadin-in-a-nutshell/...} are nested below this entry (their logical route parent is
 * derived from the URL). This view only forwards to the first one.
 */
@Route("vaadin-in-a-nutshell")
@PageTitle("Vaadin in a Nutshell")
@Menu(order = 0, icon = LineAwesomeIconUrl.VAADIN)
public class NutshellView extends Div implements BeforeEnterObserver {

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.forwardTo(WhatIsVaadinView.class);
    }
}
