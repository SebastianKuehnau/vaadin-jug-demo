package org.vaadin.demo.views.nutshell.customer.tabs;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.spring.data.VaadinSpringDataHelpers;
import org.vaadin.demo.data.Customer;
import org.vaadin.demo.repository.CustomerRepository;

/** Step 2: lazy loading — the grid fetches only the visible page (with the sort order) from the database. */
public class LazyGridTab extends VerticalLayout {

    public LazyGridTab(CustomerRepository customerRepository) {
        var grid = new Grid<>(Customer.class);
        grid.setItemsPageable(
                page -> customerRepository.findAll(page).toList(),
                _ -> customerRepository.count());
        addAndExpand(grid);
        setPadding(false);
    }
}
