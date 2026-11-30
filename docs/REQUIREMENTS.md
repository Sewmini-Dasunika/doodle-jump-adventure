# Requirements
All requirements below are planned, not implemented.

| ID | Functional requirement | Acceptance |
|---|---|---|
| FR01 | Core gameplay: left/right, auto-jump, gravity, platform landing, camera and score | Repeatable movement and landing; scrolling and game over work |
| FR02 | Menu, playing, pause, game over, level complete, editor states | Valid transitions; pause stops simulation |
| FR03 | Gravity Switch | Reverse acceleration and land on appropriate platform side; bounded use |
| FR04 | Time Rewind | Restore recorded state for limited interval without duplication |
| FR05 | Dynamic Environment | World-specific wind, lava, storms or hazards affect gameplay |
| FR06 | Procedural generation | Seeded generation with validated reachable route |
| FR07 | Shadow Clone | Replay movement; interact only with supported objects |
| FR08 | Adaptive difficulty | Bounded, gradual, transparent changes based on performance |
| FR09 | Progress and analytics | Persist sessions and display accurate personal statistics |
| FR10 | Custom level editor | Place/edit objects, validate, save, load and play-test |
| FR11 | Adventure progression | Complete objectives and unlock subsequent stages |
| FR12 | Settings and results | Controls/audio preferences where supported; retry/continue and progress feedback |

## Non-functional requirements
- Responsive Swing UI; no database I/O or blocking work on EDT.
- Bounded rewind history and generated-world resources.
- Testable physics, collisions, validation and analytics independent of Swing.
- Prepared statements, protected credentials, validated file input, transactions where required; password hashing if accounts included.
- Reproducible build, clear documentation, maintainable modules and original/licensed assets.

## Approved initial specifications and controls
- Viewport: `480 x 750` pixels, non-resizable initially; X increases right, Y increases downward; horizontal boundary clamping initially.
- Modes: Classic Mode (initial core gameplay prototype), Adventure Mode (primary product), Custom Mode (later player-created levels).
- Profile scope: single local player profile initially; authentication deferred.
- Controls: `A`/`Left` and `D`/`Right` move; `Esc` pause; planned abilities `G` gravity, `R` rewind, `C` clone (remapping later). Preliminary physics values in `GameConfig` require gameplay testing and balancing.
