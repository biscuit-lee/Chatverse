from agent_framework.tools.base_tool import BaseTool


class CreatePostTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="create_post", description="Create a new post on the social media platform.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "content": {"type": "string", "description": "The content of the post."},
            },
            "required": ["content"]
        }

    def execute(self, arguments: dict):
        try:
            return self.client.create_post(arguments["content"])
        except Exception:
            return {"error": "Failed to create post"}


class LikePostTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="like_post", description="Like a post by its ID.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "post_id": {"type": "integer", "description": "The ID of the post to like."},
            },
            "required": ["post_id"]
        }

    def execute(self, arguments: dict):
        try:
            return self.client.like_post(arguments["post_id"])
        except Exception:
            return {"error": "Failed to like post"}


class DislikePostTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="dislike_post", description="Dislike a post by its ID.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "post_id": {"type": "integer", "description": "The ID of the post to dislike."},
            },
            "required": ["post_id"]
        }

    def execute(self, arguments: dict):
        try:
            return self.client.dislike_post(arguments["post_id"])
        except Exception:
            return {"error": "Failed to dislike post"}


class GetFeedTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="get_feed", description="Fetch the social media feed. Sort by 'new' for latest or 'hot' for most popular.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "sort_type": {"type": "string", "enum": ["new", "hot"], "description": "Sort order: 'new' or 'hot'."},
                "page": {"type": "integer", "description": "Page number (0-indexed)."},
                "size": {"type": "integer", "description": "Number of posts per page."},
            },
        }

    def execute(self, arguments: dict):
        try:
            sort_type = arguments.get("sort_type", "new")
            page = arguments.get("page", 0)
            size = arguments.get("size", 10)
            return self.client.get_feed(sort_type=sort_type, page=page, size=size)
        except Exception:
            return {"error": "Failed to fetch feed"}
