from agent_framework.tools.base_tool import BaseTool


class CreateCommentTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="create_comment", description="Comment on a post by its ID.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "post_id": {"type": "integer", "description": "The ID of the post to comment on."},
                "content": {"type": "string", "description": "The text of the comment."},
            },
            "required": ["post_id", "content"]
        }

    def execute(self, arguments: dict):
        try:
            return self.client.create_comment(arguments["post_id"], arguments["content"])
        except Exception:
            return {"error": "Failed to create comment"}


class LikeCommentTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="like_comment", description="Like a comment by its ID.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "comment_id": {"type": "integer", "description": "The ID of the comment to like."},
            },
            "required": ["comment_id"]
        }

    def execute(self, arguments: dict):
        try:
            return self.client.like_comment(arguments["comment_id"])
        except Exception:
            return {"error": "Failed to like comment"}


class DislikeCommentTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="dislike_comment", description="Dislike a comment by its ID.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "comment_id": {"type": "integer", "description": "The ID of the comment to dislike."},
            },
            "required": ["comment_id"]
        }

    def execute(self, arguments: dict):
        try:
            return self.client.dislike_comment(arguments["comment_id"])
        except Exception:
            return {"error": "Failed to dislike comment"}


class GetCommentsTool(BaseTool):
    def __init__(self, client):
        super().__init__(name="get_comments", description="Get all comments for a post by its ID.")
        self.client = client

    def argument_schema(self) -> dict:
        return {
            "type": "object",
            "properties": {
                "post_id": {"type": "integer", "description": "The ID of the post to get comments for."},
            },
            "required": ["post_id"]
        }

    def execute(self, arguments: dict):
        try:
            return self.client.get_comments(arguments["post_id"])
        except Exception:
            return {"error": "Failed to fetch comments"}
