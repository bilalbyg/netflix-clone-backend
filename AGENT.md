# AGENT.md - netflix-clone-backend

Rules for any coding agent working in this repository. Project goal: learn Netflix's real architecture step by step. The main goal is learning, not shipping. A technology is added only when the previous version created a real problem for it.

The full brief is `../netflix-clone-agent-prompt.md`. The task board is https://github.com/users/bilalbyg/projects/1.

## Working rules

1. **One step at a time.** Do not write a whole version at once. Finish a step, summarize it, wait for approval.
2. **Plan before code.** For a new feature present a short plan first: which tests, which classes, why.
3. **Explain the why.** A new library, tool or pattern needs an ADR in `docs/decisions/` with the problem, the alternatives and the reason.
4. **Respect module boundaries.** A module may use another module only through its public API or events. `ApplicationModules.verify()` and ArchUnit enforce this.
5. **Do not assume.** If a decision is not in the brief, list the options with pros and cons and ask.
6. **Ask before changing a decision** in the decisions table of the brief.

## TDD

Red, Green, Refactor.

1. **Red:** write a failing test and run it. Show that it really fails.
2. **Green:** write the simplest code that passes. Nothing more.
3. **Refactor:** clean up while the tests stay green.

- No production code without a test. Configuration and plain DTOs are the only exceptions.
- A bug starts with a test that reproduces it.
- Concurrency problems are reproduced with `ExecutorService` and `CountDownLatch`, first against the naive implementation.
- Coverage target for domain and service code is 80 percent lines. Do not write pointless tests to reach it.

## Git rules

Commit history must show the TDD cycle: a `test` commit, then a `feat` commit, then an optional `refactor` commit.

Commit messages:
- Written in English.
- Format: `type: description`, for example `test: add failing test for profile limit`.
- **No parentheses anywhere in the message.** That also means no scope, so write `feat: add profile creation` and not `feat(profile): ...`.
- The description says what was done, in the imperative mood, so a reader understands the change without opening the diff. Add a body when the why is not obvious.
- The type must match the real change:

| Type | Use for |
|---|---|
| `feat` | New behavior for users or API clients |
| `test` | Adding or changing tests only |
| `fix` | Fixing a bug |
| `refactor` | Restructuring without behavior change |
| `docs` | Documentation, ADRs, learning documents |
| `chore` | Build, dependencies, tooling, configuration, repository setup |
| `perf` | Performance improvement |
| `ci` | CI configuration |

- Reference the issue with a number such as `#15` in the body or as the last line: `Closes #15` closes it on the commit that finishes the issue. Keep that line free of parentheses too.
- **Never create a commit until the user says so.** "Prepare the commit" means: run the `mattpocock-skills:code-review` skill on the pending changes, fix or report its findings, and write the commit messages and descriptions, then wait. Only "commit it" (or similar) from the user triggers `git commit`. Never push without being asked either.
- Never commit videos (`sample-videos/`), `.env` files or secrets.

Versions: when a version is complete, update `CHANGELOG.md` and create a tag such as `v1.0.0` in every repository.

## Definition of done for a step

- Tests green: `./gradlew check`.
- Docs under `docs/architecture/` updated when behavior or structure changed.
- ADR written for every new decision.
- Learning scenario document written when the step belongs to one (`docs/learning/`).
- Task board card moved: Backlog, Plan bekliyor, Kırmızı, Yeşil, İncelemede, Bitti.
