package org.vaadin.demo.views.draiv.customeraifilter.services;

import org.vaadin.demo.data.CreditRating;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    /** An empty filter that matches every customer. */
    public static CustomerFilter empty() {
        return new CustomerFilter(null, null, null, Set.of(), Set.of(), null, Set.of(),
                null, null, null, null, null, null);
    }
}
