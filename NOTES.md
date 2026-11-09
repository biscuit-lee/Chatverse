# Teaching notes

## Learner and preferences
- Software engineering master's student; specific technical proficiency is not yet assessed.
- Wants senior backend mentorship, technical review, and debugging coaching through Chatverse.
- Focus: concurrency, networking, databases, debugging, reliability, and distributed systems.
- Ask one question per turn. Request reasoning, offer hints before solutions, and leave important implementation attempts to the learner.
- Track demonstrated understanding separately from exposure. Revisit weak concepts through spaced retrieval.
- Production changes require explicit approval. Learning documents are authorized.

## Current assessment (2026-11-09)
- Learner understands that a mocked unit test does not establish real database persistence; see learning-records/0001-unit-tests-do-not-establish-database-persistence.md.
- Has unit-test experience; integration-test design is new.
- Current subsystem: post-like persistence in PostService.likePost().
- User requested that the agent supply setup boilerplate, leaving the actual like-test body for the learner.
- Transactions and their interaction with JPA need later reinforcement; do not mark them mastered.
- Avoid repeated trivial questions and concurrency detours. Explain unfamiliar setup directly, then offer a meaningful coding attempt.
- Next exercise: persist a user and post, call likePost(), and independently verify the counter and Like row.
- Candidate later topics: concurrent likes, scheduler shutdown, bounded agent execution.

## Evidence and verification from repository audit
- Python suite: 64 passed with PYTHONPATH=src and existing virtual environment; no Java suite run.
- Counter durability and concurrent-update behavior have not been reproduced against PostgreSQL.
- Existing scheduler and CI edits belong to the user; preserve them.

## Persistence policy
- Add numbered learning records only for demonstrated understanding, disclosed prior knowledge, corrected misconceptions, or mission changes, following the teach skill.
- Do not create a mastery record merely because material was discussed.
- Create short lessons and reusable reference assets when the assessment establishes an appropriate level.
