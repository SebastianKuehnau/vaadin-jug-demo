package org.vaadin.demo.views.aiui.examples;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import org.vaadin.demo.data.Expense;
import org.vaadin.demo.data.ExpenseCategory;
import org.vaadin.demo.data.PaymentMethod;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The expense form of the Form Filler, AI Form Filler and Compliance Check views, bound to {@link Expense}.
 * Load and save through {@link #getBinder()}.
 */
public class ExpenseForm extends FormLayout {

    // Field names match the Expense properties, so Binder#bindInstanceFields binds them.
    private final DatePicker expenseDate = new DatePicker("Date");
    private final TextField merchant = new TextField("Merchant");
    private final ComboBox<ExpenseCategory> category = new ComboBox<>("Category", ExpenseCategory.values());
    private final BigDecimalField amount = new BigDecimalField("Amount (gross)");
    private final ComboBox<String> currency = new ComboBox<>("Currency", "EUR", "CHF", "USD", "GBP", "CZK");
    private final BigDecimalField vatAmount = new BigDecimalField("VAT included");
    private final ComboBox<PaymentMethod> paymentMethod = new ComboBox<>("Payment method", PaymentMethod.values());
    private final TextField employee = new TextField("Employee");
    private final TextArea description = new TextArea("Description / business purpose");

    private final Binder<Expense> binder = new BeanValidationBinder<>(Expense.class);
    /** Short label per field, e.g. for the source boxes on the receipt. */
    private final Map<HasValue<?, ?>, String> fieldLabels = new LinkedHashMap<>();

    public ExpenseForm() {
        category.setItemLabelGenerator(ExpenseCategory::getLabel);
        paymentMethod.setItemLabelGenerator(PaymentMethod::getLabel);
        description.setMinRows(2);

        fieldLabels.put(expenseDate, "Date");
        fieldLabels.put(merchant, "Merchant");
        fieldLabels.put(category, "Category");
        fieldLabels.put(amount, "Amount");
        fieldLabels.put(currency, "Currency");
        fieldLabels.put(vatAmount, "VAT");
        fieldLabels.put(paymentMethod, "Payment");
        fieldLabels.put(employee, "Employee");
        fieldLabels.put(description, "Purpose");
        // Stable ids keep the LLM's tool calls readable.
        fieldLabels.forEach((field, label) -> ((Component) field).setId("expense-" + label.toLowerCase(Locale.ROOT)));

        add(merchant, expenseDate, category, paymentMethod, amount, currency, vatAmount, employee, description);
        setColspan(merchant, 3);
        setColspan(description, 3);
        setAutoResponsive(true);
        setExpandFields(true);
        setAutoRows(true);

        binder.bindInstanceFields(this);
    }

    public Binder<Expense> getBinder() {
        return binder;
    }

    public DatePicker expenseDate() {
        return expenseDate;
    }

    public ComboBox<ExpenseCategory> category() {
        return category;
    }

    public BigDecimalField amount() {
        return amount;
    }

    public BigDecimalField vatAmount() {
        return vatAmount;
    }

    public TextField employee() {
        return employee;
    }

    public TextArea description() {
        return description;
    }

    public Map<HasValue<?, ?>, String> fieldLabels() {
        return fieldLabels;
    }
}
