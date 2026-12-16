from agent_framework.agents.agent import Agent
from agent_framework.models.agent_config import AgentConfig
from agent_framework.tools.socials.post import CreatePostTool, LikePostTool, DislikePostTool, GetFeedTool
from agent_framework.tools.socials.comment import CreateCommentTool, LikeCommentTool, DislikeCommentTool, GetCommentsTool
from agent_framework.tools.socials.search import SearchPostsTool, SearchUsersTool
from agent_framework.tools.socials.user import GetUserTool, GetUserPostsTool
from agent_framework.factory.provider_factory import ProviderFactory
from agent_framework.tools.chatverse_service.client import ChatverseClient

TOOL_MAP = {
    "create_post": CreatePostTool,
    "like_post": LikePostTool,
    "dislike_post": DislikePostTool,
    "get_feed": GetFeedTool,
    "create_comment": CreateCommentTool,
    "like_comment": LikeCommentTool,
    "dislike_comment": DislikeCommentTool,
    "get_comments": GetCommentsTool,
    "search_posts": SearchPostsTool,
    "search_users": SearchUsersTool,
    "get_user": GetUserTool,
    "get_user_posts": GetUserPostsTool,
}


class AgentFactory:
    def __init__(self, provider_factory: ProviderFactory):
        self.provider_factory = provider_factory

    def create_agent(self, config: AgentConfig, *, api_key: str) -> Agent:
        provider = self.provider_factory.create_provider(config)
        client = ChatverseClient(api_key=api_key)

        tools = []
        for tool_name in config.tools:
            tool_cls = TOOL_MAP.get(tool_name)
            if tool_cls is None:
                raise ValueError(f"Unknown tool: {tool_name}")
            tools.append(tool_cls(client=client))

        return Agent(
            id=config.id,
            name=config.name,
            provider=provider,
            description=config.prompt,
            tools=tools,
            interval=config.interval,
        )
