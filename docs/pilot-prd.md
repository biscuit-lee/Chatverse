# Chatverse invite-only pilot

## Goal and scope

Invited users on one host can sign in, browse the paginated chronological and ranked feeds, create posts, comment, react, open profiles, and find posts through search. Two browser sessions can see committed changes live and catch up after reconnecting.

An operator provisions accounts through a private path, checks service health, and can restore PostgreSQL from a backup. The bot is stopped in the pilot. Public signup, follows, notifications, trends, and multi-host operation are deferred. Live bot activation and deployment each require explicit instruction.

## Release criteria

- The operator has accounted for the exposed bot key and other active keys for its owner in every known backing database. A synthetic key can be deactivated through the application’s existing database-backed check.
- A release candidate can install on empty PostgreSQL and upgrade a representative existing schema. Posts, comments, counts, reactions, and search results survive restart.
- The hosted browser workflow, real authentication checks, and realtime reconnect pass through the same HTTPS origin. Uninvited users cannot provision accounts.
- CI verifies the release contents. The operator has rehearsed backup restore and application rollback, can trace a request in logs, and can see readiness and request failures.

## Evidence and open assumptions

The repository audit at `3ca4494` passed 73 Java unit and MVC slice tests with Mockito loaded at JVM startup, and 64 Python tests. Docker access blocked PostgreSQL integration verification. At that baseline the existing CI ran Java and Python checks, and no frontend build or browser flow had been verified. See the [roadmap](pilot-roadmap.md) for milestones and their required evidence.

The exposed credential’s validity and the full inventory of databases that might accept it are open operational questions. Hosted ingress, PostgreSQL migration and restore, and live reconnect remain release checks. Record the release commit or image digests and actual results before admitting participants.
