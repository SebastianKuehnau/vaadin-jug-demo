# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Purpose

Conference/JUG live-demo app (Vaadin Flow + Spring Boot + Spring AI). Each event gets its own branch named `YYYY-MM-<EVENT>` (e.g. `2026-03-JUGCH`, `2026-12-JUGVIE`) and is merged to `main` afterwards. Branches are often reset to a minimal starting point so the demo can be built live, so the README's "What's Inside" list may describe views that no longer exist — trust the code, not the README.

The current demo themes are a **customer list with AI-driven natural-language filtering** (see the header comment in `src/main/resources/data.sql`) and the **draiv** menu group (`views/draiv`; `DraivView`, route `/ai-ui/draiv`, shown as the last sub-group of "AI-Driven UI", only forwards to the first sub-view): **Customer List with AI Filter** (`views/draiv/customeraifilter`, route `/ai-ui/draiv/customer-ai-filter`: a draiv `AiGoalBar` fills in the customer search form), `LetsTalkView` (`/ai-ui/draiv/lets-talk`: screenshot of and links to the separate web-speech-demo app, github.com/mstahv/web-speech-demo, run locally on port 8087) and the static `MoreExamplesView` (`/ai-ui/draiv/more-examples`: a slide pointing to Marc Englund's Vaadin Create 2026 talk on draiv), and the **AI-Driven UI** menu group (`views/aiui`): one view per use case under `/ai-ui/<name>`, shown as sub-items of the "AI-Driven UI" menu entry (`AiUiView`, route `/ai-ui`, only forwards to the first one) — first the static **Call AI Principles** explainer (`aiui/callaiprinciples`: a slide from the talk rebuilt in CSS — tool calling vs. structured output), then **Hello AI-Driven UI** (`aiui/helloaidrivenui`: minimal principle demo — `ask()` holds variants, all but one commented out: answer as text (`content()`), as number (`entity(Integer.class)`), async, or streamed token by token into a `TextArea` (`stream().content()`)), then the **Examples** sub-group (`ExamplesView`, route `/ai-ui/examples`, only forwards to the first one; its views live under `/ai-ui/examples/<name>`): assistant chat that navigates to the other views (`NavAssistantView`: plain Vaadin `MessageList` + Spring AI `ChatClient` with a `navigateTo` tool), free text → form with plain Vaadin + Spring AI structured output (`FormFillerView`, no commercial components), receipt → form (`AiFormFillerView`, source tracking/confidence), description compliance check (`views/aiui/compliance`: `ComplianceView`, `PolicyCard`, and the AI logic in its `services` subpackage), `AiGridView` and `AiChartView` over expenses. The static **Thank you** view (`views/thankyou`, route `/thank-you`, last top-level menu entry) is the talk's closing slide with contact, repository link and a QR code (`images/thank-you-qr.svg`, points to the `2026-12-JUGVIE` branch).

Feature packages: each view package holds its view, its UI helpers, and a `services` subpackage with the non-UI classes only that view uses (e.g. `views/aiui/services`, `views/draiv/customeraifilter/services`). Only shared domain classes live in `data`/`repository`.

## Commands

- Run (dev mode, default Maven goal): `./mvnw` or `./mvnw spring-boot:run` → http://localhost:8080
- Production build: `./mvnw -Pproduction clean package && java -jar target/*.jar`
- Integration tests (TestBench, starts the app via the `it` profile): `./mvnw -Pit verify`
- Single IT: `./mvnw -Pit verify -Dit.test=HelloWorldViewIT` (add `#methodName` for one method)
- Reset frontend build when it breaks: `./mvnw vaadin:dance`

There are no unit tests; all tests are `*IT` browser tests extending `AbstractIT`, which opens `http://$HOSTNAME:8080/<getViewName()>` and requires a local Chrome.

`OPENAI_API_KEY` must be set for the AI features (the app starts without it via a placeholder, but every AI call then fails with 401). Commented properties there show how to point at a local Ollama instead.

## Stack

Java 25, Spring Boot 4.2, Vaadin 25.4 (beta; Flow, **Aura** theme — use `--aura-*` CSS properties, not Lumo), Spring AI 2.1 (OpenAI starter), Spring Data JPA, H2 in-memory DB. Package root `org.vaadin.demo` (also set as `vaadin.allowed-packages`).

## Architecture

- AI-Driven UI (`views/aiui`): uses Vaadin's `AiOrchestrator` (preview, enabled in `vaadin-featureflags.properties`) with `FormAiController`/`GridAiController`/`ChartAiController` (commercial). Each orchestrator needs its own `LlmProvider` (it holds conversation memory) — get one from `LlmProviders.create()`. Grid/Chart query SQL through `ExpenseDatabaseProvider` (a `QueryExecutor`; the grid pages/counts via its default methods, which wrap the query in a sub-select), which only allows read-only queries on `EXPENSE`. draiv (`com.vaadin:draiv-ai`, snapshot from the vaadin-prereleases repo) is configured app-wide by auto-config + `DraivConfiguration`, but its components (`AiGoalBar`) are only used in `CustomerAiFilterView`. Inject the chat model as `OpenAiResponsesChatModel` (OpenAI Responses API; `spring.ai.openai.chat.api=responses`, which draiv-ai also sets as default, so Spring AI creates no `OpenAiChatModel`; its options live under `spring.ai.openai.responses.*`): draiv also brings Mistral/Anthropic models onto the classpath.

- `Application` is both the Spring Boot entry point and the Vaadin `AppShellConfigurator`: it applies the Aura stylesheet + `styles.css` and enables `@Push` (needed for streamed AI responses / server-initiated UI updates).
- DB seeding: Hibernate creates the schema from entities; `data.sql` is run afterwards (`spring.jpa.defer-datasource-initialization=true`). A custom `ApplicationDataSourceScriptDatabaseInitializer` bean in `Application` only runs it when `CustomerRepository.count() == 0`. `data.sql` uses explicit uppercase column names, so renaming entity fields requires updating the SQL.
- Domain: `Customer` entity with an `@Embedded Address` (address columns live flat in the `CUSTOMER` table). `CreditRating` has no column — it is derived from `creditScore` via `CreditRating.fromScore`, and exposes `minScoreInclusive/maxScoreInclusive` so filters on rating translate to score ranges.
- `CustomerRepository` extends `JpaSpecificationExecutor` — dynamic filtering (e.g. from AI-parsed queries) is meant to be built as JPA `Specification`s.
- UI: `MainLayout` (`@Layout`) builds the side nav automatically from `MenuConfiguration.getMenuEntriesTree()`, so a view appears in the menu only if it has `@Menu` (and its header title comes from `@PageTitle`). Views are nested under their logical route parent, derived from the URL (`/ai-ui/form-filler` under `/ai-ui`); use `@Menu(parent = ...)`/`@RouteParent` only to deviate from that. Views use constructor injection of Spring beans.
- Static CSS lives in `src/main/resources/META-INF/resources/` (some `views/*.css` are leftovers from removed views). `src/main/frontend/generated/` is generated by the Vaadin plugin — never edit it.
