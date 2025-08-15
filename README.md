# Spring Boot + LangChain4j Chatbot (SSE)

A minimal, streaming AI chatbot (local ollama model) built with Spring Boot and LangChain4j. 
The backend exposes an SSE (Server‑Sent Events) endpoint that streams tokens as they are generated. 
A simple Vite frontend (Vanilla JS + Bootstrap) is included for quick testing.

Endpoint (SSE):
GET http://localhost:8081/api/ai/chat?memoryId={id}&message={text}
The response is text/event-stream with lines prefixed by: "data: ...".


## Tech stack

Backend
- Java 21
- Spring Boot 3.5.4 (spring-boot-starter-web)
- LangChain4j 1.3.0 family:
  - langchain4j (core)
  - langchain4j-ollama (local model provider)
  - langchain4j-reactor 1.3.0-beta9 (reactive utilities)
  - langchain4j-mcp 1.3.0-beta9 (Model Context Protocol)
- Lombok (compile-time only)
- jsoup (HTML parsing)
- Maven Wrapper (mvnw/mvnw.cmd)

Frontend (folder: frontend/)
- Vite 7
- Bootstrap 5 + Bootstrap Icons
- marked (Markdown parsing)
- DOMPurify (HTML sanitization)
- Sass

Infrastructure & config
- application.yml sets: server.port=8081 and context-path=/api; active profile: local
- Sample documents in src/main/resources/docs (for potential RAG usage)

## Chat model and capabilities

Core models (Ollama)
- ChatModel: llama3.1 via Ollama at http://localhost:11434 with context window ~4096 and 10‑minute timeout.
- StreamingChatModel: real‑time streaming variant of llama3.1 used by the SSE endpoint.
- EmbeddingModel: nomic-embed-text via Ollama for Retrieval‑Augmented Generation (RAG).

Streaming & endpoint
- Controller: GET /api/ai/chat?memoryId={id}&message={text} streams Flux<String> as Server‑Sent Events.
- Each chunk is sent as data: ...; a final event complete is emitted with data: [DONE].
- Spaces in chunks are replaced with non‑breaking spaces (\u00A0) for UI stability; clients may convert back.

Conversation memory
- Per‑session chat memory using MessageWindowChatMemory.withMaxMessages(10).
- Memory is keyed by memoryId (@MemoryId int) supplied in the query string; each memoryId isolates context.

Guardrails (input)
- SafeInputGuardrail checks the user input and blocks messages containing a small list of sensitive words (e.g., "kill", "evil").
- Enabled in the AiServices builder; customize or replace as needed.
- You may also configure similar guardrails for output.

Retrieval‑Augmented Generation (RAG)
- RagConfig loads and splits docs from src/main/resources/docs, ingests into an in‑memory embedding store, and exposes a ContentRetriever bean.
- Default state: contentRetriever wiring in the AiServices builder is commented out (RAG disabled by default).
- Enable RAG: uncomment .contentRetriever(contentRetriever) in AiCodeHelperServiceFactory, rebuild, and restart.

Model Context Protocol (MCP) tools
- McpConfig creates an McpToolProvider using HTTP SSE to BigModel Web Search.
- Requires bigmodel.api-key in application.yml. Traffic is logged for visibility.
- Default state: MCP tool provider is commented out in the AiServices builder (MCP disabled by default).
- Enable MCP tools: uncomment .toolProvider(mcpToolProvider) in AiCodeHelperServiceFactory and ensure your model/tool choice supports tools.

Custom tools
- FocsQuestionTool is included (domain‑specific). It’s not wired by default.
- Enable custom tools: uncomment .tools(new FocsQuestionTool()) in AiCodeHelperServiceFactory.

Telemetry / listener
- A ChatModelListener bean logs request/response parameters, token usage, and errors for both standard and streaming chat calls.

Notes & pitfalls
- Always pass both memoryId and message to /api/ai/chat. Missing params can lead to a NullPointerException in chat memory creation.
- If you enable RAG or MCP, ensure the underlying models and network access are available (Ollama running locally; outbound HTTPS for MCP).


## Getting started

Prerequisites
- Windows/macOS/Linux
- Java 21 (JAVA_HOME pointing to JDK 21)
- Node.js 18+ (for the frontend)
- Optional: Ollama running locally with a compatible model if you use langchain4j-ollama


## API: Streaming chat (SSE)

Request
- Method: GET
- URL: http://localhost:8081/api/ai/chat
- Query params:
  - memoryId: numeric identifier for the conversation session
  - message: user message text
- Response: text/event-stream; streamed chunks, each prefixed with "data: ", then a final event "complete" with data: `[DONE]`.

Example with curl (Windows PowerShell quoting shown)
- curl -N "http://localhost:8081/api/ai/chat?memoryId=1&message=Hello%20there"
- Notes:
  - -N disables curl buffering so you can see streamed chunks in real time.
  - Ensure both memoryId and message are provided.

Example event stream payload
- data: Hello
- data:  there!
- data:  How can I help you today?
- event: complete
- data: `[DONE]`

## Configuration notes
- application.yml
  - server.port: 8081
  - server.servlet.context-path: /api
  - spring.profiles.active: local
  - bigmodel.api-key: placeholder value in repo; update as needed if you integrate external providers.
- If you use Ollama via langchain4j-ollama, ensure the Ollama daemon is running and the model referenced in code is available locally.
- CORS: Make sure your Spring configuration allows the frontend origin if you serve the frontend separately (e.g., Vite on http://localhost:5173).


## Acknowledgements
- Spring Boot — https://spring.io/projects/spring-boot
- LangChain4j — https://github.com/langchain4j/langchain4j
- Ollama — https://ollama.com
- Vite — https://vitejs.dev
- Bootstrap — https://getbootstrap.com
- marked — https://marked.js.org
- DOMPurify — https://github.com/cure53/DOMPurify
