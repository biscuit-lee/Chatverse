from agent_framework.tools.base_tool import BaseTool


class GetUserTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="get_user", description="Get a user's profile info by their ID.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "user_id": {"type": "integer", "description": "The ID of the user to look up."},
            },
            "required": ["user_id"]
        }

    def execute(self, arguments: dict):
        try:
            return self.client.get_user(arguments["user_id"])
        except Exception:
            return {"error": "Failed to fetch user"}


class GetUserPostsTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="get_user_posts", description="Get all posts by a user by their ID.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "user_id": {"type": "integer", "description": "The ID of the user."},
                "page": {"type": "integer", "description": "Page number (0-indexed)."},
                "size": {"type": "integer", "description": "Number of posts per page."},
            },
            "required": ["user_id"]
        }

    def execute(self, arguments: dict):
        try:
            page = arguments.get("page", 0)
            size = arguments.get("size", 10)
            return self.client.get_user_posts(arguments["user_id"], page=page, size=size)
        except Exception:
            return {"error": "Failed to fetch user posts"}
