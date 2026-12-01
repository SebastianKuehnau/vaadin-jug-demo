package org.vaadin.demo.views.shared.sourcecode;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.List;

/**
 * The source code of the current view, shown by MainLayout to the right of the view when the code
 * button is clicked. Scrolls on its own; the header with the file name and the close button stays.
 */
@StyleSheet("views/source-code.css")
public class SourceCodePanel extends Div {

    private final Runnable onClose;

    public SourceCodePanel(Runnable onClose) {
        this.onClose = onClose;
        addClassName("source-panel");
    }

    /** Scrolls to the line marked with "// focus", leaving a few lines above it; to the top if none. */
    public void scrollToFocus() {
        getElement().executeJs("""
                const anchor = this.querySelector('.source-focus-anchor');
                this.scrollTop = anchor
                    ? anchor.getBoundingClientRect().top - this.getBoundingClientRect().top + this.scrollTop - 80
                    : 0;
                """);
    }

    /**
     * Loads the source of the given classes, one below the other; empty for no classes. The first
     * file's header stays on top while scrolling and holds the close button.
     */
    public void show(List<Class<?>> sourceClasses) {
        removeAll();
        for (int i = 0; i < sourceClasses.size(); i++) {
            var sourceClass = sourceClasses.get(i);
            var header = new Div(new Span(sourceClass.getSimpleName() + ".java"));
            if (i == 0) {
                var close = new Button(new SvgIcon(LineAwesomeIconUrl.TIMES_SOLID), _ -> onClose.run());
                close.addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.SMALL);
                close.setAriaLabel("Close source code");
                header.add(close);
                header.addClassName("source-panel__header");
            } else {
                header.addClassName("source-panel__file");
            }
            add(header, new Html(JavaSourceHighlighter.render(JavaSourceHighlighter.readSource(sourceClass))));
        }
    }
}
