# Decision log
## Confirmed context
- D001: Greenfield project. No existing Java Swing game; any earlier source-doc assumption of extending an existing game is superseded.
- D002: Java 21, Swing/Java 2D, Maven, and JUnit 5. Local environment verified (JDK 21.0.12.1, Maven 3.10.0, Git 2.51.0).
- D003: Antigravity Request Review preset selected; no custom terminal allow rules observed.

## Approved baseline decisions (2026-11-30)
- D004: Layered MVC-oriented architecture under base package `com.adventureplatformer`; begin with minimal Milestone 1 packages (`app`, `model`, `controller`, `engine`, `view`) and 9 foundation classes, introducing later packages incrementally.
- D005: Swing `Timer` on EDT using `System.nanoTime()` with a `1/60` s fixed simulation timestep (`60` UPS) and bounded catch-up capped at `3` simulation updates per callback.
- D006: Placeholder rectangle graphics for prototype; original/licensed art later.
- D007: Start with a single local player profile; defer authentication, MySQL/JDBC, and JSON dependencies until their respective milestones.
- D011: Maven identity `com.adventureplatformer:doodle-jump-adventure:0.1.0-SNAPSHOT`, Java 21, UTF-8, `jar` packaging with main class `com.adventureplatformer.app.Main`.
- D012: Initial gameplay viewport `480 x 750` pixels (non-resizable initially), X-right / Y-down coordinate system, separated world and screen coordinates, horizontal boundary clamping initially, and vertical camera scrolling.
- D013: Swing Key Bindings for keyboard input, clearing held input flags and pending pause requests on focus loss; swept vertical collision checks planned for platform landings; read-only `paintComponent`.
- D014: Configurable preliminary physics values (`32 x 40` player, `260` px/s horizontal speed, `1500` px/s^2 gravity, `-650` px/s bounce velocity, `90 x 14` standard platform) subject to gameplay balancing in Milestone 2+.
- D015: Gameplay mode roadmap: Classic Mode (initial core prototype), Adventure Mode (primary product), Custom Mode (later player-created levels).
- D016: Local Git repository with `main` as the stable branch and `feature/foundation` for Milestone 1 work; `.gitignore` tracks `.env.example` exception; no remote or GitHub push until approved.

## Provisional decisions requiring future review
- D008: Use PDF's 16-week schedule adapted to new development; blueprint supplies detail. Schedule not guaranteed.
- D009: Start rewind with player-only snapshots and expand deliberately; define non-rewindable rewards and energy.
- D010: Private GitHub repository later; exact multi-branch workflow beyond `main` and `feature/foundation` pending.

## Open decisions
Game title for public release, display scaling/clipping mitigation if needed, physics tuning/balancing, Gravity Switch energy/cooldown, rewind world-state policy, account/login model if added later, campaign stage scope, JSON schema and parser dependency, final DB schema, asset licensing, and release packaging.

Record future decisions with date, alternatives, rationale, consequences and approval status.
