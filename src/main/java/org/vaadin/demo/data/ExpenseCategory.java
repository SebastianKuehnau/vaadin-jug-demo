package org.vaadin.demo.data;

/** Expense categories; stored by name in the {@code CATEGORY} column. */
public enum ExpenseCategory {

    TRAVEL("Travel"),
    HOTEL("Hotel"),
    MEALS("Meals & entertainment"),
    OFFICE("Office supplies"),
    SOFTWARE("Software & subscriptions"),
    TRAINING("Training & conferences");

    private final String label;

    ExpenseCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
