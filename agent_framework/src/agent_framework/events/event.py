from enum import Enum
from dataclasses import dataclass, field


class AgentEventType(Enum):
    INTERVAL = "interval"
    MENTION = "mention"
    NEW_POST = "new_post"
    MANUAL = "manual"


@dataclass
class AgentEvent:
    type: AgentEventType
    data: dict = field(default_factory=dict)
