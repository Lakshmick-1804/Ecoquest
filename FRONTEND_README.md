# EcoQuest – Java Swing Frontend

This document describes the complete Swing frontend added under `src/ui` for
**EcoQuest – An Environmental Adventure Game**. The frontend uses only Java:
Swing for components, AWT for layouts/graphics/events, Java2D for the
environmental illustrations, and Core Java for the session adapter.

No HTML, CSS, JavaScript, React, Python, PHP, or web framework is used. No
teammate-owned backend file was modified.

---

## 1. What was built

Nine screens, one router window, one integration adapter, and a reusable design
system:

| # | Screen | File | Purpose |
|---|--------|------|---------|
| 1 | Welcome | `WelcomeScreen.java` | Cinematic landing page with illustration and "Begin Your Journey" |
| 2 | Main Menu | `MainMenuScreen.java` | Hub with four large navigation tiles |
| 3 | Player Registration | `RegistrationScreen.java` | Name entry, validation, creates `Player` + `MissionManager` |
| 4 | Game Dashboard | `DashboardScreen.java` | Eco-points, world health, mission progress, next objective, eco tip |
| 5 | Level Selection | `LevelSelectScreen.java` | Four level cards, health, lock state, mission rows and start/resume |
| 6 | Mission | `MissionScreen.java` | Live score/energy/combo, action cards, mission log, claim/restart/abandon |
| 7 | Results / Score | `ResultsScreen.java` | Grade, score, reward, health impact, unlocks, new achievements |
| 8 | Achievements | `AchievementsScreen.java` | Five badges with locked/unlocked state and progress |
| 9 | Instructions | `InstructionsScreen.java` | Rules, mission loop, scoring, energy, saving notes |

The application is resizable, scrollable on small screens, and all navigation
routes work without dead ends.

---

## 2. Package and file layout

All frontend files use:

```java
package ui;
```

```
src/ui/
├── package-info.java          Package documentation
├── ScreenId.java              Navigation enum (nine screen ids)
├── ScreenHost.java            Navigation contract implemented by the frame
├── BaseScreen.java            Common screen base (background, dialogs, rebuild)
├── EcoQuestFrame.java         JFrame + CardLayout router + close guard
├── UiPreviewLauncher.java     TEMPORARY preview launcher (documented below)
├── GameSession.java           Integration adapter for Player + MissionManager
│
├── UiTheme.java               Palette, fonts, spacing, global UI defaults
├── UiAssets.java              Optional PNG loading with cover-scaling
├── GlyphIcon.java             Resolution-independent Java2D icons
├── EcoArt.java                Five procedural environmental scenes
├── RoundedPanel.java          Rounded card/surface with optional shadow
├── EcoButton.java             Custom-painted button (six variants)
├── EcoProgressBar.java        Rounded progress/health bar
├── EcoTextField.java          Rounded text field with placeholder
├── PillLabel.java             Small status chip
├── UiComponents.java          Shared layout/label/scroll/card factories
│
├── StatCard.java              Dashboard/result statistic card
├── MenuTile.java              Large main-menu navigation card
├── LevelCard.java             Level card with art, health and lock state
├── MissionRow.java            Mission summary row with start/resume button
├── AchievementCard.java       Achievement badge card
├── ActionCard.java            Mission action card
├── AppHeader.java             Shared top navigation bar
│
├── WelcomeScreen.java
├── MainMenuScreen.java
├── RegistrationScreen.java
├── DashboardScreen.java
├── LevelSelectScreen.java
├── MissionScreen.java
├── ResultsScreen.java
├── AchievementsScreen.java
└── InstructionsScreen.java
```

Backend files are **not** duplicated, recreated, or edited:
`EnvironmentLevel`, `RiverLevel`, `ForestLevel`, `BeachLevel`, `WaterLevel`,
`EcoAction`, `MissionManager`, `Player`, `Achievement`, `GameTimer`,
`ProgressManager`.

---

## 3. Compile and run

Requirements: JDK 8+ (verified with Java 26), no external libraries.

### PowerShell (Windows)

```powershell
$files = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out ui.UiPreviewLauncher
```

### Bash (macOS / Linux / Git Bash)

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ui.UiPreviewLauncher
```

### Production entry point

`EcoQuestFrame` is already a complete, public `JFrame`. The final `main`
package owner only needs:

```java
package main;

import javax.swing.SwingUtilities;
import ui.EcoQuestFrame;

public final class EcoQuestApplication {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EcoQuestFrame().setVisible(true));
    }
}
```

`UiPreviewLauncher` exists only because the team's production main class is
outside the UI scope. It is documented as temporary and can be deleted when the
real entry point lands.

---

## 4. Navigation model

`EcoQuestFrame` owns one `CardLayout` and one `GameSession`. Screens never
create windows or backend managers.

```
Welcome ──► Registration ──► Main Menu ──► Dashboard
   │                            │             │
   └──► Instructions            ├──► Level Selection ──► Mission ──► Results
                                │                              │        │
                                ├──► Dashboard                 │        ├──► Level Selection
                                ├──► Achievements ◄────────────┘        ├──► Achievements
                                └──► Instructions                       └──► Dashboard
```

Guards applied in `EcoQuestFrame.showScreen(...)`:

- Screens that need a profile (`Main Menu`, `Dashboard`, `Levels`, `Mission`,
  `Results`, `Achievements`) redirect to registration when no profile exists.
- `Mission` redirects to level selection when no mission is active.
- `Results` redirects to the dashboard when no result exists.
- Closing the window while a mission is active asks for confirmation and
  abandons the attempt before saving and closing.

Screens rebuild their content in `BaseScreen.onShow()` so they always read
fresh values from the shared session.

---

## 5. Integration adapter – `GameSession`

`GameSession` is the only class that talks to the game logic and player
modules. Screens call it through `ScreenHost.getSession()`.

| UI action | `GameSession` method | Backend calls |
|-----------|----------------------|---------------|
| Create profile | `startNewGame(name)` | `new Player(name)`, `new MissionManager(name, 0)`, `new ProgressManager()`, `saveProfile()` |
| Start/resume mission | `startMission(mission)` | `MissionManager.startMission(...)` or `abandonMission()` then start |
| Perform action | `performAction(actionId)` | `MissionManager.performAction(...)` and health snapshot |
| Claim reward | `completeMission()` | `MissionManager.completeMission()`, then `Player.markMissionCompleted`, `synchronizeEcoPoints`, `setLevelEnvironmentalHealth`, `unlockLevel`, `setGameCompleted`, `evaluateAchievements`, save |
| Restart attempt | `restartMission()` | `MissionManager.restartMission()` |
| Abandon attempt | `abandonMission()` | `MissionManager.abandonMission()`, save |
| Save profile | `saveProfile()` | `ProgressManager.save(player)` |
| Read live state | `getActiveMission`, `getActiveProgress`, `getActiveLevel`, `isActiveMissionFailed`, `isActiveMissionComplete` | `MissionManager` getters |
| Read progress | `getLevels`, `getLevelCompletionPercentage`, `getMissionStatus`, `getNextMission`, `getAchievementProgress` | `MissionManager` / `Player` getters |

Important: `GameSession.startMission(...)` abandons a different active mission
so the engine never enters an invalid state. `LevelSelectScreen` always asks the
user for confirmation **before** calling it, so switching missions is explicit.

The adapter never recalculates game rules. Scores, energy, combos, grades,
rewards, health clamping, unlock requirements and achievements are all read
from the backend.

---

## 6. Important classes and methods

### `UiTheme`
Central visual language.

- Palette constants: `FOREST_900`, `EMERALD`, `LEAF`, `LIME`, `MINT`, `CREAM`,
  `INK`, `WATER`, `SUN`, `GOLD`, `CORAL`, `DANGER`, etc.
- Fonts: `DISPLAY`, `HERO`, `H1`, `H2`, `H3`, `BODY`, `SMALL`, `TINY`, `BUTTON`.
- `applyGlobalDefaults()` – aligns native controls, dialogs, tooltips, scrollbars.
- `paintAppBackground(...)` – soft green gradient with organic shapes and waves.
- `paintSurface(...)` – rounded surface with optional shadow.
- `healthColor(int)` – green/yellow/orange/red health scale.
- `alpha(...)`, `mix(...)` – colour helpers.
- `createAppIcon(int)` – vector leaf application icon.

### `EcoArt`
The illustration engine.

- `enum Scene { WELCOME, RIVER, FOREST, BEACH, WATER }`
- `sceneForLevel(int)` maps level number to artwork.
- `paintScene(...)` draws one of five detailed 1000×600 Java2D scenes:
  river, forest, beach, reservoir, welcome landscape.
- `UiAssets.load(...)` is tried first; if an optional PNG exists it replaces the
  procedural scene, otherwise the vector scene is used.

### `UiAssets`
- `load(fileName)` – classpath then project-folder lookup, cached, returns
  `null` when absent.
- `drawCover(...)` – scales/crops an image to fill a rounded area without
  stretching.

Optional drop-in images:

```
assets/images/welcome.png
assets/images/river.png
assets/images/forest.png
assets/images/beach.png
assets/images/water.png
```

### `GlyphIcon`
Resolution-independent icons from a 24×24 virtual grid. Glyphs include leaf,
drop, star, trophy, target, bolt, heart, lock, check, play, arrows, home, book,
map, user, medal, globe, wave, tree, fish, recycle, sun, clock, sparkle, X,
shield, flag and flame. Used everywhere instead of external icon files.

### `BaseScreen`
- `onShow()` – called on every navigation; rebuilds the screen.
- `rebuild()` – `removeAll()`, `build()`, revalidate, repaint.
- `header(ScreenId)` – adds the shared `AppHeader`.
- `body()` – adds consistent page padding.
- `showError`, `showInfo`, `confirm` – dialog helpers.
- Paints the shared eco background.

### Reusable components
- `RoundedPanel` – card surface with colour/border/arc/shadow setters.
- `EcoButton` – variants `PRIMARY`, `SECONDARY`, `GHOST`, `DARK`, `DANGER`,
  `SUN`, `LINK`; optional glyph and active state.
- `EcoProgressBar` – gradient score/energy/health bar with caption and percent.
- `EcoTextField` – placeholder, focus ring, hover border.
- `PillLabel` – rounded status chip.
- `StatCard` – value + hint + icon.
- `LevelCard` – artwork, level name, theme, health bar, lock reason, completion.
- `MissionRow` – difficulty, target, energy, reward, status-aware button.
- `ActionCard` – cost, base points, health impact, required/preferred tags,
  usage count, affordability state.
- `AchievementCard` – locked/unlocked styling, progress bar, badge icon.

### Screen-specific methods
- `RegistrationScreen.createProfile()` validates 2–30 characters, starts the
  session, navigates to the main menu.
- `LevelSelectScreen.resolveSelectedLevel()` keeps a valid selected region.
- `LevelSelectScreen.openMission(mission)` confirms mission switching, handles
  active/failed/resume states, catches `EcoQuestException`.
- `MissionScreen.performAction(actionId)` updates the log, detects failure and
  objective completion, rebuilds while preserving scroll position.
- `MissionScreen.completeMission()` claims the reward and navigates to results.
- `MissionScreen.restartMission()` / `abandonMission()` confirm destructive
  actions before calling the adapter.
- `ResultsScreen` reads exclusively from `MissionResult` and displays newly
  unlocked achievements from `GameSession.getNewlyUnlocked()`.
- `AchievementsScreen` shows all five badges whether unlocked or not.

---

## 7. Error handling

All game-logic failures are checked exceptions under `EcoQuestException`
(`ActionException`, `InsufficientEnergyException`, `InvalidGameStateException`,
`LevelLockedException`, `MissionNotActiveException`, `MissionNotCompleteException`,
etc.). Screens catch `EcoQuestException` at action boundaries and show the
backend message in a friendly dialog. Navigation guards prevent most invalid
screens; the remaining engine errors are reported without crashing the UI.

---

## 8. Saving and the one intentional limitation

`ProgressManager` can persist a `Player` profile to `ecoquest-save.dat` after
every mission, and the UI does that.

However, `MissionManager` currently has **no public hydration API** to restore
its internal `GameProgress`, levels, completed missions, or best scores from a
saved `Player`. Because the UI must not modify teammate-owned classes or invent
mutation APIs, it deliberately does **not** expose a "Continue saved profile"
button. Doing so would create a half-restored state where the profile says a
mission is complete but the engine does not.

Current behaviour:

1. Registration always starts a fresh `Player` and a fresh `MissionManager`.
2. The profile (name, eco-points, completed mission ids, unlocked levels,
   environmental health, game completion, achievements) is saved after every
   mission and on exit.
3. A new launch starts a new adventure. In-progress mission attempts are not
   restored.
4. When the game-logic owner adds a supported restore/hydration method,
   `GameSession.startNewGame` / a new `GameSession.loadGame` is the single place
   to wire it; no screen changes are required.

This limitation is also stated on the Instructions screen so players are not
surprised.

---

## 9. Visual and UX decisions

- Natural palette: forest greens, mint, cream, water blue, sun gold, coral.
- Cards, pills, progress bars and painted vector illustrations instead of a
  basic grey Swing form.
- Resizable window with minimum size, scrollable content, and layouts that
  reflow at smaller widths.
- Responsive text measurement: page scroll bodies implement `Scrollable` so they
  track the viewport width, and `UiComponents.body(...)` returns a wrapping text
  area that estimates its wrapped height from the assigned width. This keeps
  paragraphs and card descriptions from clipping between resize passes.
- Buttons report minimum and maximum sizes from their current font, so
  `BoxLayout` cannot squeeze a button narrower than its label. Long labels such
  as "Back to Adventure Map" and "View All Achievements" therefore stay readable.
- Labels and body text default to left alignment inside vertical stacks, keeping
  section headings lined up with the paragraphs underneath them.
- Confirmations for mission switching, restart, abandon and closing with an
  active mission.
- Live mission feedback: score target, energy, combo, required-action checklist,
  preferred-action tags, action log, failure and completion banners.
- No external images or fonts are required; if the team adds PNG artwork it is
  picked up automatically.

---

## 10. Verification performed

- All `src/**/*.java` files compile with `javac -encoding UTF-8 -d out`.
- A headless smoke test instantiated every screen, laid it out at 1280×820,
  painted it into a `BufferedImage`, ran a real mission through
  `GameSession.performAction`, claimed the reward, and rendered `ResultsScreen`
  and the updated `AchievementsScreen`. All screens passed.
- A live layout probe rendered every screen at 1120×720, 1340×860 and 1600×1000
  and checked both label truncation and wrapped text-area overflow. All reported
  `textClipped=0` and `labelsClipped=0`.
- A button probe checked every `EcoButton` at the same three sizes and confirmed
  each button was at least its preferred width, so no label was squeezed.
- The real `EcoQuestFrame` was launched briefly and remained running with no
  stderr output.

The frontend is ready for the production `main` class to open
`ui.EcoQuestFrame`.
