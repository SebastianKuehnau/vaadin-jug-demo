package org.vaadin.demo.views.aiui.examples;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.messages.MessageListItem;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.popover.PopoverPosition;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.vaadin.demo.views.aiui.shared.ExamplesButton;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Navigation assistant with plain Vaadin and Spring AI (no commercial AI components): a chat that
 * recommends the view that fits the user's request and navigates there through a tool.
 */
@Route("ai-ui/examples/nav-assistant")
@PageTitle("Navigation-Assistant")
@Menu(order = 1)
@StyleSheet("views/ai-ui.css")
public class NavAssistantView extends VerticalLayout {

    /** Every place the assistant can navigate to: route → what the user can do there. */
    private static final Map<String, String> DESTINATIONS = new LinkedHashMap<>();

    static {
        // Customers: the customer list's tabs are part of the URL, so each tab is its own destination.
        DESTINATIONS.put("vaadin-in-a-nutshell/customer-list/simple", "Customer List, all fields — every customer "
                + "with all their data in one table.");
        DESTINATIONS.put("vaadin-in-a-nutshell/customer-list/lazy", "Customer List, page by page — the same table, "
                + "loaded only as far as the user scrolls; for browsing many customers quickly.");
        DESTINATIONS.put("vaadin-in-a-nutshell/customer-list/formatting", "Customer List, overview — a readable "
                + "overview with formatted dates and revenue, colored credit rating and status.");
        DESTINATIONS.put("vaadin-in-a-nutshell/customer-list/column-filter", "Customer List with column filters — "
                + "filter right in the column headers: company, contact, location, customer since, last order, "
                + "minimum revenue, credit rating, status.");
        DESTINATIONS.put("vaadin-in-a-nutshell/customer-list/filter-form", "Customer List with search form — combine "
                + "many criteria: cities, countries, status, credit rating, revenue range, customer since and last "
                + "order date ranges.");
        DESTINATIONS.put("vaadin-in-a-nutshell/customer-list/simple-search", "Customer List with quick search — one "
                + "search field that finds customers by name, contact, e-mail, phone or any part of the address.");
        DESTINATIONS.put("ai-ui/draiv/customer-ai-filter", "Customer List with AI Filter — find customers by describing "
                + "them in plain words, e.g. by city, country, credit rating, revenue or last order.");
        // Expenses.
        DESTINATIONS.put("ai-ui/examples/nav-assistant", "Navigation-Assistant — chat that explains which view "
                + "fits the user's request and can open it.");
        DESTINATIONS.put("ai-ui/examples/form-filler", "Form Filler — capture a new expense from free text (e.g. a pasted "
                + "e-mail or a short description): the AI fills the expense form from it.");
        DESTINATIONS.put("ai-ui/examples/compliance", "Compliance Check — write or improve the description (business "
                + "purpose) of an expense; the AI checks it against the company expense policy and points out "
                + "which rules it breaks.");
        DESTINATIONS.put("ai-ui/examples/ai-form-filler", "AI Form Filler — capture a new expense from a receipt photo or "
                + "scan: upload it and the AI fills the expense form, shows how confident it is and where on the "
                + "receipt each value was found.");
        DESTINATIONS.put("ai-ui/examples/ai-grid", "AI Grid — ask questions about existing expenses and get the answer as "
                + "a table, e.g. top expenses, totals per employee or per category, rejected claims.");
        DESTINATIONS.put("ai-ui/examples/ai-chart", "AI Chart — visualize expenses as a chart from a natural-language "
                + "request, e.g. monthly totals, share per category, comparison of departments.");
    }

    private static final String SYSTEM_PROMPT = """
            You are the assistant of a demo application. Help the user find the right place for \
            what they want to do: recommend the best fitting destination, briefly explain why and \
            what they can do there. Ask before you navigate — unless the user explicitly asks you \
            to go there, or confirms. Then call navigateTo.
            Answer in the user's language, short and friendly. Use markdown sparingly.

            Destinations (route: description):
            %s
            """;

    private final MessageList messageList = new MessageList();
    private final ChatClient chatClient;
    /** The conversation so far, sent with every request so that "yes, go there" works. */
    private final List<Message> history = new ArrayList<>();

    public NavAssistantView(OpenAiResponsesChatModel chatModel) {
        setSizeFull();
        addClassName("nav-assistant-view");

        var destinations = DESTINATIONS.entrySet().stream()
                .map(entry -> "- " + entry.getKey() + ": " + entry.getValue())
                .collect(Collectors.joining("\n"));
        chatClient = ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT.formatted(destinations))
                .defaultTools(new NavigationTools())
                .build();

        messageList.setMarkdown(true);
        messageList.setSizeFull();
        addMessage("Assistant", "Hi! Tell me what you want to do — e.g. *\"I have a taxi receipt to "
                + "submit\"* — and I'll show you the right place.");

        var messageInput = new MessageInput(event -> send(event.getValue()));
        // Fills the rest of the row next to the examples button, without overflowing it.
        messageInput.setMinWidth("0");

        var examples = new ExamplesButton(ExamplesButton.fillInto(messageInput),
                "I need to submit my hotel bill from Vienna",
                "Show me customers from Berlin",
                "How much did we spend on travel per month?",
                "Is \"Dinner\" a good enough description for my expense?")
                .openTo(PopoverPosition.TOP_START);
        var inputRow = new HorizontalLayout(examples, messageInput);
        inputRow.setWidthFull();
        inputRow.setAlignItems(Alignment.CENTER);
        inputRow.expand(messageInput);

        add(messageList, inputRow);
    }

    private void send(String text) {
        addMessage("You", text);
        var ui = UI.getCurrent();
        var previousMessages = List.copyOf(history);
        // The LLM call (including tool calls) runs off the UI thread; @Push brings the answer back.
        CompletableFuture.supplyAsync(() -> chatClient.prompt().messages(previousMessages).user(text).call().content())
                .whenComplete((answer, error) -> ui.access(() -> {
                    if (error != null) {
                        addMessage("Assistant", "AI request failed: " + error.getMessage());
                        return;
                    }
                    history.add(new UserMessage(text));
                    history.add(new AssistantMessage(answer));
                    addMessage("Assistant", answer);
                }));
    }

    private void addMessage(String user, String text) {
        messageList.addItem(new MessageListItem(text, Instant.now(), user));
    }

    /** The tool the LLM can call. Runs off the UI thread, so it navigates via {@link UI#access}. */
    public class NavigationTools {

        @Tool(description = "Navigates the user to one of the destinations.")
        public String navigateTo(@ToolParam(description = "The route of the destination") String route) {
            if (!DESTINATIONS.containsKey(route)) {
                return "Unknown route '" + route + "'. Use one of: " + String.join(", ", DESTINATIONS.keySet());
            }
            getUI().ifPresent(ui -> ui.access(() -> ui.navigate(route)));
            return "Navigated to " + route + ".";
        }
    }
}
