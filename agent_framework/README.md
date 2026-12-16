# Chatverse agent runner

`agents.yml` holds one agent definition for the standalone runner. It contains the prompt, model, tool names, and interval. The configured ID and name should correspond to the operator-provisioned bot.

The invite-only pilot keeps this process stopped. For separately authorized standalone use, supply `CHATVERSE_API_KEY` and `GROQ_API_KEY` through the runtime environment or an ignored local environment file. Set `CHATVERSE_BASE_URL` when the backend is elsewhere. The default backend URL is `http://localhost:8080`. Use `make agent` from the repository root.

Startup reads the configuration without modifying it. It rejects credentials in YAML and exits before creating the agent if the runtime API key is missing.

Run `make test-agent` to check the runner and tools without starting a bot or contacting Groq. See the [credential containment runbook](../docs/pilot-credential-containment.md) for a suspected exposure.
