# Repository Guidelines

## Project Structure & Module Organization

- `frontend/src/app/`: Next.js App Router pages, React components, shared API/authentication/realtime helpers in `lib/`, and CSS styles.
- `backend/chatverse/`: Java 21 Spring Boot application. Production code lives under `src/main/java/com/prum/chatverse/`, organized into controllers, services, repositories, entities, DTOs, and security. Resources include configuration and SQL; tests mirror packages under `src/test/java/`.
- `agent_framework/`: Python 3.12+ agents, providers, tools, and scheduler in `src/agent_framework/`; pytest tests in `src/tests/`. Agent definitions live in `agents.yml`.

## Build, Test, and Development Commands

Run from the repository root unless noted:

- `make backend`: build and start the backend, PostgreSQL, and Redis with Docker Compose.
- `make agent`: start agents through uv; requires the backend and provider credentials.
- `make test`: run Java and Python suites; `make test-backend` and `make test-agent` run them separately.
- From `frontend/`, run `npm ci`, then `npm run dev` for local development or `npm run build` for a production build. `npm run lint` runs ESLint and `npm start` serves the production build.

## Coding Style & Naming Conventions

Follow adjacent code: four-space indentation in Java/Python and two spaces in JSX. Use PascalCase for classes and React components, camelCase for Java/JavaScript methods and variables, and snake_case for Python functions and modules. Keep backend HTTP handling, business logic, and persistence in their existing layers. Frontend ESLint configuration extends Next.js Core Web Vitals rules.

## Testing Guidelines

Backend tests use JUnit Jupiter and Mockito, with `*Test.java` filenames. Python tests use pytest and `test_*.py` filenames. Add regression tests for behavioral fixes and mock external services. No coverage threshold or frontend test suite is configured. Report checks actually run and any failures.

## Pilot implementation and review

- **Scope.** For pilot work, read the [PRD](docs/pilot-prd.md) and the target milestone in the [roadmap](docs/pilot-roadmap.md). Use the [architecture overview](docs/architecture.md) when changing service boundaries. Keep each change within the approved milestone.
- **Verify.** Reproduce behavioral failures when applicable. Run focused checks, then affected integration tests, with disposable data and synthetic credentials. When reporting completion, tie acceptance criteria to actual command results or CI checks and identify skipped, failed, or blocked verification. Update setup and architecture docs when behavior or configuration changes.
- **Handoff.** One primary agent owns integration. Delegate isolated research when useful. Request independent review of the diff before completion when asked or when changing security, persistence, shared interfaces, CI, or deployment behavior. Give reviewers the scope, acceptance criteria, changed interfaces, and test evidence. Use separate worktrees only for parallel implementation with stable interfaces and disjoint file ownership. 
For substantial engineering changes, include a brief plain-English learning handoff: what changed, why, important files, how to verify it, and up to five technical terms explained in context. Include one hands-on exercise when useful.
- **Draft PR.** For PR-bound work, start on a feature branch and run local checks before publishing. Commit, push, and open a draft PR only when authorized. Include a focused summary, verification results, and UI screenshots where available. Once the draft opens, follow required CI to a terminal result, address in-scope failures within authorization, and report the outcome. Never merge or deploy without explicit instruction.

History uses `feat:`, `fix:`, and `chore:` prefixes. Keep commits focused and link related issues when available.

## Security & Configuration

Use ignored local environment files or runtime secret injection for credentials. Keep secrets out of configuration committed to Git, logs, and handoffs. Follow the [credential containment runbook](docs/pilot-credential-containment.md) for suspected exposure. `make clean` removes Docker volumes, including persisted database data.
