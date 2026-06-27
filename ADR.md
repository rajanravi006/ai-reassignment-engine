# Architecture Decision Records — ZipRun AI Reassignment Engine

---

## ADR-1: Event-Driven Agentic Re-Planning Loop

**Status:** Accepted

**Context:**  
When an agent goes OFFLINE, the system must automatically detect all affected orders and generate reassignment suggestions without blocking the HTTP response. Doing this synchronously inside the PATCH /agents/:id/status handler would add LLM latency (up to 30 s) to every status update.

**Decision:**  
Use Spring's `ApplicationEventPublisher` + `@Async @EventListener` pattern. `AgentService` publishes an `AgentOfflineEvent` immediately after persisting the status change. `AgentOfflineEventListener` picks it up on a separate thread pool, queries all `ASSIGNED` orders for that agent, and calls `SuggestionService.generateAndSave` per order.

**Consequences:**
- HTTP response returns in < 200 ms regardless of LLM latency.
- The async thread pool (core 5, max 10) is configurable via `spring.task.execution.pool.*`.
- The UI polls `GET /suggestions?status=PENDING` every 5 seconds, so ops sees results within 5–35 seconds of the agent going offline.
- If the event listener throws, Spring logs the exception but does not crash the application — a deliberate trade-off for resilience in a demo context.

---

## ADR-2: Strategy Pattern for Routing (Rule-Based + AI)

**Status:** Accepted

**Context:**  
We need a pluggable routing mechanism: a deterministic rule-based strategy for reliability and an AI strategy for richer reasoning. Switching between them must not require code changes.

**Decision:**  
Define a `RoutingStrategy` interface with a single method `recommend(order, eligibleAgents, triggerReason) → RoutingRecommendation`. Implement:
- `RuleBasedRoutingStrategy` (`@Component("rule")`) — sorts eligible agents by `currentOrderCount` ascending; always picks the agent with the most remaining capacity.
- `AiRoutingStrategy` (`@Component("ai")`) — builds a structured prompt for the configured LLM (Groq `llama-3.1-8b-instant`), parses the JSON response, and validates the returned `agentId` against the eligible list.

`RoutingService` injects a `Map<String, RoutingStrategy>` (auto-populated by Spring) and selects the active strategy using `routing.strategy` in `application.properties`.

**Consequences:**
- Adding a new strategy requires only a new `@Component("name")` bean — zero changes elsewhere.
- Switching strategies is a single property change (no redeploy needed with DevTools).

---

## ADR-3: AI Fallback to Rule-Based on Any Exception

**Status:** Accepted

**Context:**  
The Groq free tier has rate limits, and LLM responses can be malformed or contain a `agentId` not in the eligible list. A hard failure would leave orders without any suggestion.

**Decision:**  
`AiRoutingStrategy` wraps the entire LLM call + parse + validate cycle in a `try/catch`. On any exception (network timeout, JSON parse error, invalid agent ID, rate-limit HTTP 429), it logs a warning and delegates to `RuleBasedRoutingStrategy.recommend(...)`.

**Consequences:**
- The system always produces a suggestion, even when the LLM is unavailable.
- Confidence is `1.0` for rule-based suggestions vs. a decimal (e.g. `0.85`) for AI, letting ops distinguish the source.
- There is no silent failure — every fallback is logged at WARN level.

---

## ADR-4: LLM Provider — Groq (OpenAI-Compatible Endpoint)

**Status:** Accepted

**Context:**  
Local LLM inference via Ollama + phi3.5 was initially planned but failed due to an out-of-memory error (`failed to allocate buffer of size 654 MB`) on the development machine. Ollama failure is structural (insufficient RAM), not transient.

**Decision:**  
Use Groq's free-tier API (`https://api.groq.com/openai/v1/chat/completions`) with model `llama-3.1-8b-instant`. The Groq endpoint is OpenAI-compatible, so `LLMGateway` uses a generic HTTP client with no Groq-specific SDK dependency.

**Consequences:**
- LLM inference is now cloud-dependent; local-only operation requires switching `routing.strategy=rule`.
- The API key is stored as a Windows User Environment Variable (`LLM_API_KEY`) and referenced via `${LLM_API_KEY}` in `application.properties` — never committed to git.
- Switching to any other OpenAI-compatible provider (OpenAI, Azure, Ollama when available) requires only changing `llm.base-url` and `llm.model`.

---

## ADR-5: Denormalized `currentOrderCount` on Agent

**Status:** Accepted

**Context:**  
Routing needs to know each agent's current load to filter eligible agents and rank them. Counting `ORDER BY agent WHERE status = ASSIGNED` on every routing call is a valid alternative.

**Decision:**  
Keep a `currentOrderCount` integer directly on the `Agent` entity. Increment it when a suggestion is accepted (`acceptSuggestion`), decrement it for the previously assigned agent. The field is initialized correctly by the data seeder to match the number of assigned orders.

**Consequences:**
- Routing queries are a single `findByStatusNot(OFFLINE)` call — no joins or subqueries.
- The count can drift if suggestions are rejected or orders are cancelled outside the happy path. Acceptable for a hackathon scope; a production system would recompute from the orders table.

---

## ADR-6: PostgreSQL Timezone Fix (Asia/Kolkata)

**Status:** Accepted

**Context:**  
The JVM default timezone on this Windows machine is `Asia/Calcutta` (the legacy Java name for IST). PostgreSQL's JDBC driver sends the JVM timezone during connection handshake, and PostgreSQL rejects `Asia/Calcutta` with an error.

**Decision:**  
Force the JVM timezone to `Asia/Kolkata` (the IANA/PostgreSQL-accepted name) via two independent mechanisms:
1. A `static {}` block in `AiReassignmentEngineApplication` fires before any Spring bean initialisation during `main()`.
2. `-Duser.timezone=Asia/Kolkata` in the Maven Surefire `<argLine>` covers `@SpringBootTest`, which does not call `main()`.

`spring.jpa.properties.hibernate.jdbc.time_zone=UTC` is also set to ensure all `TIMESTAMP` values are stored in UTC.

**Consequences:**
- Application starts cleanly on the local machine without any OS-level timezone change.
- The static block must remain at the top of the main class; any refactor that moves it below JDBC initialisation will reintroduce the bug.
