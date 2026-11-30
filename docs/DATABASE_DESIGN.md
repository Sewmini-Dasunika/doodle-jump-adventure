# Preliminary database design
Not implemented; MySQL/JDBC deferred until weeks 10–11. Final schema depends on approved profile/account scope.

| Table | Candidate fields |
|---|---|
| users | user_id PK, username unique, email/password_hash if accounts, created_at |
| game_sessions | session_id PK, user_id FK, score, duration_ms, height_reached, falls, collectibles, rewind_count, gravity_switch_count, played_at |
| worlds | world_id PK, name, unlock requirements |
| level_progress | user_id FK, world/level reference, completion, best score |
| custom_levels | level_id PK, user_id FK, title, theme, relative file_path, created_at, updated_at |
| level_results | result_id PK, session_id FK, level reference, completion_status |
| player_statistics | optional aggregate cache keyed by user_id |

Optional later: player_profiles, achievements, player_achievements, game_settings. Decide level identifiers and foreign keys before DDL; do not use ambiguous polymorphic IDs without an explicit design.

## Integrity and security
PreparedStatement; transactions for related updates; close JDBC resources; no credentials in source control. BCrypt if login included. Validate scores and duration. Derive analytics from sessions initially to avoid inconsistent aggregate caches. Work off EDT. Store custom layouts in versioned JSON with metadata in DB; use safe relative paths and validate imports.

## Planned verification
Session insert/read, restart persistence, aggregation, foreign key rejection, connection failure, rollback and invalid input. No real credentials or SQL schema generated yet.
