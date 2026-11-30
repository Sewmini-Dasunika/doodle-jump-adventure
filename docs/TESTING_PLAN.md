# Testing plan
JUnit 5 for pure game logic; manual Swing testing; database integration tests against a dedicated test database later. Record actual results and environment in progress records.

| Area | Planned cases |
|---|---|
| Physics | acceleration, jump apex, fixed timestep, horizontal boundaries |
| Collision | downward landing, underside landing, missed platform, high velocity crossing |
| Game states | pause/resume, restart, game over, completion |
| Rewind | bounded history, exact state restoration, empty history, no duplicate rewards |
| Clone | sequence replay, designated switches, lifetime cleanup |
| Environment | wind/lava effects, timing and pause |
| Generation | deterministic seeds, reachable route, invalid layouts, fallback |
| Difficulty | thresholds, lower/upper limits, no invalid gaps |
| Persistence | CRUD, rollback, invalid data, outage, restart |
| Analytics | totals, averages, empty history and completion rate |
| Editor | placement, invalid objects, JSON round trip, malformed input, playable route |
| Performance | responsive UI, bounded history and world objects, no I/O on EDT |

Build gate after initialization: `mvn clean test`; manually launch and verify affected behavior. Milestone 2: developer confirmed 27 tests and manual checks passed. Milestone 3: 11 additional JUnit tests supplied; Java 25 execution pending.

Milestone 3 manual checks: G toggle/energy/underside bounce, R exact rewind and exhaustion/release, C replay and purple trigger/gate, pause freezes ability timers, focus loss clears R, game-over recovery and Enter resets resources.
