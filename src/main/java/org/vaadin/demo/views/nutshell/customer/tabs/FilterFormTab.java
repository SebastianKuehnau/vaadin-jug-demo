package org.vaadin.demo.views.nutshell.customer.tabs;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.spring.data.VaadinSpringDataHelpers;
import org.springframework.data.jpa.domain.Specification;
import org.vaadin.demo.data.Address;
import org.vaadin.demo.data.Customer;
import org.vaadin.demo.repository.CustomerRepository;
import org.vaadin.demo.views.aiui.draiv.customeraifilter.CustomerSearchForm;
import org.vaadin.demo.views.aiui.draiv.customeraifilter.services.CustomerFilter;
import org.vaadin.demo.views.aiui.draiv.customeraifilter.services.CustomerSpecifications;

import java.util.List;
import java.util.function.Function;

/**
 * Step 5: a search form, filled in by hand — the same form the AI fills in on the draiv example.
 * More criteria, more fields, more query code.
 */
public class FilterFormTab extends VerticalLayout {

    public FilterFormTab(CustomerRepository customerRepository) {
        var grid = new CustomerGrid();
        var form = new CustomerSearchForm(distinct(customerRepository, Address::getCity),
                distinct(customerRepository, Address::getCountry),
                filter -> showCustomers(grid, customerRepository, CustomerSpecifications.matching(filter)));
        showCustomers(grid, customerRepository, CustomerSpecifications.matching(CustomerFilter.empty()));

        add(form);
        addAndExpand(grid);
        setPadding(false);
    }

    private static void showCustomers(CustomerGrid grid, CustomerRepository customerRepository,
                                      Specification<Customer> specification) {
        grid.setItemsPageable(
                page -> customerRepository.findAll(specification, page).toList(),
                _ -> customerRepository.count(specification));
    }

    private static List<String> distinct(CustomerRepository customerRepository, Function<Address, String> property) {
        return customerRepository.findAll().stream()
                .map(Customer::getAddress)
                .map(property)
                .distinct()
                .sorted()
                .toList();
    }
}
