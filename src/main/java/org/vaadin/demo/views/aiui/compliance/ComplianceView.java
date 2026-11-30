package org.vaadin.demo.views.aiui.compliance;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.vaadin.demo.data.Expense;
import org.vaadin.demo.data.ExpenseCategory;
import org.vaadin.demo.data.PaymentMethod;
import org.vaadin.demo.repository.ExpenseRepository;
import org.vaadin.demo.views.aiui.ExpenseForm;
import org.vaadin.demo.views.aiui.compliance.services.ComplianceService;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Structured output: the AI checks the description of an expense against the company's expense
 * policy and answers with a {@code ComplianceResult} record, which drives the UI — the field's
 * error state, the rule badges and whether the expense can be saved. All other fields are given
 * (read-only).
 */
@Route("ai-ui/examples/compliance")
@PageTitle("Compliance Check")
@Menu(order = 3)
@StyleSheet("views/ai-ui.css")
public class ComplianceView extends FlexLayout {

    private final ExpenseForm form = new ExpenseForm();
    private final PolicyCard policyCard = new PolicyCard();
    private final Button checkButton = new Button("Check with AI", _ -> check());
    private final Button saveButton = new Button("Save expense", _ -> save());

    private final ComplianceService complianceService;
    private final ExpenseRepository expenseRepository;

    public ComplianceView(ComplianceService complianceService, ExpenseRepository expenseRepository) {
        this.complianceService = complianceService;
        this.expenseRepository = expenseRepository;
        addClassName("compliance-view");
        setFlexWrap(FlexWrap.WRAP);
        setSizeFull();

        form.getBinder().readBean(sampleExpense());
        var description = form.description();
        description.setMinRows(3);
        // The AI decides validity; the component must not reset it on its own.
        description.setManualValidation(true);
        // A changed description needs a new check before it can be saved.
        description.addValueChangeListener(_ -> saveButton.setEnabled(false));
        // Only the description is checked; all other details are given.
        form.fieldLabels().keySet().forEach(field -> field.setReadOnly(field != description));

        checkButton.addClassName("aura-accent-purple");
        checkButton.setDisableOnClick(true);
        saveButton.addThemeVariants(ButtonVariant.PRIMARY);
        saveButton.setEnabled(false);

        var formColumn = new VerticalLayout(new H3("Expense"), form, new HorizontalLayout(checkButton, saveButton));
        formColumn.addClassName("form-column");
        formColumn.setWidth(null);
        add(formColumn, policyCard);
    }

    private void check() {
        var result = complianceService.check(form.description().getValue(), form.category().getValue(),
                form.amount().getValue(), form.expenseDate().getValue());

        form.description().setInvalid(!result.compliant());
        form.description().setErrorMessage(result.messages());
        policyCard.showViolations(result.violatedRuleIds());
        saveButton.setEnabled(result.compliant());
        checkButton.setEnabled(true);
    }

    private void save() {
        var expense = new Expense();
        if (form.getBinder().writeBeanIfValid(expense)) {
            expense.setDepartment("Developer Relations");
            expenseRepository.save(expense);
            Notification.show("Compliant expense saved.", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.SUCCESS);
        }
    }

    private static Expense sampleExpense() {
        var expense = new Expense();
        expense.setEmployee("Sebastian Kühnau");
        expense.setExpenseDate(LocalDate.now());
        expense.setMerchant("Figlmüller");
        expense.setCategory(ExpenseCategory.MEALS);
        expense.setAmount(new BigDecimal("200.00"));
        expense.setPaymentMethod(PaymentMethod.CORPORATE_CARD);
        expense.setDescription("Dinner");
        return expense;
    }
}
