package org.vaadin.demo.views.shared;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.Image;

/**
 * Slide-to-slide navigation for the talk: clicking a slide's Vaadin logo opens the next slide, with
 * the side menu closed (presentation mode).
 */
public final class NextSlide {

    private NextSlide() {
    }

    /** Makes the logo a "next slide" button and returns it. */
    public static Image linkTo(Image logo, Class<? extends Component> next) {
        logo.addClassName("next-slide");
        logo.getElement().setAttribute("title", "Next slide");
        logo.addClickListener(_ -> {
            var layout = logo.findAncestor(AppLayout.class);
            if (layout != null) {
                layout.setDrawerOpened(false);
            }
            logo.getUI().ifPresent(ui -> ui.navigate(next));
        });
        return logo;
    }
}
