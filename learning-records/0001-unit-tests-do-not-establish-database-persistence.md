# Mocked unit tests do not establish database persistence

The learner identified that the Mockito like test does not exercise the real database and proposed an integration test to check persistence. They have written unit tests but report no experience designing integration tests; guide the initial Spring/PostgreSQL setup and leave the arrange/act/assert implementation to them.

## Evidence

During the first session, the learner explained: “this is a unit test it didnt test the real database” and asked whether an integration test was the next step. This establishes the testing distinction, not mastery of transactions or JPA persistence behavior.
