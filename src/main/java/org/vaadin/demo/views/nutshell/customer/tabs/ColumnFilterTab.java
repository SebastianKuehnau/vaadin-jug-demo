package org.vaadin.demo.views.nutshell.customer.tabs;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.spring.data.VaadinSpringDataHelpers;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.vaadin.demo.data.CreditRating;
import org.vaadin.demo.data.Customer;
import org.vaadin.demo.repository.CustomerRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Step 4: filtering by hand, one field under each column header. Every field needs its own UI,
 * listener and query predicate — filtering is not a trivial topic.
 */
public class ColumnFilterTab extends VerticalLayout {

    private final CustomerRepository customerRepository;
    private final CustomerGrid grid = new CustomerGrid();

    private final TextField company = textFilter();
    private final TextField contact = textFilter();
    private final TextField location = textFilter();
    private final DatePicker customerSince = new DatePicker();
    private final DatePicker lastOrder = new DatePicker();
    private final BigDecimalField minRevenue = new BigDecimalField();
    private final ComboBox<CreditRating> creditRating = new ComboBox<>();
    private final ComboBox<String> status = new ComboBox<>();

    public ColumnFilterTab(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;

        customerSince.setPlaceholder("since");
        customerSince.setClearButtonVisible(true);
        lastOrder.setPlaceholder("since");
        lastOrder.setClearButtonVisible(true);
        minRevenue.setPlaceholder("min");
        minRevenue.setClearButtonVisible(true);
        minRevenue.setValueChangeMode(ValueChangeMode.LAZY);
        creditRating.setItems(CreditRating.values());
        creditRating.setItemLabelGenerator(CreditRating::getLabel);
        creditRating.setPlaceholder("any");
        creditRating.setClearButtonVisible(true);
        status.setItems("Active", "Inactive");
        status.setPlaceholder("any");
        status.setClearButtonVisible(true);

        HeaderRow filters = grid.appendHeaderRow();
        filters.getCell(grid.getColumnByKey(CustomerGrid.COMPANY)).setComponent(company);
        filters.getCell(grid.getColumnByKey(CustomerGrid.CONTACT)).setComponent(contact);
        filters.getCell(grid.getColumnByKey(CustomerGrid.LOCATION)).setComponent(location);
        filters.getCell(grid.getColumnByKey(CustomerGrid.CUSTOMER_SINCE)).setComponent(customerSince);
        filters.getCell(grid.getColumnByKey(CustomerGrid.LAST_ORDER)).setComponent(lastOrder);
        filters.getCell(grid.getColumnByKey(CustomerGrid.REVENUE)).setComponent(minRevenue);
        filters.getCell(grid.getColumnByKey(CustomerGrid.CREDIT_RATING)).setComponent(creditRating);
        filters.getCell(grid.getColumnByKey(CustomerGrid.STATUS)).setComponent(status);

        customerSince.addClassName("column-filter");
        lastOrder.addClassName("column-filter");
        minRevenue.addClassName("column-filter");
        creditRating.addClassName("column-filter");
        status.addClassName("column-filter");
        company.addValueChangeListener(_ -> refresh());
        contact.addValueChangeListener(_ -> refresh());
        location.addValueChangeListener(_ -> refresh());
        customerSince.addValueChangeListener(_ -> refresh());
        minRevenue.addValueChangeListener(_ -> refresh());
        creditRating.addValueChangeListener(_ -> refresh());
        status.addValueChangeListener(_ -> refresh());

        refresh();
        addAndExpand(grid);
        setPadding(false);
    }

    private void refresh() {
        var specification = specification(company.getValue(), contact.getValue(), location.getValue(),
                customerSince.getValue(), minRevenue.getValue(), creditRating.getValue(), status.getValue());
        grid.setItemsPageable(
                page -> customerRepository.findAll(specification, page).toList(),
                _ -> customerRepository.count(specification));
    }

    /** Builds the database query from the filter values, one predicate per filled-in field. */
    private static Specification<Customer> specification(String company, String contact, String location,
            LocalDate customerSince, BigDecimal minRevenue, CreditRating creditRating, String status) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            var address = root.get("address");
            if (!company.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("companyName")), contains(company)));
            }
            if (!contact.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("contactName")), contains(contact)));
            }
            if (!location.isBlank()) {
                predicates.add(cb.or(
                        cb.like(cb.lower(address.get("city")), contains(location)),
                        cb.like(cb.lower(address.get("country")), contains(location))));
            }
            if (customerSince != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("customerSince"), customerSince));
            }
            if (minRevenue != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("annualRevenue"), minRevenue));
            }
            if (creditRating != null) {
                predicates.add(cb.between(root.get("creditScore"),
                        creditRating.minScoreInclusive(), creditRating.maxScoreInclusive()));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("active"), "Active".equals(status)));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String contains(String value) {
        return "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
    }

    private static TextField textFilter() {
        var field = new TextField();
        field.setPlaceholder("Filter");
        field.setClearButtonVisible(true);
        field.setValueChangeMode(ValueChangeMode.LAZY);
        field.addClassName("column-filter");
        return field;
    }
}
