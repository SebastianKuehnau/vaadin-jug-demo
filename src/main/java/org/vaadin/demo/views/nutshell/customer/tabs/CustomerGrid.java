package org.vaadin.demo.views.nutshell.customer.tabs;

import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.data.renderer.LocalDateRenderer;
import org.vaadin.demo.data.Customer;

import java.text.NumberFormat;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.Function;

/**
 * A formatted customer grid — chosen columns with headers, formatted dates and revenue, colored
 * badges and dimmed inactive customers. Each column sorts in memory (comparator) and lazily in the
 * database (by its key, which is the Customer property).
 */
@StyleSheet("views/customer-grid.css")
public class CustomerGrid extends Grid<Customer> {

    // Column keys = Customer properties: lazy sorting sends the key of the sorted column to the
    // database, so setSortable(true) is all a column needs.
    public static final String COMPANY = "companyName";
    public static final String CONTACT = "contactName";
    public static final String LOCATION = "address.country";
    public static final String CUSTOMER_SINCE = "customerSince";
    public static final String LAST_ORDER = "lastOrderDate";
    public static final String REVENUE = "annualRevenue";
    // The rating is derived from the score and has no database column: sort by the score.
    public static final String CREDIT_RATING = "creditScore";
    public static final String STATUS = "active";

    private static final NumberFormat REVENUE_FORMAT = NumberFormat.getNumberInstance(Locale.GERMANY);
    private static final String DATE_FORMAT = "dd.MM.yyyy";

    public CustomerGrid() { //focus
        addColumn(Customer::getCompanyName)
                .setKey(COMPANY)
                .setHeader("Company")
                .setComparator(Customer::getCompanyName)
                .setSortable(true)
                .setFlexGrow(2);

        addColumn(Customer::getContactName)
                .setKey(CONTACT)
                .setHeader("Contact")
                .setComparator(Customer::getContactName)
                .setSortable(true);

        addColumn(c -> c.getAddress().getCity() + ", " + c.getAddress().getCountry())
                .setKey(LOCATION)
                .setHeader("Location")
                .setComparator(Comparator.comparing((Customer c) -> c.getAddress().getCountry())
                        .thenComparing(c -> c.getAddress().getCity()))
                .setSortable(true);

        addColumn(new LocalDateRenderer<>(Customer::getCustomerSince, DATE_FORMAT))
                .setKey(CUSTOMER_SINCE)
                .setHeader("Customer since")
                .setComparator(nullsFirst(Customer::getCustomerSince))
                .setSortable(true);

        addColumn(new LocalDateRenderer<>(Customer::getLastOrderDate, DATE_FORMAT))
                .setKey(LAST_ORDER)
                .setHeader("Last order")
                .setComparator(nullsFirst(Customer::getLastOrderDate))
                .setSortable(true);

        addColumn(c -> c.getAnnualRevenue() == null ? "" : REVENUE_FORMAT.format(c.getAnnualRevenue()) + " €")
                .setKey(REVENUE)
                .setHeader("Annual revenue")
                .setTextAlign(ColumnTextAlign.END)
                .setComparator(nullsFirst(Customer::getAnnualRevenue))
                .setSortable(true);

        addComponentColumn(CustomerGrid::creditBadge)
                .setKey(CREDIT_RATING)
                .setHeader("Credit rating")
                .setComparator(Customer::getCreditScore)
                .setSortable(true);

        addComponentColumn(CustomerGrid::statusBadge)
                .setKey(STATUS)
                .setHeader("Status")
                .setComparator(Customer::isActive)
                .setSortable(true);

        addThemeVariants(GridVariant.ROW_STRIPES);
        // Inactive customers are dimmed, see customer-grid.css.
        setPartNameGenerator(c -> c.isActive() ? null : "inactive");
        setSizeFull();
    }

    private static <V extends Comparable<? super V>> Comparator<Customer> nullsFirst(Function<Customer, V> property) {
        return Comparator.comparing(property, Comparator.nullsFirst(Comparator.naturalOrder()));
    }

    private static Badge creditBadge(Customer customer) {
        var badge = new Badge(customer.getCreditRating().getLabel());
        badge.addThemeVariants(switch (customer.getCreditRating()) {
            case GOOD -> BadgeVariant.SUCCESS;
            case MEDIUM -> BadgeVariant.WARNING;
            case POOR -> BadgeVariant.ERROR;
        });
        return badge;
    }

    private static Badge statusBadge(Customer customer) {
        var badge = new Badge(customer.isActive() ? "Active" : "Inactive");
        badge.addThemeVariants(customer.isActive() ? BadgeVariant.DOT : BadgeVariant.CONTRAST);
        return badge;
    }
}
