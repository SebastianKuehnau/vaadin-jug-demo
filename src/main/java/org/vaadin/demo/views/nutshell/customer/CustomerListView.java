package org.vaadin.demo.views.nutshell.customer;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.vaadin.demo.repository.CustomerRepository;
import org.vaadin.demo.views.aiui.draiv.customeraifilter.CustomerSearchForm;
import org.vaadin.demo.views.nutshell.NutshellView;
import org.vaadin.demo.views.nutshell.customer.tabs.CustomerGrid;
import org.vaadin.demo.views.shared.sourcecode.HasSourceCode;
import org.vaadin.demo.views.nutshell.customer.tabs.ColumnFilterTab;
import org.vaadin.demo.views.nutshell.customer.tabs.FilterFormTab;
import org.vaadin.demo.views.nutshell.customer.tabs.FormattedGridTab;
import org.vaadin.demo.views.nutshell.customer.tabs.LazyGridTab;
import org.vaadin.demo.views.nutshell.customer.tabs.SimpleSearchTag;
import org.vaadin.demo.views.nutshell.customer.tabs.SimpleGridTab;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The customer grid step by step, one tab per step: simple → lazy loading → formatting →
 * filtering by hand (column filters, search form) → one simple search field. The selected tab is
 * part of the URL ({@code /vaadin-in-a-nutshell/customer-list/lazy}), so every step can be
 * deep-linked during the talk.
 */
@Menu(order = 3, parent = NutshellView.class)
@PageTitle("Customer List")
@Route("vaadin-in-a-nutshell/customer-list/:tab?")
public class CustomerListView extends VerticalLayout implements BeforeEnterObserver, HasSourceCode {

    private final TabSheet tabSheet = new TabSheet();
    private final Map<String, Tab> tabs = new HashMap<>();
    /** Per tab id: the files shown in the source code panel — the tab, plus the helpers it relies on. */
    private final Map<String, List<Class<?>>> sources = new HashMap<>();

    public CustomerListView(CustomerRepository customerRepository) {
        addTab("simple", "1. Simple", new SimpleGridTab(customerRepository));
        addTab("lazy", "2. Lazy Loading", new LazyGridTab(customerRepository));
        addTab("formatting", "3. Formatting", new FormattedGridTab(customerRepository), CustomerGrid.class);
        addTab("column-filter", "4. Column Filter", new ColumnFilterTab(customerRepository));
        addTab("filter-form", "5. Filter Form", new FilterFormTab(customerRepository), CustomerSearchForm.class);
        addTab("simple-search", "6. Simple Search", new SimpleSearchTag(customerRepository));

        // Keep the URL and the source code panel in sync with the selected tab, without a navigation round trip.
        tabSheet.addSelectedChangeListener(event -> {
            event.getSelectedTab().getId().ifPresent(id -> getUI().ifPresent(ui -> ui.getPage().getHistory()
                    .replaceState(null, "vaadin-in-a-nutshell/customer-list/" + id)));
            HasSourceCode.sourceChanged(this);
        });

        tabSheet.setSizeFull();
        setSizeFull();
        add(tabSheet);
    }

    private <T extends Component & HasSize> void addTab(String id, String title, T content, Class<?>... helpers) {
        var files = new ArrayList<Class<?>>();
        files.add(content.getClass());
        files.addAll(List.of(helpers));
        sources.put(id, files);
        var tab = new Tab(title);
        // The id is the URL segment; set it before adding, TabSheet links the content by it.
        tab.setId(id);
        content.setSizeFull();
        tabs.put(id, tabSheet.add(tab, content));
    }

    @Override
    public boolean sourceButtonAlwaysVisible() {
        return true;
    }

    @Override
    public List<Class<?>> sourceClasses() {
        return tabSheet.getSelectedTab().getId().map(sources::get).orElse(List.of());
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        event.getRouteParameters().get("tab").map(tabs::get).ifPresent(tabSheet::setSelectedTab);
    }
}
