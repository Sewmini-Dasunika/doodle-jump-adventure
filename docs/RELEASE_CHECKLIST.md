# Release candidate verification
- Java 25 `mvn clean package`: expect 78 tests, zero failures/errors/skips.
- Play Classic and all four worlds, verify physics and hazards, pause/restart, abilities, campaign unlocking and persistence.
- Verify animation, readable HUD, mouse/keyboard menu, F2 mute, music stops on pause/menu, all effects, no audio-device crash.
- Verify editor native layout, JSON import/export and custom playtest; analytics offline and MySQL synchronization/duplicates.
- Run `powershell -ExecutionPolicy Bypass -File release/Build-Release.ps1` from project root (process-local execution policy only), inspect target release archive and launch from extracted directory with Java 25.
- Do not include credentials or real player history; confirm naming rights before any public distribution. Tag only after passing checks.

Known limitations: simple synthesized loop and vector art, no bundled JRE/installer, audio hardware playback not tested in headless environment, static reachability is not full hazard avoidance, custom levels have no automatic hazards or custom clone triggers. No gameplay balancing changes in this batch.

## v1.0.0 sign-off and publication
The developer reported all final release checks passed before the version update. Repeat `mvn clean package` (78 tests, zero failures/errors/skips), launch `target/doodle-jump-adventure-1.0.0.jar`, verify fonts and window title, and run `release/Build-Release.ps1`. Extract and launch the resulting v1.0.0 ZIP separately. Inspect assets for credentials and verify checksum. Commit on feature/final-release, merge into main, rebuild, tag v1.0.0 and publish the ZIP and SHA256SUMS.txt on GitHub after verification. Publication is not yet performed.
