package org.vaadin.demo.views.nutshell.customer.tabs;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import org.vaadin.demo.data.Customer;
import org.vaadin.demo.repository.CustomerRepository;

/** Step 1: the simplest way — columns from the bean, all customers loaded at once. */
public class SimpleGridTab extends HorizontalLayout {

    public SimpleGridTab(CustomerRepository customerRepository) {
        var grid = new Grid<>(Customer.class);
        grid.setItems(customerRepository.findAll());
        addAndExpand(grid);
    }
}
