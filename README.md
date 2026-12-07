# EcoQuest — 2D Environmental Adventure

EcoQuest is a complete, playable 2D top-down environmental adventure/simulation
game written in **pure Java** (Swing + AWT + Graphics2D + Core Java). It replaces
the earlier quiz/form prototype with a real game: you walk around four different
environments, collect resources, use stations, complete timed objectives, earn
eco-points, unlock achievements, and save your progress.

No HTML, CSS, JavaScript, Python, Unity, Godot, or external game engine is used.
The game runs from `main.EcoQuestApp` in jGRASP, a terminal, or any Java IDE.

---

## 1. Requirements

* JDK 8 or newer (tested with **JDK 27**, `javac 27`)
* A desktop environment that can display a Swing window
* No external libraries or asset downloads

---

## 2. Run it

### Easiest way (Windows PowerShell)

From the project folder:

```powershell
powershell -ExecutionPolicy Bypass -File .\run.ps1
```

The script compiles everything into `build/` and starts the game.

### Manual compile + run (Windows PowerShell)

```powershell
cd "C:\Users\My PC\OneDrive\Desktop\Ecoquest"
New-Item -ItemType Directory -Force -Path build | Out-Null
$src = Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName
javac -d build $src
java -cp build main.EcoQuestApp
```

### Manual compile + run (macOS / Linux / Git Bash)

```bash
cd Ecoquest
mkdir -p build
javac -d build $(find src -name "*.java")
java -cp build main.EcoQuestApp
```

### jGRASP

1. Open the project folder in jGRASP.
2. Open `src/main/EcoQuestApp.java`.
3. Click **Compile** (the Build button), then **Run**.
4. Make sure the working directory is the project root so the `saves/` folder is
   created next to `src/`.

---

## 3. Controls

| Key | Action |
|-----|--------|
| **W A S D** or arrow keys | Move the player |
| **E** | Interact / collect / use the nearby object |
| **I** | Open or close the inventory |
| **ESC** | Pause / resume (closes the inventory if it is open) |
| **R** (while paused) | Restart the current mission |
| **M** (while paused) | Quit to the main menu |

The nearest interactive object is highlighted with an on-screen prompt such as
“Press E to collect River Trash” or “Press E to plant a sapling here”.

---

## 4. Game flow

1. **Welcome** → **Registration** (enter a name or play as guest).
2. **Main Menu** → Play Missions, Achievements, Settings, Save/Load, Quit.
3. **World Selection** → four environments. Each completed mission unlocks the
   next one; the four cards show their objectives and lock status.
4. **Gameplay** → explore, collect, sort/deposit/plant/repair, and finish the
   objectives before the countdown reaches zero.
5. **Mission Results** → score, eco-points earned, remaining health, summary,
   newly unlocked achievements, and buttons for Next / Retry / World Map / Menu.

### HUD

* Level name, countdown timer, total eco-points
* Health bar and mission score
* Objectives panel with progress and bonus objectives
* Inventory capacity indicator
* Minimap with tile colors, station markers, and the player marker
* Context prompt, mission messages, and control hints
* Pause overlay and inventory overlay

---

## 5. The four environments

| # | Level | Map / mechanic | Main objectives |
|---|-------|----------------|-----------------|
| 1 | **River Rescue** | A river cuts the map in half; a bridge is the only crossing. Collect trash and plastic from both banks and deposit each type in the matching recycling station. | Deposit 6 trash + 5 plastic; bonus: cleaning tool |
| 2 | **Forest Guardian** | Dense woodland with paths, clearings, and damaged dirt patches. Collect saplings and plant them at the five planting spots; collect water cans for the forest. | Plant 5 saplings + collect 2 water cans; bonus: native seeds |
| 3 | **Plastic-Free Planet** | Beach with the ocean at the top. Two separate bins force correct sorting of plastic and metal; using the wrong bin is penalized. | Sort 6 plastic + 5 metal; bonus: cleanup net |
| 4 | **Water Warriors** | Drought-hit land with a central reservoir. Find repair kits to fix four leaking pipes/pumps, then deliver water cans to the reservoir station. | Repair 4 leaks + deliver 3 water cans; bonus: valve tool |

Every level has its own tile layout, scenery, object placement, objectives, and
time limit, but shares the same engine and interaction rules.

---

## 6. Scoring, penalties, and achievements

* Collecting an item: +8 to +20 score
* Correct deposit / plant / repair / delivery: +15 to +20 score
* Completing all required objectives: **time bonus of 2 points per remaining second**
* Wrong bin in Plastic-Free Planet: score and health penalty
* Trying to deposit an item you are not carrying: small score/health penalty
* Health reaching zero or the timer expiring fails the mission
* A failed mission still awards half of the accumulated score as eco-points

Achievements (8 total):

* First Steps — complete your first mission
* River Guardian / Forest Friend / Plastic-Free Hero / Water Warrior — complete each environment
* Eco Champion — complete all four distinct environments
* Eco Legend — score 300+ in one mission
* Pristine Performance — finish a mission at full health

---

## 7. Saving and settings

* Progress is saved to `saves/ecoquest_save.txt` in a simple escaped
  `key=value` format.
* Progress auto-saves after each mission, and can also be saved/loaded manually
  from the Main Menu.
* Saved data: player name, eco-points, missions completed, completed levels,
  unlocked level, display settings, and unlocked achievements.
* Settings: show/hide the minimap and control hints. Settings are stored in the
  same save file.
* Save/load file I/O runs off the Event Dispatch Thread (`SwingWorker` for menu
  saves, a background daemon thread for auto-save). `SaveManager` methods are
  synchronized so saves cannot corrupt each other.

---

## 8. Project structure

```text
src/
  main/
    EcoQuestApp.java          entry point (SwingUtilities.invokeLater)
  ui/
    EcoQuestFrame.java        JFrame + CardLayout screen coordinator
    screens/
      BaseScreen.java         shared scenic background and painting helpers
      WelcomeScreen.java
      RegistrationScreen.java
      MainMenuScreen.java
      WorldSelectionScreen.java
      GameplayScreen.java     hosts GamePanel, bridges to results
      AchievementsScreen.java
      MissionResultsScreen.java
      SettingsScreen.java
    components/
      EcoButton.java          custom painted rounded button
  game/
    GameEngine.java           gameplay rules, camera, interaction dispatch
    GamePanel.java            world + HUD rendering, input listener, overlays
    GameLoop.java             Swing Timer loop (16 ms frames, 1 s mission ticks)
    InputHandler.java         WASD / E / I / ESC / R / M key state
    Camera.java               viewport clamping
    CollisionManager.java     tile + solid object collisions
    GameSession.java          persistent profile, unlocks, settings, achievements
  levels/
    EnvironmentLevel.java     abstract level contract + map helpers
    RiverLevel.java
    ForestLevel.java
    BeachLevel.java
    WaterLevel.java
    LevelCatalog.java         metadata + factory for menus
  world/
    TileType.java             tile enum (solid flag + color)
    GameMap.java              tile grid, objects, spawn, rendering
  entity/
    PlayerEntity.java         movement state, animation, optional sprite fallback
  objects/
    GameObject.java           abstract drawable/interactive base class
    CollectibleItem.java
    DepositStation.java
  player/
    Inventory.java            capacity-limited collection
    InventoryItem.java
    PlayerProfile.java
  missions/
    MissionState.java         timer, score, health, objectives, completion
    MissionObjective.java
    MissionResult.java
  achievements/
    Achievement.java
    AchievementManager.java
  utilities/
    EcoTheme.java             palette and fonts
    ImageLoader.java          ImageIO loader with null fallback
    SaveManager.java          file persistence
tests/
  EcoQuestSmokeTest.java      headless game-logic verification
  UiSmokeTest.java            constructs/paints every screen offscreen
```

### Design notes

* **Inheritance / abstraction:** `EnvironmentLevel`, `GameObject`, and
  `BaseScreen` are abstract; `PlayerEntity` and the four level classes share
  reusable base behavior.
* **Polymorphism:** `GameEngine` calls `obj.interact(this)` and
  `level.handleCollect(...)`/`handleStationInteraction(...)`; concrete objects
  and levels decide what happens.
* **Interfaces:** `GamePanel.Listener` decouples gameplay from screen
  navigation.
* **Encapsulation:** state is private with getters; mission rules live in
  `MissionState`, not in the renderer.
* **Collections:** `ArrayList`, `LinkedHashMap`, `LinkedHashSet`, `HashSet`,
  `List`, `Map`, `Set`.
* **Exceptions:** `SaveManager` handles `IOException`; save/load failures are
  reported in the UI instead of crashing.
* **Threads / timers:** `GameLoop` uses two `javax.swing.Timer` instances (frame
  updates and mission countdown); saves run on background threads. All rendering
  and game-state mutation stays on the EDT.

---

## 9. Assets

No external assets are required. The entire world, player, objects, HUD, and
menus are drawn procedurally with `Graphics2D`.

`ImageLoader` uses Java `ImageIO` and returns `null` when a file is missing.
`PlayerEntity` tries to load the optional `assets/player.png`; if it is absent
(the default), the procedural character art is used. Nothing breaks when assets
are missing.

---

## 10. Verification performed

These commands were run from the project root after the final code changes.

```powershell
# 1. Compile the game
$src = Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName
javac -Xlint:all -d build $src
# result: 0 errors (40 informational lint warnings: serialVersionUID and this-escape)

# 2. Compile and run the headless logic test
$tests = Get-ChildItem tests -Filter *.java | Select-Object -ExpandProperty FullName
javac -cp build -d build $tests
java -cp build EcoQuestSmokeTest
# result: ALL CHECKS PASSED: 149

# 3. Construct and paint every screen offscreen
java -cp build UiSmokeTest
# result: UI SMOKE TEST PASSED: 8 screens rendered

# 4. Launch the real application
java -cp build main.EcoQuestApp
# result: process stayed alive and produced no error output
```

The logic test covers level/map creation, mission objectives, every collection
and deposition path for all four levels, wrong-bin penalties, collision
blocking, achievement unlocks, and save/load round-tripping. The save/load test
backs up and restores any existing save file, so running tests does not destroy
a real player's progress.

---

## 11. Troubleshooting

* **`javac` is not recognized** — install a JDK and add its `bin` folder to
  `PATH` (a JRE alone cannot compile).
* **The window opens behind other windows** — check the taskbar; the game is a
  normal Swing window.
* **Progress is not found after moving the project** — the save file lives in
  `saves/ecoquest_save.txt` relative to the working directory. Run the game from
  the project root.
* **A stale build causes strange behaviour** — delete the `build/` folder and
  recompile with `run.ps1`.
