# SlimyMusic

A simple local music player for Android built with Jetpack Compose, Material 3, and Media3 (ExoPlayer). It scans audio files on your device and lets you browse by album, artist, or song, search your library, play in the background, and tweak the theme (system/light/dark and dynamic color).

## Deploying

Requires a device or emulator running **Android 16 (API 36)** or higher (built against API 37).

- **Android Studio:** Open the project, let Gradle sync, select a device, and hit **Run**.

Grant the audio media permission on first launch so the app can find your music.

## Project structure

Code lives in `app/src/main/java/com/monz/slimymusic/`:

| Folder | What goes there |
| --- | --- |
| `data/` | The song, album and artist models, search rules, and everything that reads or saves data |
| `playback/` | The background playback service |
| `ui/` | The app frame: top bar, navigation bar and tab switching |
| `ui/library/` | The Songs, Albums and Artists tabs |
| `ui/player/` | The mini player and full-screen player |
| `ui/search/` | The search box and pull-to-search |
| `ui/settings/` | The Settings tab |
| `ui/components/` | Small pieces shared by several screens |
| `ui/theme/` | Colors and Material theme |

Conventions:

- `…Screen` files draw the UI.
- `…ViewModel` classes hold screen data and actions, and survive rotation. `…UiState` classes are the snapshots they publish.
- `…State` classes are smaller holders for one piece of UI, such as a search box.
- State is passed down to composables, and events come back up through functions.
- `ui/` uses `data/` and `playback/`; `data/` never imports from `ui/`.

Release signing is explained in [SIGNING.md](SIGNING.md).

Versions are managed in `gradle/libs.versions.toml`.
