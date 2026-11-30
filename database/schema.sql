-- Run as a MySQL administrator. Application credentials are configured separately.
CREATE DATABASE IF NOT EXISTS doodle_jump CHARACTER SET utf8mb4;
USE doodle_jump;
CREATE TABLE IF NOT EXISTS players (
  player_id INT PRIMARY KEY, display_name VARCHAR(100) NOT NULL
);
CREATE TABLE IF NOT EXISTS game_sessions (
  session_id CHAR(36) PRIMARY KEY, player_id INT NOT NULL,
  ended_at VARCHAR(40) NOT NULL, world VARCHAR(20) NOT NULL, outcome VARCHAR(20) NOT NULL,
  score INT NOT NULL, duration_ms BIGINT NOT NULL, gems INT NOT NULL,
  landings INT NOT NULL, falls INT NOT NULL, gravity_switches INT NOT NULL,
  rewinds INT NOT NULL, clones INT NOT NULL, difficulty_changes INT NOT NULL,
  FOREIGN KEY (player_id) REFERENCES players(player_id), INDEX(player_id, ended_at)
);
CREATE TABLE IF NOT EXISTS world_progress (
  player_id INT PRIMARY KEY, completed_worlds INT NOT NULL,
  FOREIGN KEY(player_id) REFERENCES players(player_id)
);
