# EcoQuest — 2D Environmental Adventure

EcoQuest is a complete, playable environmental game written in **pure Java**
(Swing + AWT + Graphics2D + Core Java). It combines a real-time character-action
world, a tile-based forest restoration strategy game, a coastal protection
budget planner, and a timed sustainable energy allocation puzzle. You explore
threatened habitats, make environmental decisions, complete missions, earn
eco-points, unlock achievements, and save your progress.

No HTML, CSS, JavaScript, Python, Unity, Godot, or external game engine is used.
The game runs from `main.EcoQuestApp` in jGRASP, a terminal, or any Java IDE.

---

## 1. Requirements

* JDK 8 or newer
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
New-Item -ItemType Directory -Force -Path build | Out-Null
$src = Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName
javac -d build $src
java -cp build main.EcoQuestApp
```

### Manual compile + run (macOS / Linux / Git Bash)

```bash
mkdir -p build
javac -d build $(find src -name "*.java")
java -cp build main.EcoQuestApp
```

### jGRASP

1. Open the project folder in jGRASP.
2. Open `src/main/EcoQuestApp.java`.
3. Click **Compile** (the Build button), then **Run**.
4. Make sure the working directory is the project root.

---

## 3. Controls

| Key / Input | Action |
|-------------|--------|
| **Enter** / **Start Game** (instruction screen) | Start the selected mission after reading instructions |
| **Esc** / **Back** (instruction screen) | Return to World Selection |
| **W A S D** or arrow keys | Move the player (River Rescue) |
| **E** | Interact / collect / use the nearby object (River Rescue) |
| **I** | Open or close the inventory (River Rescue) |
| **ESC** | Pause / resume during timed gameplay (River Rescue, Energy Guardians) |
| **R** (while paused in River Rescue) | Restart the current mission |
| **M** (while paused in River Rescue) | Quit to the main menu |
| **Mouse** (Forest Guardian) | Select a tool and left-click a board tile; right-click removes a placed feature |
| **Mouse** (Coastal Guardians) | Select a measure chip and left-click a coastal zone; right-click removes and refunds it |
| **Mouse** (Energy Guardians) | Click a source chip to assign it to a district row; click the selected chip again to remove it |

River Rescue highlights the nearest interactive object with prompts such as
“Press E to collect River Trash”. Forest Guardian, Coastal Guardians, and Energy
Guardians are mouse-driven and show validity, budget, and goal feedback
directly in their boards and status panels.

---

## 4. Game flow

1. **Welcome** → **Registration** (enter a name or play as guest; returning names restore saved progress).
2. **Main Menu** → Play Missions, How to Play, Achievements, Settings, Save/Load, Quit.
3. **World Selection** → four environments. Each completed mission unlocks the next one.
4. **Instructions** → every world opens a reusable instruction screen first.
   The mission/timer does **not** start until the player presses **Start Game** (or Enter).
5. **Gameplay**:
   - **River Rescue** is a timed character-action mission.
   - **Forest Guardian** is an untimed two-stage strategy board.
   - **Coastal Guardians** is an untimed budget-and-risk planning puzzle.
   - **Energy Guardians** is a timed sustainable energy allocation puzzle.
6. **Mission Results / Congratulations** → score, eco-points earned, health summary,
   newly unlocked achievements, and Next / Retry / World Map / Menu (or the
   four-world **Congratulations** celebration screen when a player finishes all
   four worlds for the first time in a journey). Next and Retry return to the
   instruction screen; in-game paused restart goes directly back into gameplay.

### HUD

River Rescue shows:

* Level name, countdown timer, total eco-points
* Health bar and mission score
* Objectives panel with progress and bonus objectives
* Inventory capacity indicator
* Minimap with tile colours, station markers, and the player marker
* Context prompt, mission messages, and control hints
* Pause overlay and inventory overlay

Forest Guardian shows a strategy HUD:

* Stage title and two-stage campaign progress
* Restoration Points (RP) total, remaining RP and RP bar
* Biodiversity and ecosystem health
* Tool buttons with RP costs and a permanent legend
* Live objective checklist with progress values
* Hover tile info with the exact valid/invalid reason
* Rules overlay, stage briefing and campaign result

Coastal Guardians shows:

* Protected-zone progress, coastal health bar, and 18-point budget meter
* Six interactive coastal zone cards with risk descriptions and accepted measures
* Bottom protection measure palette with budget costs and health bonuses
* Hover zone inspector, Reset Plan / Submit Plan buttons, and explanation feedback

Energy Guardians shows:

* 180-second planning timer, 12-point budget meter, and environmental impact limit (max 4)
* Four district rows with demand, preferred source (+1 supply bonus), and live supply bars
* Source deck cards (Solar x2, Wind x2, Hydro x1, Geothermal x1)
* Reset Plan / Submit Plan controls and ESC pause overlay

---

## 5. The four environments

| # | Level | Map / mechanic | Main objectives |
|---|-------|----------------|-----------------|
| 1 | **River Rescue** | Timed 180s action world. A river cuts the map in half; a bridge is the only crossing. Collect trash and plastic from both banks and deposit each type in the matching recycling station. Waste colours are shared everywhere: dark grey trash, orange plastic. | Deposit 6 trash + 5 plastic; bonus: cleaning tool |
| 2 | **Forest Guardian** | Untimed 9×6 strategy board with 2 stages and one currency: Restoration Points (RP). Plant pine/oak/willow on matching soil, keep spacing, restore damaged land, create water and place connected habitats. | Complete 2 restoration stages; RP-only budget, biodiversity and ecosystem-health goals |
| 3 | **Coastal Guardians** | Untimed coastal protection planning puzzle. Spend an 18-point shared budget to match protective measures to six threatened coastal zones. | Protect at least 5 of 6 zones and reach 70% coastal health |
| 4 | **Energy Guardians** | Timed 180s allocation puzzle. Assign scarce Solar, Wind, Hydro, and Geothermal cards across four districts within a 12-point budget and environmental impact cap of 4. | Meet all 4 district demands within budget and impact <= 4 |

River Rescue uses the real-time movement, camera, and action HUD systems.
Forest Guardian, Coastal Guardians, and Energy Guardians deliberately use
their own dedicated domain models and Swing planner/strategy screens.

---

## 6. Scoring, penalties, and achievements

* **River Rescue**: collecting and correct deposits award score (+10 trash, +12
  plastic, +20 bonus tool, +15 deposit + 2 health); completing all required
  objectives adds **2 points per remaining second**. Wrong stations waste time
  and reduce river health. Mission fails if river health reaches 0 or time
  expires (failed missions still award half of accumulated score as eco-points).
* **Forest Guardian**:
  * Two stages: Stage 1 (30 RP) basic restoration, Stage 2 (55 RP) ecosystem planning.
  * RP is the only currency and can never go below zero.
  * Score combines ecosystem health, biodiversity, trees, habitats, restored land, and created water.
  * Tree rules: pine on Dry Soil (3 RP), oak on Rich Soil (4 RP), willow on Wet Soil within 2 tiles of water (4 RP); trees need a one-tile orthogonal gap.
  * Habitats cost 4 RP and need 2 trees within 2 tiles and water within 3 tiles.
  * Untimed, with no fail state.
* **Coastal Guardians**:
  * +100 per protected zone, +2 per health point, +8 per unspent budget point, plus +100 completion bonus.
  * Right-clicking a zone removes its measure and refunds its full cost.
  * Untimed, with no fail state.
* **Energy Guardians**:
  * +100 per district demand met, +8 per surplus supply, +10 per unspent budget point, +150 completion bonus, and up to +40 for low impact.
  * Preferred source grants +1 bonus supply in that district.
  * Loses if the 180-second planning timer reaches zero before a valid plan is submitted.

Achievements (8 total):

* First Steps — complete your first mission
* River Guardian — complete River Rescue
* Forest Friend — complete Forest Guardian
* Coastal Guardian — complete Coastal Guardians
* Energy Hero — complete Energy Guardians
* Eco Champion — complete all four environments
* Eco Legend — earn 300 or more points in a single mission
* Pristine Performance — finish a mission at full health

---

## 7. Saving and settings

* Progress is saved per player outside the project folder under:
  * Windows: `%APPDATA%\EcoQuest\profiles\<player_key>.txt`
  * macOS / Linux: `~/.ecoquest/profiles/<player_key>.txt`
  * (Overridable via `-Decoquest.saveDir=...`; legacy `saves/` files are still read as fallbacks.)
* Progress auto-saves after each mission, and can also be saved/loaded manually from the Main Menu.
* Saved data: player name, eco-points, missions completed, completed levels, unlocked level, best scores, journey completion stats, display settings, and unlocked achievements.
* Settings: show/hide the minimap and control hints. Settings are stored in the player's save file.
* Save/load file I/O runs off the Event Dispatch Thread (`SwingWorker` for menu saves, a background daemon thread for auto-save). `SaveManager` methods are synchronized so saves cannot corrupt each other.

---

## 8. Project structure

```text
src/
  main/
    EcoQuestApp.java            entry point (SwingUtilities.invokeLater)
  ui/
    EcoQuestFrame.java          JFrame + CardLayout screen coordinator
    screens/
      BaseScreen.java           shared scenic background and responsive canvas scaling
      WelcomeScreen.java
      RegistrationScreen.java
      MainMenuScreen.java
      HowToPlayScreen.java
      WorldSelectionScreen.java
      InstructionScreen.java    reusable pre-game instructions (Start/Back)
      GameplayScreen.java       hosts GamePanel for River Rescue
      ForestGuardianScreen.java two-stage Forest Guardian strategy UI
      CoastalPlannerScreen.java Coastal Guardians planning UI
      EnergyPlannerScreen.java  Energy Guardians allocation UI + timer
      AchievementsScreen.java
      MissionResultsScreen.java
      CongratulationsScreen.java four-world completion celebration screen
      SettingsScreen.java
    components/
      EcoButton.java            custom painted rounded button
      OverlayPanel.java         reusable modal overlay panel
  instructions/
    GameInstructions.java       per-game instruction content model
  forest/
    ForestStage.java            board state, RP rules, goals, metrics
    ForestTile.java             terrain/tree/habitat/water state
    ForestTerrain.java          dry/rich/wet/damaged/water/rock terrain
    ForestSpecies.java          pine/oak/willow requirements and values
    ForestTool.java             planting, habitat, water, restore, remove
    ForestGoal.java             stage objective types and progress
  ocean/
    CoastalBoard.java           coastal protection budget, health, and goal model
    CoastalZone.java            threatened coastal zone and accepted measures
    CoastalMeasure.java         protection measures with cost and health gain
  energy/
    EnergyBoard.java            district allocation, budget, impact, and scoring model
    EnergyDistrict.java         district demand, preferred source, and supply state
    EnergySource.java           Solar, Wind, Hydro, Geothermal cards
  game/
    GameEngine.java             action gameplay rules, camera, interaction dispatch
    GamePanel.java              world + HUD rendering, input listener, overlays
    GameLoop.java               Swing Timer loop (16 ms frames, 1 s mission ticks)
    InputHandler.java           WASD / E / I / ESC / R / M key state
    Camera.java                 viewport clamping
    CollisionManager.java       tile + solid object collisions
    GameSession.java            persistent profile, unlocks, settings, achievements
  levels/
    EnvironmentLevel.java       abstract action-level contract + map helpers
    RiverLevel.java             River Rescue map, items, and stations
    LevelCatalog.java           metadata + action factories + instruction content
  world/
    TileType.java               tile enum (solid flag + color)
    GameMap.java                tile grid, objects, spawn, rendering
  entity/
    PlayerEntity.java           movement state, animation, optional sprite fallback
  objects/
    GameObject.java             abstract drawable/interactive base class
    CollectibleItem.java        shared pickups for River Rescue
    DepositStation.java         River Rescue recycling stations
    WasteCategory.java          shared River trash/plastic colour/category source
  player/
    Inventory.java              capacity-limited collection
    InventoryItem.java
    PlayerProfile.java
  missions/
    MissionState.java           timer, score, health, objectives, completion
    MissionObjective.java
    MissionResult.java
  achievements/
    Achievement.java
    AchievementManager.java
  utilities/
    EcoTheme.java               palette and fonts
    ImageLoader.java            ImageIO loader with null fallback
    SaveManager.java            per-player file persistence
tests/
  EcoQuestSmokeTest.java        headless game-logic verification
  UiSmokeTest.java              screen rendering + instruction/timer/layout checks
```

### Design notes

* **Inheritance / abstraction:** `EnvironmentLevel`, `GameObject`, and
  `BaseScreen` are abstract; `PlayerEntity` and `RiverLevel` share reusable
  action behavior.
* **Separate game models:** `forest.ForestStage`, `ocean.CoastalBoard`, and
  `energy.EnergyBoard` own their respective board/budget/goal rules without
  coupling to the character movement/inventory system.
* **Polymorphism:** `GameEngine` calls `obj.interact(this)` and
  `level.handleCollect(...)`/`handleStationInteraction(...)` for action gameplay.
* **Interfaces:** `GamePanel.Listener` decouples action gameplay from screen
  navigation; Forest, Coastal, and Energy screens report results through frame callbacks.
* **Encapsulation:** state is private with getters; action rules live in
  `MissionState`, Forest rules in `ForestStage`, Coastal rules in `CoastalBoard`,
  and Energy rules in `EnergyBoard`.
* **Collections:** `ArrayList`, `LinkedHashMap`, `LinkedHashSet`, `HashSet`,
  `List`, `Map`, `Set`.
* **Exceptions:** `SaveManager` handles `IOException`; save/load failures are
  reported in the UI instead of crashing.
* **Threads / timers:** `GameLoop` uses two `javax.swing.Timer` instances for
  River Rescue updates and mission countdown. Energy Guardians uses a Swing
  `Timer` for its 180-second planning clock. Forest Guardian and Coastal Guardians
  are untimed. Timers start only after Start Game and stop when leaving gameplay.
  Saves run on background threads. All rendering and game-state mutation stays on the EDT.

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

These commands can be run from the project root to compile and run the test suite:

```powershell
# 1. Compile the game + tests
$src = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
$tests = Get-ChildItem tests -Filter *.java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force -Path build | Out-Null
javac -Xlint:all -encoding UTF-8 -d build @($src + $tests)

# 2. Headless logic test
java -cp build EcoQuestSmokeTest

# 3. UI/instruction/timer smoke test (offscreen EDT rendering)
java -cp build UiSmokeTest
```

---

## 11. Troubleshooting

* **`javac` is not recognized** — install a JDK and add its `bin` folder to
  `PATH` (a JRE alone cannot compile).
* **The window opens behind other windows** — check the taskbar; the game is a
  normal Swing window.
* **A stale build causes strange behaviour** — delete the `build/` folder and
  recompile with `run.ps1`.
