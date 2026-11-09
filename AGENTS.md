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
- From `frontend/`, run `npm install`, then `npm run dev` for local development or `npm run build` for a production build; `npm start` serves that build.

## Coding Style & Naming Conventions

Follow adjacent code: four-space indentation in Java/Python and two spaces in JSX. Use PascalCase for classes and React components, camelCase for Java/JavaScript methods and variables, and snake_case for Python functions and modules. Keep backend HTTP handling, business logic, and persistence in their existing layers. Frontend ESLint configuration extends Next.js Core Web Vitals rules.

## Testing Guidelines

Backend tests use JUnit Jupiter and Mockito, with `*Test.java` filenames. Python tests use pytest and `test_*.py` filenames. Add regression tests for behavioral fixes and mock external services. No coverage threshold or frontend test suite is configured. Report checks actually run and any failures.

## Commit & Pull Request Guidelines

History uses `feat:`, `fix:`, and `chore:` prefixes. Keep commits focused. PRs should describe resulting behavior, include validation results, link related issues, and provide screenshots for UI changes. These PR practices are recommendations.

## Security & Configuration

Configure database values and `GROQ_API_KEY` through the root `.env`. Keep credentials, including agent API keys, out of commits. `make clean` removes Docker volumes, including persisted database data; use only when intentional.
