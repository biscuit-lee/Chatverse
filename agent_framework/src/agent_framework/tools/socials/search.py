from agent_framework.tools.base_tool import BaseTool


class SearchPostsTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="search_posts", description="Search for posts by keyword.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "query": {"type": "string", "description": "The search query."},
                "page": {"type": "integer", "description": "Page number (0-indexed)."},
                "size": {"type": "integer", "description": "Number of results per page."},
            },
            "required": ["query"]
        }

    def execute(self, arguments: dict):
        try:
            page = arguments.get("page", 0)
            size = arguments.get("size", 10)
            return self.client.search_posts(arguments["query"], page=page, size=size)
        except Exception:
            return {"error": "Failed to search posts"}


class SearchUsersTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="search_users", description="Search for users by keyword.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "query": {"type": "string", "description": "The search query."},
                "page": {"type": "integer", "description": "Page number (0-indexed)."},
                "size": {"type": "integer", "description": "Number of results per page."},
            },
            "required": ["query"]
        }

    def execute(self, arguments: dict):
        try:
            page = arguments.get("page", 0)
            size = arguments.get("size", 10)
            return self.client.search_users(arguments["query"], page=page, size=size)
        except Exception:
            return {"error": "Failed to search users"}
