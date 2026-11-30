# Decision log
## Confirmed context
- D001: Greenfield project. No existing Java Swing game; any earlier source-doc assumption of extending an existing game is superseded.
- D002: Initial baseline: Java 21, Swing/Java 2D, Maven, and JUnit 5. The Java baseline was upgraded to Java 25 by D018; the initial environment verification recorded JDK 21.0.12.1, Maven 3.10.0, and Git 2.51.0.
- D003: Antigravity Request Review preset selected; no custom terminal allow rules observed.

## Approved baseline decisions (2026-11-30)
- D004: Layered MVC-oriented architecture under base package `com.adventureplatformer`; begin with minimal Milestone 1 packages (`app`, `model`, `controller`, `engine`, `view`) and 9 foundation classes, introducing later packages incrementally.
- D005: Swing `Timer` on EDT using `System.nanoTime()` with a `1/60` s fixed simulation timestep (`60` UPS) and bounded catch-up capped at `3` simulation updates per callback.
- D006: Placeholder rectangle graphics for prototype; original/licensed art later.
- D007: Start with a single local player profile; defer authentication, MySQL/JDBC, and JSON dependencies until their respective milestones.
- D011: Initial Maven setup: `com.adventureplatformer:doodle-jump-adventure:0.1.0-SNAPSHOT`, Java 21, UTF-8, `jar` packaging with main class `com.adventureplatformer.app.Main`. Java target superseded by D018.
- D012: Initial gameplay viewport `480 x 750` pixels (non-resizable initially), X-right / Y-down coordinate system, separated world and screen coordinates, horizontal boundary clamping initially, and vertical camera scrolling.
- D013: Swing Key Bindings for keyboard input, clearing held input flags and pending pause requests on focus loss; swept vertical collision checks planned for platform landings; read-only `paintComponent`.
- D014: Configurable preliminary physics values (`32 x 40` player, `260` px/s horizontal speed, `1500` px/s^2 gravity, `-650` px/s bounce velocity, `90 x 14` standard platform) subject to gameplay balancing in Milestone 2+.
- D015: Gameplay mode roadmap: Classic Mode (initial core prototype), Adventure Mode (primary product), Custom Mode (later player-created levels).
- D016: Local Git repository with `main` as the stable branch and `feature/foundation` for Milestone 1 work; `.gitignore` tracks `.env.example` exception; no remote or GitHub push until approved.
- D017: Milestone 1 pinned Maven toolchain (`junit-jupiter:5.11.4`, `maven-clean-plugin:3.4.0`, `maven-resources-plugin:3.3.1`, `maven-compiler-plugin:3.13.0`, `maven-surefire-plugin:3.5.2`, `maven-jar-plugin:3.4.2`) and `FixedStepLoop` safety policy (ignore non-finite or `<= 0` elapsed deltas without altering valid fractional accumulator; reset accumulator on pause/resume). Approved 2026-11-30.
- D018: Upgrade the project runtime/compiler target from Java 21 to Java 25 LTS. Keep Swing, Java 2D, Maven, JUnit 5, existing dependencies, and architecture unchanged. Set `maven.compiler.release` to 25 and align project guidance/documentation; verify with JDK 25 and regression tests. Approved by the explicit Java runtime upgrade request on 2026-11-30.

## Provisional decisions requiring future review
- D008: Use PDF's 16-week schedule adapted to new development; blueprint supplies detail. Schedule not guaranteed.
- D009: Start rewind with player-only snapshots and expand deliberately; define non-rewindable rewards and energy.
- D010: Private GitHub repository later; exact multi-branch workflow beyond `main` and `feature/foundation` pending.

## Technical debt and Milestone 2+ follow-ups (2026-11-30 review)
- TD-01 (**High priority — Milestone 2 Step 1, before player movement**): `InputBinder` uses exact-modifier Swing `KeyStroke` specs (`"pressed A"`, `"released A"`, etc.), so releasing a movement key while `Shift`/`Ctrl`/`Alt` is held can miss the release event. Resolve at the beginning of Milestone 2 before implementing player movement.
- TD-02 (Low): `GamePanel` allocates `new Font(...)` objects on each `paintComponent` repaint; cache them as `private static final Font` constants when expanding Milestone 2 rendering.
- TD-03 (Low): `FixedStepLoop.STEP_EPSILON` (`1e-9`) is absolute rather than scaled relative to `fixedDtSeconds`; scale from `fixedDtSeconds` if arbitrary small timesteps are ever introduced.
- TD-04 (Informational): `SwingGameLoop` calls `panel.repaint()` on every tick even when `PAUSED` and passes `false` directly to `FixedStepLoop.stepFrame` while handling pause reset separately; consider idle repaint optimization and unified pause parameter passing in Milestone 2+.
- TD-05 (Informational): `.gitignore` narrowed from blanket `*credentials*` to explicit secret/config patterns (`credentials`, `credentials.*`, `*credentials*.{json,properties,yml,yaml,xml,txt,conf,ini,env}`, `*.secret`, `*.secrets`, `secrets/`) so legitimate Java classes are not ignored.

## Open decisions
Game title for public release, display scaling/clipping mitigation if needed, physics tuning/balancing, Gravity Switch energy/cooldown, rewind world-state policy, account/login model if added later, campaign stage scope, JSON schema and parser dependency, final DB schema, asset licensing, and release packaging.

Record future decisions with date, alternatives, rationale, consequences and approval status.

### TD-01 — Modifier-Sensitive Keyboard Release Resolution

**Status:** Resolved

**Date:** 2026-11-30

**Milestone:** M2.1 — Classic Mode Core Gameplay

**Problem:**

The original Swing Key Bindings matched exact keyboard modifier masks. Releasing a movement key while Shift, Ctrl, Alt or another modifier was held could cause the release event to be missed, leaving the movement state incorrectly active.

**Decision:**

Retain the existing Swing InputMap and ActionMap architecture and register key release bindings for every combination of the following keyboard modifiers:

- Shift
- Ctrl
- Alt
- Meta
- AltGraph

**Rationale:**

This approach resolves the stuck-input issue without introducing global keyboard listeners, additional dependencies or major architectural changes.

Normal key press bindings remain unchanged to avoid unintentionally activating movement during keyboard shortcuts.

**Implementation:**

- Modified `InputBinder.java`.
- Added `InputBinderTest.java`.
- Preserved the existing `InputState.java` implementation.

**Verification:**

- Regression tests cover modified key releases, overlapping movement inputs and Escape key reactivation.
- All manual keyboard regression tests passed.

**Consequences:**

- Improved reliability of player movement input.
- Existing application architecture preserved.
- Future gameplay abilities can follow the same input-binding strategy where appropriate.

### Classic Mode candidate decisions
- Retain fixed 60 UPS and existing baseline physics values.
- Standard platforms are one-way; swept feet crossing selects the first landing surface.
- Seeded baseline generation uses 65–95 px vertical and at most 75 px horizontal gaps; this is conservative geometry, not a full adventure reachability validator.
- Camera moves upward only; score is maximum height in pixels above spawn. Enter restarts the same seeded layout after game over.
- Placeholder Java2D graphics; no new runtime dependencies.
- Final gameplay balancing and approval remain pending.

## Milestone 3 candidate decisions
- G toggles gravity; standard platforms are two-sided relative to gravity, with explicit top-only/bottom-only support. Reversed energy lasts 120 fixed steps; normal recharge 0.25 units/step; reactivation cooldown 30 forward steps. Existing velocity is retained when gravity changes.
- R consumes one energy unit and one history frame per step. History/energy capacity 180 steps, normal recharge 0.25/step when R is released. Rewind restores player kinematics, gravity (unless depleted), and camera; never refunds resources or peak score, cancels clone, freezes cooldowns and discards future history. Static generated platforms and generator frontier stay intact; prune below oldest retained camera. Exhaustion requires release before reuse. Game over is recoverable while history/energy remain.
- C copies up to 180 recent player snapshots, requires 15 frames, one active ghost, 300 forward-step cooldown. Non-physical ghost may activate only designated trigger; optional spawn gate demonstration does not block the baseline generated route.
- Ability timings are prototype tuning choices, subject to playtesting; no new dependencies. Future world state/collectibles/hazards and full puzzle design require separate integration decisions.

## Milestone 3 verification
Developer confirmed the special ability candidate passed automated and manual checks; retain player-only rewind and non-refundable resources as the baseline.

## Milestone 4 baseline decisions
- All worlds selectable immediately for testing; M abandons current run. Classic remains the abilities-enabled baseline.
- Static platforms form a validated ordinary-gravity route; optional moving platforms oscillate horizontally, disappearing platforms return after two forward seconds. Moving surfaces use per-step positions, not continuous relative-motion sweeps.
- Reachability uses discrete vertical integration with conservative center-to-center horizontal travel, an 8px margin and worst-case wind. Twelve attempts then a checked vertical fallback. This is local geometric feasibility, not a full-game solver.
- Wind contributes horizontal velocity; lava rises at 24px/s after a five-second grace period; rock warning precedes falling rock; Cosmic storms dim visibility. Rock path is viewport-relative; hazards are not included in reachability validation.
- Environment clock and dynamic platform state freeze during successful rewind but are not restored; player may rewind into a hazard and must escape or retry. Restart resets all world state and repeats the seed. No extra dependencies.


## Milestone 4 sign-off
Developer confirmed all 47 automated tests and manual world checks passed. Local Git finalization pending. Milestone 5 authorized.


## Milestone 5 provisional decisions
- Adventure missions require score/gems: Sky 1000/3, Forest 1500/4, Lava 2000/5, Cosmic 2500/6. Rewards are next-world unlocks. Classic remains endless. All stages remain generated routes rather than handcrafted destinations. No inventory/currency economy yet.
- Every second generated static adventure platform carries a gem. Player overlap collects it; ghost cannot collect. Rewind preserves collected gems and peak score to avoid duplication. Missed gems can be replaced by collecting later generated gems. Completion freezes gameplay and M returns to menu.
- Adaptive difficulty begins NORMAL; five consecutive new highest static landings increase one tier; two consecutive falls or distinct successful rewind episodes decrease one tier. Opposing signals reset the streak. Tiers EASY/NORMAL/HARD use platform widths 110/90/80 and baseline gap/shift offsets -12/0/+8. Only future geometry changes. Difficulty carries through same-world retry, resets when switching worlds, and is not persisted. Hazard frequency remains world-specific. Geometric validation does not prove hazard avoidance.
- Single-profile local save version v1 stores number of sequentially completed worlds (0–4). Load occurs before EDT starts; writes use a single worker and temporary file replacement. Missing/invalid save starts at zero; invalid read/write logs error. No cross-process locking or database integration yet.

## Milestone 5 sign-off
Developer confirmed all campaign and adaptive difficulty tests passed. Milestone 6 database and analytics authorized.

## Milestone 6 candidate decisions
Use a single local profile, local TSV history with UUIDs and optional MySQL mirror via Connector/J. Keep campaign.txt authoritative. Count new attempts finalized on completion or leaving/restarting/closing, including abandoned runs; game-over can be rescued before finalization. Count successful rewind episodes and ability activations, not rejected inputs. No historical backfill, multi-user login or database import. Dashboard aggregates local records and provides a recent-ten score chart; SQL reporting queries included. Database schema is deliberately three tables, with metrics on session rows. Use environment credentials and background JDBC operations. Actual live DB verification pending.


## Milestone 6 sign-off
Developer confirmed all 64 JUnit tests and manual database/analytics checks passed, including live MySQL synchronization, duplicate prevention and persistence. Local Git finalization remains to be performed. Milestone 7 custom level editor authorized.

## Milestone 7 candidate decisions
- Finite 480 x 1500 canvas, 200 objects maximum; version 1 integer-coordinate JSON, bounded strict parser, no extra dependencies. Spawn and goal anchored to static platform centers; ordinary downward landing on goal completes; gems optional. Theme is visual only, explicit rectangular hazards are lethal. Existing moving/fading platforms optional. Static route validation does not prove hazard avoidance or dynamic timing. Draft retained in memory; JSON required for persistence across restarts. Custom playtest excludes campaign/analytics updates and demo clone switch; G/R/C remain available. DB metadata and custom clone switch placement deferred.


## Milestone 7 sign-off
Developer confirmed all 75 automated tests and manual Custom Level Editor/JSON checks passed. Git finalization is to be performed locally. Milestone 8 presentation and release candidate authorized.

## Milestone 8 — Release candidate
Original Java2D themed scenery, mascot motion/blink, textured platforms, animated gems, background particles, clickable menu, dark Swing theme, and original synthesized WAV music/effects. F2 toggles audio; music pauses outside active gameplay. Existing physics, persistence and JSON logic retained. Three presentation tests added (78 expected total). Java 21 compilation and headless menu/five-world/custom rendering and all eight WAV decodes passed. Java 25 Maven, real sound playback, native dialog layout and full interactive regression remain pending. No Git operations performed. Public title rights must be checked before distribution.

## Milestone 8 — v1.0.0 sign-off
Developer confirmed all final release checks passed, including 78 automated tests and manual gameplay, audio, arcade UI, MySQL, custom levels and standalone packaging. The final design uses Lilita One and Nunito Sans, themed ability chips and Echo Pad/sealed platform artwork. Version 1.0.0 is prepared; repeat the build and portable package checks before committing, merging, tagging and publishing. Git operations remain local to the developer.
