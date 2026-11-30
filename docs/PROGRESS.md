# Progress
## Phase 0 — Preparation
- [x] Java/Javac 21, Maven and Git verified in Windows PowerShell
- [x] Antigravity installed and local project selected
- [x] Request Review preset selected; terminal custom rules empty
- [x] Project directory and docs directory created
- [x] Extract and review documentation package
- [ ] Configure persistent workspace instructions (AGENTS.md active; IDE file-read rule preset not independently verified)
- [x] Review and approve initial architecture (Milestone 1 9-class foundation approved 2026-11-30)
- [x] Initialize Java Maven project
- [x] Set up local Git repository (no GitHub remote yet)

## Milestone 1 — Application Foundation (Authorized 2026-11-30)
- [x] Documentation baseline updated and committed on `main` (`3146428`)
- [x] `feature/foundation` branch created
- [x] Maven `pom.xml` (`com.adventureplatformer:doodle-jump-adventure:0.1.0-SNAPSHOT`, initial Java 21 baseline later upgraded by the Java 25 runtime task, JUnit 5)
- [x] Nine foundation classes implemented (`app`, `model`, `controller`, `engine`, `view`)
- [x] JUnit 5 tests passing (`mvn clean test`) and executable JAR built (`mvn package`)
- [x] Manual GUI verification by developer (2026-11-30)
- [x] Final source code review completed (2026-11-30; 0 Critical/High/Medium issues; 5 Low/Informational items logged in `DECISIONS.md`)

## Log
- 2026-11-30: Phase 0 familiarization completed and Milestone 1 baseline design approved. Documentation updated and committed on `main` (`3146428`); switched to `feature/foundation`.
- 2026-11-30: Milestone 1 Foundation implemented (`pom.xml`, 9 main classes, 3 test classes). Executable JAR launch checked (`Viewport=480x750, Window=494x787, AvailableDisplay=1536x816`).
- 2026-11-30: Developer completed all 10 manual GUI checks (successful launch, window fits screen, tick count and elapsed time advance, individual and overlapping movement keys work, `Esc` pauses once with auto-repeat suppressed, `Esc` resumes without time jump, focus loss clears held inputs, clean exit). Final read-only code review completed with 0 Critical/High/Medium findings; 5 Low/Informational follow-ups logged (`TD-01`–`TD-05` in `DECISIONS.md`, with `TD-01` modifier-sensitive key release prioritized before Milestone 2 player movement). Latest verification: `mvn clean test` (15 passed, 0 failures, 0 errors, 0 skipped) and `mvn package` succeeded. Next: awaiting merge approval into `main` and authorization for Milestone 2 (starting with `TD-01` fix before player movement).

For each task append date, task, files, actual build/test outcomes, unresolved issues and next task.

## Milestone 2 — Classic Mode Core Gameplay

Development environment: Visual Studio Code  
Development branch: `feature/core-gameplay`

### Development Checklist

- [x] M2.1 — Correct modifier-sensitive keyboard input handling
- [ ] M2.2 — Implement Player model
- [ ] M2.3 — Implement Platform model
- [ ] M2.4 — Implement player movement and gravity
- [ ] M2.5 — Implement collision detection and automatic bouncing
- [ ] M2.6 — Implement vertical camera scrolling
- [ ] M2.7 — Implement basic platform generation
- [ ] M2.8 — Implement scoring system
- [ ] M2.9 — Implement game-over and restart functionality
- [ ] M2.10 — Integrate gameplay rendering
- [ ] M2.11 — Automated testing and gameplay balancing
- [ ] M2.12 — Documentation and milestone release

### M2.1 — Keyboard Input Correction

Status: Completed

Changes:
- Corrected modifier-sensitive key release handling in `InputBinder.java`.
- Registered release bindings for all 32 combinations of five keyboard modifiers.
- Preserved existing movement activation and pause behaviour.
- Added `InputBinderTest.java` with five regression tests.
- Preserved the existing `InputState` implementation.

Verification:
- Automated unit tests: 20 passed, 0 failures, 0 errors, 0 skipped.
- Maven package: BUILD SUCCESS.
- All manual keyboard regression tests passed.
- Overlapping movement keys verified.
- Modified key release behaviour verified.
- Pause, resume and focus-loss behaviour verified.

Technical debt item `TD-01` resolved.

Next task: M2.2 — Player Model.

## Java Runtime Upgrade — Java 25 LTS (2026-11-30)

Status: Completed

Changes:
- Raised the Maven compiler release and project description to Java 25.
- Updated the active Java requirement in `AGENTS.md`, `README.md`, project context, and architecture documentation.
- Recorded the runtime-target decision in `DECISIONS.md`; retained Java 21 as historical baseline context.
- No dependencies, source APIs, or application architecture changed.

Verification:
- Baseline on JDK 21: `mvn clean compile test-compile -q` and `mvn clean test -q` succeeded; 20 tests passed, 0 failures, 0 errors, 0 skipped.
- Target runtime: Eclipse Temurin `25.0.5.1+2`, Maven 3.10.0.
- Target compile: `mvn clean test-compile -q` succeeded with Java 25.
- Target regression tests: `mvn clean test -q` succeeded; 20 tests passed, 0 failures, 0 errors, 0 skipped.
- `javap -verbose target/classes/com/adventureplatformer/app/Main.class` reported class-file major version 69 (Java 25).

No commits or pushes were created, as required. Java 25 is installed locally, but the shell's default `java` remains Java 21; set `JAVA_HOME` to the Java 25 installation before running Maven in this environment.

## Accelerated Classic Mode implementation (M2.2–M2.10)

Completed: developer confirmed all 27 JUnit tests and all Classic Mode manual verification checks passed.
- Added Player, Platform, PhysicsEngine, CollisionManager, Camera, PlatformGenerator and ClassicGame.
- Integrated fixed-step simulation, automatic bounce, horizontal clamping, upward camera, height score, game over and Enter restart.
- Added seven JUnit regression tests; existing tests retained.
- Java 21 compatibility compilation and standalone headless smoke checks passed in the preparation environment; Java 25 Maven/JUnit execution and interactive testing must be confirmed on the developer's machine.
- Java 25 migration was committed and pushed as 7ef12c1 (developer terminal evidence).
- M2.11 prototype verification passed; additional balancing can continue during integration. M2.12 Git commit, merge, tag and push are pending until performed locally.

## Milestone 2 sign-off
Developer confirmed all Classic Mode checks passed. Stable source is ready for local commit and merge; no remote operations performed by this update.

## Milestone 3 — Special Abilities (candidate)
- Implemented directional acceleration and swept underside collisions, platform face types, gravity energy/cooldown, bounded player snapshots, rewind with camera restoration, shadow playback and a clone-only trigger that enables an optional platform.
- Integrated G/R/C controls, focus clear and pause handling, HUD indicators, and game-over rewind recovery.
- Added 11 JUnit tests in AbilitySystemTest; total expected suite: 38 tests. Existing 27 tests preserved.
- Actual preparation verification: all main sources compiled with Java 21, standalone smoke checks passed (including 50,000 randomized ticks, headless rendering and modified release binding). Full Java 25 Maven/JUnit and interactive testing pending; no Git operations performed here.
- Future integration: dedicated adventure puzzle levels, gravity-specific level design, dynamic world rewind policy, difficulty balancing.

## Milestone 3 sign-off
Developer confirmed all 38 JUnit tests and all manual ability checks passed. Git finalization remains a local operation. Milestone 4 world-system implementation authorized.

## Milestone 4 — World systems candidate
- Added keyboard world selection (0 Classic, 1 Sky Kingdom, 2 Enchanted Forest, 3 Lava Realm, 4 Cosmic Dimension; M returns to menu and abandons current run).
- Added themed world settings, seeded validated static routes, optional moving/fading platforms, sinusoidal wind, rising lava, storm dimming and telegraphed falling rocks.
- Added nine WorldSystemsTest cases; expected total 47 tests. Java 21 source compilation and independent smoke runs passed: 50,000 deterministic route transitions, 50,000 world updates, five world renderings and menu, fading/lava checks and previous ability smoke suite (50,000 randomized ticks).
- Full Java 25 Maven/JUnit and interactive verification pending; no Git operations performed here.
- All worlds currently endless prototypes. Stage goals, missions, collectibles, unlocking, adaptive difficulty and persistent progression are deferred. Geometry validator does not prove hazard avoidance or ability-dependent routes.


## Milestone 4 sign-off
Developer confirmed all 47 automated tests and manual world checks passed. Local Git finalization pending. Milestone 5 authorized.


## Milestone 5 — Campaign and adaptive difficulty candidate
- Implemented score + gem missions, sequential unlocking, completion screen, local progress store and bounded performance-driven difficulty.
- Added nine CampaignTest methods; expected total 56 JUnit tests. Existing tests retained. Java 21 source compilation and standalone smoke checks passed (150,000 route transitions, difficulty bounds, ordered unlocking, gem rewind, synthetic mission completion/freeze, save round trip/corruption rejection, menu and completion rendering). Full Java 25 Maven/JUnit and interactive testing pending. No Git operations performed on developer repository.
- Next after verification: MySQL persistence and performance analytics.

## Milestone 5 sign-off
Developer confirmed all 56 JUnit tests and manual campaign/adaptive difficulty checks passed. Local Git finalization pending. Milestone 6 authorized.

## Milestone 6 — Database and analytics candidate
- Added immutable attempt records, local session history, optional MySQL JDBC mirror and dashboard (T from world menu). Added eight AnalyticsTest methods; expected total 64 tests.
- Actual verification: Java 21 source compilation and standalone smoke checks passed for action counters, attempt boundaries, serialization, local duplicate handling, aggregation and asynchronous offline persistence. Full Java 25 Maven/JUnit, shaded JAR, live MySQL and GUI verification pending.
- No local developer Git operations performed. Next after verification: Custom Level Editor.


## Milestone 6 sign-off
Developer confirmed all 64 JUnit tests and manual database/analytics checks passed, including live MySQL synchronization, duplicate prevention and persistence. Local Git finalization remains to be performed. Milestone 7 custom level editor authorized.

## Milestone 7 — Custom Level Editor candidate
- Added immutable level objects, strict versioned JSON codec, Swing editor with placement/drag/delete/width/theme and playtest integration using existing engine.
- Added 11 JUnit cases (expected total 75). Java 21 source compilation and 21 standalone checks passed, including a full scripted example route, JSON round-trip/invalid data, hazard collision, headless gameplay rendering and campaign isolation. Java 25 Maven/JUnit, interactive editor and live database regression checks pending.
- No remote operations performed. Next: final visual polish and release after verification.


## Milestone 7 sign-off
Developer confirmed all 75 automated tests and manual Custom Level Editor/JSON checks passed. Git finalization is to be performed locally. Milestone 8 presentation and release candidate authorized.

## Milestone 8 — Release candidate
Original Java2D themed scenery, mascot motion/blink, textured platforms, animated gems, background particles, clickable menu, dark Swing theme, and original synthesized WAV music/effects. F2 toggles audio; music pauses outside active gameplay. Existing physics, persistence and JSON logic retained. Three presentation tests added (78 expected total). Java 21 compilation and headless menu/five-world/custom rendering and all eight WAV decodes passed. Java 25 Maven, real sound playback, native dialog layout and full interactive regression remain pending. No Git operations performed. Public title rights must be checked before distribution.

## Milestone 8 — v1.0.0 sign-off
Developer confirmed all final release checks passed, including 78 automated tests and manual gameplay, audio, arcade UI, MySQL, custom levels and standalone packaging. The final design uses Lilita One and Nunito Sans, themed ability chips and Echo Pad/sealed platform artwork. Version 1.0.0 is prepared; repeat the build and portable package checks before committing, merging, tagging and publishing. Git operations remain local to the developer.
