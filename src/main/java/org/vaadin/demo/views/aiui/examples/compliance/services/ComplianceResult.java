package org.vaadin.demo.views.aiui.examples.compliance.services;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Structured answer of the compliance check: Spring AI derives a JSON schema from this record
 * (including the descriptions), the model answers in that shape and Spring AI maps it back.
 */
public record ComplianceResult(
        @JsonPropertyDescription("true if the description satisfies every rule") boolean compliant,
        @JsonPropertyDescription("one entry per violated rule, empty if compliant") List<Violation> violations) {

    public record Violation(
            @JsonPropertyDescription("the id of the violated rule") String ruleId,
            @JsonPropertyDescription("short, friendly explanation for the employee") String message) {
    }

    public ComplianceResult {
        violations = violations == null ? List.of() : violations;
    }

    public List<String> violatedRuleIds() {
        return violations.stream().map(Violation::ruleId).toList();
    }

    public String messages() {
        return violations.stream().map(Violation::message).collect(Collectors.joining(" "));
    }
}
