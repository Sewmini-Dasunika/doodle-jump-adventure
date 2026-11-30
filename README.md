# Doodle Jump – Adventure Platformer
A new single-player vertical adventure platformer built from scratch in Java 25, Swing, and Java 2D.

Status: **Milestone 3 — Special Abilities candidate**. Milestone 2 gameplay verified by developer; local Milestone 3 verification pending.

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

## Controls
- `A` / `Left Arrow`: Move left
- `D` / `Right Arrow`: Move right
- `Esc`: Pause / resume simulation
- `Enter`: Restart after game over

## Documentation & Governance
Read `AGENTS.md` and `docs/PROJECT_CONTEXT.md` first. `docs/DEVELOPMENT_ROADMAP.md` and `docs/PROGRESS.md` track milestones, technical debt, and verified test outcomes.

Before public release, verify rights to the game name, artwork, sound and other assets; use original or appropriately licensed assets.


## Classic Mode
Run `mvn clean package`, then `java -jar target/doodle-jump-adventure-0.1.0-SNAPSHOT.jar` with JDK 25.
A/D or arrows: move; Esc: pause/resume; Enter: restart after falling. Jumping is automatic. Score tracks maximum height. Special abilities are available in this prototype; adventure worlds and other advanced systems remain pending.

## Special abilities prototype
- `G`: Toggle gravity. Reversed gravity uses a 2-second energy budget, recharges at quarter speed during normal forward gameplay, and has a 0.5-second reactivation cooldown after returning down.
- Hold `R`: Rewind up to 3 seconds of recorded player movement and camera position. Release to resume. Rewind can recover from game over if history and energy remain. After exhaustion release R before trying again.
- `C`: Replay recent movement as a non-physical shadow (up to 3 seconds, 0.25 seconds minimum history, 5-second cooldown). The purple spawn trigger activates a bonus platform only while a ghost overlaps it. Try C soon after starting/restarting to observe this demonstration.
- Rewind preserves peak score and energy already consumed, cancels active ghosts, and discards rewound history. Static generated platforms are retained for the rewind window. Future dynamic hazards and world-wide rewind are not implemented.
- Esc pauses forward simulation, ability timers and ghost playback; Enter restarts after game over.

## World systems prototype
Start with 0 Classic, 1 Sky Kingdom, 2 Enchanted Forest, 3 Lava Realm or 4 Cosmic Dimension. M returns to world selection (abandons current run). A/D or arrows move, G toggles gravity, R rewinds, C summons a clone, Esc pauses, Enter restarts after game over. Blue platforms move; purple optional platforms fade on contact and return after two seconds. Orange warning columns signal rocks. Lava begins rising after five forward seconds. All worlds are currently endless test environments, not completed campaign stages.


## Milestone 4 sign-off
Developer confirmed all 47 automated tests and manual world checks passed. Local Git finalization pending. Milestone 5 authorized.


## Adventure campaign (Milestone 5 candidate)
Classic remains endless. On a fresh save, only Classic and Sky Kingdom are selectable. Press 1–4 to choose an unlocked world; M returns to the menu, including after victory. Collect gold diamonds and reach the score target shown on the HUD to complete a stage. Completion unlocks the next world; completing Cosmic finishes the campaign. Gems are consumed permanently within the current run, including during rewind. Restarting a run resets gems and score. A single local save at `%USERPROFILE%\.doodle-jump-adventure\campaign.txt` remembers unlocked worlds; no database is used yet. Save failures are logged to the terminal. Do not run multiple game instances against the same save. Difficulty affects future adventure platform width and spacing, not existing geometry; it is not persisted. Classic retains normal generation. Run `mvn clean package` with Java 25. Expected suite: 56 tests. Earlier prototype descriptions above are historical.

## Player analytics (Milestone 6)
Press **T** on the world menu to view recorded attempts, performance totals and the recent score chart. Local history works without MySQL. For optional MySQL setup see [database/setup.md](database/setup.md). Build with `mvn clean package` and launch the existing executable JAR; Connector/J is bundled. Java 25 remains required. No real credentials belong in Git.


## Milestone 6 sign-off
Developer confirmed all 64 JUnit tests and manual database/analytics checks passed, including live MySQL synchronization, duplicate prevention and persistence. Local Git finalization remains to be performed. Milestone 7 custom level editor authorized.

## Custom Level Editor (Milestone 7 candidate)
Press **E** from the world menu to create, edit, validate, save/load and play-test finite custom levels. See [editor guide](docs/CUSTOM_LEVEL_EDITOR.md) and [example level](levels/example-adventure.json). Custom playtests do not affect campaign progression or official analytics. Expected suite: 75 tests.


## Milestone 7 sign-off
Developer confirmed all 75 automated tests and manual Custom Level Editor/JSON checks passed. Git finalization is to be performed locally. Milestone 8 presentation and release candidate authorized.
