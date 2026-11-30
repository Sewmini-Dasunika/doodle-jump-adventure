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

Current authorization: Milestones 1–4 verified; campaign and adaptive difficulty batch authorized. Do not automatically commit, merge or push.

Current batch: Milestone 5 candidate supplied; verify Java 25 Maven and manual campaign behavior before sign-off.


## Milestone 4 sign-off
Developer confirmed all 47 automated tests and manual world checks passed. Local Git finalization pending. Milestone 5 authorized.

Current authorization: Milestone 5 verified; Milestone 6 database and analytics authorized.

Current batch: Milestone 6 candidate supplied; verify Java 25 build, dashboard, offline and MySQL synchronization before sign-off.


## Milestone 6 sign-off
Developer confirmed all 64 JUnit tests and manual database/analytics checks passed, including live MySQL synchronization, duplicate prevention and persistence. Local Git finalization remains to be performed. Milestone 7 custom level editor authorized.

Current batch: Milestone 7 custom level editor candidate supplied. Verify Java 25 Maven, editor interaction, save/load, custom gameplay and regression checks before sign-off. Do not automatically commit, merge or push.


## Milestone 7 sign-off
Developer confirmed all 75 automated tests and manual Custom Level Editor/JSON checks passed. Git finalization is to be performed locally. Milestone 8 presentation and release candidate authorized.

## Milestone 8 — Release candidate
Original Java2D themed scenery, mascot motion/blink, textured platforms, animated gems, background particles, clickable menu, dark Swing theme, and original synthesized WAV music/effects. F2 toggles audio; music pauses outside active gameplay. Existing physics, persistence and JSON logic retained. Three presentation tests added (78 expected total). Java 21 compilation and headless menu/five-world/custom rendering and all eight WAV decodes passed. Java 25 Maven, real sound playback, native dialog layout and full interactive regression remain pending. No Git operations performed. Public title rights must be checked before distribution.

## Milestone 8 — v1.0.0 sign-off
Developer confirmed all final release checks passed, including 78 automated tests and manual gameplay, audio, arcade UI, MySQL, custom levels and standalone packaging. The final design uses Lilita One and Nunito Sans, themed ability chips and Echo Pad/sealed platform artwork. Version 1.0.0 is prepared; repeat the build and portable package checks before committing, merging, tagging and publishing. Git operations remain local to the developer.
