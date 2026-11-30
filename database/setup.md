# MySQL setup (optional for gameplay)
Use an existing MySQL 8.x server or install MySQL Server separately. Workbench is an optional client, not the server.

1. Connect to your local server as an administrator and execute `database/schema.sql` in Workbench or the mysql CLI.
2. Create a dedicated local application account. Replace the example password with a strong private password before executing these statements. Never commit the real password:

```sql
CREATE USER 'doodle_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_YOUR_PRIVATE_PASSWORD';
GRANT SELECT, INSERT, UPDATE ON doodle_jump.* TO 'doodle_app'@'localhost';
```

If the account already exists, use its existing credentials or change them deliberately via ALTER USER. Do not grant global privileges or use root from the game.

3. In the VS Code PowerShell session, set environment variables (the password is entered interactively and not put into command history):

```powershell
$env:DOODLE_DB_URL = 'jdbc:mysql://localhost:3306/doodle_jump'
$env:DOODLE_DB_USER = 'doodle_app'
$secret = Read-Host 'MySQL application password' -AsSecureString
$env:DOODLE_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
mvn clean package
java -jar target/doodle-jump-adventure-0.1.0-SNAPSHOT.jar
```

These variables are session-local. For a remote database use verified TLS and a restricted account; do not expose the database publicly. The local fallback needs no credentials. Connector/J is included in the shaded executable JAR. When closing the game, the background executor drains queued writes; an unreachable DB can delay process exit. Clear the password from your shell when finished using `Remove-Item Env:DOODLE_DB_PASSWORD`.

4. Play a run, then press M (or restart after game over). From the world menu press T, then Sync / refresh. Check status. Query from a SQL client:

```sql
USE doodle_jump;
SELECT world, outcome, score, duration_ms, gems FROM game_sessions ORDER BY ended_at DESC;
SELECT COUNT(*) AS games, MAX(score) AS highest, AVG(score) AS average_score FROM game_sessions;
SELECT * FROM world_progress;
SELECT SUM(gravity_switches), SUM(rewinds), SUM(clones) FROM game_sessions;
```

5. Test offline mode by closing the game and removing DOODLE_DB_URL from the shell, then relaunching. Play and finish another run. Restore the URL and relaunch or refresh; the local history is mirrored using stable UUIDs. Repeated synchronization must not duplicate rows. SQL schema and actual connection have not been verified against a live server in the preparation environment.

Local history lives at `~/.doodle-jump-adventure/sessions.tsv`. Existing campaign progress remains in `campaign.txt`. Analytics counts only new attempts after installation, not historical runs that were never recorded. Local data is authoritative; this release does not restore from MySQL onto another machine or support simultaneous instances. A game-over attempt remains open for rewind rescue and is finalized on restart, menu return, or exit; successful missions finalize immediately. Abandoned attempts count in totals and adventure completion denominator. Active time counts fixed simulation and successful rewind steps, not pause or menu time. Falls count transitions to game over, including those rescued. Collectibles are existing gems, not a new coin currency. The dashboard computes aggregates from local history; SQL queries above provide equivalent database reporting. Each sync currently mirrors the full in-memory history; intended for small single-player histories.
