package org.vaadin.demo.views.customeraifilter;

import com.vaadin.draiv.ai.ui.AgentScope;
import com.vaadin.draiv.ai.ui.AiGoalBar;
import com.vaadin.draiv.ai.ui.UiAssistant;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.vaadin.demo.data.Customer;
import org.vaadin.demo.repository.CustomerRepository;
import org.vaadin.demo.views.customeraifilter.services.CustomerFilter;
import org.vaadin.demo.views.customeraifilter.services.CustomerSpecifications;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import javax.swing.*;
import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Customer list with an AI filter — the only place draiv components are used: an {@link AiGoalBar} drives the
 * customer search form that is already on screen. The AI does not translate text to a query; it
 * inspects the form, fills in the matching fields and presses Search, so the user sees (and can
 * correct) the resulting criteria. {@link AgentScope#within} keeps the agent inside the form —
 * the grid rows and the rest of the page never enter its context.
 */
@Route("customer-ai-filter")
@PageTitle("Customer List with AI Filter")
@Menu(order = 2, icon = LineAwesomeIconUrl.FILTER_SOLID)
public class CustomerAiFilterView extends VerticalLayout {

    private static final NumberFormat REVENUE_FORMAT = NumberFormat.getNumberInstance(Locale.GERMANY);

    /** How the AI should operate THIS screen. {@code %s} receives the user's words. */
    private static final String AI_GOAL = """
            The user described a customer search in plain language. Using the customer search \
            form currently on screen, set only the filter fields this request implies (leave \
            every other field untouched), then click the Search button to run it.

            Map the request to the form sensibly:
            - company / contact / email: the matching text fields;
            - city: the City multi-select (select every city the user names);
            - country: the Country multi-select;
            - active vs. inactive: the Status field;
            - credit standing: the Credit rating field (Creditworthy = good, Limited = medium, \
            At risk = poor);
            - "revenue over/under/between …": the Annual revenue min/max fields;
            - time phrases about when they became a customer or last ordered: the Customer since \
            / Last order from–until date fields (today's date is given above).

            Do not invent constraints the user did not ask for. Request: "%s"
            """;


    private final List<String> examplePrompts = List.of(
            "from berlin",
            "from Berlin and Hamburg",
            "aus München und Köln",
            "solvente Kunden aus Berlin",
            "ordered last month"
    );


    private final Grid<Customer> grid = new Grid<>(Customer.class, false);
    private final CustomerRepository customerRepository;
    private final AiGoalBar aiBar ;

    public CustomerAiFilterView(UiAssistant assistant, CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
        setSizeFull();

        CustomerSearchForm searchForm = new CustomerSearchForm(distinctCities(), distinctCountries(), this::applyFilter);

        aiBar = new AiGoalBar(assistant, "Search", AI_GOAL);
        aiBar.setPlaceholder("Describe your search, e.g. \"active German customers with good credit "
                + "and revenue over 100k\"");
        // The agent sees and drives the search form only, never the grid or the rest of the page.
        aiBar.setScope(AgentScope.within(searchForm));
        // Keep the request in the prompt, so it can be refined.
        aiBar.setClearPromptOnSuccess(false);
        //reset when clear button is pressed
        aiBar.getPromptField().addValueChangeListener(event -> {
            if (event.getValue().isBlank())
                searchForm.reset();
        });

        grid.addColumn(Customer::getCompanyName).setHeader("Company").setSortable(true).setFlexGrow(2);
        grid.addColumn(Customer::getContactName).setHeader("Contact").setSortable(true);
        grid.addColumn(c -> c.getAddress().getCity()).setHeader("City").setSortable(true);
        grid.addColumn(c -> c.getAddress().getCountry()).setHeader("Country").setSortable(true);
        grid.addColumn(Customer::getCustomerSince).setHeader("Customer since").setSortable(true);
        grid.addColumn(Customer::getLastOrderDate).setHeader("Last order").setSortable(true);
        grid.addColumn(c -> c.getAnnualRevenue() == null ? "" : REVENUE_FORMAT.format(c.getAnnualRevenue()) + " €")
                .setHeader("Annual revenue").setTextAlign(ColumnTextAlign.END)
                .setComparator(Comparator.comparing(Customer::getAnnualRevenue,
                        Comparator.nullsFirst(Comparator.naturalOrder())));
        grid.addComponentColumn(CustomerAiFilterView::creditBadge).setHeader("Credit rating")
                .setComparator(Comparator.comparingInt(Customer::getCreditScore));
        grid.addColumn(c -> c.isActive() ? "Active" : "Inactive").setHeader("Status").setSortable(true);
        grid.setItems(customerRepository.findAll());
        grid.setSizeFull();

        examplePrompts.forEach(p -> {
            var promptButton = new Button(p, event -> {
                searchForm.reset();
                aiBar.getPromptField().setValue(p);
            });
            promptButton.addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.SMALL);
            add(promptButton);
        });

        add(aiBar, searchForm, grid);
    }

    private void applyFilter(CustomerFilter filter) {
        grid.setItems(customerRepository.findAll(CustomerSpecifications.matching(filter)));
    }

    private List<String> distinctCities() {
        return customerRepository.findAll().stream()
                .map(customer -> customer.getAddress().getCity())
                .distinct()
                .sorted()
                .toList();
    }

    private List<String> distinctCountries() {
        return customerRepository.findAll().stream()
                .map(customer -> customer.getAddress().getCountry())
                .distinct()
                .sorted()
                .toList();
    }

    private static Badge creditBadge(Customer customer) {
        Badge badge = new Badge(customer.getCreditRating().getLabel());
        badge.addThemeVariants(switch (customer.getCreditRating()) {
            case GOOD -> BadgeVariant.SUCCESS;
            case MEDIUM -> BadgeVariant.WARNING;
            case POOR -> BadgeVariant.ERROR;
        });
        return badge;
    }
}
