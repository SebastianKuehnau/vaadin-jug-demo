package org.vaadin.demo.views.aiui.draiv.customeraifilter.services;

import com.vaadin.draiv.ai.mcp.CapabilityMcpTools;
import com.vaadin.draiv.ai.presenter.PresenterToolCatalog;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The only draiv-ai wiring the app has to provide: the tool catalogue the presenter uses to
 * drive the UI (inspect / list_capabilities / apply / apply_many / navigate).
 * <p>
 * Everything else (UI registry, demo identity, {@code UiAssistant}) comes from draiv's Spring Boot
 * auto-configuration. The draiv components themselves ({@code AiGoalBar}) are only used in
 * {@code CustomerAiFilterView} and scoped to its search form.
 * <p>
 * The {@code ToolCallbackProvider} is built inline on purpose: as a bean it would be published to
 * external agents by Spring AI's MCP server auto-configuration.
 */
@Configuration
public class DraivConfiguration {

    @Bean(name = "chatToolCatalog")
    PresenterToolCatalog chatToolCatalog(CapabilityMcpTools capabilityTools) {
        return new PresenterToolCatalog(MethodToolCallbackProvider.builder()
                .toolObjects(capabilityTools)
                .build());
    }
}
