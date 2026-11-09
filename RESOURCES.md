# Backend and Distributed Systems Resources

## Knowledge

- [PostService.likePost()](backend/chatverse/src/main/java/com/prum/chatverse/service/PostService.java)
  Primary project evidence for the read/check/increment/save/publish workflow. Use to make predictions about persistence and concurrent requests.
- [PostServiceTest](backend/chatverse/src/test/java/com/prum/chatverse/service/PostServiceTest.java)
  Primary project evidence for the existing mocked tests. Use to distinguish object mutation and interaction assertions from database verification.
- [Like entity](backend/chatverse/src/main/java/com/prum/chatverse/entity/Like.java)
  Primary project evidence for the unique user/post constraint. Use when investigating duplicate requests.

## Wisdom (Communities)

No community preference established yet; do not let community selection delay the current exercise.

## Gaps

- Consult and verify official Spring Data JPA and Hibernate documentation before teaching transaction, persistence-context, and flush behavior.
- Curate PostgreSQL concurrency and Python threading primary sources as those exercises become active.
- No external resources have yet been verified for this teaching workspace.
