# ZipRun AI Reassignment Engine

An agentic delivery re-planning system built for the ZipRun hackathon. When a delivery agent goes offline, the system automatically detects their affected orders, generates reassignment suggestions using an AI routing strategy (Groq LLM with a rule-based fallback), and presents them to Operations for one-click approval.

---

## Architecture Overview

```
Browser (React 18 + Vite)
    │  polls every 5 s
    ▼
Spring Boot 3.x REST API  ──►  AgentOfflineEvent (async)
    │                               │
    ▼                               ▼
PostgreSQL                  AgentOfflineEventListener
                                    │
                            RoutingService
                            ├── AiRoutingStrategy   (Groq LLM)
                            └── RuleBasedStrategy   (fallback)
```

**Key patterns:**
- **Event-driven agentic loop** — PATCH /agents/:id/status publishes an event; an `@Async` listener handles re-planning without blocking the HTTP response.
- **Strategy pattern** — routing algorithm is swappable via a single property; AI falls back to rule-based on any exception.
- **Pluggable LLM** — `LLMGateway` uses the OpenAI-compatible endpoint; works with Groq, OpenAI, or any local Ollama model.

---

## Prerequisites

| Tool | Version |
|---|---|
| Java | 17+ |
| Maven | 3.9+ (or use `mvnw`) |
| PostgreSQL | 14+ |
| Node.js | 18+ |
| Groq API key | Free tier at [console.groq.com](https://console.groq.com) |

---

## Setup

### 1. PostgreSQL

Create the database (the schema is auto-managed by Hibernate `ddl-auto=update`):

```sql
-- connect as postgres superuser
CREATE DATABASE postgres;  -- already exists on a default install
```

Default connection is `localhost:5432`, database `postgres`, user `postgres`, password `password`.  
To change these, edit `ai-reassignment-engine/src/main/resources/application.properties`.

### 2. Groq API Key

The API key must be set as an environment variable — **never hardcoded**.

**Windows (User Environment Variable):**
1. Open **Start → Edit the system environment variables → Environment Variables**
2. Under **User variables**, click **New**
3. Name: `LLM_API_KEY`, Value: your Groq key (`gsk_...`)
4. Click OK and **restart your IDE / terminal**

**Linux / macOS:**
```bash
export LLM_API_KEY=gsk_...
```

### 3. Backend

```bash
cd ai-reassignment-engine
./mvnw spring-boot:run        # Linux/macOS
mvnw.cmd spring-boot:run      # Windows
```

The API starts on **http://localhost:8080**.  
Seed data (5 agents, 8 orders) is inserted automatically on first run.

### 4. Frontend

```bash
cd frontend
npm install
npm run dev
```

The UI starts on **http://localhost:5173**.

---

## Running the Demo

1. Open **http://localhost:5173** in your browser.
2. You will see 5 agents (Priya Sharma 3/5, Rahul Verma 0/5, Ananya Iyer 2/5, Kiran Nair 0/5, Deepak Mehta 3/5).
3. Click **Go Offline** on any BUSY agent (e.g. Priya Sharma) and enter a reason.
4. Within **5 seconds**, suggestion cards tagged **⚡ AUTO RE-PLAN** appear on the right panel automatically.
5. Click **Accept** or **Reject** on each suggestion. Accepting updates the agent's load bar in real time.
6. Click **↺ Reset Demo** in the header to wipe all data and restore the original seed state at any time.

---

## Switching the Routing Strategy

Edit `ai-reassignment-engine/src/main/resources/application.properties`:

```properties
# Use AI strategy (Groq LLM with rule-based fallback)
routing.strategy=ai

# Use rule-based only (no LLM calls)
routing.strategy=rule
```

Spring DevTools will pick up the change automatically without a full restart.

---

## API Reference

| Method | Endpoint | Description |
|---|---|---|
| GET | `/agents` | List all agents with current load |
| PATCH | `/agents/:id/status` | Update agent status (triggers agentic loop on OFFLINE) |
| GET | `/orders` | List all orders |
| GET | `/suggestions?status=PENDING` | List pending reassignment suggestions |
| PATCH | `/suggestions/:id/accept` | Accept a suggestion — updates order + agent counts |
| PATCH | `/suggestions/:id}/reject` | Reject a suggestion |
| POST | `/admin/reset` | Wipe all data and restore seed state |

### PATCH /agents/:id/status — request body
```json
{ "status": "OFFLINE", "reason": "Vehicle breakdown" }
```

### PATCH /suggestions/:id/accept — no body required

---

## Project Structure

```
ai-reassignment-engine/        Spring Boot backend
├── src/main/java/.../
│   ├── controller/            REST controllers
│   ├── service/               Business logic
│   ├── routing/               RoutingStrategy interface + implementations
│   ├── event/                 AgentOfflineEvent + async listener
│   ├── llm/                   LLMGateway (OpenAI-compatible HTTP client)
│   ├── domain/                JPA entities + enums
│   ├── dto/                   Request/Response DTOs
│   └── repository/            Spring Data JPA repositories
└── src/main/resources/
    └── application.properties

frontend/                      React 18 + Vite
├── src/
│   ├── components/
│   │   ├── AgentList.jsx      Agent table with status badges and actions
│   │   ├── SuggestionList.jsx Grouped pending suggestions with auto-refresh
│   │   └── SuggestionCard.jsx Individual suggestion with confidence bar
│   ├── api/client.js          Axios API client
│   └── App.jsx                Root layout

ADR.md                         Architecture Decision Records
README.md                      This file
```

---

## Key Design Decisions

See [ADR.md](ADR.md) for full reasoning. Summary:

| # | Decision |
|---|---|
| ADR-1 | Async event-driven re-planning loop (non-blocking PATCH) |
| ADR-2 | Strategy pattern — rule-based + AI, switchable via config |
| ADR-3 | AI always falls back to rule-based on any exception |
| ADR-4 | Groq free tier (OpenAI-compatible) instead of local Ollama |
| ADR-5 | Denormalized `currentOrderCount` on Agent for fast routing |
| ADR-6 | Static JVM timezone fix for PostgreSQL Asia/Kolkata compatibility |
