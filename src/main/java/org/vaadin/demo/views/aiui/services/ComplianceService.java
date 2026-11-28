package org.vaadin.demo.views.aiui.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;
import org.springframework.stereotype.Service;
import org.vaadin.demo.data.ExpenseCategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Collectors;

/**
 * Checks an expense description against the {@link ComplianceRule#RULES company policy} using
 * Spring AI structured output. Synchronous — call it off the UI thread.
 */
@Service
public class ComplianceService {

    private static final String SYSTEM_PROMPT = """
            You are the expense compliance checker of a software company.
            Check the expense description against the policy rules below. Use the expense \
            context (category, amount, nights) to evaluate rules like the hotel limit.
            Report one violation per broken rule, with the rule id and a short, friendly \
            explanation addressed to the employee, written in the language of the description.
            If there are violations, suggest an improved description that keeps all facts the \
            employee gave, does not invent facts, and marks missing information as \
            [placeholder]. If the description is compliant, return an empty suggestion.

            Policy rules:
            %s
            """;

    private final ChatClient chatClient;

    public ComplianceService(OpenAiResponsesChatModel chatModel) {
        String rules = ComplianceRule.RULES.stream()
                .map(rule -> "- " + rule.id() + " (" + rule.title() + "): " + rule.text())
                .collect(Collectors.joining("\n"));
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT.formatted(rules))
                .build();
    }

    public ComplianceResult check(String description, ExpenseCategory category, BigDecimal amount,
                                  LocalDate date, Integer nights) {
        String context = """
                Category: %s
                Amount: %s EUR
                Date: %s
                Nights (hotel only): %s

                Description:
                %s
                """.formatted(
                category == null ? "unknown" : category.getLabel(),
                amount == null ? "unknown" : amount.toPlainString(),
                date == null ? "unknown" : date,
                nights == null ? "n/a" : nights,
                description);
        return chatClient.prompt().user(context).call().entity(ComplianceResult.class);
    }
}
