package org.vaadin.demo.views.aiui.examples.compliance.services;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;
import org.springframework.stereotype.Service;
import org.vaadin.demo.data.ExpenseCategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Checks an expense description against the {@link ComplianceRule#RULES company policy} using
 * Spring AI structured output. Synchronous — call it off the UI thread.
 */
@Service
public class ComplianceAgent {

    private static final String SYSTEM_PROMPT = """
            You are the expense compliance checker of a software company.
            Check the expense description against the policy rules below. Use the expense \
            context (category, amount, date) where a rule depends on it.
            Read the description like a sensible reviewer: accept facts that are clearly implied \
            (e.g. the number of participants from the listed names); report a violation only if \
            the information is really missing.
            Report one violation per broken rule, with the rule id and a short, friendly \
            explanation addressed to the employee. Always answer in English.

            Policy rules:
            %s
            """;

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

    private final ChatClient chatClient;

    public ComplianceAgent(OpenAiResponsesChatModel chatModel) {
        var rules = ComplianceRule.RULES.stream()
                .map(rule -> "- " + rule.id() + " (" + rule.title() + "): " + rule.text())
                .collect(Collectors.joining("\n"));
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT.formatted(rules))
                .build();
    }

    public ComplianceResult check(String description, ExpenseCategory category, BigDecimal amount,
                                  LocalDate date) {
        String context = """
                Category: %s
                Amount: %s EUR
                Date: %s

                Description:
                %s
                """.formatted(
                category == null ? "unknown" : category.getLabel(),
                amount == null ? "unknown" : amount.toPlainString(),
                date == null ? "unknown" : date,
                description);
        return chatClient.prompt().user(context).call().entity(ComplianceResult.class);
    }
}
