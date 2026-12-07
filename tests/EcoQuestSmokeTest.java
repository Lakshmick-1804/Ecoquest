import game.GameSession;
import game.CollisionManager;
import levels.EnvironmentLevel;
import levels.LevelCatalog;
import missions.MissionResult;
import missions.MissionState;
import objects.CollectibleItem;
import objects.DepositStation;
import objects.GameObject;
import player.Inventory;
import world.GameMap;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Headless verification of the EcoQuest game logic (no Swing window needed).
 */
public class EcoQuestSmokeTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        testLevelsAndMaps();
        testRiverMission();
        testForestMission();
        testBeachMission();
        testWaterMission();
        testBeachPenalty();
        testCollision();
        testSaveLoad();
        System.out.println("ALL CHECKS PASSED: " + checks);
    }

    private static void testLevelsAndMaps() {
        for (int n = 1; n <= LevelCatalog.COUNT; n++) {
            EnvironmentLevel level = LevelCatalog.create(n);
            check(level != null, "level " + n + " created");
            check(level.getLevelNumber() == n, "level number matches");
            check(LevelCatalog.title(n) != null && !LevelCatalog.title(n).isEmpty(), "title exists");
            GameMap map = level.createMap();
            check(map.getCols() > 0 && map.getRows() > 0, "map dimensions");
            check(map.getSpawnX() > 0 && map.getSpawnY() > 0, "spawn point");
            check(!map.getObjects().isEmpty(), "level has objects");
            MissionState mission = new MissionState(level.getName(), level.getTimeLimitSeconds());
            level.setupMission(mission);
            check(mission.getObjectives().size() >= 2, "objectives defined");
            check(mission.getTimeRemainingSeconds() >= 60, "timer configured");
        }
    }

    private static void testRiverMission() {
        EnvironmentLevel level = LevelCatalog.create(1);
        MissionState mission = start(level);
        GameMap map = level.createMap();
        Inventory inv = new Inventory(16);
        collect(level, map, mission, inv, "trash", 6);
        deposit(level, map, mission, inv, "recycle", "trash", 6);
        collect(level, map, mission, inv, "plastic", 5);
        deposit(level, map, mission, inv, "recycle", "plastic", 5);
        collect(level, map, mission, inv, "tool", 1);
        check(mission.isCompleted(), "river mission completes");
        check(mission.getScore() > 0, "river score positive");
        MissionResult result = mission.toResult();
        check(result.isWon(), "river result won");
    }

    private static void testForestMission() {
        EnvironmentLevel level = LevelCatalog.create(2);
        MissionState mission = start(level);
        GameMap map = level.createMap();
        Inventory inv = new Inventory(16);
        collect(level, map, mission, inv, "sapling", 5);
        plant(level, map, mission, inv, 5);
        collect(level, map, mission, inv, "water_can", 2);
        check(mission.isCompleted(), "forest mission completes");
        check(mission.getScore() > 0, "forest score positive");
    }

    private static void testBeachMission() {
        EnvironmentLevel level = LevelCatalog.create(3);
        MissionState mission = start(level);
        GameMap map = level.createMap();
        Inventory inv = new Inventory(16);
        collect(level, map, mission, inv, "plastic", 6);
        deposit(level, map, mission, inv, "recycle", "plastic", 6);
        collect(level, map, mission, inv, "metal", 5);
        deposit(level, map, mission, inv, "recycle", "metal", 5);
        check(mission.isCompleted(), "beach mission completes");
        check(mission.getScore() > 0, "beach score positive");
    }

    private static void testWaterMission() {
        EnvironmentLevel level = LevelCatalog.create(4);
        MissionState mission = start(level);
        GameMap map = level.createMap();
        Inventory inv = new Inventory(16);
        collect(level, map, mission, inv, "repair_kit", 4);
        repair(level, map, mission, inv, 4);
        collect(level, map, mission, inv, "water_can", 3);
        deliver(level, map, mission, inv, 3);
        check(mission.isCompleted(), "water mission completes");
        check(mission.getScore() > 0, "water score positive");
    }

    private static void testBeachPenalty() {
        EnvironmentLevel level = LevelCatalog.create(3);
        MissionState mission = start(level);
        GameMap map = level.createMap();
        Inventory inv = new Inventory(16);
        collect(level, map, mission, inv, "plastic", 1);
        int before = mission.getScore();
        int health = mission.getHealth();
        for (GameObject o : map.getObjects()) {
            if (o instanceof DepositStation) {
                DepositStation station = (DepositStation) o;
                if ("metal".equals(station.getAcceptedItemId())) {
                    level.handleStationInteraction(station, mission, inv);
                    break;
                }
            }
        }
        check(mission.getScore() < before || mission.getHealth() < health, "wrong bin penalized");
    }

    private static void testCollision() {
        EnvironmentLevel level = LevelCatalog.create(1);
        GameMap map = level.createMap();
        check(map.isSolidPixel(5 * GameMap.TILE_SIZE + 5, 14 * GameMap.TILE_SIZE + 5), "river water is solid");
        check(!map.isSolidPixel(map.getSpawnX(), map.getSpawnY()), "spawn is walkable");
        CollisionManager cm = new CollisionManager();
        entity.PlayerEntity player = new entity.PlayerEntity(map.getSpawnX(), map.getSpawnY());
        check(cm.canMove(player, map.getSpawnX() + 1, map.getSpawnY(), map), "open ground movement allowed");
        int waterX = 5 * GameMap.TILE_SIZE;
        int waterY = 14 * GameMap.TILE_SIZE;
        player.setPosition(waterX, waterY);
        check(!cm.canMove(player, waterX, waterY, map), "movement into water blocked");
    }

    private static void testSaveLoad() throws Exception {
        // Preserve any real save file so running tests never destroys player data.
        File saveFile = new File("saves", "ecoquest_save.txt");
        byte[] backup = saveFile.exists() ? Files.readAllBytes(saveFile.toPath()) : null;

        try {
            GameSession session = new GameSession();
            session.register("Test Hero");
            session.getProfile().addEcoPoints(120);
            session.getProfile().markLevelCompleted();
            MissionResult result = new MissionResult("River Rescue", true, 320, 320, 100, "done");
            List<String> unlocked = new ArrayList<String>();
            for (achievements.Achievement a : session.applyMissionResult(1, result)) unlocked.add(a.getName());
            check(session.getUnlockedLevel() == 2, "next level unlocks on win");
            check(session.getCompletedLevelCount() == 1, "completed level recorded");
            check(unlocked.size() >= 3, "achievements unlock on win");

            check(session.save(), "session saves");
            GameSession loaded = new GameSession();
            check(loaded.load(), "session loads");
            check("Test Hero".equals(loaded.getProfile().getName()), "name restored");
            check(loaded.getProfile().getTotalEcoPoints() == 120, "eco points restored");
            check(loaded.getUnlockedLevel() == 2, "unlock progress restored");
            check(loaded.getCompletedLevelCount() == 1, "completed levels restored");
            check(loaded.getAchievements().getUnlockedCount() == session.getAchievements().getUnlockedCount(),
                    "achievements restored");
        } finally {
            if (backup != null) {
                saveFile.getParentFile().mkdirs();
                Files.write(saveFile.toPath(), backup);
            } else if (saveFile.exists()) {
                saveFile.delete();
            }
        }
    }

    private static MissionState start(EnvironmentLevel level) {
        MissionState mission = new MissionState(level.getName(), level.getTimeLimitSeconds());
        level.setupMission(mission);
        return mission;
    }

    private static void collect(EnvironmentLevel level, GameMap map, MissionState mission, Inventory inv,
                                String kind, int count) {
        int collected = 0;
        for (GameObject o : map.getObjects()) {
            if (collected >= count) break;
            if (o instanceof CollectibleItem) {
                CollectibleItem item = (CollectibleItem) o;
                if (kind.equals(item.getItemId()) && item.isActive()) {
                    boolean handled = level.handleCollect(item, mission, inv);
                    check(handled, "collect handled: " + kind);
                    check(!item.isActive(), "item removed after collect: " + kind);
                    collected++;
                }
            }
        }
        check(collected == count, "collected " + count + " x " + kind + " (got " + collected + ")");
    }

    private static void deposit(EnvironmentLevel level, GameMap map, MissionState mission, Inventory inv,
                                String stationKind, String acceptedId, int count) {
        int done = 0;
        for (GameObject o : map.getObjects()) {
            if (done >= count) break;
            if (o instanceof DepositStation) {
                DepositStation station = (DepositStation) o;
                if (stationKind.equals(station.getKind()) && acceptedId.equals(station.getAcceptedItemId())) {
                    while (done < count && inv.has(acceptedId, 1)) {
                        level.handleStationInteraction(station, mission, inv);
                        done++;
                    }
                }
            }
        }
        check(done == count, "deposited " + count + " x " + acceptedId);
    }

    private static void plant(EnvironmentLevel level, GameMap map, MissionState mission, Inventory inv, int count) {
        int done = 0;
        for (GameObject o : map.getObjects()) {
            if (done >= count) break;
            if (o instanceof DepositStation && "plant".equals(((DepositStation) o).getKind()) && o.isActive()) {
                level.handleStationInteraction((DepositStation) o, mission, inv);
                done++;
            }
        }
        check(done == count, "planted " + count + " saplings");
    }

    private static void repair(EnvironmentLevel level, GameMap map, MissionState mission, Inventory inv, int count) {
        int done = 0;
        for (GameObject o : map.getObjects()) {
            if (done >= count) break;
            if (o instanceof DepositStation && "repair".equals(((DepositStation) o).getKind()) && o.isActive()) {
                level.handleStationInteraction((DepositStation) o, mission, inv);
                done++;
            }
        }
        check(done == count, "repaired " + count + " leaks");
    }

    private static void deliver(EnvironmentLevel level, GameMap map, MissionState mission, Inventory inv, int count) {
        int done = 0;
        for (GameObject o : map.getObjects()) {
            if (done >= count) break;
            if (o instanceof DepositStation && "water".equals(((DepositStation) o).getKind())) {
                while (done < count && inv.has("water_can", 1)) {
                    level.handleStationInteraction((DepositStation) o, mission, inv);
                    done++;
                }
            }
        }
        check(done == count, "delivered " + count + " water cans");
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new RuntimeException("FAILED: " + message);
    }
}
