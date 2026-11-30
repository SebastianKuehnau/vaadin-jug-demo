package org.vaadin.demo.views.aiui;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import org.vaadin.demo.views.aiui.services.ComplianceResult;
import org.vaadin.demo.views.aiui.services.ComplianceRule;
import org.vaadin.demo.views.aiui.services.ComplianceService;
import org.vaadin.demo.data.Expense;
import org.vaadin.demo.data.ExpenseCategory;
import org.vaadin.demo.repository.ExpenseRepository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Use case 3: the description of an expense is validated by an LLM against the company's
 * expense policy. The check runs when the user leaves the field (or clicks "Check"), off the UI
 * thread; the result marks the field invalid, flags the violated rules and offers a compliant
 * rewrite. A compliant description is saved directly; despite a warning the user can still
 * "Save anyway" after confirming the violations (the expense then needs manual review).
 */
@Route("ai-ui/compliance")
@PageTitle("Compliance Check")
@Menu(order = 3)
@StyleSheet("views/ai-ui.css")
public class ComplianceView extends FlexLayout {

    private final TextField employee = new TextField("Employee");
    private final DatePicker date = new DatePicker("Date");
    private final ComboBox<ExpenseCategory> category = new ComboBox<>("Category");
    private final BigDecimalField amount = new BigDecimalField("Amount (EUR)");
    private final IntegerField nights = new IntegerField("Nights");
    private final TextArea description = new TextArea("Description / business purpose");

    private final ProgressBar progress = new ProgressBar();
    private final Div suggestionBox = new Div();
    private final Paragraph suggestionText = new Paragraph();
    private final Button saveButton = new Button("Save expense");
    private final Button saveAnywayButton = new Button("Save anyway");
    private final Map<String, Badge> ruleBadges = new LinkedHashMap<>();

    private final ComplianceService complianceService;
    private final ExpenseRepository expenseRepository;

    /** Increases with every check, so a slow, outdated answer can't overwrite a newer one. */
    private int checkSequence;
    /** The description text the last successful check was run on, or null if there is no valid verdict. */
    private String checkedDescription;
    /** Violation messages of the last check; empty if the description was compliant. */
    private List<String> checkedViolations = List.of();

    public ComplianceView(ComplianceService complianceService, ExpenseRepository expenseRepository) {
        this.complianceService = complianceService;
        this.expenseRepository = expenseRepository;
        addClassName("compliance-view");
        setFlexWrap(FlexWrap.WRAP);
        setSizeFull();

        employee.setValue("Sebastian Kühnau");
        date.setValue(LocalDate.now());
        category.setItems(ExpenseCategory.values());
        category.setItemLabelGenerator(ExpenseCategory::getLabel);
        category.setValue(ExpenseCategory.MEALS);
        amount.setValue(new java.math.BigDecimal("200.00"));
        nights.setMin(1);
        nights.setStepButtonsVisible(true);
        nights.setVisible(false);
        category.addValueChangeListener(e -> nights.setVisible(e.getValue() == ExpenseCategory.HOTEL));

        description.setValue("Dinner");
        description.setMinRows(3);
        description.setHelperText("Checked against the expense policy by AI when you leave the field.");
        // The AI decides validity; the component must not reset it on its own.
        description.setManualValidation(true);
        description.setValueChangeMode(ValueChangeMode.ON_CHANGE);
        description.addValueChangeListener(_ -> check());
        // Context changes (e.g. hotel nights) can change the verdict, too.
        category.addValueChangeListener(_ -> resetVerdict());
        amount.addValueChangeListener(_ -> resetVerdict());
        nights.addValueChangeListener(_ -> resetVerdict());

        progress.setIndeterminate(true);
        progress.setVisible(false);

        Button applySuggestion = new Button("Use suggestion", _ -> description.setValue(suggestionText.getText()));
        applySuggestion.addThemeVariants(ButtonVariant.SMALL);
        applySuggestion.addClassName("aura-accent-purple");
        suggestionBox.add(new Span("AI suggestion"), suggestionText, applySuggestion);
        suggestionBox.addClassName("suggestion-box");
        suggestionBox.setVisible(false);

        Button checkButton = new Button("Check with AI", _ -> check());
        checkButton.addClassName("aura-accent-purple");
        saveButton.addThemeVariants(ButtonVariant.PRIMARY);
        saveButton.setEnabled(false);
        saveButton.addClickListener(_ -> save(false));
        saveAnywayButton.addThemeVariants(ButtonVariant.WARNING);
        saveAnywayButton.setVisible(false);
        saveAnywayButton.addClickListener(_ -> confirmSaveAnyway());

        FormLayout form = new FormLayout(employee, date, category, amount, nights, description);
        form.setAutoResponsive(true);
        form.setExpandFields(true);
        form.setAutoRows(true);
        form.setColspan(description, 2);

        VerticalLayout formColumn = new VerticalLayout(new H3("Expense"), form, progress, suggestionBox,
                new HorizontalLayout(checkButton, saveButton, saveAnywayButton));
        formColumn.addClassName("form-column");
        formColumn.setWidth(null);
        add(formColumn, createPolicyCard());
    }

    private Card createPolicyCard() {
        Card card = new Card();
        card.setTitle("Expense policy");
        card.setSubtitle("The AI checks the description against these rules");
        card.addClassName("policy-card");
        for (ComplianceRule rule : ComplianceRule.RULES) {
            Badge badge = new Badge("not checked");
            ruleBadges.put(rule.id(), badge);
            Div title = new Div(new Span(rule.title()), badge);
            title.addClassName("policy-rule__title");
            Div ruleItem = new Div(title, new Paragraph(rule.text()));
            ruleItem.addClassName("policy-rule");
            card.add(ruleItem);
        }
        return card;
    }

    private void check() {
        String text = description.getValue();
        if (text == null || text.isBlank()) {
            return;
        }
        int sequence = ++checkSequence;
        clearVerdict();
        progress.setVisible(true);
        description.setHelperText("AI is checking the description…");
        ExpenseCategory categoryValue = category.getValue();
        var amountValue = amount.getValue();
        LocalDate dateValue = date.getValue();
        Integer nightsValue = categoryValue == ExpenseCategory.HOTEL ? nights.getValue() : null;

        UI ui = UI.getCurrent();
        CompletableFuture
                .supplyAsync(() -> complianceService.check(text, categoryValue, amountValue, dateValue, nightsValue))
                .whenComplete((result, error) -> ui.access(() -> {
                    if (sequence != checkSequence) {
                        return; // a newer check is running
                    }
                    progress.setVisible(false);
                    if (error != null) {
                        description.setHelperText("The AI check failed: " + error.getMessage());
                    } else {
                        showResult(text, result);
                    }
                }));
    }

    private void showResult(String checkedText, ComplianceResult result) {
        Map<String, String> violations = result.violations() == null ? Map.of()
                : result.violations().stream().collect(Collectors.toMap(
                        ComplianceResult.Violation::ruleId, ComplianceResult.Violation::message, (a, b) -> a));
        boolean compliant = result.compliant() && violations.isEmpty();

        ruleBadges.forEach((ruleId, badge) -> {
            boolean violated = violations.containsKey(ruleId);
            badge.setText(violated ? "violated" : "ok");
            badge.removeThemeVariants(BadgeVariant.SUCCESS, BadgeVariant.ERROR);
            badge.addThemeVariants(violated ? BadgeVariant.ERROR : BadgeVariant.SUCCESS);
        });

        description.setInvalid(!compliant);
        description.setErrorMessage(String.join(" ", violations.values()));
        description.setHelperText(compliant ? "✓ Compliant with the expense policy." : null);

        boolean hasSuggestion = !compliant && result.suggestion() != null && !result.suggestion().isBlank();
        suggestionText.setText(hasSuggestion ? result.suggestion() : "");
        suggestionBox.setVisible(hasSuggestion);

        if (!Objects.equals(checkedText, description.getValue())) {
            return; // the text changed meanwhile; its own check will follow
        }
        checkedDescription = checkedText;
        checkedViolations = List.copyOf(violations.values());
        saveButton.setEnabled(compliant);
        saveAnywayButton.setVisible(!compliant);
    }

    private void clearVerdict() {
        checkedDescription = null;
        checkedViolations = List.of();
        saveButton.setEnabled(false);
        saveAnywayButton.setVisible(false);
    }

    private void resetVerdict() {
        if (checkedDescription != null) {
            clearVerdict();
            description.setHelperText("Details changed — check the description again.");
        }
    }

    /** The AI flagged policy violations; the user may still save after explicitly confirming them. */
    private void confirmSaveAnyway() {
        if (checkedDescription == null) {
            return;
        }
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Save despite policy warnings?");
        VerticalLayout text = new VerticalLayout(
                new Paragraph("The AI validator found these issues:"));
        text.setPadding(false);
        text.setSpacing(false);
        checkedViolations.forEach(v -> text.add(new Paragraph("• " + v)));
        text.add(new Paragraph("The expense will be submitted and flagged for manual review."));
        dialog.setText(text);
        dialog.setCancelable(true);
        dialog.setConfirmButton("Save anyway", _ -> save(true), ButtonVariant.WARNING.getVariantName() + " "
                + ButtonVariant.PRIMARY.getVariantName());
        dialog.open();
    }

    private void save(boolean override) {
        if (checkedDescription == null || category.isEmpty() || amount.isEmpty() || date.isEmpty()) {
            Notification.show("Fill in date, category and amount first.");
            return;
        }
        Expense expense = new Expense();
        expense.setEmployee(employee.getValue());
        expense.setDepartment("Developer Relations");
        expense.setExpenseDate(date.getValue());
        expense.setCategory(category.getValue());
        expense.setAmount(amount.getValue());
        expense.setMerchant(category.getValue().getLabel());
        expense.setDescription(checkedDescription);
        expenseRepository.save(expense);
        if (override) {
            Notification.show("Expense saved with policy warnings — flagged for manual review.", 4000,
                    Notification.Position.BOTTOM_END).addThemeVariants(NotificationVariant.WARNING);
        } else {
            Notification.show("Compliant expense saved.", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.SUCCESS);
        }
    }
}
