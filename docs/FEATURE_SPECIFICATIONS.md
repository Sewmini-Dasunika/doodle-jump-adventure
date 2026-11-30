# Feature specifications
## Core prototype
Start with rectangle placeholders, a player, standard platforms, automatic bounce on landing, horizontal controls, vertical camera, score and game-over/restart. Add moving, breakable, disappearing, spring and ability-triggered platforms incrementally.

## 1. Gravity Switch
Reverse vertical acceleration; support underside landing under reversed gravity. Define energy/cooldown, boundary handling and visual indicator. Test normal/reversed collisions and blocked activation when depleted.

## 2. Time Rewind
Use bounded Deque of immutable snapshots: position, velocity, gravity, relevant status. Target 3–5 seconds (proposed). Restore newest to oldest while activated; stop on release, empty history or exhausted energy. Start with player-only rewind; explicitly define camera, hazards, collectibles, timers and score policies before expanding. Avoid duplicate rewards and refund loops. Test exact restoration and history capacity.

## 3. Dynamic Environment
Independent systems for wind, rising lava, storms and falling rocks. Moving/disappearing platforms have their own behavior. Keep rendering separate from simulation. Test predictable changes and pause behavior.

## 4. Procedural Level Generation
Seeded generator selects positions/types within physics reach; validate a route before accepting a segment. Use a safe fallback for failed generation. Place hazards and collectibles after defining the safe path; test many fixed seeds. Moving platforms and ability-dependent paths require additional validation.

## 5. Shadow Clone
Record recent positions/actions; replay via a temporary ghost with bounded lifetime. Clone can activate designated switches, not collect rewards or collide with player unless later approved. Example: hold a switch while player reaches locked platform. Test playback and cleanup.

## 6. Adaptive Difficulty
Rule-based recent performance: falls, progress, successful jumps, time or ability usage. Adjust future gaps/hazards within safe limits; use bounded levels and gradual changes. Example thresholds of three failures/successes are illustrative, not final. Show feedback; never invalidate an existing route.

## 7. Player Performance Analytics
Record score, duration, height, falls, collectibles, ability usage, stage completion. Show totals, best/average score, completion rate and recent score trends from persisted data. Verify values across restart and handle database errors.

## 8. Custom Level Editor
Canvas, palette, placement/deletion/drag, properties, theme, spawn, goal, hazards, collectibles. Validate before save/play; use versioned JSON and optional DB metadata. Reject malformed, out-of-bounds and unreachable layouts. Reuse gameplay engine for play-test; ensure editing state is preserved.

## Integrated mission example
Lava Realm: rising lava, gravity route, rewind after missed jump, clone holding a switch. Generated layouts and bounded adaptive challenge provide replay value. Integrate only after individual features are tested.
