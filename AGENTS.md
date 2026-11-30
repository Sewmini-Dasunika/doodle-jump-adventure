# Agent instructions
This is a greenfield Java project, not a refactor of an existing game.

Before each task read `docs/PROJECT_CONTEXT.md`, `docs/PROGRESS.md`, `docs/DECISIONS.md` and relevant requirements, feature, architecture and testing documents. Treat proposed designs as provisional, not implemented facts. Ask for approval before major architecture changes or dependencies.

- Use Java 25, Swing, Java 2D, Maven and JUnit 5; later MySQL/JDBC and JSON level files. No external game engine or web framework without approval.
- Work on one assigned task; present a plan before major edits. Do not scaffold unrelated future features.
- Separate input, simulation, rendering and persistence. Keep paintComponent free of game-state mutations. Keep blocking I/O off the EDT.
- Prefer readable code, deterministic tests and simple abstractions. Explain important algorithms and tradeoffs.
- Never hardcode secrets, delete unrelated files, run destructive commands or push to remote without explicit approval. Respect workspace and terminal permissions.
- Compile and test changes; report actual results, including failures or unrun checks. Never remove tests to hide failures.
- Update progress and decision records after approved work. Report changed files, implementation, tests, limitations and next task.

Current authorization: Milestone 1 (Application Foundation) is complete. Do not begin Milestone 2+ implementation, merge branches, or add dependencies without explicit developer authorization.

## Current Development Authorization

- Milestone 1 — Application Foundation: Completed, verified, merged and published to GitHub.
- Milestone 2 — Classic Mode Core Gameplay: In progress.
- M2.1 — Keyboard Input Correction: Completed.
- Current task: M2.2 — Player Model.
- Development environment: Visual Studio Code.
- Development branch: `feature/core-gameplay`.

Continue implementing one approved development task at a time. Preserve existing verified functionality and run regression tests after each implementation.