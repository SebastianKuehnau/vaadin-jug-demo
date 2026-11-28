package org.vaadin.demo.views.aiui.tabs;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.ai.orchestrator.AiOrchestrator;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.messages.MessageListItem;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.vaadin.demo.views.aiui.services.LlmProviders;

import java.time.Instant;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Use case 1: a chat that explains which tab fits the user's request and navigates there.
 * The LLM gets two tools: one listing the tabs, one opening a tab.
 */
public class AssistantTab extends VerticalLayout {

    private static final String SYSTEM_PROMPT = """
            You are the assistant of the "AI-Driven UI" demo application. The application has \
            several tabs, each for one task. Help the user find the right tab for what they \
            want to do: call listTabs to learn what the tabs do, recommend the best fitting tab \
            and briefly explain why and what they can do there.
            Ask before you switch the tab — unless the user explicitly asks you to open it, \
            or confirms. Then call openTab.
            Answer in the user's language, short and friendly. Use markdown sparingly.
            """;

    private final MessageList messageList = new MessageList();
    private final AiOrchestrator orchestrator;
    private UI ui;

    public AssistantTab(LlmProviders llmProviders, Consumer<AiTab> navigator) {
        setSizeFull();
        addClassName("assistant-tab");

        messageList.setMarkdown(true);
        messageList.setSizeFull();
        messageList.addItem(new MessageListItem(
                "Hi! Tell me what you want to do — e.g. *\"I have a taxi receipt to submit\"* — "
                        + "and I'll show you the right place.", Instant.now(), "Assistant"));

        MessageInput messageInput = new MessageInput();
        messageInput.setWidthFull();

        orchestrator = AiOrchestrator.builder(llmProviders.create(), SYSTEM_PROMPT)
                .withMessageList(messageList)
                .withInput(messageInput)
                .withTools(new NavigationTools(tab -> ui.access(() -> navigator.accept(tab))))
                .withUserName("You")
                .withAssistantName("Assistant")
                .build();

        add(new PromptSuggestions(orchestrator::prompt,
                        "I need to submit my hotel bill from Vienna",
                        "Which of our customers in Germany have a bad credit rating?",
                        "How much did we spend on travel per month?",
                        "Is \"Dinner\" a good enough description for my expense?"),
                messageList, messageInput);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        // Tools run on the LLM client's threads; remember the UI to get back into it.
        ui = attachEvent.getUI();
    }

    /** Spring AI tools the LLM can call. Executed off the UI thread. */
    public static class NavigationTools {

        private final Consumer<AiTab> navigator;

        NavigationTools(Consumer<AiTab> navigator) {
            this.navigator = navigator;
        }

        @Tool(description = "Lists the tabs of the application with their id and what they are for.")
        public String listTabs() {
            return Arrays.stream(AiTab.values())
                    .map(tab -> "- id: " + tab.id() + ", title: " + tab.title() + " — " + tab.description())
                    .collect(Collectors.joining("\n"));
        }

        @Tool(description = "Opens (switches to) the tab with the given id.")
        public String openTab(@ToolParam(description = "The tab id as returned by listTabs") String tabId) {
            return AiTab.fromId(tabId)
                    .map(tab -> {
                        navigator.accept(tab);
                        return "Opened the tab \"" + tab.title() + "\".";
                    })
                    .orElse("Unknown tab id '" + tabId + "'. Call listTabs for valid ids.");
        }
    }
}
