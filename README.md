# Doodle Jump Adventure

**Version 1.0.0 | Java 25 | Swing | Maven | MySQL (optional)**

An academic single-player vertical arcade-adventure platformer built using Java Swing and Java2D. Explore Classic endless mode and four campaign worlds: Sky Kingdom, Enchanted Forest, Lava Realm and Cosmic Dimension.

## Features

Gravity Switch, Time Rewind, Shadow Clone, dynamic environments, procedural platform generation, adaptive difficulty, player performance analytics and a custom level editor with JSON import/export. Campaign missions combine score and gem objectives; completing stages unlocks the next world. Local progress and analytics work offline, with optional MySQL mirroring.

## Build and run on Windows

Requires JDK 25 and Apache Maven. From the project root in PowerShell, install the arcade fonts if not already present:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/Install-GameFonts.ps1
mvn clean package
java -jar target/doodle-jump-adventure-1.0.0.jar
```

Font installer downloads Lilita One and Nunito Sans with SIL Open Font License notices. The JAR bundles resources at build time. Without the fonts, the application can use system fallback fonts. The release script installs missing fonts automatically.

## Controls

| Key | Action |
|---|---|
| A/D or arrow keys | Move |
| G | Gravity Switch |
| Hold R | Time Rewind |
| C | Shadow Clone |
| Esc | Pause/resume |
| Enter | Restart |
| M | World menu |
| 0–4 | Select world |
| E | Build a level |
| T | My stats |
| F2 | Sound toggle |

Jumping is automatic. Mouse menu selection is supported.

## Testing and distribution

The developer confirmed the 78 JUnit tests and final manual checks passed before v1.0.0 preparation. Repeat verification after updating the version:

```powershell
mvn clean test
powershell -ExecutionPolicy Bypass -File release/Build-Release.ps1
```

The packaging script produces `target/Doodle-Jump-Adventure-v1.0.0.zip` and `target/SHA256SUMS.txt`. Extract the player package separately and run `Launch-Game.cmd` with Java 25 installed.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Custom level editor](docs/CUSTOM_LEVEL_EDITOR.md)
- [Optional MySQL setup](database/setup.md)
- [Release checklist](docs/RELEASE_CHECKLIST.md)
- [Asset credits](docs/ASSET_CREDITS.md)
- [Development history](docs/PROGRESS.md)
- [Changelog](CHANGELOG.md)

Custom playtests do not modify official campaign or analytics. Local save files are stored under the user's `.doodle-jump-adventure` directory. Do not commit database credentials or player history.

Original Java2D graphics and synthesized audio; font credits are documented separately. This independent academic project is not affiliated with the creators of the original Doodle Jump game. Verify naming and distribution rights before public publication.
