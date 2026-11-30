package org.vaadin.demo.views.draiv.customeraifilter.services;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.vaadin.demo.data.Customer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Translates a {@link CustomerFilter} into a JPA {@link Specification}. */
public final class CustomerSpecifications {

    private CustomerSpecifications() {
    }

    public static Specification<Customer> matching(CustomerFilter f) {
        return (root, query, cb) -> {
            List<Predicate> and = new ArrayList<>();
            Path<?> address = root.get("address");

            if (hasText(f.companyName())) {
                and.add(contains(cb, root.get("companyName"), f.companyName()));
            }
            if (hasText(f.contactName())) {
                and.add(contains(cb, root.get("contactName"), f.contactName()));
            }
            if (hasText(f.email())) {
                and.add(contains(cb, root.get("email"), f.email()));
            }
            if (f.cities() != null && !f.cities().isEmpty()) {
                and.add(address.get("city").in(f.cities()));
            }
            if (f.countries() != null && !f.countries().isEmpty()) {
                and.add(address.get("country").in(f.countries()));
            }
            if (f.active() != null) {
                and.add(cb.equal(root.get("active"), f.active()));
            }
            if (f.creditRatings() != null && !f.creditRatings().isEmpty()) {
                Path<Integer> score = root.get("creditScore");
                and.add(cb.or(f.creditRatings().stream()
                        .map(r -> cb.between(score, r.minScoreInclusive(), r.maxScoreInclusive()))
                        .toArray(Predicate[]::new)));
            }
            if (f.minRevenue() != null) {
                and.add(cb.greaterThanOrEqualTo(root.get("annualRevenue"), f.minRevenue()));
            }
            if (f.maxRevenue() != null) {
                and.add(cb.lessThanOrEqualTo(root.get("annualRevenue"), f.maxRevenue()));
            }
            if (f.customerSinceFrom() != null) {
                and.add(cb.greaterThanOrEqualTo(root.get("customerSince"), f.customerSinceFrom()));
            }
            if (f.customerSinceTo() != null) {
                and.add(cb.lessThanOrEqualTo(root.get("customerSince"), f.customerSinceTo()));
            }
            if (f.lastOrderFrom() != null) {
                and.add(cb.greaterThanOrEqualTo(root.get("lastOrderDate"), f.lastOrderFrom()));
            }
            if (f.lastOrderTo() != null) {
                and.add(cb.lessThanOrEqualTo(root.get("lastOrderDate"), f.lastOrderTo()));
            }
            return and.isEmpty() ? cb.conjunction() : cb.and(and.toArray(Predicate[]::new));
        };
    }

    private static Predicate contains(CriteriaBuilder cb, Path<String> field, String value) {
        return cb.like(cb.lower(field), "%" + value.trim().toLowerCase(Locale.ROOT) + "%");
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
