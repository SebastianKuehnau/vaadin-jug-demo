package org.vaadin.demo.views.aiui.examples.compliance;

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
import org.vaadin.demo.views.aiui.shared.ExamplesButton;
import org.vaadin.demo.views.aiui.examples.ExpenseForm;
import org.vaadin.demo.views.aiui.examples.compliance.services.ComplianceService;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Structured output: the AI checks the description of an expense against the company's expense
 * policy and answers with a {@code ComplianceResult} record, which drives the UI — the field's
 * error state, the rule badges and whether the expense can be saved. All other fields are given
 * (read-only). The AI only advises: after a warning, "Save anyway" leaves the decision to the user.
 */
@Route("ai-ui/examples/compliance")
@PageTitle("Compliance Check")
@Menu(order = 3)
@StyleSheet("views/ai-ui.css")
public class ComplianceView extends FlexLayout {

    private final ExpenseForm form = new ExpenseForm();
    private final PolicyCard policyCard = new PolicyCard();
    private final Button checkButton = new Button("Check with AI", _ -> check());
    private final Button saveButton = new Button("Save expense", _ -> save(false));
    /** The AI only advises: despite a warning, the user can still decide to save. */
    private final Button saveAnywayButton = new Button("Save anyway", _ -> save(true));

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
        description.addValueChangeListener(_ -> {
            saveButton.setEnabled(false);
        saveAnywayButton.addThemeVariants(ButtonVariant.WARNING);
        saveAnywayButton.setVisible(false);
            saveAnywayButton.setVisible(false);
        });
        // Only the description is checked; all other details are given.
        form.fieldLabels().keySet().forEach(field -> field.setReadOnly(field != description));

        checkButton.addClassName("aura-accent-purple");
        checkButton.setDisableOnClick(true);
        saveButton.addThemeVariants(ButtonVariant.PRIMARY);
        saveButton.setEnabled(false);
        saveAnywayButton.addThemeVariants(ButtonVariant.WARNING);
        saveAnywayButton.setVisible(false);

        // Example descriptions behind a light bulb next to the label: three break the policy, two comply.
        var examples = new ExamplesButton(description::setValue)
                .addGroup("Breaks the policy", "✗ ",
                        "Dinner",
                        "Dinner with Jack from Panther AG about the webshop project, incl. two bottles of wine",
                        "Birthday dinner with my family")
                .addGroup("Complies", "✓ ",
                        "Dinner with Jack and John from Panther AG discussing the next webshop project",
                        "Business dinner with 3 guests from ACME GmbH to kick off the Vaadin migration, no alcohol");
        var labelRow = examples.labelRowFor(description);
        form.addComponentAtIndex(form.indexOf(description), labelRow);
        form.setColspan(labelRow, 3);

        var formColumn = new VerticalLayout(new H3("Expense"), form, new HorizontalLayout(checkButton, saveButton, saveAnywayButton));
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
        saveAnywayButton.setVisible(!result.compliant());
        checkButton.setEnabled(true);
    }

    private void save(boolean despiteWarnings) {
        var expense = new Expense();
        if (form.getBinder().writeBeanIfValid(expense)) {
            expense.setDepartment("Developer Relations");
            expenseRepository.save(expense);
            if (despiteWarnings) {
                Notification.show("Saved despite the AI's warnings — your decision.", 4000,
                        Notification.Position.BOTTOM_END).addThemeVariants(NotificationVariant.WARNING);
            } else {
                Notification.show("Compliant expense saved.", 3000, Notification.Position.BOTTOM_END)
                        .addThemeVariants(NotificationVariant.SUCCESS);
            }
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
