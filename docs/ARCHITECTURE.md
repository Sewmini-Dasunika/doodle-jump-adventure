# Architecture (Milestone 1 Approved; Later Layers Provisional)
Layered MVC-oriented desktop application under base package `com.adventureplatformer`. Start small; introduce packages when needed, not empty classes for every future feature.

```mermaid
flowchart TD
  Input[Input controller] --> Loop[Game loop]
  Loop --> Systems[Physics and game systems]
  Systems --> Model[Game model]
  Model --> View[Swing rendering]
  Loop --> Services[Session and level services]
  Services --> DAO[JDBC DAO / JSON storage]
```

## Packages under `com.adventureplatformer`
### Milestone 1 active packages (approved)
| Package | Classes / Responsibilities |
|---|---|
| `app` | `Main` — EDT startup, `JFrame` setup, focus/close lifecycle, display bounds check |
| `model` | `GameConfig`, `GameModeState`, `SimulationState` — baseline constants and foundation state |
| `controller` | `InputState`, `InputBinder` — Swing Key Bindings, overlapping movement & edge-triggered pause state |
| `engine` | `FixedStepLoop`, `SwingGameLoop` — `1/60` s fixed timestep, max 3 catch-up steps, Swing `Timer` + `System.nanoTime()` |
| `view` | `GamePanel` — `480 x 750` read-only `Graphics2D` debug/placeholder rendering |

### Deferred packages (introduced in later milestones)
| Package | Responsibilities / candidates |
|---|---|
| `abilities` | `GravitySwitch`, `TimeRewind`, `ShadowClone` |
| `environment` | `WindEffect`, `RisingLava`, `StormEffect` |
| `generation` | `LevelGenerator`, `LevelValidator` |
| `service` | `DifficultyService`, `AnalyticsService`, session/progress management |
| `editor` | Editor controller, `LevelSerializer` |
| `dao` / `database` | JDBC DAO, connection management |

## Simulation and UI
- Initial viewport: `480 x 750` pixels, non-resizable initially; X increases right, Y increases downward; world coordinates kept separate from screen coordinates.
- Swing `Timer` on EDT drives `FixedStepLoop` (`1/60` s fixed timestep, `System.nanoTime()` elapsed measurement, clamped delta, max 3 simulation updates per callback, pause halts advancement and resets accumulator).
- Swing Key Bindings (`InputMap`/`ActionMap`) record pressed/released states (supporting overlapping keys such as `A` + `Left`) and suppress pause auto-repeat; `WindowFocusListener` clears held inputs and pending pause requests on focus loss.
- Render using `paintComponent`/`Graphics2D`, never mutate game state during painting.
- Swept vertical collision checks will be used for platform landings in Milestone 2+.
- Use `SwingWorker`/executor for blocking I/O in later milestones, returning UI updates to EDT.

## Design patterns
State for modes, Strategy for variable behavior, Factory for platform creation if useful, DAO for persistence. Do not apply patterns without a clear need. Prefer simple composition.

## Maven structure
`src/main/java`, `src/main/resources`, `src/test/java`, `pom.xml`. Coordinates: `com.adventureplatformer:doodle-jump-adventure:0.1.0-SNAPSHOT` (`jar` packaging, UTF-8, Java 25 compiler target, JUnit 5 test dependency only initially). Database and JSON dependencies are deferred until their respective milestones.


## Classic Mode
`ClassicGame` owns Player, Platform list, Camera, PlatformGenerator, and score. `PhysicsEngine` applies movement and gravity and delegates swept landing detection to `CollisionManager`. `SwingGameLoop` advances the game on fixed simulation steps and coordinates lifecycle; `GamePanel` reads the world and renders it without mutation. The world model does not depend on Swing.

## Special abilities candidate
AbilitySystem owns energy, cooldowns, gravity and bounded PlayerHistory; PlayerSnapshot is immutable, ShadowClone replays a copied chronological sequence. ClassicGame coordinates ability requests, camera restore, retention of static platforms and CloneSwitch gate collision. PhysicsEngine and CollisionManager support both gravity directions and platform face types. SwingGameLoop samples requests at fixed steps, handles game-over rewind and pauses timers. GamePanel remains read-only and renders ability meters, ghost, trigger and gate. No new runtime dependencies.

## World systems (Milestone 4 candidate)
`World` defines immutable tuning. `PlatformGenerator` uses `Reachability` for a static safe route. `DynamicPlatform` owns optional moving/fading surfaces; `EnvironmentSystem` owns forward time, wind and hazards. `ClassicGame` coordinates these with abilities. `InputState`/`InputBinder` carry menu requests; `SwingGameLoop` processes them on the EDT and freezes simulation in menus. `GamePanel` reads world state to render themes and hazards. No persistence yet.


## Milestone 5 additions
ClassicGame coordinates Mission, Gem, CampaignProgress and DifficultyManager. PlatformGenerator accepts a difficulty tier while retaining Reachability checks. ProgressStore handles versioned local file persistence outside the EDT; Main owns the single save worker. GamePanel reads mission and lock state and renders completion without mutations. UI world selection uses trySelectWorld; selectWorld remains an unrestricted setup method for engine tests.

## Milestone 7 candidate — custom levels
The `custom` package owns immutable `CustomLevel` and strict `LevelJson` codec; `view.LevelEditorDialog` owns mutable draft/UI. Main opens the editor on E from menu and stops the simulation timer while modal. A validated immutable snapshot is passed to `ClassicGame.startCustom`, which reuses movement/collisions/abilities, disables generation/pruning and excludes official session/progress writes. `GamePanel` renders hazards and goal.
