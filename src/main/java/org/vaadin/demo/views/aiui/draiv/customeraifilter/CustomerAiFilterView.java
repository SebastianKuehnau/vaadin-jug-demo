package org.vaadin.demo.views.aiui.draiv.customeraifilter;

import com.vaadin.draiv.ai.ui.AgentScope;
import com.vaadin.draiv.ai.ui.AiGoalBar;
import com.vaadin.draiv.ai.ui.UiAssistant;
import com.vaadin.flow.automation.indication.ChangeIndication;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.grid.ColumnTextAlign;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.vaadin.demo.data.Customer;
import org.vaadin.demo.repository.CustomerRepository;
import org.vaadin.demo.views.aiui.shared.ExamplesButton;
import org.vaadin.demo.views.aiui.draiv.customeraifilter.services.CustomerFilter;
import org.vaadin.demo.views.aiui.draiv.customeraifilter.services.CustomerSpecifications;

import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Customer list with an AI filter — the only place draiv components are used: an {@link AiGoalBar} drives the
 * customer search form that is already on screen. The AI does not translate text to a query; it
 * inspects the form, fills in the matching fields and presses Search, so the user sees (and can
 * correct) the resulting criteria. {@link AgentScope#within} keeps the agent inside the form —
 * the grid rows and the rest of the page never enter its context.
 */
@Route("ai-ui/draiv/customer-ai-filter")
@PageTitle("Customer List with AI Filter")
@Menu(order = 1)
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
            "ordered last quarter"
    );


    private final Grid<Customer> grid = new Grid<>(Customer.class, false);
    private final Details searchDetails = new Details();
    private final Badge criteriaBadge = new Badge();
    private final CustomerRepository customerRepository;
    private final AiGoalBar aiBar ;

    public CustomerAiFilterView(UiAssistant assistant, CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
        setSizeFull();

        var searchForm = new CustomerSearchForm(distinctCities(), distinctCountries(), this::applyFilter);

        aiBar = new AiGoalBar(assistant, "Search", AI_GOAL);
        aiBar.setPlaceholder("Describe your search, e.g. \"active German customers with good credit "
                + "and revenue over 100k\"");
        // The agent sees and drives the search form only, never the grid or the rest of the page.
        aiBar.setScope(AgentScope.within(searchForm));
        aiBar.setChangeIndication(ChangeIndication.IndicationStyle.FLASH);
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

        var examples = new ExamplesButton(prompt -> {
            searchForm.reset();
            aiBar.getPromptField().setValue(prompt);
        }, examplePrompts.toArray(String[]::new));
        var aiRow = new HorizontalLayout(examples, aiBar);
        aiRow.setWidthFull();
        aiRow.setAlignItems(Alignment.CENTER);
        aiRow.expand(aiBar);
        // AiGoalBar has no HasSize API: let it shrink, so the row does not overflow the view.
        aiBar.getElement().getStyle().set("min-width", "0");

        // The search form is collapsed, so the grid gets the space; the summary shows what is set.
        var summary = new HorizontalLayout(new Span("Search criteria"), criteriaBadge);
        summary.setAlignItems(Alignment.CENTER);
        summary.setSpacing(true);
        searchDetails.setSummary(summary);
        searchDetails.add(searchForm);
        searchDetails.setWidthFull();
        showCriteria(CustomerFilter.empty());

        add(aiRow, searchDetails, grid);
    }

    private void applyFilter(CustomerFilter filter) {
        grid.setItems(customerRepository.findAll(CustomerSpecifications.matching(filter)));
        showCriteria(filter);
    }

    /** The badge next to the collapsed search form: which criteria are set, or how to open it. */
    private void showCriteria(CustomerFilter filter) {
        var criteria = filter.activeCriteria();
        criteriaBadge.setText(criteria.isEmpty() ? "none set, click to open"
                : criteria.size() + " set: " + String.join(", ", criteria));
        criteriaBadge.setThemeVariant(BadgeVariant.SUCCESS, !criteria.isEmpty());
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
        var badge = new Badge(customer.getCreditRating().getLabel());
        badge.addThemeVariants(switch (customer.getCreditRating()) {
            case GOOD -> BadgeVariant.SUCCESS;
            case MEDIUM -> BadgeVariant.WARNING;
            case POOR -> BadgeVariant.ERROR;
        });
        return badge;
    }
}
