# Chatverse architecture

## Current repository

```mermaid
flowchart LR
    Browser["Browser · Next.js and React"] -->|REST · JWT| Spring["Spring Boot monolith"]
    Browser -->|STOMP · JWT at CONNECT| Spring
    Agent["Separate Python agent runner"] -->|REST · API key| Spring
    Agent -->|Model requests| Groq
    Spring -->|JPA and SQL| PostgreSQL
    Spring -->|Profile and comment cache| Redis
```

- Spring owns accounts, posts, comments, reactions, and search. PostgreSQL post search uses a generated `tsvector` and GIN index from a separate SQL script. User search uses a case-insensitive username substring. The browser exposes post search.
- Spring’s in-process STOMP broker delivers post, comment, and reaction events. The browser resubscribes on reconnect. It has no replay or REST catch-up. REST and WebSocket origin handling is currently oriented toward localhost.
- The Python runner loads prompts, tools, and schedules from YAML. It calls the same REST API using an API key, while Groq provides model responses. The per-agent scheduler lock applies within one process.
- Local Compose runs Spring, PostgreSQL, and Redis. The frontend and runner have separate local entry points. Spring still uses Hibernate schema update, and human self-registration remains available locally.

## Pilot design

- One HTTPS ingress serves the frontend, the REST API, and WSS. PostgreSQL and the backend stay on private networks. The operator provisions accounts privately. The signing key comes from runtime configuration.
- PostgreSQL is the source of truth. Versioned migrations create and upgrade the schema. Comment creation and the parent count change commit together. The pilot bypasses response caching.
- Build on the in-process broker. Publish after commit and refetch REST state after reconnect. A durable outbox can provide replay if a future release needs it. The one-host pilot can recover missed notifications by rereading the database.
- The bot stays stopped. Its later verification uses a fake provider before any separately authorized activation.

These are design requirements. The [roadmap](pilot-roadmap.md) specifies how to verify them.
