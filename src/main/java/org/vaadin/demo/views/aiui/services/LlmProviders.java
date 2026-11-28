package org.vaadin.demo.views.aiui.services;

import com.vaadin.flow.component.ai.provider.LlmProvider;
import com.vaadin.flow.component.ai.provider.SpringAiLlmProvider;
import org.springframework.ai.openai.responses.OpenAiResponsesChatModel;
import org.springframework.stereotype.Component;

/**
 * Creates {@link LlmProvider}s for Vaadin's {@code AiOrchestrator}.
 * <p>
 * A provider keeps its own conversation memory, so every orchestrator (i.e. every tab in every
 * browser window) needs a fresh instance — never share one as a singleton bean.
 * <p>
 * The OpenAI model is injected by its concrete type because draiv-ai brings Mistral and Anthropic
 * chat models onto the classpath as well. It is the Responses API model: with
 * {@code spring.ai.openai.chat.api=responses} Spring AI creates no {@code OpenAiChatModel}.
 */
@Component
public class LlmProviders {

    private final OpenAiResponsesChatModel chatModel;

    public LlmProviders(OpenAiResponsesChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public LlmProvider create() {
        return new SpringAiLlmProvider(chatModel);
    }
}
