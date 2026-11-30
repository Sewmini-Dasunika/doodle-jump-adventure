# Doodle Jump – Adventure Platformer
A new single-player vertical adventure platformer built from scratch in Java 25, Swing, and Java 2D.

Status: **Milestone 1 (Application Foundation) complete** on `feature/foundation` (Swing window, fixed-timestep loop, input bindings, and read-only foundation debug view; no gameplay mechanics implemented yet).

## Prerequisites
- JDK 25 (verified with Eclipse Temurin `25.0.5.1+2`)
- Apache Maven 3.x (verified with `3.10.0`)
- Git (verified with `2.51.0`)
- MySQL is not required yet (deferred until persistence milestones).

## Build and Test
```powershell
mvn clean test
mvn package
```

## Launch
After running `mvn package`:

```powershell
java -jar target/doodle-jump-adventure-0.1.0-SNAPSHOT.jar
```

## Controls (Milestone 1 Foundation)
- `A` / `Left Arrow`: Left movement input indicator
- `D` / `Right Arrow`: Right movement input indicator
- `Esc`: Pause / resume simulation

## Documentation & Governance
Read `AGENTS.md` and `docs/PROJECT_CONTEXT.md` first. `docs/DEVELOPMENT_ROADMAP.md` and `docs/PROGRESS.md` track milestones, technical debt, and verified test outcomes.

Before public release, verify rights to the game name, artwork, sound and other assets; use original or appropriately licensed assets.
