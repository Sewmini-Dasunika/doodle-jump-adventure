# Milestone 6 database design
Single local profile, no authentication UI. MySQL is an optional JDBC mirror; local session history and campaign save remain authoritative. Setup: `database/setup.md`; DDL: `database/schema.sql`.

| Table | Responsibility |
|---|---|
| players | Single local player (ID 1) |
| game_sessions | Immutable attempt record with UUID primary key, world, outcome, score, active duration, gems, landings, falls, accepted gravity switches, successful rewind episodes, accepted clones, difficulty changes |
| world_progress | Monotonic count of sequentially completed adventure worlds |

Ability usage and performance counters are stored in the session row, avoiding redundant tables. Custom level metadata is deferred to milestone 7. Aggregates are calculated on demand, not cached as database rows. All inserts are prepared statements and related writes are transactional; repeated UUID inserts are idempotent. Credentials are read from environment variables only; database operations run on a serial background executor. Local history is append-only and malformed rows are skipped with diagnostics. This version is intended for one running instance and one player; no database import or multi-user support. SQL DDL and live JDBC integration require local verification.
