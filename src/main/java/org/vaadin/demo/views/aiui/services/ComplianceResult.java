package org.vaadin.demo.views.aiui.services;

import java.util.List;

/**
 * Structured answer of the compliance check, mapped by Spring AI from the model's JSON output.
 *
 * @param compliant  {@code true} if the description satisfies every rule
 * @param violations one entry per violated rule
 * @param suggestion an improved, compliant description (empty if already compliant)
 */
public record ComplianceResult(boolean compliant, List<Violation> violations, String suggestion) {

    /** @param ruleId the {@link ComplianceRule#id()} that is violated */
    public record Violation(String ruleId, String message) {
    }
}
