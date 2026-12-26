# CLAUDE.md - netflix-clone-backend

Read `AGENT.md` first: it holds the project rules (TDD, one step at a time, ADRs, module boundaries, commit rules). This file only lists commands and conventions specific to Claude Code.

At the start of every session read `../llm-wiki/index.md` and `../llm-wiki/wiki/status.md`. They are a short, current summary of the project and cost far fewer tokens than the full brief. Read `../netflix-clone-agent-prompt.md` only when the wiki has no answer or looks wrong. Work only on the current version and step.

When a step, decision or version is finished, update the wiki as described in `../llm-wiki/CLAUDE.md`.

## Commands

Run from this directory. Java 21 is required. On Windows Git Bash set `JAVA_HOME` to the Temurin 21 folder if `java -version` is not 21.

| Task | Command |
|---|---|
| Start dependencies | `docker compose up -d --wait` (PostgreSQL 5432, MinIO 9000 and console 9001, pgAdmin 5050, Mailpit inbox 8025). Without `--wait` the app can start before PostgreSQL is ready |
| Stop dependencies | `docker compose down` (add `-v` to delete data) |
| Run the app | `./gradlew bootRun` (http://localhost:8080) |
| Fast tests, no Docker | `./gradlew test` |
| Integration tests, need Docker | `./gradlew integrationTest` |
| All tests | `./gradlew check` |
| Open race condition exercises, red on purpose | `./gradlew exercises`. The user solves them by hand, see `docs/learning/`; do not fix them |
| One test class | `./gradlew test --tests "com.netflixclone.identity.RegisterUserTest"` |
| Coverage report | `./gradlew jacocoTestReport` then open `build/reports/jacoco/test/html/index.html` |
| Sample videos | `./scripts/download-sample-videos.sh` |
| Catalog pictures and preview videos into MinIO | `./scripts/load-catalog-images.sh` |

Useful URLs while the app runs: `/api-docs` (OpenAPI), `/swagger-ui.html`, `/actuator/health`, `/actuator/modulith`.

## Conventions

- Tests that start Testcontainers must carry `@Tag("integration")`. Everything else must run without Docker.
- Test names describe behavior: `should_reject_playback_when_stream_limit_reached`. Use Given / When / Then.
- The schema belongs to Flyway (`src/main/resources/db/migration`, files `V<number>__<description>.sql`). Never change an applied migration, add a new one.
- Module `X` is the package `com.netflixclone.X`. Its top level package is its public API. Subpackages such as `X.internal` are private.
- API paths start with `/api/v1/`. Errors use RFC 9457 Problem Details. Lists use cursor pagination.
- Spring Boot is 4.x. Code from Boot 3 tutorials may need changes: starter names, Jackson 3, Testcontainers 2 package names.

## Commit gate

Do not run `git commit` or `git push` until the user says so. When asked to "prepare the commit", run the `mattpocock-skills:code-review` skill first, then write the commit messages and descriptions and wait for approval. Details are in `AGENT.md`.

## Before you finish a step

1. `./gradlew check` is green.
2. The summary for the user lists what was done and what is next, then waits for approval.
3. Docs, ADRs and `CHANGELOG.md` are updated when the step needs them.
