package org.vaadin.demo.views.aiui.tabs;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.ai.common.AiAttachment;
import com.vaadin.flow.component.ai.common.ConfidenceLevel;
import com.vaadin.flow.component.ai.common.PageRegion;
import com.vaadin.flow.component.ai.common.SourceExtract;
import com.vaadin.flow.component.ai.common.ValueSource;
import com.vaadin.flow.component.ai.form.FieldValueChangeEvent;
import com.vaadin.flow.component.ai.form.FormAiController;
import com.vaadin.flow.component.ai.orchestrator.AiOrchestrator;
import com.vaadin.flow.component.badge.Badge;
import com.vaadin.flow.component.badge.BadgeVariant;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.server.streams.UploadHandler;
import org.vaadin.demo.views.aiui.services.LlmProviders;
import org.vaadin.demo.data.Expense;
import org.vaadin.demo.data.ExpenseCategory;
import org.vaadin.demo.data.PaymentMethod;
import org.vaadin.demo.repository.ExpenseRepository;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Use case 2: capture an expense from a receipt with Vaadin's AI Form Filler.
 * <p>
 * {@link FormAiController} fills the form from the attached receipt image. Source tracking is on,
 * so for every value the model reports where on the receipt it read it and how confident it is:
 * <ul>
 *     <li>the built-in field marker shows the confidence and an "AI" badge with revert,</li>
 *     <li>the marker popover shows the text snippet the value came from,</li>
 *     <li>the receipt preview gets a highlighted box per value; focusing a field highlights its box.</li>
 * </ul>
 */
public class ReceiptTab extends FlexLayout {

    private static final String DEMO_RECEIPTS = "/META-INF/resources/demo-receipts/";
    private static final String DEFAULT_EMPLOYEE = "Me";

    private static final String SYSTEM_PROMPT = """
            You capture expense claims from receipts. Fill in the expense form using the \
            attached receipt image. Today is %s.
            - Receipts are often German or Austrian: dates are dd.MM.yyyy, decimal separator is a comma.
            - Amount is the total actually paid, including VAT (and the tip, if it was paid).
            - VAT is the sum of all VAT lines on the receipt.
            - Choose the category and payment method from the available options.
            - Description: one factual English sentence with the business purpose. Take the \
            purpose from the receipt (e.g. a "Zweck"/"Purpose" line, the route of a taxi ride). \
            Do not invent customers or purposes that are not on the receipt.
            - Leave fields empty that the receipt does not support.
            After filling, answer with one short sentence summarizing what you filled in and \
            what the user should double-check.
            """;
    private static final String FILL_PROMPT = "Fill in the expense form from the attached receipt.";

    // Field names match the Expense properties, so Binder#bindInstanceFields binds them.
    private final DatePicker expenseDate = new DatePicker("Date");
    private final TextField merchant = new TextField("Merchant");
    private final ComboBox<ExpenseCategory> category = new ComboBox<>("Category");
    private final BigDecimalField amount = new BigDecimalField("Amount (gross)");
    private final ComboBox<String> currency = new ComboBox<>("Currency");
    private final BigDecimalField vatAmount = new BigDecimalField("VAT included");
    private final ComboBox<PaymentMethod> paymentMethod = new ComboBox<>("Payment method");
    private final TextField employee = new TextField("Employee");
    private final TextArea description = new TextArea("Description / business purpose");

    private final Binder<Expense> binder = new BeanValidationBinder<>(Expense.class);
    private final FormAiController formController;
    private final AiOrchestrator orchestrator;
    private final ExpenseRepository expenseRepository;

    private final Image receiptImage = new Image();
    private final Div regionOverlay = new Div();
    private final Div receiptPreview = new Div(receiptImage, regionOverlay);
    private final Paragraph aiNote = new Paragraph();
    private final Button fillButton = new Button("Fill form from receipt");

    /** Label shown for each field on its region box. */
    private final Map<HasValue<?, ?>, String> fieldLabels = new LinkedHashMap<>();
    private final Map<HasValue<?, ?>, List<Div>> regionsByField = new HashMap<>();
    private AiAttachment receipt;

    public ReceiptTab(LlmProviders llmProviders, ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
        addClassName("receipt-tab");
        setFlexWrap(FlexWrap.WRAP);
        setSizeFull();

        FormLayout form = createForm();
        binder.bindInstanceFields(this);
        binder.readBean(newExpense());

        formController = new FormAiController(form, binder)
                .setSourceTrackingEnabled(true)
                .setFieldMarkerPopoverContentProvider(this::createSourcePopoverContent)
                .describeField(amount, "Total amount actually paid, including VAT and tip.")
                .describeField(vatAmount, "Sum of all VAT amounts contained in the total.")
                .describeField(employee, "Name of the employee the expense belongs to, e.g. the hotel guest.");
        formController.addFieldValueChangeListener(this::showSourceRegions);

        orchestrator = AiOrchestrator.builder(llmProviders.create(), SYSTEM_PROMPT.formatted(LocalDate.now()))
                .withController(formController)
                .withRequestListener(_ -> aiNote.setText("AI is reading the receipt…"))
                .withResponseListener(event -> {
                    // Runs on the LLM client's thread.
                    String text = event.getError().map(error -> "AI request failed: " + error.getMessage())
                            .orElse(event.getResponse());
                    getUI().ifPresent(ui -> ui.access(() -> aiNote.setText(text)));
                })
                .build();

        fillButton.addThemeVariants(ButtonVariant.PRIMARY);
        fillButton.addClassName("aura-accent-purple");
        fillButton.setEnabled(false);
        fillButton.addClickListener(_ -> fill());

        Button save = new Button("Save expense", _ -> save());
        Button reset = new Button("Reset", _ -> reset());
        aiNote.addClassName("ai-note");

        VerticalLayout receiptColumn = new VerticalLayout(new H3("1. Receipt"), createReceiptPicker(), receiptPreview);
        receiptColumn.addClassName("receipt-column");
        // VerticalLayout defaults to 100% width; let the flex basis in ai-ui.css decide instead.
        receiptColumn.setWidth(null);
        receiptPreview.addClassName("receipt-preview");
        regionOverlay.addClassName("receipt-overlay");
        receiptImage.setAlt("Receipt");
        receiptPreview.setVisible(false);

        VerticalLayout formColumn = new VerticalLayout(new H3("2. Expense"), form,
                new HorizontalLayout(fillButton, save, reset), aiNote);
        formColumn.addClassName("form-column");
        formColumn.setWidth(null);
        add(receiptColumn, formColumn);
    }

    private FormLayout createForm() {
        category.setItems(ExpenseCategory.values());
        category.setItemLabelGenerator(ExpenseCategory::getLabel);
        paymentMethod.setItems(PaymentMethod.values());
        paymentMethod.setItemLabelGenerator(PaymentMethod::getLabel);
        currency.setItems("EUR", "CHF", "USD", "GBP", "CZK");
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

        fieldLabels.forEach((field, label) -> {
            Component component = (Component) field;
            // Stable ids keep the LLM's tool calls readable.
            component.setId("receipt-" + label.toLowerCase(Locale.ROOT));
            // Focusing a field highlights where its value came from on the receipt.
            component.getElement().addEventListener("focusin", _ -> highlightRegions(field, true));
            component.getElement().addEventListener("focusout", _ -> highlightRegions(field, false));
            // A value edited by the user no longer comes from the receipt.
            field.addValueChangeListener(event -> {
                if (event.isFromClient()) {
                    removeRegions(field);
                }
            });
        });

        FormLayout form = new FormLayout(merchant, expenseDate, category, paymentMethod,
                amount, currency, vatAmount, employee, description);
        form.setColspan(merchant, 3);
        form.setColspan(description, 3);
        form.setAutoResponsive(true);
        form.setExpandFields(true);
        form.setAutoRows(true);
        return form;
    }

    private Component createReceiptPicker() {
        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) ->
                getUI().ifPresent(ui -> ui.access(() ->
                        useReceipt(new AiAttachment(metadata.fileName(), metadata.contentType(), data), null)))));
        upload.setAcceptedMimeTypes("image/png", "image/jpeg", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(10 * 1024 * 1024);
        upload.setWidthFull();

        FlexLayout samples = new FlexLayout(new Span("…or use a sample:"),
                sampleButton("Hotel Vienna", "hotel-vienna.png"),
                sampleButton("Restaurant", "restaurant-dinner.png"),
                sampleButton("Taxi", "taxi-airport.png"));
        samples.setFlexWrap(FlexWrap.WRAP);
        samples.setAlignItems(Alignment.BASELINE);
        samples.setFlexDirection(FlexDirection.COLUMN);
        samples.addClassName("prompt-suggestions");
        return new VerticalLayout(upload, samples);
    }

    private Button sampleButton(String label, String file) {
        Button button = new Button(label, _ -> useReceipt(
                new AiAttachment(file, "image/png", readSample(file)), "demo-receipts/" + file));
        button.addThemeVariants(ButtonVariant.SMALL, ButtonVariant.TERTIARY);
        return button;
    }

    private static byte[] readSample(String file) {
        try (InputStream in = ReceiptTab.class.getResourceAsStream(DEMO_RECEIPTS + file)) {
            return in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Shows the receipt and immediately lets the AI fill the form from it. */
    private void useReceipt(AiAttachment attachment, String url) {
        receipt = attachment;
        receiptImage.setSrc(url != null ? url
                : "data:" + attachment.mimeType() + ";base64," + Base64.getEncoder().encodeToString(attachment.data()));
        receiptPreview.setVisible(true);
        fillButton.setEnabled(true);
        binder.readBean(newExpense());
        clearRegions();
        fill();
    }

    private void fill() {
        if (receipt != null) {
            orchestrator.prompt(FILL_PROMPT, currentAttachments());
        }
    }

    /** One attachment per prompt: source locations can't tell several documents apart. */
    private List<AiAttachment> currentAttachments() {
        return receipt == null ? List.of() : List.of(receipt);
    }

    // --- Where did the value come from? ------------------------------------------------------

    /** Content of the AI field marker's popover: confidence plus the snippet read on the receipt. */
    private Component createSourcePopoverContent(FieldValueChangeEvent change) {
        return change.getFieldSource().map(source -> {
            Div content = new Div(confidenceBadge(source.confidence()));
            content.addClassName("source-popover");
            source.extracts().stream()
                    .map(SourceExtract::text)
                    .map(text -> new Paragraph("“" + text + "”"))
                    .forEach(content::add);
            return (Component) content;
        }).orElse(null);
    }

    private void showSourceRegions(FieldValueChangeEvent change) {
        HasValue<?, ?> field = change.getField();
        removeRegions(field);
        change.getFieldSource().ifPresent(source -> addRegions(field, source));
    }

    private void addRegions(HasValue<?, ?> field, ValueSource source) {
        String level = source.confidence() == null ? "unknown" : source.confidence().name().toLowerCase(Locale.ROOT);
        String label = fieldLabels.getOrDefault(field, "Value");
        for (SourceExtract extract : source.extracts()) {
            if (!(extract.location() instanceof PageRegion region) || region.page() != 1) {
                continue;
            }
            Div box = new Div(new Span(label));
            box.addClassNames("receipt-region", "receipt-region--" + level);
            // Position is data from the model: fractions (0..1) of the image size.
            box.getStyle()
                    .set("left", percent(region.rect().x()))
                    .set("top", percent(region.rect().y()))
                    .set("width", percent(region.rect().width()))
                    .set("height", percent(region.rect().height()));
            box.getElement().setAttribute("title", label + ": " + extract.text());
            box.addClickListener(_ -> ((Focusable<?>) field).focus());
            regionOverlay.add(box);
            regionsByField.computeIfAbsent(field, _ -> new ArrayList<>()).add(box);
        }
    }

    private void highlightRegions(HasValue<?, ?> field, boolean active) {
        regionOverlay.setClassName("receipt-overlay--focus", active && regionsByField.containsKey(field));
        regionsByField.getOrDefault(field, List.of())
                .forEach(box -> box.setClassName("receipt-region--active", active));
    }

    private void removeRegions(HasValue<?, ?> field) {
        List<Div> boxes = regionsByField.remove(field);
        if (boxes != null) {
            boxes.forEach(regionOverlay::remove);
        }
    }

    private void clearRegions() {
        regionOverlay.removeAll();
        regionsByField.clear();
    }

    private static String percent(double fraction) {
        return String.format(Locale.ROOT, "%.2f%%", Math.max(0, Math.min(1, fraction)) * 100);
    }

    static Badge confidenceBadge(ConfidenceLevel level) {
        if (level == null) {
            return new Badge("Confidence: not rated");
        }
        Badge badge = new Badge("Confidence: " + level.name().toLowerCase(Locale.ROOT));
        badge.addThemeVariants(switch (level) {
            case HIGH -> BadgeVariant.SUCCESS;
            case MEDIUM -> BadgeVariant.WARNING;
            case LOW -> BadgeVariant.ERROR;
        });
        return badge;
    }

    // --- Save / reset ------------------------------------------------------------------------

    private void save() {
        Expense expense = newExpense();
        if (binder.writeBeanIfValid(expense)) {
            expense.setDepartment("Developer Relations");
            expenseRepository.save(expense);
            Notification.show("Expense saved — try asking for it in the AI Grid tab.", 4000,
                    Notification.Position.BOTTOM_END).addThemeVariants(NotificationVariant.SUCCESS);
            reset();
        } else {
            binder.validate();
        }
    }

    private void reset() {
        receipt = null;
        receiptPreview.setVisible(false);
        fillButton.setEnabled(false);
        aiNote.setText("");
        clearRegions();
        binder.readBean(newExpense());
    }

    private static Expense newExpense() {
        Expense expense = new Expense();
        expense.setEmployee(DEFAULT_EMPLOYEE);
        expense.setCurrency("EUR");
        return expense;
    }
}
