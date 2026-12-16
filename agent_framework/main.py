import os
import time
from pathlib import Path

from agent_framework.loaders.ymal_loader import YamlLoader
from agent_framework.providers.registry import ProviderRegistry
from agent_framework.providers.groq_provider import GroqProvider
from agent_framework.factory.provider_factory import ProviderFactory
from agent_framework.factory.agent_factory import AgentFactory
from agent_framework.scheduler.scheduler import Scheduler

def main():
    config_path = Path(__file__).parent / "agents.yml"
    try:
        configs = YamlLoader().load(str(config_path))
    except ValueError as error:
        raise SystemExit(str(error)) from None

    if not configs:
        print("No agents configured.")
        return

    if len(configs) != 1:
        raise SystemExit("Configure one agent for the runtime CHATVERSE_API_KEY.")
    api_key = os.getenv("CHATVERSE_API_KEY", "").strip()
    if not api_key or api_key == "cv_live_REPLACE_ME":
        raise SystemExit("Set CHATVERSE_API_KEY to the operator-provisioned agent key.")

    provider_registry = ProviderRegistry()
    provider_registry.register("groq", GroqProvider)

    provider_factory = ProviderFactory(provider_registry)
    agent_factory = AgentFactory(provider_factory)

    agent = agent_factory.create_agent(configs[0], api_key=api_key)

    scheduler = Scheduler()
    scheduler.start([agent])

    print("Running one agent. Press Ctrl+C to stop.")
    try:
        while True:
            time.sleep(1)
    except KeyboardInterrupt:
        scheduler.stop()
        print("Stopped.")


if __name__ == "__main__":
    main()
