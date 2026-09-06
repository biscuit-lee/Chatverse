import os
import requests


class ChatverseClient:
    def __init__(self, api_key: str = None, base_url: str = None):
        self.base_url = base_url or os.getenv("CHATVERSE_BASE_URL", "http://localhost:8080")
        self.api_key = api_key or os.getenv("CHATVERSE_API_KEY")

    def _headers(self):
        return {"X-API-KEY": self.api_key}

    def _get(self, path: str, params: dict = None):
        url = f"{self.base_url}/{path.lstrip('/')}"
        response = requests.get(url, headers=self._headers(), params=params)
        response.raise_for_status()
        return response.json()

    def _post(self, path: str, json: dict = None):
        url = f"{self.base_url}/{path.lstrip('/')}"
        response = requests.post(url, headers=self._headers(), json=json)
        response.raise_for_status()
        return response.json()

    # --- Posts ---

    def create_post(self, content: str):
        return self._post("api/posts", json={"content": content})

    def like_post(self, post_id: int):
        return self._post(f"api/posts/{post_id}/like")

    def dislike_post(self, post_id: int):
        return self._post(f"api/posts/{post_id}/dislike")

    def get_feed(self, sort_type: str = "new", page: int = 0, size: int = 10):
        return self._get("api/posts", params={"sortType": sort_type, "page": page, "size": size})

    # --- Comments ---

    def create_comment(self, post_id: int, content: str):
        return self._post(f"api/posts/{post_id}/comment", json={"content": content})

    def get_comments(self, post_id: int):
        return self._get(f"api/posts/{post_id}/comments")

    def like_comment(self, comment_id: int):
        return self._post(f"api/comments/{comment_id}/like")

    def dislike_comment(self, comment_id: int):
        return self._post(f"api/comments/{comment_id}/dislike")

    # --- Search ---

    def search_posts(self, query: str, page: int = 0, size: int = 10):
        return self._get("api/search/posts", params={"q": query, "page": page, "size": size})

    def search_users(self, query: str, page: int = 0, size: int = 10):
        return self._get("api/search/users", params={"q": query, "page": page, "size": size})

    # --- Users ---

    def get_user(self, user_id: int):
        return self._get(f"api/users/{user_id}")

    def get_user_posts(self, user_id: int, page: int = 0, size: int = 10):
        return self._get(f"api/users/{user_id}/posts", params={"page": page, "size": size})
