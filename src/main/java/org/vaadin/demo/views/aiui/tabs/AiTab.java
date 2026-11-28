package org.vaadin.demo.views.aiui.tabs;

import org.vaadin.demo.views.aiui.AiUiView;

import java.util.Arrays;
import java.util.Optional;

/**
 * The tabs of {@link AiUiView}. The {@link #id()} is the URL segment ({@code /ai-ui/<id>}) and the
 * id the assistant uses to navigate; the description tells the assistant what each tab is for.
 */
public enum AiTab {

    NAVASSISTANT("nav-assistant", "Navigation-Assistant",
            "Chat that explains which tab fits the user's request and can open it."),
    FORMFILLER("form-filler", "Form Filler",
            "Capture a new expense from free text (e.g. a pasted e-mail or a short description): "
                    + "the AI fills the expense form from it."),
    COMPLIANCE("compliance", "Compliance Check",
            "Write or improve the description (business purpose) of an expense; the AI checks it "
                    + "against the company expense policy and suggests a compliant wording."),
    AIFORMFILLER("ai-form-filler", "AI Form Filler *",
            "Capture a new expense from a receipt photo or scan: upload it and the AI fills the "
                    + "expense form, shows how confident it is and where on the receipt each value was found."),
    AIGRID("ai-grid", "AI Grid *",
            "Ask questions about existing expenses and get the answer as a table, e.g. top "
                    + "expenses, totals per employee or per category, rejected claims."),
    AICHART("ai-chart", "AI Chart *",
            "Visualize expenses as a chart from a natural-language request, e.g. monthly totals, "
                    + "share per category, comparison of departments.");

    private final String route;
    private final String title;
    private final String description;

    AiTab(String route, String title, String description) {
        this.route = route;
        this.title = title;
        this.description = description;
    }

    public String id() {
        return route;
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public static Optional<AiTab> fromId(String id) {
        return Arrays.stream(values()).filter(tab -> tab.route.equalsIgnoreCase(id)).findFirst();
    }
}
