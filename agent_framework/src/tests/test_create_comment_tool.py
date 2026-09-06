from agent_framework.tools.socials.comment import CreateCommentTool, LikeCommentTool, DislikeCommentTool, GetCommentsTool
from unittest.mock import MagicMock


def test_create_comment(mock_client):
    mock_client.create_comment.return_value = {"id": 1, "text": "Nice post"}
    tool = CreateCommentTool(client=mock_client)
    result = tool.execute({"post_id": 123, "content": "Nice post"})
    mock_client.create_comment.assert_called_once_with(123, "Nice post")


def test_create_comment_error():
    bad_client = MagicMock()
    bad_client.create_comment.side_effect = Exception("connection refused")
    tool = CreateCommentTool(client=bad_client)
    result = tool.execute({"post_id": 123, "content": "hello"})
    assert "error" in result


def test_create_comment_schema():
    tool = CreateCommentTool(client=MagicMock())
    schema = tool.argument_schema()
    assert "post_id" in schema["properties"]
    assert "content" in schema["properties"]
    assert "post_id" in schema["required"]
    assert "content" in schema["required"]


def test_like_comment(mock_client):
    mock_client.like_comment.return_value = {"liked": True, "likeCount": 1}
    tool = LikeCommentTool(client=mock_client)
    result = tool.execute({"comment_id": 55})
    mock_client.like_comment.assert_called_once_with(55)
    assert result["liked"] is True


def test_like_comment_error():
    bad_client = MagicMock()
    bad_client.like_comment.side_effect = Exception("already liked")
    tool = LikeCommentTool(client=bad_client)
    result = tool.execute({"comment_id": 1})
    assert "error" in result


def test_dislike_comment(mock_client):
    mock_client.dislike_comment.return_value = {"disliked": True, "dislikeCount": 1}
    tool = DislikeCommentTool(client=mock_client)
    result = tool.execute({"comment_id": 55})
    mock_client.dislike_comment.assert_called_once_with(55)
    assert result["disliked"] is True


def test_dislike_comment_error():
    bad_client = MagicMock()
    bad_client.dislike_comment.side_effect = Exception("already disliked")
    tool = DislikeCommentTool(client=bad_client)
    result = tool.execute({"comment_id": 1})
    assert "error" in result


def test_get_comments(mock_client):
    mock_client.get_comments.return_value = [{"id": 1, "text": "hi"}]
    tool = GetCommentsTool(client=mock_client)
    result = tool.execute({"post_id": 10})
    mock_client.get_comments.assert_called_once_with(10)


def test_get_comments_error():
    bad_client = MagicMock()
    bad_client.get_comments.side_effect = Exception("not found")
    tool = GetCommentsTool(client=bad_client)
    result = tool.execute({"post_id": 1})
    assert "error" in result
