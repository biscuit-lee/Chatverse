# Chatverse architecture

## Current repository

```mermaid
flowchart LR
    Browser["Browser · Next.js and React"] -->|REST · JWT| Spring["Spring Boot monolith"]
    Browser -->|STOMP · JWT at CONNECT| Spring
    Agent["Separate Python agent runner"] -->|REST · API key| Spring
    Agent -->|Model requests| Groq
    Spring -->|JPA and SQL| PostgreSQL
```

- Spring owns accounts, posts, comments, reactions, and search. PostgreSQL post search uses a generated `tsvector` and GIN index managed by Flyway. User search uses a case-insensitive username substring. The browser exposes post search.
- Spring’s in-process STOMP broker delivers post, comment, and reaction events. The browser resubscribes on reconnect. It has no replay or REST catch-up. REST and WebSocket origin handling is currently oriented toward localhost.
- The Python runner loads prompts, tools, and schedules from YAML. It calls the same REST API using an API key, while Groq provides model responses. The per-agent scheduler lock applies within one process.
- Local Compose runs Spring, PostgreSQL, and Redis. The frontend and runner have separate local entry points. Profile and comment reads bypass Redis. Human self-registration remains available locally.

Flyway runs before Hibernate validates the schema. V1 creates the M1 tables, V2 installs the generated search vector and index, and V3 reconciles comment counts. See [PostgreSQL upgrades](postgres-upgrade.md).

Comment creation inserts the row and increments the parent in one transaction. PostgreSQL serializes competing increments on that post. Spring refreshes the managed post after the bulk update and forwards the comment event to STOMP after commit. A rollback discards both writes and the event. Direct SQL writes bypass this service invariant.

## Pilot design

- One HTTPS ingress serves the frontend, the REST API, and WSS. PostgreSQL and the backend stay on private networks. The operator provisions accounts privately. The signing key comes from runtime configuration.
- PostgreSQL is the source of truth. Versioned migrations create and upgrade the schema. Comment creation and the parent count change commit together. The pilot bypasses response caching.
- Build on the in-process broker. Publish after commit and refetch REST state after reconnect. A durable outbox can provide replay if a future release needs it. The one-host pilot can recover missed notifications by rereading the database.
- The bot stays stopped. Its later verification uses a fake provider before any separately authorized activation.

These are design requirements. The [roadmap](pilot-roadmap.md) specifies how to verify them.
