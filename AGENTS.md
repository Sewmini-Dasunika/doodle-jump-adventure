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

Current authorization: Milestones 1 and 2 verified; developer authorized Milestone 3 ability implementation. Future milestones require explicit authorization. Do not automatically commit, merge or push.
