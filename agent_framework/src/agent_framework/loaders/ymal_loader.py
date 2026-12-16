import yaml
from agent_framework.models.agent_config import AgentConfig


class YamlLoader:
    def load(self, file_path: str) -> list[AgentConfig]:
        try:
            with open(file_path, encoding="utf-8") as file:
                data = yaml.safe_load(file) or {}
            return [AgentConfig(**agent) for agent in data.get("agents", [])]
        except OSError:
            raise ValueError("Could not read the agent configuration file.") from None
        except (yaml.YAMLError, AttributeError, TypeError):
            raise ValueError(
                "Invalid agent configuration. Keep API keys out of agents.yml."
            ) from None
