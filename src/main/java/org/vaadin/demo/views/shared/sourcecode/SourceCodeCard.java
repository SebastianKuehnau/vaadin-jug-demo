package org.vaadin.demo.views.shared.sourcecode;

import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

/**
 * The highlighted source of a class in a black card, shown right on the page (unlike the
 * {@link SourceCodePanel}, which MainLayout slides in). Always "Vaadin Dark", in light and dark mode.
 * Mark the line that adds the card with "// hide" so it is not part of the shown code.
 */
@StyleSheet("views/source-code.css")
public class SourceCodeCard extends Div {

    public SourceCodeCard(Class<?> sourceClass) {
        addClassName("source-card");
        var header = new Div(new Span(sourceClass.getSimpleName() + ".java"));
        header.addClassName("source-card__header");
        add(header, new Html(JavaSourceHighlighter.render(JavaSourceHighlighter.readSource(sourceClass))));
    }
}
