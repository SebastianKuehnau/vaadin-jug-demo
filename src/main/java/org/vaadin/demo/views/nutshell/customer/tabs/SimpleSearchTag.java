package org.vaadin.demo.views.nutshell.customer.tabs;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import jakarta.persistence.criteria.Predicate;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.vaadin.demo.data.Customer;
import org.vaadin.demo.repository.CustomerRepository;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.stream.Stream;

/** Step 6: one simple search field over all text columns — the starting point for AI-driven filtering. */
public class SimpleSearchTag extends VerticalLayout {

    private static final NumberFormat REVENUE_FORMAT = NumberFormat.getNumberInstance(Locale.GERMANY);

    private final Grid<Customer> grid;
    private final CustomerRepository customerRepository;

    public SimpleSearchTag(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;

        var filterField = new TextField(e -> onFilter(e.getValue()));
        filterField.setPlaceholder("filter for ...");
        filterField.setClearButtonVisible(true);
        filterField.setWidthFull();

        var filterButton = new Button("Filter", e -> onFilter(filterField.getValue()));
        filterButton.addThemeVariants(ButtonVariant.TERTIARY);

        var filterLayout = new HorizontalLayout(filterField, filterButton);
        filterLayout.setWidthFull();
        add(filterLayout);

        grid = new CustomerGrid();
        grid.setItemsPageable(
                p -> customerRepository.findAll(p).toList(),
                _ -> customerRepository.count());

        grid.setSizeFull();

        setSizeFull();
        add(grid);

        setPadding(false);
    }

    private void onFilter(String filterValue) {
        grid.setItemsPageable(
                page -> customerRepository.findAll(customerFilterSpec(filterValue), page).toList(),
                _ -> customerRepository.count(customerFilterSpec(filterValue)));
    }

    private static @NonNull Specification<Customer> customerFilterSpec(String filterValue) {
        return (root, query, cb) -> {
            if (filterValue == null || filterValue.isBlank()) {
                return cb.conjunction();
            }
            var pattern = "%" + filterValue.trim().toLowerCase(Locale.ROOT) + "%";
            var address = root.get("address");
            var predicates = new ArrayList<>();

            // Text fields: case-insensitive "contains"
            Stream.of(root.<String>get("companyName"), root.<String>get("contactName"),
                            root.<String>get("email"), root.<String>get("phone"),
                            address.<String>get("street"), address.<String>get("houseNumber"),
                            address.<String>get("postalCode"), address.<String>get("city"),
                            address.<String>get("state"), address.<String>get("country"),
                            address.<String>get("countryCode"))
                    .forEach(path -> predicates.add(cb.like(cb.lower(path), pattern)));

            return cb.or(predicates.toArray(Predicate[]::new));
        };
    }

    private Component createCreditRatingComponent(Customer customer) {
        var creditRatingSpan = new Span(customer.getCreditRating().getLabel());
        var color = switch (customer.getCreditRating()) {
            case GOOD -> "green" ;
            case MEDIUM -> "orange" ;
            case POOR -> "red";
        };
        creditRatingSpan.getElement().getStyle().set("color", color);
        creditRatingSpan.getElement().getStyle().set("font-weight", "600");
        return creditRatingSpan;
    }
}
