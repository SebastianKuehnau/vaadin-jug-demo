package org.vaadin.demo.data;

/** How an expense was paid; stored by name in the {@code PAYMENT_METHOD} column. */
public enum PaymentMethod {

    CORPORATE_CARD("Corporate card"),
    PRIVATE_CARD("Private card"),
    CASH("Cash"),
    BANK_TRANSFER("Bank transfer");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
