# PoC 2 — Multi-Agent Research Assistant (Java / Spring Boot)

A 3-agent system that takes a research topic and produces a comprehensive
report. Demonstrates **multi-agent architectures**, **supervisor patterns**,
and **agent handoffs** via a shared task queue.

## Architecture

```
                    ┌──────────────┐
                    │  Supervisor  │ ← Orchestrates the pipeline
                    └──────┬───────┘
                           │
              ┌────────────┼────────────┐
              ▼            ▼            ▼
        ┌──────────┐ ┌──────────┐ ┌──────────┐
        │ Planner  │ │Researcher│ │  Writer  │
        │          │ │          │ │          │
        │ Decompose│ │ Web Search│ │ Synthesize│
        │ topic → │ │ + RAG →  │ │ findings →│
        │ questions│ │ findings │ │ report   │
        └──────────┘ └──────────┘ └──────────┘
              │            │            │
              └────────────┼────────────┘
                           ▼
                   ┌──────────────┐
                   │  Task Queue  │ ← Shared communication bus
                   └──────────────┘
```

## Flow

1. **Planner** receives the topic → produces 3-5 research questions
2. **Researcher** tackles each question (web search + RAG) → stores findings
3. **Writer** reads all findings → produces polished final report
4. **Supervisor** orchestrates handoffs, no agent talks directly to another

## Quick Start

```bash
export ANTHROPIC_API_KEY=sk-ant-...
./mvnw spring-boot:run

curl -X POST http://localhost:8080/research \
  -H "Content-Type: application/json" \
  -d '{"topic": "The impact of AI agents on enterprise software development"}'
```

## Endpoints

| Method | Path                    | Description              |
|--------|-------------------------|--------------------------|
| POST   | `/research`             | Start a research session |
| GET    | `/sessions/{sessionId}` | Get session results      |
| GET    | `/health`               | Health check             |

## Project Structure

```
src/main/java/com/poc2/research/
├── ResearchAssistantApplication.java
├── agents/
│   ├── BaseAgent.java          # Agent interface
│   ├── AgentRegistry.java      # Auto-discovers agents
│   ├── PlannerAgent.java       # Decomposes topic → questions
│   ├── ResearcherAgent.java    # Web search + RAG → findings
│   └── WriterAgent.java        # Findings → polished report
├── config/
│   └── AnthropicClient.java    # Anthropic Messages API wrapper
├── controller/
│   └── ResearchController.java # REST endpoints
├── model/
│   ├── AgentTask.java          # Unit of work
│   ├── SessionState.java       # Shared state across agents
│   ├── TaskType.java / TaskStatus.java
│   ├── ResearchRequest.java / ResearchResponse.java
│   └── ...
├── queue/
│   └── TaskQueue.java          # In-memory shared task queue
└── service/
    └── SupervisorService.java  # Orchestrator / supervisor
```

## Adding a New Agent

1. Create a class implementing `BaseAgent`
2. Annotate with `@Component`
3. It auto-registers via `AgentRegistry`
4. Add tasks for it in `SupervisorService`

## Production Considerations

- Replace `TaskQueue` with Redis/RabbitMQ/SQS for async execution
- Replace simulated web search with Tavily/Serper API
- Replace simulated RAG with Pinecone/Weaviate/pgvector
- Add streaming support for long-running research sessions
- Add retry logic and circuit breakers on LLM calls
