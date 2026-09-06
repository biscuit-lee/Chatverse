from agent_framework.tools.socials.user import GetUserTool, GetUserPostsTool
from unittest.mock import MagicMock


def test_get_user(mock_client):
    mock_client.get_user.return_value = {"id": 42, "username": "batman"}
    tool = GetUserTool(client=mock_client)
    result = tool.execute({"user_id": 42})
    mock_client.get_user.assert_called_once_with(42)
    assert result["username"] == "batman"


def test_get_user_error():
    bad_client = MagicMock()
    bad_client.get_user.side_effect = Exception("not found")
    tool = GetUserTool(client=bad_client)
    result = tool.execute({"user_id": 1})
    assert "error" in result


def test_get_user_posts(mock_client):
    mock_client.get_user_posts.return_value = {"content": [], "totalElements": 0}
    tool = GetUserPostsTool(client=mock_client)
    result = tool.execute({"user_id": 42, "page": 1, "size": 5})
    mock_client.get_user_posts.assert_called_once_with(42, page=1, size=5)


def test_get_user_posts_defaults(mock_client):
    mock_client.get_user_posts.return_value = {"content": []}
    tool = GetUserPostsTool(client=mock_client)
    tool.execute({"user_id": 42})
    mock_client.get_user_posts.assert_called_once_with(42, page=0, size=10)


def test_get_user_posts_error():
    bad_client = MagicMock()
    bad_client.get_user_posts.side_effect = Exception("not found")
    tool = GetUserPostsTool(client=bad_client)
    result = tool.execute({"user_id": 1})
    assert "error" in result
