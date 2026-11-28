package org.vaadin.demo.views.aiui.services;

import java.util.List;

/** A single expense policy rule that the AI checks an expense description against. */
public record ComplianceRule(String id, String title, String text) {

    /** The company's expense policy as shown in the Compliance tab and sent to the LLM. */
    public static final List<ComplianceRule> RULES = List.of(
            new ComplianceRule("PURPOSE", "Business purpose",
                    "The description must state the concrete business purpose (customer, project, "
                            + "event or task). Vague texts like \"misc\", \"various\", \"expenses\" or "
                            + "\"see receipt\" are not accepted."),
            new ComplianceRule("PARTICIPANTS", "Participants for meals",
                    "Meals & entertainment must name the external party (company) and the number "
                            + "of participants."),
            new ComplianceRule("ALCOHOL", "No alcohol",
                    "Alcoholic drinks are not reimbursed. If the description mentions wine, beer, "
                            + "cocktails or similar, it must say they are excluded from the claimed amount."),
            new ComplianceRule("HOTEL_LIMIT", "Hotel limit",
                    "Hotel costs above 150 EUR per night require a justification in the description "
                            + "(e.g. conference hotel, no cheaper option available)."),
            new ComplianceRule("PRIVATE", "No private expenses",
                    "Private or personal items (family, gifts for oneself, leisure activities, "
                            + "minibar, upgrades) are not reimbursable."),
            new ComplianceRule("LANGUAGE", "Professional wording",
                    "The description must be factual, at least 5 words long and written in English "
                            + "or German.")
    );
}
