# vaadin-jug-demo (Vienna Dec 2026)

Demo app for the talk **From Java to AI-Assisted Web UIs with Vaadin**: Vaadin Flow, Spring Boot
and Spring AI, everything written in Java.

## What's inside

- **Vaadin in a Nutshell**: What is Vaadin?, adding Vaadin to a project, Hello World, and a
  customer list built step by step (simple grid, lazy loading, formatting, filters, search).
- **AI-Driven UI**: how an app talks to an LLM, with slides and runnable examples:
  - *Structured Output*: the AI returns data (text, a Java type, JSON), your code updates the UI.
  - *Tool Calling*: the AI calls `@Tool` methods that change the UI itself.
  - *Better UX Examples*: navigation assistant, form filling from free text or a receipt,
    expense compliance check, AI grid and chart (views marked * use commercial Vaadin components).
  - *Draiv*: an experimental agent that operates the existing customer search form from a
    plain-language request.
- **Source code next to the view**: the code button on the right edge shows the source of the
  current view.

Behind the scenes: Spring AI calls OpenAI from the server, Spring Data JPA reads demo customers and
expenses from an in-memory H2 database.

## Run

Requires JDK 25 and an **OpenAI API key** (without it, the app starts but every AI call fails):

```bash
export OPENAI_API_KEY=sk-...
./mvnw
```

Then open http://localhost:8090.

Production build: `./mvnw -Pproduction clean package && java -jar target/*.jar`
