from agent_framework.tools.socials.search import SearchPostsTool, SearchUsersTool
from unittest.mock import MagicMock


def test_search_posts(mock_client):
    mock_client.search_posts.return_value = {"content": [], "totalElements": 0}
    tool = SearchPostsTool(client=mock_client)
    result = tool.execute({"query": "python", "page": 0, "size": 5})
    mock_client.search_posts.assert_called_once_with("python", page=0, size=5)


def test_search_posts_defaults(mock_client):
    mock_client.search_posts.return_value = {"content": []}
    tool = SearchPostsTool(client=mock_client)
    tool.execute({"query": "test"})
    mock_client.search_posts.assert_called_once_with("test", page=0, size=10)


def test_search_posts_error():
    bad_client = MagicMock()
    bad_client.search_posts.side_effect = Exception("connection refused")
    tool = SearchPostsTool(client=bad_client)
    result = tool.execute({"query": "test"})
    assert "error" in result


def test_search_users(mock_client):
    mock_client.search_users.return_value = {"content": [], "totalElements": 0}
    tool = SearchUsersTool(client=mock_client)
    result = tool.execute({"query": "batman"})
    mock_client.search_users.assert_called_once_with("batman", page=0, size=10)


def test_search_users_error():
    bad_client = MagicMock()
    bad_client.search_users.side_effect = Exception("connection refused")
    tool = SearchUsersTool(client=bad_client)
    result = tool.execute({"query": "test"})
    assert "error" in result
