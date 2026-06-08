# FSE 2025 RAG Demo

Spring Boot and Spring AI demo for showing students the difference between semantic retrieval and Retrieval-Augmented Generation (RAG). The application indexes FSE 2025 paper summaries in ChromaDB using local Ollama embeddings, then retrieves similar papers or asks OpenAI to answer using only the retrieved context.

## Stack

- Java 21+ source level (runs on newer JDKs such as Java 25)
- Spring Boot 3.5.x
- Spring AI 1.0.x
- ChromaDB in Docker on port `8000`
- Ollama embeddings with `embeddinggemma`
- OpenAI chat model, default `gpt-5-mini`

## Data

Put the paper JSON files in `data/papers`. The loader accepts both:

- one JSON object per file, and
- JSON arrays containing many papers.

Only the `problem` field is embedded. The document metadata includes `title`, `url`, `domain`, `keywords`, `solution`, `evaluation`, `presentation`, and `session`.

## Run locally

```bash
docker compose up -d
ollama pull embeddinggemma
export OPENAI_API_KEY=your-api-key
mvn spring-boot:run
```

The API starts on `http://localhost:8082`.

## Endpoints

### Index papers

```http
POST /index
```

### Semantic search

```http
POST /search
Content-Type: application/json

{
  "query": "paper that tackles code search behaviors",
  "topK": 5
}
```

### RAG with OpenAI

```http
POST /rag/openai
Content-Type: application/json

{
  "query": "What solutions do FSE 2025 papers propose for improving code search?",
  "topK": 5
}
```

### Diagnostics

```http
GET /papers/count
GET /vector-store/status
GET /models
```

## IntelliJ HTTP client

Example requests are available in [`requests.http`](requests.http).
