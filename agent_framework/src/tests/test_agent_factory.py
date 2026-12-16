from unittest.mock import MagicMock
from agent_framework.factory.agent_factory import AgentFactory
from agent_framework.models.agent_config import AgentConfig
from agent_framework.tools.socials.post import CreatePostTool, LikePostTool, DislikePostTool, GetFeedTool
from agent_framework.tools.socials.comment import CreateCommentTool, LikeCommentTool, DislikeCommentTool, GetCommentsTool
from agent_framework.tools.socials.search import SearchPostsTool, SearchUsersTool
from agent_framework.tools.socials.user import GetUserTool, GetUserPostsTool


ALL_TOOLS = [
    "create_post", "like_post", "dislike_post", "get_feed",
    "create_comment", "like_comment", "dislike_comment", "get_comments",
    "search_posts", "search_users", "get_user", "get_user_posts",
]

ALL_CLASSES = [
    CreatePostTool, LikePostTool, DislikePostTool, GetFeedTool,
    CreateCommentTool, LikeCommentTool, DislikeCommentTool, GetCommentsTool,
    SearchPostsTool, SearchUsersTool, GetUserTool, GetUserPostsTool,
]


def _make_factory():
    mock_provider_factory = MagicMock()
    mock_provider_factory.create_provider.return_value = MagicMock()
    return AgentFactory(provider_factory=mock_provider_factory)


def _make_config(tools=None):
    return AgentConfig(
        id=1,
        name="TestBot",
        model="gpt-4",
        prompt="You are a test bot",
        tools=tools or ["create_post", "create_comment"],
    )


def test_create_agent_returns_agent():
    factory = _make_factory()
    with patch("agent_framework.factory.agent_factory.ChatverseClient"):
        agent = factory.create_agent(_make_config(), api_key="synthetic-key")
    assert agent.id == 1
    assert agent.name == "TestBot"
    assert agent.description == "You are a test bot"


def test_create_agent_sets_provider():
    factory = _make_factory()
    with patch("agent_framework.factory.agent_factory.ChatverseClient"):
        agent = factory.create_agent(_make_config(), api_key="synthetic-key")
    assert agent.provider is not None


def test_create_agent_creates_client_with_api_key():
    factory = _make_factory()
    with patch("agent_framework.factory.agent_factory.ChatverseClient") as mock_cls:
        factory.create_agent(_make_config(), api_key="synthetic-key")
    mock_cls.assert_called_once_with(api_key="synthetic-key")


def test_create_agent_creates_tools():
    factory = _make_factory()
    with patch("agent_framework.factory.agent_factory.ChatverseClient"):
        agent = factory.create_agent(_make_config(), api_key="synthetic-key")
    tool_types = [type(t).__name__ for t in agent.tools]
    assert "CreatePostTool" in tool_types
    assert "CreateCommentTool" in tool_types


def test_create_agent_tools_share_client():
    factory = _make_factory()
    with patch("agent_framework.factory.agent_factory.ChatverseClient"):
        agent = factory.create_agent(_make_config(), api_key="synthetic-key")
    assert agent.tools[0].client is agent.tools[1].client


def test_all_tools_in_tool_map():
    factory = _make_factory()
    with patch("agent_framework.factory.agent_factory.ChatverseClient"):
        agent = factory.create_agent(_make_config(tools=ALL_TOOLS), api_key="synthetic-key")
    tool_names = {t.name for t in agent.tools}
    expected_names = {
        "create_post", "like_post", "dislike_post", "get_feed",
        "create_comment", "like_comment", "dislike_comment", "get_comments",
        "search_posts", "search_users", "get_user", "get_user_posts",
    }
    assert tool_names == expected_names


def test_unknown_tool_raises():
    factory = _make_factory()
    with patch("agent_framework.factory.agent_factory.ChatverseClient"):
        try:
            factory.create_agent(_make_config(tools=["nonexistent_tool"]), api_key="synthetic-key")
            assert False, "Should have raised ValueError"
        except ValueError as e:
            assert "nonexistent" in str(e)


from unittest.mock import patch
