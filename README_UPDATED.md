# agentic-fintech-java25

## Problem Statement
Financial systems (FinTech) must make thousands of micro-decisions daily—fast, consistent, and explainable. Manual review and basic rule engines are slow to adapt, and integrating AI often causes latency spikes and scaling issues in Java-based stacks.

## Solution
A Java 25 EA microservice using Structured Concurrency + Virtual Threads to call a GenAI reasoning agent (CrewAI, via FastAPI) and vector search in parallel, returning a decision and justification that is fast, explainable, and reproducible.

## Architecture
- `src/` — Java Spring Boot app orchestrates requests, parallelizes AI and vector search calls, and exposes `/api/decision` endpoint.
- `crew-agent/` — Python FastAPI CrewAI agent provides explainable AI decisions at `/crew/decision`.
- `vector-db/` — (Optional) Vector DB for context enrichment (stubbed in dev).
- `docker/` — (Optional) Docker Compose configs for local services.
- `docs/` — Diagrams/screenshots.

## End-to-End Flow
1. Java API receives a decision request (transaction, amount, description).
2. Calls CrewAI agent and vector search in parallel using virtual threads.
3. Returns a fast, explainable decision and justification.

## How to Run Locally
1. Start the CrewAI agent:
   ```bash
   cd crew-agent
   python3 -m venv venv
   source venv/bin/activate
   pip install crewai fastapi uvicorn langchain pydantic
   uvicorn main:app --reload --port 8001
   ```
2. Start the Java Spring Boot app:
   ```bash
   cd src
   mvn spring-boot:run
   ```
3. Test the API:
   ```bash
   curl -X POST http://localhost:8080/api/decision \
     -H "Content-Type: application/json" \
     -d '{"transaction_id":"TX123","amount":420.00,"description":"POS purchase"}'
   ```

## Output Example
```json
{
  "decision": "approve",
  "justification": "Pattern matches historical approvals. Context: [vector search disabled in dev]",
  "latencyMs": 12
}
```

## Open Source & Extensible
All code is open-source and ready for extension—add business logic, vector DB integration, or production-grade AI as needed.
