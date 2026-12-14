# CostWise HR – prototype

Cost-aware RAG assistant for employee reimbursements (CODERED'26, team InnovX).

## Tech stack
| Layer | Choice |
|---|---|
| Backend | Java 17, Spring Boot 3.3 (Web, Data JPA, Validation), Lombok, Maven |
| Database | MySQL 8 (chunks + vectors, chat history, semantic cache, cost metrics) |
| Embeddings | Local hashed bag-of-words (swappable for a real embedding API) |
| Vector search | Cosine top-k over MySQL-stored vectors cached in memory |
| LLM | `mock` (offline, default) or any OpenAI-compatible API (`costwise.llm.provider=openai`) |
| UI | Static HTML/JS chat served by Spring Boot |

## Run
1. Start MySQL 8 (user `root`; set `DB_PASSWORD` if not `root`). The DB `costwise_hr` is created automatically.
2. `mvn spring-boot:run`
3. Open http://localhost:8080, ask questions, then click **Run benchmark**.

## API
- `POST /api/chat` `{ "conversationId": null, "message": "What is the hotel limit?", "mode": "optimized" }`
- `GET  /api/chat/{id}/history`
- `GET  /api/metrics/summary`
- `POST /api/benchmark?rounds=3`
- `DELETE /api/metrics`

## Use a real LLM
Set `costwise.llm.provider=openai`, `LLM_API_KEY=...` and the two model names in `application.properties`.

## Edit the policy
Change `src/main/resources/policy/reimbursement_policy.txt`, restart. The policy hash changes, chunks are
re-embedded and the semantic cache is invalidated automatically.
