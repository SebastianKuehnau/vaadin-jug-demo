package org.vaadin.demo.views.draiv.customeraifilter;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import org.vaadin.demo.data.CreditRating;
import org.vaadin.demo.views.draiv.customeraifilter.services.CustomerFilter;

import java.util.List;
import java.util.function.Consumer;

/**
 * A conventional "query builder" form over the customer grid (taken from draiv's
 * {@code vaadin-grid-search-ui} example). Pressing <em>Search</em> turns the field values into a
 * {@link CustomerFilter}. The draiv agent fills in exactly these fields and presses Search, so a
 * natural-language query ends up as visible, editable criteria.
 */
public class CustomerSearchForm extends FormLayout {

    private final TextField companyName = new TextField("Company name");
    private final TextField contactName = new TextField("Contact name");
    private final TextField email = new TextField("Email");
    private final MultiSelectComboBox<String> cities = new MultiSelectComboBox<>("City");
    private final MultiSelectComboBox<String> countries = new MultiSelectComboBox<>("Country");
    private final Select<ActiveStatus> active = new Select<>();
    private final MultiSelectComboBox<CreditRating> creditRatings = new MultiSelectComboBox<>("Credit rating");
    private final NumberRange revenue = new NumberRange("Annual revenue (€)");
    private final DateRange customerSince = new DateRange("Customer since");
    private final DateRange lastOrder = new DateRange("Last order");

    private final Consumer<CustomerFilter> onSearch;

    /** Tri-state for the boolean {@code active} flag, so "no preference" is expressible. */
    private enum ActiveStatus {
        ANY("Any"), ACTIVE("Active only"), INACTIVE("Inactive only");

        final String label;

        ActiveStatus(String label) {
            this.label = label;
        }

        Boolean toFilterValue() {
            return this == ANY ? null : this == ACTIVE;
        }
    }

    public CustomerSearchForm(List<String> availableCities, List<String> availableCountries,
                       Consumer<CustomerFilter> onSearch) {
        this.onSearch = onSearch;

        cities.setItems(availableCities);
        cities.setClearButtonVisible(true);
        countries.setItems(availableCountries);
        countries.setClearButtonVisible(true);
        active.setLabel("Status");
        active.setItems(ActiveStatus.values());
        active.setItemLabelGenerator(status -> status.label);
        active.setValue(ActiveStatus.ANY);
        creditRatings.setItems(CreditRating.values());
        creditRatings.setItemLabelGenerator(CreditRating::getLabel);
        creditRatings.setClearButtonVisible(true);

        // Stable ids so the agent can target each field precisely when it inspects the UI.
        companyName.setId("filter-company-name");
        contactName.setId("filter-contact-name");
        email.setId("filter-email");
        cities.setId("filter-cities");
        countries.setId("filter-countries");
        active.setId("filter-status");
        creditRatings.setId("filter-credit-rating");
        revenue.from.setId("filter-revenue-min");
        revenue.to.setId("filter-revenue-max");
        customerSince.from.setId("filter-customer-since-from");
        customerSince.to.setId("filter-customer-since-to");
        lastOrder.from.setId("filter-last-order-from");
        lastOrder.to.setId("filter-last-order-to");

        setResponsiveSteps(
                new ResponsiveStep("0", 1),
                new ResponsiveStep("500px", 2),
                new ResponsiveStep("900px", 3));
        add(companyName, contactName, email, cities, countries, active, creditRatings,
                revenue, customerSince, lastOrder);

        Button search = new Button("Search", _ -> onSearch.accept(buildFilter()));
        search.setId("search-button");
        search.addThemeVariants(ButtonVariant.PRIMARY);
        search.addClickShortcut(Key.ENTER);
        Button reset = new Button("Reset", _ -> reset());
        HorizontalLayout buttons = new HorizontalLayout(search, reset);
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        buttons.setWidthFull();
        add(buttons);
        setColspan(buttons, 3);
    }

    private CustomerFilter buildFilter() {
        return new CustomerFilter(
                companyName.getValue(),
                contactName.getValue(),
                email.getValue(),
                cities.getValue(),
                countries.getValue(),
                active.getValue().toFilterValue(),
                creditRatings.getValue(),
                revenue.from.getValue(),
                revenue.to.getValue(),
                customerSince.from.getValue(),
                customerSince.to.getValue(),
                lastOrder.from.getValue(),
                lastOrder.to.getValue());
    }

    /** Clears every field back to "no constraint" and re-runs the (now empty) search. */
    void reset() {
        companyName.clear();
        contactName.clear();
        email.clear();
        cities.clear();
        countries.clear();
        active.setValue(ActiveStatus.ANY);
        creditRatings.clear();
        revenue.clear();
        customerSince.clear();
        lastOrder.clear();
        onSearch.accept(CustomerFilter.empty());
    }

    /** A "min – max" pair of numeric inputs shown as one form item. */
    private static class NumberRange extends HorizontalLayout {
        final BigDecimalField from = new BigDecimalField();
        final BigDecimalField to = new BigDecimalField();

        NumberRange(String label) {
            from.setLabel(label);
            from.setPlaceholder("min");
            to.setPlaceholder("max");
            layOut(this, from, to);
        }

        void clear() {
            from.clear();
            to.clear();
        }
    }

    /** A "from – until" pair of date pickers shown as one form item. */
    private static class DateRange extends HorizontalLayout {
        final DatePicker from = new DatePicker();
        final DatePicker to = new DatePicker();

        DateRange(String label) {
            from.setLabel(label);
            from.setPlaceholder("from");
            to.setPlaceholder("until");
            layOut(this, from, to);
        }

        void clear() {
            from.clear();
            to.clear();
        }
    }

    private static <F extends com.vaadin.flow.component.Component & com.vaadin.flow.component.HasSize>
    void layOut(HorizontalLayout pair, F from, F to) {
        for (F field : List.of(from, to)) {
            field.setWidthFull();
            // Let the pair share the form column instead of overflowing into the next one.
            field.setMinWidth("0");
        }
        pair.setWidthFull();
        pair.setAlignItems(FlexComponent.Alignment.BASELINE);
        pair.add(from, to);
    }
}
