package org.vaadin.demo.views.nutshell.customer.tabs;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.spring.data.VaadinSpringDataHelpers;
import org.vaadin.demo.repository.CustomerRepository;

/** Step 3: the same lazy data, nicely formatted — see {@link CustomerGrid}. */
public class FormattedGridTab extends VerticalLayout {

    public FormattedGridTab(CustomerRepository customerRepository) {
        var grid = new CustomerGrid();
        grid.setItemsPageable(
                p -> customerRepository.findAll(p).toList(),
                _ -> customerRepository.count());
        addAndExpand(grid);
        setPadding(false);
    }
}
