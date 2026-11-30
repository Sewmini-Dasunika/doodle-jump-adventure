# Project context
## Goal
Build a new desktop 2D vertical adventure platformer that demonstrates game programming, software engineering and persistent data management. Retain the familiar auto-jumping gameplay concept, not an existing implementation.

## Scope
Single player starting with a single local player profile; gameplay modes progress from Classic Mode (initial core prototype) to Adventure Mode (primary product: stages, missions, collectibles, checkpoints where appropriate) and Custom Mode (later player-created levels). Eight features: Gravity Switch, Time Rewind, Dynamic Environment, Procedural Level Generation, Shadow Clone, Adaptive Difficulty, Player Performance Analytics and Custom Level Editor.

Proposed worlds: Sky Kingdom (basic movement/gravity), Enchanted Forest (changing platforms), Lava Realm (rising lava/time challenges), Cosmic Dimension (combined abilities). Complete one polished world before expanding.

Out of scope initially: multiplayer, cloud sync, mobile, external game engines, ML-based difficulty. Accounts/authentication and advanced achievements are deferred/optional pending approval.

## Stack
Java 21, Swing, Java 2D, Maven, JUnit 5, Git/GitHub; MySQL/JDBC and JSON deferred until their milestones. BCrypt only if accounts are later implemented.

## Sources and precedence
Based on Doodle_Jump_Adventure_Project_Proposal.pdf and The-Adventure-Platformer-Game.txt. Superseded assumption: earlier references to extending an existing game do not apply—this is a completely new greenfield project. The PDF milestone timing is used as the baseline; detailed mechanics from the blueprint supplement it. Unresolved design choices are recorded in DECISIONS.md. Neither source proves implementation exists.
