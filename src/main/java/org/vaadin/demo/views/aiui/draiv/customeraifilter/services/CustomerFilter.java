package org.vaadin.demo.views.aiui.draiv.customeraifilter.services;

import org.vaadin.demo.data.CreditRating;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Structured "which customers to show" — produced by the customer search form (which the draiv
 * agent fills in) and translated to SQL by {@link CustomerSpecifications}. Every field is
 * optional; {@code null} or an empty collection means "don't constrain on this dimension".
 */
public record CustomerFilter(
        String companyName,
        String contactName,
        String email,
        Set<String> cities,
        Set<String> countries,
        Boolean active,
        Set<CreditRating> creditRatings,
        BigDecimal minRevenue,
        BigDecimal maxRevenue,
        LocalDate customerSinceFrom,
        LocalDate customerSinceTo,
        LocalDate lastOrderFrom,
        LocalDate lastOrderTo) {

    /** Names of the dimensions this filter constrains, e.g. "city", "credit rating". */
    public List<String> activeCriteria() {
        var criteria = new ArrayList<String>();
        if (companyName != null && !companyName.isBlank()) criteria.add("company");
        if (contactName != null && !contactName.isBlank()) criteria.add("contact");
        if (email != null && !email.isBlank()) criteria.add("e-mail");
        if (cities != null && !cities.isEmpty()) criteria.add("city");
        if (countries != null && !countries.isEmpty()) criteria.add("country");
        if (active != null) criteria.add("status");
        if (creditRatings != null && !creditRatings.isEmpty()) criteria.add("credit rating");
        if (minRevenue != null || maxRevenue != null) criteria.add("revenue");
        if (customerSinceFrom != null || customerSinceTo != null) criteria.add("customer since");
        if (lastOrderFrom != null || lastOrderTo != null) criteria.add("last order");
        return criteria;
    }

    /** An empty filter that matches every customer. */
    public static CustomerFilter empty() {
        return new CustomerFilter(null, null, null, Set.of(), Set.of(), null, Set.of(),
                null, null, null, null, null, null);
    }
}
