# Mathra Adventure — Godot 4.x Android Project

A complete, playable 2D cartoon adventure platformer built for **Godot 4.3+** (GDScript) with procedural cartoon vector artwork and synthesized audio so it runs immediately on first launch with zero missing dependencies.

## Project Structure

- `project.godot` — Landscape configuration (`1280x720`), `canvas_items` stretch mode, `Mobile` renderer, autoloads, and input actions (`move_left`, `move_right`, `jump`, `pause`).
- `export_presets.cfg` — Pre-configured Android APK export preset (`com.mathra.adventure`).
- `scripts/autoload/game_manager.gd` — 10-level registry, star/score/coin progression, and local `ConfigFile` save/load (`user://mathra_save.cfg`).
- `scripts/autoload/audio_manager.gd` — Procedural `AudioStreamGenerator` woodland BGM and SFX with Music & SFX volume controls.
- `scripts/player.gd`, `slime_enemy.gd`, `collectible.gd`, `checkpoint.gd`, `moving_platform.gd`, `hazard_obstacle.gd`, `level_exit.gd`, `parallax_forest.gd`, `level_controller.gd`.
- `scripts/ui/` & `scenes/` — Main Menu, Level Select (10 levels), Settings, Gameplay HUD, multi-touch Left/Right/Jump controls, Pause, Level Complete, and Game Over overlays.
- `assets/art/` & `assets/audio/` — Dedicated folders for any optional custom sprite sheets or `.ogg`/`.wav` replacements.

## How to Open & Test in Godot 4

1. Install **Godot Engine 4.3 or newer** (Standard edition).
2. Open the Godot Project Manager, click **Import**, and select `godot_project/project.godot`.
3. Click **Run Project (F5)** to play immediately:
   - **Desktop controls:** `A`/`D` or `Left`/`Right` Arrow to move, `Space`/`W`/`Up` Arrow to jump, `Esc`/`P` to pause (mouse clicks also emulate touch on the on-screen buttons).
   - **Mobile controls:** Use the on-screen Left, Right, and Jump touch buttons.

## How to Export as an Android APK

1. In Godot 4, open **Editor → Manage Export Templates…** and click **Download and Install** for your Godot version.
2. Install **Android Studio** (or Android SDK Command-line Tools) with **Android SDK Platform 34**, **Build-Tools 34.0.0**, and **OpenJDK 17**.
3. Create a debug keystore (if you don't already have one):
   ```bash
   keytool -genkey -v -keystore debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
   ```
4. In Godot, go to **Editor → Editor Settings → Export → Android** and set:
   - **Java SDK Path** (e.g., OpenJDK 17 directory)
   - **Android SDK Path** (your `Android/Sdk` directory)
   - **Debug Keystore** path, user (`androiddebugkey`), and password (`android`)
5. Open **Project → Export…**, select the **Android** preset, and click **Export Project…** to build `mathra_adventure.apk`.
6. Install on a connected Android device with `adb install -r build/mathra_adventure.apk`.
