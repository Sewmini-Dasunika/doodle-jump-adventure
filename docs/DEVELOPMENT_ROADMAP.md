# Roadmap
Planning estimate: 16 development weeks, 3 hours/day, 7 days/week (336 hours), excluding initial preparation. Greenfield development schedule (any earlier source-doc reference to extending an existing game is superseded); revisit after prototype.

| Weeks | Milestone | Exit criteria |
|---|---|---|
| 1–2 | Foundation (Milestone 1) | Maven build, application window (`480 x 750`), fixed-step loop, input bindings, foundation debug view, basic tests, local Git baseline |
| 3–4 | Core gameplay (Classic Mode prototype) | Movement, bounce, swept collisions, camera, platforms, score, pause/restart |
| 5–6 | Abilities | Gravity Switch, rewind, clone demonstrated separately |
| 7–8 | World systems | Dynamic environment, seeded reachable generation, initial adventure progression |
| 9 | Adaptive difficulty | Bounded rules and fair transitions |
| 10–11 | Persistence/analytics | MySQL/JDBC sessions and accurate dashboard |
| 12–13 | Editor | Validated JSON save/load and play-test |
| 14 | Integration | Menus, HUD, results, settings, one polished world |
| 15 | Testing | Regression, unit, integration, performance and bug fixes |
| 16 | Release | UML, README, database docs, screenshots, demo, runnable package |

Daily pattern: 30 min planning/learning, 2 h implementation, 30 min verification and commit. Test throughout, not only week 15. Expand worlds only if core milestones remain stable.

Next: Milestone 3 — special abilities. Classic Mode tests and manual checks confirmed; Git release pending locally.


## Accelerated Milestone 5
Campaign and adaptive difficulty implementation supplied; local verification pending. Remaining batches: database and analytics, custom level editor, final integration and visual polish.
