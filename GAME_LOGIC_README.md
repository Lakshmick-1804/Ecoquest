# EcoQuest - Game Logic Module

This folder contains **only the Core Java game logic** for EcoQuest. It does not
contain Swing screens, HTML/CSS/JavaScript, a second `Player` class, or any other
frontend code owned by teammates.

## 1. What is included

```
src/
  exceptions/   custom checked exception hierarchy
  actions/      EcoAction interface, AbstractEcoAction, four action classes
  levels/       EnvironmentLevel abstract class and four level classes
  missions/     Mission, MissionProgress, MissionManager, rewards, progression
samples/
  GameLogicDemo.java   standalone smoke test / demonstration
```

The teammate-owned `player` package is intentionally **not** recreated. The game
logic keeps its own `GameProgress` object for the current session and exposes
`GameListener` callbacks so the Swing UI or `ProgressManager` can copy the values
into the real `Player`.

## 2. Compile and run

From the project root on Windows PowerShell:

```powershell
javac -Xlint:all -d build (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
javac -cp build -d build (Get-ChildItem -Recurse -Filter *.java samples | ForEach-Object { $_.FullName })
java -cp build samples.GameLogicDemo
```

On macOS/Linux:

```bash
javac -Xlint:all -d build $(find src -name "*.java")
javac -cp build -d build $(find samples -name "*.java")
java -cp build samples.GameLogicDemo
```

The game-logic module compiles independently of the Swing and Player modules.

## 3. UI integration API

The main entry point is `missions.MissionManager`.

```java
MissionManager manager = new MissionManager(playerName); // or (playerName, startingPoints)

// Level / mission discovery
List<EnvironmentLevel> levels = manager.getLevels();
List<Mission> missions = manager.getMissionsForLevel(1);
MissionStatus status = manager.getMissionStatus("RIVER-1");

// Start a mission
manager.startMission("RIVER-1");
List<EcoAction> actions = manager.getAvailableActions();

// Perform an action
ActionOutcome outcome = manager.performAction("clean_river");
int liveScore = manager.getCurrentMissionScore();
int energyLeft = manager.getCurrentEnergyRemaining();
int worldHealth = manager.getCurrentLevel().getEnvironmentalHealth();

// Check completion, then claim the reward
if (manager.isMissionComplete()) {
    MissionResult result = manager.completeMission();
}

// Failure / retry
if (manager.isMissionFailed()) {
    manager.restartMission();   // rolls back health and starts the same mission
    // or manager.abandonMission();
}

// Progression
int total = manager.getTotalEcoPoints();
boolean unlocked = manager.isLevelUnlocked(2);
```

### Listener-based integration

```java
manager.addGameListener(new GameListener() {
    @Override
    public void onActionPerformed(EnvironmentLevel level, Mission mission,
                                  ActionOutcome outcome, MissionProgress progress) {
        scoreLabel.setText("Score: " + progress.getScore());
        energyLabel.setText("Energy: " + progress.getEnergyRemaining());
        healthBar.setValue(level.getEnvironmentalHealth());
    }

    @Override
    public void onMissionCompleted(EnvironmentLevel level, MissionResult result) {
        // Example: copy the result into the teammate-owned Player/ProgressManager.
        // player.addEcoPoints(result.getTotalAwarded());
        // player.setEnvironmentalHealth(result.getLevelHealth());
        JOptionPane.showMessageDialog(null, result.getSummary());
    }

    @Override
    public void onLevelUnlocked(EnvironmentLevel level) {
        JOptionPane.showMessageDialog(null, "Unlocked: " + level.getLevelName());
    }
});
```

The listener methods are optional because `GameListener` supplies empty default
implementations.

## 4. How the gameplay works

### Mission score

Every action produces eco-points using this formula:

```
base points
  x action effectiveness in the current level
  x level-specific scoring rule
  x mission difficulty
  x urgency multiplier (damaged levels are more urgent)
  x repetition multiplier (using the same action repeatedly is less effective)
  x combo multiplier (alternating different actions builds a combo)
  x preferred-action bonus (+20% for actions highlighted by the mission)
```

This means the score is not fixed. A player who understands the level theme and
varies their actions earns more than a player who presses one button repeatedly.

### Mission completion

A mission is complete when **both** conditions are true:

1. the mission score reaches the target, and
2. every required action has been used at least once.

`isMissionComplete()` checks this. The reward is only added to the player's total
when `completeMission()` is called.

If the energy budget reaches zero before the objective is met, the mission becomes
`FAILED`. The player must call `restartMission()` or `abandonMission()`.

Abandoning or restarting rolls back the level-health changes made during that
attempt and discards the mission score. This prevents reward farming.

### Environmental health

Each level has health from 0 to 100. Actions improve health based on their
effectiveness in that level. Lower health increases the urgency multiplier, so
early restoration actions are worth more. Completing a mission also adds a small
restoration bonus.

### Level unlocking

Level 1 is always unlocked. Each later level opens when:

- the previous level is fully complete, **and**
- the player has enough total eco-points.

Current requirements:

| Level | Name | Required eco-points to unlock |
|---|---|---|
| 1 | River Rescue | 0 |
| 2 | Forest Guardian | 800 |
| 3 | Plastic-Free Planet | 2000 |
| 4 | Water Warriors | 3000 |

The thresholds are deliberately low enough that completing the previous level
always earns enough points to unlock the next one.

## 5. Levels, missions, and actions

| Level | Signature action | Other available actions | Missions |
|---|---|---|---|
| River Rescue | Clean the River | Save Water, Recycle Waste | Sewage Shutdown, Current of Change, Guardian of the River |
| Forest Guardian | Plant Trees | Recycle Waste, Save Water | Roots of Recovery, The Logging Alert, Canopy Guardian |
| Plastic-Free Planet | Recycle Waste | Clean the River, Plant Trees | Plastic Pickup, Turtle Nest Rescue, Zero-Waste Shoreline |
| Water Warriors | Save Water | Clean the River, Recycle Waste | Leak Hunt, Community Reservoir, Water Warrior Legacy |

Each mission has its own description, challenge, target score, energy budget,
difficulty, preferred actions, required actions, and base reward.

Action classes:

- `CleanRiver` - strong in river/water levels, useful on beaches.
- `PlantTrees` - strongest in the forest, also useful on riverbanks and dunes;
  not applicable in the reservoir level.
- `RecycleWaste` - strongest on the beach; works everywhere, with a synergy bonus
  when performed right after a river cleanup.
- `SaveWater` - strongest in the water level; gets a bonus in large water-security
  missions.

## 6. OOP concepts demonstrated

### Classes and objects

Every game entity is a class: `MissionManager`, `Mission`, `MissionProgress`,
`GameProgress`, `MissionResult`, `ActionOutcome`, the four levels, and the four
actions. Objects are created and passed through the API; the UI never manipulates
raw data structures.

### Encapsulation

- Fields are `private` and exposed through getters.
- Mutating progress methods such as `MissionProgress.recordAction(...)` and
  `GameProgress.addEcoPoints(...)` are package-private, so UI code cannot corrupt
  the game state.
- Collections returned to callers are wrapped with `Collections.unmodifiable...`.
- Constructors validate their arguments and throw `IllegalArgumentException` for
  invalid configuration.

### Inheritance

- `EnvironmentLevel` is the parent of `RiverLevel`, `ForestLevel`, `BeachLevel`,
  and `WaterLevel`.
- `AbstractEcoAction` is the parent of `CleanRiver`, `PlantTrees`,
  `RecycleWaste`, and `SaveWater`.
- `EcoQuestException` is the parent of `ActionException`, `LevelLockedException`,
  `MissionNotFoundException`, and the other custom exceptions.

### Abstraction

- `EnvironmentLevel` declares the common data and the abstract hooks
  `getScoringMultiplier(...)` and `calculateMissionReward(...)`.
- `AbstractEcoAction` implements the shared scoring pipeline and leaves only
  `getLevelEffectiveness(...)` and optional hooks to subclasses.
- `Mission` is an immutable definition; `MissionProgress` is mutable state. This
  separation keeps mission data reusable and safe.

### Interfaces

- `EcoAction` defines the behaviour every environmental action must provide.
- `GameListener` defines optional UI/progression callbacks.

### Method overriding

- Each level overrides `getScoringMultiplier` and `calculateMissionReward`.
- Each action overrides `getLevelEffectiveness`, and optionally
  `calculatePoints`, `calculateHealthImpact`, and `buildMessage`.
- `toString` is overridden in the domain classes for useful debugging output.

### Runtime polymorphism

`MissionManager` stores actions as `EcoAction` references and calls
`action.execute(context)`. The actual subclass (`CleanRiver`, `PlantTrees`, etc.)
is selected at runtime. The same happens with `EnvironmentLevel`: the manager
calls the level's scoring and reward methods through the abstract parent type.

### Constructors

Every class has a constructor that validates required data. Level constructors
register actions first and then missions, and `MissionManager` builds the complete
level catalogue in its constructor.

### Exception handling

The game throws checked exceptions for expected gameplay failures instead of
returning magic numbers or silently ignoring invalid input. See section 7.

### Collections

- `List<EnvironmentLevel>`, `List<Mission>`, `List<EcoAction>` for catalogues.
- `Map<String, Mission>`, `Map<Integer, EnvironmentLevel>`,
  `Map<String, EcoAction>` for fast lookup.
- `LinkedHashSet<String>` for used actions and completed missions (stable order).
- `LinkedHashMap<String, Integer>` for action-use counts and best scores.
- `CopyOnWriteArrayList<GameListener>` for safe listener iteration.
- `Collections.unmodifiableList/Set/Map` to protect internal state.

## 7. Exception hierarchy

```
EcoQuestException
  ActionException
    ActionNotApplicableException
    InvalidActionException
    InsufficientEnergyException
  LevelLockedException
  LevelNotFoundException
  MissionNotFoundException
  MissionNotActiveException
  MissionAlreadyCompletedException
  MissionNotCompleteException
  InvalidGameStateException
```

Typical UI handling:

- `LevelLockedException` -> show the unlock requirement.
- `MissionNotActiveException` -> tell the player to start a mission first.
- `InvalidActionException` / `ActionNotApplicableException` -> disable or explain
  the action button.
- `InsufficientEnergyException` -> show "not enough energy".
- `MissionNotCompleteException` -> show the remaining score/actions.
- `MissionAlreadyCompletedException` -> prevent replaying a completed mission for
  duplicate rewards.

## 8. Player integration without duplicating Player

The player-management module owns `Player`, `Achievement`, `GameTimer`, and
`ProgressManager`. This module does not import or recreate them. There are two
supported ways to connect them:

1. **Read the result directly** after `completeMission()`:

   ```java
   MissionResult result = manager.completeMission();
   int pointsAwarded = result.getTotalAwarded();
   int newLevelHealth = result.getLevelHealth();
   ```

2. **Implement `GameListener`** and update the Player/ProgressManager in the
   callbacks. The listener receives the live `MissionProgress`, the `MissionResult`,
   and the `GameProgress` snapshot.

If the Player already has eco-points, pass them as the starting total:

```java
MissionManager manager = new MissionManager(player.getName(), player.getEcoPoints());
```

The exact Player method names are deliberately not hard-coded here because they
belong to the teammate's module. The game logic only depends on the result and
listener data.

## 9. Sample test code

`samples/GameLogicDemo.java` is intentionally outside `src`. It demonstrates:

- locked-level exceptions,
- missing-mission exceptions,
- incomplete-mission exceptions,
- invalid-action exceptions,
- insufficient-energy exceptions,
- failed missions and abandon rollback,
- a full 12-mission playthrough,
- level unlocking and final game completion.

The demo ends with `All game-logic checks passed.` when the module is working.
