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

## Milestone 4 candidate checks
Run `mvn clean package` (47 expected tests). Select all five modes using 0–4, verify M returns to the menu and new selection resets state. Verify moving/fading platforms, wind, lava after five seconds, rock warnings and collisions, cosmic storm visibility, ability behavior in each world, pause and rewind clock policy, game over and restart. Test sustained climbing and report unreachable or unfair hazard combinations. Local path validation is not proof of hazard-free gameplay.


## Milestone 5 regression verification
Run Java 25 `mvn clean package` (expected 56 tests). CampaignTest covers unlock order, score/gem conjunction, save round trip and corruption, bounded difficulty, route feasibility, locked menu selection, no duplicate gems during rewind, mission completion/freeze. Manually complete Sky, verify Forest unlocks, relaunch and verify persistence; repeat all four worlds. Verify Classic remains endless, pause/restart, all abilities, difficulty changes and no existing platform geometry changes. Check terminal for save errors.
