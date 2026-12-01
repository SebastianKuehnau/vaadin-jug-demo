package org.vaadin.demo.views.aiui.shared;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasAriaLabel;
import com.vaadin.flow.component.HasLabel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.popover.Popover;
import com.vaadin.flow.component.popover.PopoverPosition;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.function.Consumer;

/**
 * A small light bulb button that opens a popover with example prompts; clicking one hands it to
 * {@code onSelect} (fill a field, send a message, …) and closes the popover. Keeps the examples
 * out of the layout until needed. Styles in ai-ui.css.
 */
public class ExamplesButton extends Button {

    private final Popover popover = new Popover();
    private final Consumer<String> onSelect;

    public ExamplesButton(Consumer<String> onSelect, String... examples) {
        super(new SvgIcon(LineAwesomeIconUrl.LIGHTBULB));
        this.onSelect = onSelect;
        addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.SMALL);
        addClassName("examples-button");
        setAriaLabel("Examples");
        setTooltipText("Examples");

        popover.setTarget(this);
        popover.setPosition(PopoverPosition.BOTTOM_START);
        popover.addClassName("example-descriptions");
        for (var example : examples) {
            popover.add(exampleButton("", example));
        }
    }

    /**
     * For a {@link MessageInput}: puts the example into the input and focuses it, so the user
     * sends it with Enter. MessageInput has no value API in Flow, hence the element property.
     */
    public static Consumer<String> fillInto(MessageInput messageInput) {
        return example -> {
            messageInput.getElement().setProperty("value", example);
            messageInput.focus();
        };
    }

    /** Adds a group of examples under a small heading, each prefixed with a mark like "✓ ". */
    public ExamplesButton addGroup(String heading, String mark, String... examples) {
        popover.add(new Span(heading));
        for (var example : examples) {
            popover.add(exampleButton(mark, example));
        }
        return this;
    }

    /** Where the popover opens relative to the button, e.g. above it for an input at the bottom. */
    public ExamplesButton openTo(PopoverPosition position) {
        popover.setPosition(position);
        return this;
    }

    /**
     * Field labels are text only: moves the field's label into a row with this button, to be
     * placed right above the field. The label stays available to screen readers.
     */
    public <F extends Component & HasLabel & HasAriaLabel> Div labelRowFor(F field) {
        var label = new Span(field.getLabel());
        field.setAriaLabel(field.getLabel());
        field.setLabel(null);
        var row = new Div(label, this);
        row.addClassName("field-label-row");
        return row;
    }

    private Button exampleButton(String mark, String example) {
        var button = new Button(mark + example, _ -> {
            onSelect.accept(example);
            popover.close();
        });
        button.addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.SMALL);
        return button;
    }
}
