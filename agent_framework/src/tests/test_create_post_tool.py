from agent_framework.tools.socials.post import CreatePostTool, LikePostTool, DislikePostTool, GetFeedTool
from unittest.mock import MagicMock


def test_create_post(mock_client):
    tool = CreatePostTool(client=mock_client)
    response = tool.execute({"content": "Hello from my agent"})
    mock_client.create_post.assert_called_once_with("Hello from my agent")


def test_create_post_error():
    bad_client = MagicMock()
    bad_client.create_post.side_effect = Exception("connection refused")
    tool = CreatePostTool(client=bad_client)
    result = tool.execute({"content": "hello"})
    assert "error" in result


def test_create_post_schema():
    tool = CreatePostTool(client=MagicMock())
    schema = tool.argument_schema()
    assert "content" in schema["properties"]
    assert "content" in schema["required"]


def test_like_post(mock_client):
    mock_client.like_post.return_value = {"liked": True, "likeCount": 1}
    tool = LikePostTool(client=mock_client)
    result = tool.execute({"post_id": 42})
    mock_client.like_post.assert_called_once_with(42)
    assert result["liked"] is True


def test_like_post_error():
    bad_client = MagicMock()
    bad_client.like_post.side_effect = Exception("already liked")
    tool = LikePostTool(client=bad_client)
    result = tool.execute({"post_id": 1})
    assert "error" in result


def test_dislike_post(mock_client):
    mock_client.dislike_post.return_value = {"disliked": True, "dislikeCount": 1}
    tool = DislikePostTool(client=mock_client)
    result = tool.execute({"post_id": 42})
    mock_client.dislike_post.assert_called_once_with(42)
    assert result["disliked"] is True


def test_dislike_post_error():
    bad_client = MagicMock()
    bad_client.dislike_post.side_effect = Exception("already disliked")
    tool = DislikePostTool(client=bad_client)
    result = tool.execute({"post_id": 1})
    assert "error" in result


def test_get_feed(mock_client):
    mock_client.get_feed.return_value = {"content": [], "totalElements": 0}
    tool = GetFeedTool(client=mock_client)
    result = tool.execute({"sort_type": "hot", "page": 1, "size": 5})
    mock_client.get_feed.assert_called_once_with(sort_type="hot", page=1, size=5)


def test_get_feed_defaults(mock_client):
    mock_client.get_feed.return_value = {"content": []}
    tool = GetFeedTool(client=mock_client)
    tool.execute({})
    mock_client.get_feed.assert_called_once_with(sort_type="new", page=0, size=10)


def test_get_feed_error():
    bad_client = MagicMock()
    bad_client.get_feed.side_effect = Exception("connection refused")
    tool = GetFeedTool(client=bad_client)
    result = tool.execute({})
    assert "error" in result
