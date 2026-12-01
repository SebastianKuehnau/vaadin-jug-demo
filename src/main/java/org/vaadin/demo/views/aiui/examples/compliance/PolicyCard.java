package org.vaadin.demo.views.aiui.examples.compliance;

import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import org.vaadin.demo.views.aiui.examples.compliance.services.ComplianceRule;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** The expense policy: one entry per {@link ComplianceRule} with a badge showing the AI's verdict. */
public class PolicyCard extends Card {

    private final Map<String, Badge> ruleBadges = new LinkedHashMap<>();

    public PolicyCard() {
        setTitle("Expense policy");
        setSubtitle("The AI checks the description against these rules");
        addClassName("policy-card");
        for (var rule : ComplianceRule.RULES) {
            var badge = new Badge("not checked");
            ruleBadges.put(rule.id(), badge);
            var title = new Div(new Span(rule.title()), badge);
            title.addClassName("policy-rule__title");
            var ruleItem = new Div(title, new Paragraph(rule.text()));
            ruleItem.addClassName("policy-rule");
            add(ruleItem);
        }
    }

    /** Marks the given rules as violated and all others as ok. */
    public void showViolations(Collection<String> violatedRuleIds) {
        ruleBadges.forEach((ruleId, badge) -> {
            var violated = violatedRuleIds.contains(ruleId);
            badge.setText(violated ? "violated" : "ok");
            badge.removeThemeVariants(BadgeVariant.SUCCESS, BadgeVariant.ERROR);
            badge.addThemeVariants(violated ? BadgeVariant.ERROR : BadgeVariant.SUCCESS);
        });
    }
}
