package samples;

import actions.ActionOutcome;
import actions.EcoAction;
import exceptions.ActionException;
import exceptions.InsufficientEnergyException;
import exceptions.InvalidActionException;
import exceptions.LevelLockedException;
import exceptions.MissionNotCompleteException;
import exceptions.MissionNotFoundException;
import levels.EnvironmentLevel;
import missions.GameListener;
import missions.Mission;
import missions.MissionManager;
import missions.MissionProgress;
import missions.MissionResult;
import missions.MissionStatus;

/**
 * Standalone demonstration and smoke test for the EcoQuest game logic.
 *
 * <p>This file lives outside {@code src} on purpose. It is not part of the
 * application; it only exercises the logic classes. Run it with assertions
 * enabled if desired:</p>
 *
 * <pre>
 * javac -d build src/**&#47;*.java samples/GameLogicDemo.java
 * java -cp build samples.GameLogicDemo
 * </pre>
 */
public class GameLogicDemo {

    public static void main(String[] args) {
        try {
            demonstrateExceptions();
            demonstrateAbandonRollback();
            playFullGame();
            System.out.println();
            System.out.println("All game-logic checks passed.");
        } catch (Exception ex) {
            System.err.println("DEMO FAILED: " + ex);
            ex.printStackTrace();
        }
    }

    private static void demonstrateExceptions() throws Exception {
        System.out.println("=== 1. Exception handling ===");
        MissionManager manager = new MissionManager("Exception Tester");

        try {
            manager.startMission("FOREST-1");
        } catch (LevelLockedException ex) {
            System.out.println("Locked level handled: " + ex.getMessage());
        }

        try {
            manager.startMission("MISSING-MISSION");
        } catch (MissionNotFoundException ex) {
            System.out.println("Missing mission handled: " + ex.getMessage());
        }

        manager.startMission("RIVER-1");

        try {
            manager.completeMission();
        } catch (MissionNotCompleteException ex) {
            System.out.println("Incomplete mission handled: " + ex.getMessage());
        }

        try {
            manager.performAction("plant_trees");
        } catch (InvalidActionException ex) {
            System.out.println("Invalid action handled: " + ex.getMessage());
        }

        // Deliberately waste the whole energy budget on low-value recycling.
        try {
            while (!manager.isMissionFailed()) {
                manager.performAction("recycle_waste");
            }
        } catch (InsufficientEnergyException ex) {
            System.out.println("Out-of-energy action handled: " + ex.getMessage());
        }

        System.out.println("Mission status after wasting energy: "
                + manager.getCurrentMissionStatus()
                + " (failed=" + manager.isMissionFailed() + ")");
        check(manager.isMissionFailed(), "The wasted-energy attempt should have failed.");

        try {
            manager.completeMission();
        } catch (MissionNotCompleteException ex) {
            System.out.println("Failed mission cannot be claimed: " + ex.getMessage());
        }

        manager.abandonMission();
        check(manager.getTotalEcoPoints() == 0,
                "Abandoning a failed mission must not award points.");
        System.out.println("Failed attempt abandoned safely. Eco-points: "
                + manager.getTotalEcoPoints());

        // Build a different attempt that meets the objective but uses all energy,
        // then show that another action is rejected cleanly.
        manager.startMission("RIVER-1");
        manager.performAction("clean_river");
        manager.performAction("save_water");
        manager.performAction("clean_river");
        manager.performAction("clean_river");
        try {
            manager.performAction("clean_river");
        } catch (InsufficientEnergyException ex) {
            System.out.println("Out-of-energy action handled: " + ex.getMessage());
        }
        manager.abandonMission();
        System.out.println();
    }

    private static void demonstrateAbandonRollback() throws Exception {
        System.out.println("=== 2. Abandon rollback ===");
        MissionManager manager = new MissionManager("Rollback Tester");
        manager.startMission("RIVER-1");
        int healthBefore = manager.getCurrentLevel().getEnvironmentalHealth();

        ActionOutcome outcome = manager.performAction("clean_river");
        int healthAfterAction = manager.getCurrentLevel().getEnvironmentalHealth();
        System.out.println("Action: " + outcome.getSummary());
        System.out.println("Health before=" + healthBefore + ", after action=" + healthAfterAction);

        manager.abandonMission();
        int healthAfterAbandon = manager.getCurrentLevel().getEnvironmentalHealth();
        System.out.println("Health after abandon=" + healthAfterAbandon
                + " (should equal " + healthBefore + ")");
        System.out.println("Eco-points after abandon=" + manager.getTotalEcoPoints()
                + " (mission score was discarded)");
        check(healthAfterAbandon == healthBefore,
                "Abandoning a mission must roll back level health.");
        check(manager.getTotalEcoPoints() == 0,
                "Abandoning a mission must not award points.");
        System.out.println();
    }

    private static void playFullGame() throws Exception {
        System.out.println("=== 3. Full playthrough ===");
        MissionManager manager = new MissionManager("Aarav");

        manager.addGameListener(new GameListener() {
            @Override
            public void onLevelUnlocked(EnvironmentLevel level) {
                System.out.println(">>> NEW LEVEL UNLOCKED: " + level.getLevelName());
            }

            @Override
            public void onMissionFailed(EnvironmentLevel level,
                                        Mission mission,
                                        MissionProgress progress) {
                System.out.println(">>> MISSION FAILED: " + mission.getTitle());
            }

            @Override
            public void onGameCompleted() {
                System.out.println(">>> ECOQUEST COMPLETE: the planet is recovering!");
            }
        });

        // These action orders are balanced to complete every mission. A real
        // player is free to experiment with different combinations.
        playMission(manager, "RIVER-1",
                "clean_river", "save_water", "clean_river", "clean_river");
        playMission(manager, "RIVER-2",
                "save_water", "clean_river", "save_water", "clean_river", "clean_river");
        playMission(manager, "RIVER-3",
                "clean_river", "recycle_waste", "clean_river", "save_water",
                "clean_river", "clean_river");

        playMission(manager, "FOREST-1",
                "plant_trees", "plant_trees", "plant_trees");
        playMission(manager, "FOREST-2",
                "plant_trees", "recycle_waste", "plant_trees", "plant_trees");
        playMission(manager, "FOREST-3",
                "recycle_waste", "plant_trees", "save_water", "plant_trees", "plant_trees");

        playMission(manager, "BEACH-1",
                "clean_river", "recycle_waste", "clean_river", "recycle_waste");
        playMission(manager, "BEACH-2",
                "clean_river", "recycle_waste", "clean_river", "recycle_waste", "recycle_waste");
        playMission(manager, "BEACH-3",
                "plant_trees", "clean_river", "recycle_waste", "clean_river",
                "recycle_waste", "recycle_waste");

        playMission(manager, "WATER-1",
                "save_water", "clean_river", "save_water", "save_water");
        playMission(manager, "WATER-2",
                "clean_river", "save_water", "clean_river", "save_water", "save_water");
        playMission(manager, "WATER-3",
                "clean_river", "recycle_waste", "save_water", "clean_river",
                "save_water", "save_water");

        System.out.println();
        System.out.println("Final player: " + manager.getPlayerId());
        System.out.println("Total eco-points: " + manager.getTotalEcoPoints());
        System.out.println("Missions completed: " + manager.getCompletedMissionCount()
                + "/" + manager.getTotalMissionCount());
        System.out.println("World health: " + manager.getWorldHealthBar()
                + " (" + manager.getOverallHealthStatus() + ")");
        System.out.println("Game complete: " + manager.isGameCompleted());

        for (EnvironmentLevel level : manager.getLevels()) {
            System.out.println("  Level " + level.getLevelNumber() + " "
                    + level.getLevelName() + ": "
                    + level.getHealthBar() + ", grade " + level.getHealthGrade()
                    + ", unlocked=" + manager.isLevelUnlocked(level.getLevelNumber()));
        }

        check(manager.isGameCompleted(), "Demo did not complete the game.");
        check(manager.getCompletedMissionCount() == manager.getTotalMissionCount(),
                "Mission completion count mismatch.");
        check(manager.getTotalEcoPoints() > 0, "Completed game must award eco-points.");
        for (EnvironmentLevel level : manager.getLevels()) {
            check(manager.isLevelUnlocked(level.getLevelNumber()),
                    "Every level should be unlocked after the full playthrough.");
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    private static void playMission(MissionManager manager,
                                    String missionId,
                                    String... actionIds) throws Exception {
        Mission mission = manager.startMission(missionId);
        System.out.println();
        System.out.println("Mission: " + mission.getTitle()
                + " | " + mission.getObjectiveDescription()
                + " | energy " + mission.getEnergyBudget());

        for (String actionId : actionIds) {
            EcoAction action = mission.findAction(actionId);
            if (action == null) {
                throw new IllegalStateException("Unknown demo action: " + actionId);
            }
            ActionOutcome outcome = manager.performAction(actionId);
            System.out.println("  " + action.getName() + " -> +" + outcome.getEcoPoints()
                    + " points, score " + manager.getCurrentMissionScore()
                    + "/" + mission.getTargetScore()
                    + ", energy " + manager.getCurrentEnergyRemaining()
                    + ", combo " + manager.getCurrentComboStreak());
        }

        if (!manager.isMissionComplete()) {
            throw new IllegalStateException("Demo sequence did not complete " + missionId
                    + ". Missing: "
                    + manager.getCurrentMissionProgress().getMissingRequiredActions());
        }

        MissionResult result = manager.completeMission();
        System.out.println("  RESULT: " + result.getSummary());
        System.out.println("  Status: " + manager.getMissionStatus(missionId)
                + ", level completion " + manager.getLevelCompletionPercentage(
                        manager.getCurrentLevel().getLevelNumber()) + "%");
    }
}
