package org.vaadin.demo.views.shared.sourcecode;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentUtil;

import java.util.List;

/**
 * Marks a view whose source code MainLayout can show next to it (code button on the right edge,
 * while the side menu is closed). By default it is the view's own class.
 */
public interface HasSourceCode {

    /** The classes whose source is shown, top to bottom. */
    default List<Class<?>> sourceClasses() {
        return List.of(getClass());
    }

    /**
     * Whether the code button stays visible while the side menu is open (trial, so far Customer List,
     * Structured Output Examples and Tool Calling Examples): opening the source closes the menu, opening the menu closes the source,
     * and the panel's close button brings the menu back.
     */
    default boolean sourceButtonAlwaysVisible() {
        return false;
    }

    /** Tells MainLayout that {@link #sourceClasses()} changed, e.g. after switching a tab. */
    static void sourceChanged(Component view) {
        ComponentUtil.fireEvent(view, new SourceChangedEvent(view));
    }

    class SourceChangedEvent extends ComponentEvent<Component> {
        public SourceChangedEvent(Component source) {
            super(source, false);
        }
    }
}
