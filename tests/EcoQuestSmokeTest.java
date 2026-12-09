import achievements.Achievement;
import energy.EnergyBoard;
import energy.EnergySource;
import forest.ForestGoal;
import forest.ForestSpecies;
import forest.ForestStage;
import forest.ForestTerrain;
import forest.ForestTool;
import game.CollisionManager;
import game.GameEngine;
import game.GameSession;
import instructions.GameInstructions;
import levels.EnvironmentLevel;
import levels.LevelCatalog;
import missions.MissionResult;
import missions.MissionState;
import objects.CollectibleItem;
import objects.DepositStation;
import objects.GameObject;
import objects.WasteCategory;
import ocean.CoastalBoard;
import ocean.CoastalMeasure;
import ocean.CoastalZone;
import player.Inventory;
import player.PlayerProfile;
import utilities.SaveManager;
import world.GameMap;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Headless verification of the EcoQuest game logic (no Swing window needed).
 */
public class EcoQuestSmokeTest {
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        testLevelCatalogAndInstructions();
        testRiverSharedWasteColours();
        testRiverMission();
        testForestRules();
        testForestStages();
        testCoastalRules();
        testCoastalPlan();
        testEnergyRules();
        testEnergyPlan();
        testEngineAndCollision();
        testFreshProfilesAreIsolated();
        testPerPlayerSaveRestore();
        testOlderSaveDefaults();
        testCorruptSaveQuarantine();
        testLegacySaveOnlyMatchesOwner();
        testAppDataDefaultSavePath();
        testJourneyRestartCelebratesAgain();
        System.out.println("ALL CHECKS PASSED: " + checks);
    }

    private static void testLevelCatalogAndInstructions() {
        check(LevelCatalog.COUNT == 4, "four worlds are catalogued");

        for (int n = 1; n <= LevelCatalog.COUNT; n++) {
            check(notEmpty(LevelCatalog.title(n)), "title exists for world " + n);
            check(notEmpty(LevelCatalog.tagline(n)), "tagline exists for world " + n);
            check(notEmpty(LevelCatalog.objectiveSummary(n)), "objective summary exists for world " + n);
            check(LevelCatalog.accent(n) != null, "accent colour exists for world " + n);
            check(notEmpty(LevelCatalog.icon(n)), "icon exists for world " + n);

            GameInstructions content = LevelCatalog.instructions(n);
            check(content != null, "instructions exist for world " + n);
            check(content.getLevelNumber() == n, "instruction level number matches " + n);
            check(LevelCatalog.title(n).equals(content.getTitle()), "instruction title matches world " + n);
            check(notEmpty(content.getSubtitle()), "instruction subtitle exists for world " + n);
            check(notEmpty(content.getGoal()), "instruction goal exists for world " + n);
            check(content.getControls().size() >= 4, "controls listed for world " + n);
            check(content.getHowToPlay().size() >= 5, "how-to-play steps listed for world " + n);
            check(content.getRules().size() >= 3, "rules listed for world " + n);
            check(content.getResources().size() >= 3, "resources listed for world " + n);
            check(content.getScoring().size() >= 2, "scoring listed for world " + n);
            check(content.getSpecialMechanics().size() >= 2, "special mechanics listed for world " + n);
            check(!content.getWin().isEmpty(), "win condition listed for world " + n);
            check(!content.getLose().isEmpty(), "lose condition listed for world " + n);
            check(notEmpty(content.getNote()), "closing note exists for world " + n);
            check(content.isTimed() == (n == 1 || n == 4), "only River and Energy are timed");
            check(content.getVisual() == (n == 1 ? GameInstructions.Visual.RIVER_COLORS
                    : n == 2 ? GameInstructions.Visual.FOREST_LEGEND
                    : n == 3 ? GameInstructions.Visual.COASTAL_PLAN
                    : GameInstructions.Visual.ENERGY_GRID), "instruction visual matches world " + n);

            EnvironmentLevel action = LevelCatalog.create(n);
            if (n == 1) {
                check(action != null, "River Rescue has a character level");
                check(LevelCatalog.isActionLevel(n), "River Rescue is the action level");
            } else {
                check(action == null, "world " + n + " uses its dedicated screen");
                check(!LevelCatalog.isActionLevel(n), "world " + n + " is not an action level");
            }
        }

        check(LevelCatalog.isStrategyLevel(2), "Forest Guardian is the strategy level");
        check(LevelCatalog.isCoastalLevel(3), "Coastal Guardians is the coastal level");
        check(LevelCatalog.isEnergyLevel(4), "Energy Guardians is the energy level");
        check(LevelCatalog.create(0) == null && LevelCatalog.create(5) == null,
                "out-of-range level factories are safe");
    }

    private static void testRiverSharedWasteColours() {
        check(WasteCategory.TRASH.getColor().equals(new Color(82, 90, 92)),
                "trash uses the shared dark grey");
        check(WasteCategory.PLASTIC.getColor().equals(new Color(236, 138, 42)),
                "plastic uses the shared orange");
        check(!WasteCategory.TRASH.getColor().equals(WasteCategory.PLASTIC.getColor()),
                "waste types have distinct colours");
        check("trash".equals(WasteCategory.TRASH.getItemId())
                && "deposit_trash".equals(WasteCategory.TRASH.getObjectiveId()),
                "trash ids are stable");
        check("plastic".equals(WasteCategory.PLASTIC.getItemId())
                && "deposit_plastic".equals(WasteCategory.PLASTIC.getObjectiveId()),
                "plastic ids are stable");
        check(WasteCategory.fromItemId("trash") == WasteCategory.TRASH,
                "trash item id resolves to its category");
        check(WasteCategory.fromItemId("plastic") == WasteCategory.PLASTIC,
                "plastic item id resolves to its category");
        check(WasteCategory.fromItemId("tool") == null, "bonus tool is not a waste category");

        EnvironmentLevel level = LevelCatalog.create(1);
        GameMap map = level.createMap();
        MissionState mission = start(level);

        for (int i = 0; i < 2; i++) {
            WasteCategory category = i == 0 ? WasteCategory.TRASH : WasteCategory.PLASTIC;
            check(categoryOfObjective(mission, category.getObjectiveId()) != null,
                    "HUD objective uses the shared " + category.getItemId() + " id");

            int items = 0;
            DepositStation station = null;
            for (GameObject o : map.getObjects()) {
                if (o instanceof CollectibleItem
                        && category.getItemId().equals(((CollectibleItem) o).getItemId())) {
                    items++;
                }
                if (o instanceof DepositStation
                        && ((DepositStation) o).getWasteCategory() == category) {
                    station = (DepositStation) o;
                }
            }
            check(items > 0, "river contains shared " + category.getItemId() + " items");
            check(station != null, "river contains a matching " + category.getItemId() + " bin");
            check(category.getItemId().equals(station.getAcceptedItemId()),
                    "station accepts the shared " + category.getItemId() + " id");
            check(category.getObjectiveId().equals(station.getObjectiveId()),
                    "station uses the shared " + category.getItemId() + " objective");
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
        check("HEALTH".equals(level.getHealthLabel()), "river keeps health label");
        MissionResult result = mission.toResult();
        check(result.isWon(), "river result won");

        EnvironmentLevel wrong = LevelCatalog.create(1);
        MissionState wrongMission = start(wrong);
        GameMap wrongMap = wrong.createMap();
        Inventory wrongInv = new Inventory(8);
        collect(wrong, wrongMap, wrongMission, wrongInv, "trash", 1);
        DepositStation plasticBin = null;
        for (GameObject o : wrongMap.getObjects()) {
            if (o instanceof DepositStation
                    && ((DepositStation) o).getWasteCategory() == WasteCategory.PLASTIC) {
                plasticBin = (DepositStation) o;
                break;
            }
        }
        check(plasticBin != null, "plastic bin available for wrong-deposit test");
        int health = wrongMission.getHealth();
        wrong.handleStationInteraction(plasticBin, wrongMission, wrongInv);
        check(wrongMission.getHealth() < health, "wrong river bin penalizes river health");
        check(wrongInv.has("trash", 1), "wrong river bin keeps the item in inventory");
    }

    private static void testForestRules() {
        ForestStage stage = ForestStage.create(1);
        check(stage != null, "forest stage 1 exists");
        check(stage.getTile(ForestStage.COLS - 1, ForestStage.ROWS - 1) != null,
                "forest board has every tile");
        check(stage.getRestorationPoints() == stage.getStartingRestorationPoints(),
                "forest starts with its full RP budget");
        check(stage.getStartingRestorationPoints() == 30, "stage 1 has a 30 RP budget");
        check(stage.getGoals().size() == 5, "stage 1 has five goals");
        check(!stage.isComplete(), "forest stage does not start complete");
        check(stage.getTile(0, 0).isLockedTree()
                && stage.getTile(0, 0).getTree() == ForestSpecies.PINE,
                "stage 1 starts with a permanent pine");
        check(stage.getTile(3, 0).isLockedTree()
                && stage.getTile(3, 0).getTree() == ForestSpecies.OAK,
                "stage 1 starts with a permanent oak");

        check(contains(stage.validate(ForestTool.PINE, 2, 0), "dry"),
                "pine explains its dry-soil requirement");
        check(contains(stage.validate(ForestTool.OAK, 0, 1), "rich"),
                "oak explains its rich-soil requirement");
        check(contains(stage.validate(ForestTool.WILLOW, 5, 0), "within 2"),
                "willow explains its water requirement");
        check(contains(stage.validate(ForestTool.PINE, 0, 1), "gap"),
                "tree spacing rule is explained");
        check(contains(stage.validate(ForestTool.HABITAT, 0, 1), "2 trees"),
                "habitat explains its tree requirement");
        check(contains(stage.validate(ForestTool.WATER, 3, 3), "rock"),
                "water creation explains the rock restriction");
        check(contains(stage.validate(ForestTool.RESTORE, 4, 0), "Damaged"),
                "restore explains its damaged-land requirement");
        check(contains(stage.validate(ForestTool.REMOVE, 0, 0), "permanent"),
                "permanent trees cannot be removed");

        int healthBefore = stage.getHealth();
        int pointsBefore = stage.getRestorationPoints();
        check(stage.apply(ForestTool.PINE, 0, 4), "valid pine placement accepted");
        check(stage.getPlantedSpeciesCount(ForestSpecies.PINE) == 1, "pine placement counted");
        check(stage.getRestorationPoints() == pointsBefore - 3, "pine spends 3 RP");
        check(stage.getHealth() > healthBefore, "tree placement improves ecosystem health");
        check(contains(stage.validate(ForestTool.PINE, 1, 4), "gap"),
                "orthogonal tree spacing remains enforced");
        check(!stage.apply(ForestTool.PINE, 1, 4), "invalid spacing rejected without mutation");

        int pointsAfterPlanting = stage.getRestorationPoints();
        check(stage.apply(ForestTool.REMOVE, 0, 4), "placed tree can be removed");
        check(stage.getPlantedSpeciesCount(ForestSpecies.PINE) == 0, "removed tree is cleared");
        check(stage.getRestorationPoints() > pointsAfterPlanting, "removal refunds RP");

        check(stage.apply(ForestTool.RESTORE, 7, 2), "damaged land can be restored");
        check(stage.getRestoredCount() == 1, "restoration is counted");
        check(stage.getTile(7, 2).getTerrain() == ForestTerrain.RICH,
                "restored soil becomes rich ground");
        check(contains(stage.validate(ForestTool.RESTORE, 7, 2), "Damaged"),
                "restoration cannot repeat on healthy soil");
    }

    private static void testForestStages() {
        check(ForestStage.COUNT == 2, "Forest Guardian has exactly two stages");
        check(ForestStage.create(0) == null && ForestStage.create(3) == null,
                "no third or zero-index Forest stage exists");

        for (int n = 1; n <= ForestStage.COUNT; n++) {
            ForestStage stage = ForestStage.create(n);
            check(stage != null, "forest stage " + n + " created");
            check(stage.getNumber() == n, "forest stage " + n + " numbered");
            check(notEmpty(stage.getTitle()), "forest stage " + n + " has a title");
            check(notEmpty(stage.getBrief()), "forest stage " + n + " has a briefing");
            check(stage.getGoals().size() >= 5, "forest stage " + n + " has goals");
            check(stage.getStartingRestorationPoints() > 0, "forest stage " + n + " has budget");
            check(stage.getRestorationPoints() == stage.getStartingRestorationPoints(),
                    "forest stage " + n + " starts with full RP");
            check(!stage.isComplete(), "forest stage " + n + " starts incomplete");
        }

        ForestStage stage1 = ForestStage.create(1);
        applyStage(stage1, ForestTool.PINE, 1, 1);
        applyStage(stage1, ForestTool.PINE, 7, 0);
        applyStage(stage1, ForestTool.OAK, 3, 2);
        applyStage(stage1, ForestTool.OAK, 2, 3);
        applyStage(stage1, ForestTool.RESTORE, 7, 2);
        applyStage(stage1, ForestTool.RESTORE, 6, 4);
        check(stage1.isComplete(), "stage 1 completes through a valid plan");
        check(stage1.getPlantedSpeciesCount(ForestSpecies.PINE) == 2, "stage 1 has two new pines");
        check(stage1.getPlantedSpeciesCount(ForestSpecies.OAK) == 2, "stage 1 has two new oaks");
        check(stage1.getRestoredCount() == 2, "stage 1 restores both damaged patches");
        check(stage1.getDamagedRemaining() == 0, "stage 1 clears all damaged land");
        check(stage1.getHealth() >= 45, "stage 1 reaches its health goal");
        check(stage1.getRestorationPoints() >= 0, "stage 1 never overspends RP");
        check(stage1.getScore() > 0, "stage 1 has a positive score");
        for (ForestGoal goal : stage1.getGoals()) {
            check(goal.isComplete(stage1), "stage 1 goal complete: " + goal.getDescription());
        }

        ForestStage stage2 = ForestStage.create(2);
        check(stage2.getStartingRestorationPoints() == 55, "stage 2 has a 55 RP budget");
        check(stage2.getGoals().size() == 9, "stage 2 has nine goals");
        check(stage2.getDamagedRemaining() == 4, "stage 2 starts with four damaged patches");
        check(hasGoal(stage2, ForestGoal.Type.WATER_SOURCES), "stage 2 requires a new water source");
        check(hasGoal(stage2, ForestGoal.Type.HABITATS), "stage 2 requires habitats");
        check(hasGoal(stage2, ForestGoal.Type.BIODIVERSITY), "stage 2 requires biodiversity");
        check(hasGoal(stage2, ForestGoal.Type.CONNECTED_HABITATS),
                "stage 2 requires connected habitats");

        applyStage(stage2, ForestTool.RESTORE, 2, 1);
        applyStage(stage2, ForestTool.RESTORE, 6, 1);
        applyStage(stage2, ForestTool.WATER, 5, 4);
        applyStage(stage2, ForestTool.PINE, 1, 1);
        applyStage(stage2, ForestTool.PINE, 0, 4);
        applyStage(stage2, ForestTool.OAK, 3, 1);
        applyStage(stage2, ForestTool.OAK, 2, 3);
        applyStage(stage2, ForestTool.WILLOW, 5, 2);
        applyStage(stage2, ForestTool.WILLOW, 6, 3);
        applyStage(stage2, ForestTool.HABITAT, 4, 2);
        applyStage(stage2, ForestTool.HABITAT, 2, 2);

        check(stage2.isComplete(), "stage 2 completes through a valid plan");
        check(stage2.getPlantedSpeciesCount(ForestSpecies.PINE) == 2, "stage 2 has two new pines");
        check(stage2.getPlantedSpeciesCount(ForestSpecies.OAK) == 2, "stage 2 has two new oaks");
        check(stage2.getPlantedSpeciesCount(ForestSpecies.WILLOW) == 2, "stage 2 has two new willows");
        check(stage2.getRestoredCount() == 2, "stage 2 restores two damaged patches");
        check(stage2.getWaterSourceCount() == 1, "stage 2 creates one water source");
        check(stage2.getHabitatCount() == 2, "stage 2 builds two habitats");
        check(stage2.getConnectedHabitats() == 2, "stage 2 links both habitats");
        check(stage2.getHealth() >= 65, "stage 2 reaches its health goal");
        check(stage2.getBiodiversity() >= 55, "stage 2 reaches its biodiversity goal");
        check(stage2.getRestorationPoints() >= 0, "stage 2 never overspends RP");
        check(stage2.getScore() > 0, "stage 2 has a positive score");
        for (ForestGoal goal : stage2.getGoals()) {
            check(goal.isComplete(stage2), "stage 2 goal complete: " + goal.getDescription());
        }
    }

    private static void testCoastalRules() {
        CoastalBoard board = new CoastalBoard();
        check(board.getZoneCount() == CoastalBoard.ZONE_COUNT, "coastal board has six zones");
        check(board.getBudget() == CoastalBoard.START_BUDGET, "coastal budget is 18");
        check(board.getRemainingBudget() == 18, "coastal plan starts with full budget");
        check(board.getProtectedCount() == 0, "coastal plan starts unprotected");
        check(board.getHealth() == CoastalBoard.BASE_HEALTH, "coastal health starts at 25");
        check(!board.isGoalMet(), "coastal plan starts short of its goal");

        check(contains(board.placementProblem(CoastalMeasure.CORAL_NURSERY, 0), "does not solve"),
                "a mismatched measure explains the mismatch");
        check(contains(board.placementProblem(CoastalMeasure.DUNE_FENCE, 2), "Wetland Filter"),
                "invalid placement names a measure that works");
        check(contains(board.placementProblem(null, 0), "Choose a protection measure"),
                "placement requires a selected measure");

        check(board.place(CoastalMeasure.DUNE_FENCE, 0), "dune fence protects the north beach");
        check(board.getRemainingBudget() == 15, "placing a measure spends its budget");
        check(board.getProtectedCount() == 1, "placed measure is counted");
        check(board.getHealth() == 35, "placed measure raises coastal health");
        check(contains(board.placementProblem(CoastalMeasure.MANGROVE, 0), "already protected"),
                "protected zones reject a second measure");
        check(board.remove(0), "right-click removes a measure");
        check(board.getRemainingBudget() == 18, "removal refunds the full cost");
        check(board.getHealth() == CoastalBoard.BASE_HEALTH, "removal restores base health");
        check(!board.remove(0), "removing an empty zone is safe");
    }

    private static void testCoastalPlan() {
        CoastalBoard board = new CoastalBoard();
        check(board.place(CoastalMeasure.DUNE_FENCE, 0), "north beach plan placed");
        check(board.place(CoastalMeasure.CORAL_NURSERY, 1), "coral nursery plan placed");
        check(board.place(CoastalMeasure.WETLAND_FILTER, 2), "wetland filter plan placed");
        check(board.place(CoastalMeasure.CLEANUP_SKIMMER, 3), "harbour skimmer plan placed");
        check(board.place(CoastalMeasure.MANGROVE, 4), "mangrove buffer plan placed");

        check(board.getProtectedCount() == 5, "five zones are protected");
        check(board.getRemainingBudget() == 0, "five-zone plan uses the full 18 budget");
        check(board.getHealth() == 89, "five-zone plan reaches 89 coastal health");
        check(board.isGoalMet(), "coastal plan meets both goals");
        check(!board.place(CoastalMeasure.BUOY_FIELD, 5), "a sixth measure cannot exceed the budget");
        check(contains(board.getMessage(), "Not enough budget"), "budget refusal is explained");

        board.submit();
        check(board.isGoalMet(), "goal remains met after submission");
        check(contains(board.getMessage(), "submitted"), "successful submission is reported");
        check(board.getScore() == 778, "coastal score follows its scoring rules");
        check(board.getEcoPoints() == 259, "coastal eco points follow the shared formula");
        check(board.getLastZoneIndex() == 4, "last placed zone is tracked for inspection");

        board.reset();
        check(board.getProtectedCount() == 0, "reset clears every zone");
        check(board.getRemainingBudget() == 18, "reset returns the full budget");
        check(board.getHealth() == CoastalBoard.BASE_HEALTH, "reset restores base health");
        check(!board.isGoalMet(), "reset clears the goal state");
        check(!board.place(CoastalMeasure.DUNE_FENCE, 5), "wrong measure still rejected after reset");
        for (CoastalZone zone : board.getZones()) {
            check(zone.getAcceptedMeasures().size() > 0, "every zone lists at least one solution");
        }
    }

    private static void testEnergyRules() {
        EnergyBoard board = new EnergyBoard();
        check(board.getDistrictCount() == EnergyBoard.DISTRICT_COUNT, "energy board has four districts");
        check(board.getBudget() == EnergyBoard.START_BUDGET, "energy budget is 12");
        check(board.getImpact() == 0, "energy plan starts with zero impact");
        check(board.getTimeLimitSeconds() == 180, "energy planning clock is 180 seconds");
        check(board.getAvailableCount(EnergySource.SOLAR) == 2, "two solar cards are available");
        check(board.getAvailableCount(EnergySource.WIND) == 2, "two wind cards are available");
        check(board.getAvailableCount(EnergySource.HYDRO) == 1, "one hydro card is available");
        check(board.getAvailableCount(EnergySource.GEOTHERMAL) == 1, "one geothermal card is available");
        check(!board.isGoalMet(), "energy plan starts incomplete");

        check(board.assign(0, EnergySource.WIND) != null, "a source can be assigned");
        check(board.getDistrict(0).getSupply() == 3, "wind supplies three without its site bonus");
        check(!board.getDistrict(0).isDemandMet(), "a short district is detected");
        check(board.getSpent() == 2, "assigned source spends its budget");
        board.assign(0, EnergySource.WIND);
        check(!board.getDistrict(0).isAssigned(), "clicking the same source removes it");
        check(board.getSpent() == 0, "removing a source refunds its cost");
        check(board.getAvailableCount(EnergySource.WIND) == 2, "removed card returns to the deck");

        check(board.assign(1, EnergySource.HYDRO) != null, "hydro can be assigned to a district");
        check(board.getAvailableCount(EnergySource.HYDRO) == 0, "hydro card leaves the deck");
        board.assign(2, EnergySource.HYDRO);
        check(contains(board.getMessage(), "No Hydro"), "the one-card limit is explained");
        check(!board.getDistrict(2).isAssigned(), "a duplicate limited card is rejected");
        board.assign(1, EnergySource.HYDRO);

        board.assign(0, EnergySource.SOLAR);
        check(board.getDistrict(0).getSupply() == 4, "solar gains a site bonus at Sunny Acres");
        board.assign(1, EnergySource.WIND);
        check(board.getDistrict(1).getSupply() == 4, "wind gains a site bonus at Windy Ridge");
        board.assign(2, EnergySource.HYDRO);
        check(board.getDistrict(2).getSupply() == 7, "hydro gains a site bonus at River Town");
        board.assign(3, EnergySource.GEOTHERMAL);
        check(board.getDistrict(3).getSupply() == 6, "geothermal gains a site bonus at Geo Springs");
        check(board.getSpent() == 12, "the valid plan uses the full budget");
        check(board.getImpact() == 3, "the valid plan has three impact");
        check(board.isAllDemandsMet(), "all four demands are met");
        check(board.isGoalMet(), "valid energy plan meets its goal");

        board.reset();
        check(board.getSpent() == 0 && board.getImpact() == 0, "reset clears cost and impact");
        check(board.getAvailableCount(EnergySource.HYDRO) == 1, "reset restores hydro");
        check(!board.isGoalMet(), "reset clears the goal");
    }

    private static void testEnergyPlan() {
        EnergyBoard board = new EnergyBoard();
        check(board.assign(0, EnergySource.SOLAR) != null, "solar assigned to Sunny Acres");
        check(board.assign(1, EnergySource.WIND) != null, "wind assigned to Windy Ridge");
        check(board.assign(2, EnergySource.HYDRO) != null, "hydro assigned to River Town");
        check(board.assign(3, EnergySource.GEOTHERMAL) != null, "geothermal assigned to Geo Springs");
        check(board.submit(), "balanced energy plan submits successfully");
        check(board.getScore() == 600, "energy score follows its scoring rules");
        check(board.getEcoPoints() == 200, "energy eco points follow the shared formula");
        check(board.getGridHealth() == 100, "submitted energy plan has full grid health");
        check(board.getLastDistrictIndex() == 3, "last assigned district is tracked");

        EnergyBoard shortfall = new EnergyBoard();
        shortfall.assign(0, EnergySource.SOLAR);
        check(!shortfall.submit(), "incomplete energy plan cannot submit");
        check(contains(shortfall.getMessage(), "every district"), "incomplete plan explains the shortfall");
    }

    private static void testEngineAndCollision() {
        EnvironmentLevel level = LevelCatalog.create(1);
        GameEngine engine = new GameEngine();
        engine.startLevel(level, new PlayerProfile("Engine Tester"));
        check(engine.getLevel() != null, "engine river level started");
        check(engine.getMap() != null, "engine river map created");
        check(engine.getMission() != null, "engine river mission created");
        check(engine.getInventory() != null, "engine river inventory created");
        check(engine.getLevel().getStatusLine(engine.getMission(), engine.getInventory()) != null,
                "engine status line available");
        engine.tickSecond();

        check(LevelCatalog.create(2) == null, "forest bypasses the character engine");
        check(LevelCatalog.create(3) == null, "coastal bypasses the character engine");
        check(LevelCatalog.create(4) == null, "energy bypasses the character engine");

        GameMap map = level.createMap();
        check(map.isSolidPixel(5 * GameMap.TILE_SIZE + 5, 14 * GameMap.TILE_SIZE + 5),
                "river water is solid");
        check(!map.isSolidPixel(map.getSpawnX(), map.getSpawnY()), "spawn is walkable");
        CollisionManager cm = new CollisionManager();
        entity.PlayerEntity player = new entity.PlayerEntity(map.getSpawnX(), map.getSpawnY());
        check(cm.canMove(player, map.getSpawnX() + 1, map.getSpawnY(), map),
                "open ground movement allowed");
        int waterX = 5 * GameMap.TILE_SIZE;
        int waterY = 14 * GameMap.TILE_SIZE;
        player.setPosition(waterX, waterY);
        check(!cm.canMove(player, waterX, waterY, map), "movement into water blocked");
    }

    private static void testFreshProfilesAreIsolated() throws Exception {
        String alpha = "Smoke Alpha 8f42";
        String beta = "Smoke Beta 8f42";
        File alphaFile = profileFile(alpha);
        File betaFile = profileFile(beta);
        byte[] alphaBackup = backup(alphaFile);
        byte[] betaBackup = backup(betaFile);
        try {
            GameSession first = new GameSession();
            check(!first.register(alpha), "new alpha profile is new");
            check(first.getRegisterStatus() == GameSession.RegisterStatus.NEW,
                    "new alpha status is NEW");
            check(first.getJourneyCompletions() == 0, "new alpha has no inherited journeys");
            check(first.getProfile().getTotalEcoPoints() == 0, "new alpha has no inherited eco points");
            check(first.isShowMinimap() && first.isShowHints(), "new alpha has default settings");

            GameSession second = new GameSession();
            check(!second.register(beta), "new beta profile is new");
            check(second.getCompletedLevelCount() == 0, "new beta has no inherited completions");
            check(second.getJourneyCompletions() == 0, "new beta has no inherited journeys");
            check(second.getBestJourneyScore() == 0, "new beta has no inherited journey score");
            check(second.isShowMinimap() && second.isShowHints(), "new beta has default settings");

            check(SaveManager.normalizePlayerKey("  Alice   Smith!! ").equals("alice_smith"),
                    "player keys are normalized");
            check(SaveManager.getProfileSaveLocation("Alice Smith").endsWith("alice_smith.txt"),
                    "profile save path uses the normalized key");
        } finally {
            restore(alphaFile, alphaBackup);
            restore(betaFile, betaBackup);
        }
    }

    private static void testPerPlayerSaveRestore() throws Exception {
        String alpha = "Smoke Alpha 8f43";
        String beta = "Smoke Beta 8f43";
        File alphaFile = profileFile(alpha);
        File betaFile = profileFile(beta);
        byte[] alphaBackup = backup(alphaFile);
        byte[] betaBackup = backup(betaFile);
        try {
            GameSession alphaSession = new GameSession();
            alphaSession.register(alpha);
            alphaSession.setShowMinimap(false);
            alphaSession.setShowHints(false);
            List<Achievement> unlocked = alphaSession.applyMissionResult(1,
                    new MissionResult("River Rescue", true, 100, 13, 100, "alpha win"));
            check(unlocked.size() >= 3, "alpha win unlocks achievements");
            check(alphaSession.getUnlockedLevel() == 2, "alpha win unlocks world 2");
            check(alphaSession.save(), "alpha session saves");

            GameSession betaSession = new GameSession();
            betaSession.register(beta);
            betaSession.applyMissionResult(1,
                    new MissionResult("River Rescue", true, 100, 10, 100, "beta one"));
            betaSession.applyMissionResult(2,
                    new MissionResult("Forest Guardian", true, 200, 20, 100, "beta two"));
            betaSession.applyMissionResult(3,
                    new MissionResult("Coastal Guardians", true, 300, 30, 100, "beta three"));
            betaSession.applyMissionResult(4,
                    new MissionResult("Energy Guardians", true, 400, 40, 100, "beta four"));
            check(betaSession.isAllWorldsCompleted(), "beta completes all four worlds");
            check(betaSession.getJourneyCompletions() == 1, "beta records one completed journey");
            check(betaSession.getBestJourneyScore() == 1000, "beta records its best journey score");
            check(betaSession.save(), "beta session saves");

            GameSession alphaReload = new GameSession();
            check(alphaReload.register("  smoke alpha 8f43 "), "alpha restores with normalized name");
            check(alphaReload.getRegisterStatus() == GameSession.RegisterStatus.RESTORED,
                    "alpha restore status is RESTORED");
            check("Smoke Alpha 8f43".equals(alphaReload.getProfile().getName()),
                    "alpha player name restored");
            check(alphaReload.getCompletedLevelCount() == 1, "alpha keeps only its completion");
            check(alphaReload.getUnlockedLevel() == 2, "alpha keeps only its unlock");
            check(alphaReload.getProfile().getTotalEcoPoints() == 13, "alpha keeps only its eco points");
            check(alphaReload.getBestMissionScore() == 100, "alpha keeps its best mission score");
            check(!alphaReload.isAllWorldsCompleted(), "alpha does not inherit beta completion");
            check(alphaReload.getJourneyCompletions() == 0, "alpha does not inherit journey count");
            check(!alphaReload.isShowMinimap() && !alphaReload.isShowHints(),
                    "alpha restores its saved settings");
            check(alphaReload.hasSave(), "alpha save is discoverable");

            GameSession betaReload = new GameSession();
            check(betaReload.register(beta), "beta restores");
            check(betaReload.getCompletedLevelCount() == 4, "beta keeps all four completions");
            check(betaReload.isAllWorldsCompleted(), "beta completion restored");
            check(betaReload.getJourneyCompletions() == 1, "beta journey count restored");
            check(betaReload.getBestJourneyScore() == 1000, "beta best journey score restored");
            check(betaReload.getTotalMissionScore() == 1000, "beta total mission score restored");
            check(betaReload.getProfile().getTotalEcoPoints() == 100, "beta eco points restored");

            betaReload.resetJourneyKeepPlayer();
            check("Smoke Beta 8f43".equals(betaReload.getProfile().getName()),
                    "new journey keeps player identity");
            check(betaReload.getCompletedLevelCount() == 0, "new journey clears current completions");
            check(betaReload.getUnlockedLevel() == 1, "new journey relocks the worlds");
            check(betaReload.getJourneyCompletions() == 1, "new journey preserves journey history");
            check(betaReload.getBestJourneyScore() == 1000, "new journey preserves best journey score");
            check(betaReload.save(), "new journey saves");
        } finally {
            restore(alphaFile, alphaBackup);
            restore(betaFile, betaBackup);
        }
    }

    private static void testOlderSaveDefaults() throws Exception {
        String name = "Older Save 8f44";
        File file = profileFile(name);
        byte[] data = backup(file);
        try {
            delete(file);
            write(file, "player.name=" + name + "\n"
                    + "player.ecoPoints=77\n"
                    + "progress.unlockedLevel=1\n"
                    + "progress.completedLevels=1,2\n");
            GameSession session = new GameSession();
            check(session.register(name), "older partial save restores");
            check(session.getRegisterStatus() == GameSession.RegisterStatus.RESTORED,
                    "older save status is RESTORED");
            check(session.getCompletedLevelCount() == 2, "older save keeps completed worlds");
            check(session.getUnlockedLevel() == 3, "older save repairs missing unlock consistency");
            check(session.getProfile().getTotalEcoPoints() == 77, "older save keeps eco points");
            check(session.isShowMinimap() && session.isShowHints(),
                    "older save receives default settings");
            check(!session.isAllWorldsCompleted(), "older save does not invent completion");
            check(session.getJourneyCompletions() == 0, "older save does not invent journeys");
        } finally {
            restore(file, data);
        }
    }

    private static void testCorruptSaveQuarantine() throws Exception {
        String name = "Corrupt Save 8f45";
        File file = profileFile(name);
        File dir = file.getParentFile();
        if (dir != null) dir.mkdirs();
        byte[] data = backup(file);
        List<File> quarantinesBefore = quarantineFiles(file);
        try {
            write(file, "this is not an ecoquest save\nno recognized keys here\n");
            GameSession session = new GameSession();
            check(!session.register(name), "corrupt save is not accepted");
            check(session.getRegisterStatus() == GameSession.RegisterStatus.ERROR,
                    "corrupt save reports ERROR");
            check(session.hadLoadError(), "corrupt save reports a load error");
            check(!file.exists(), "corrupt profile is moved aside");
            List<File> quarantinesAfter = quarantineFiles(file);
            check(quarantinesAfter.size() == quarantinesBefore.size() + 1,
                    "corrupt profile is quarantined");
            check(session.getCompletedLevelCount() == 0, "corrupt save starts a clean profile");
            check(session.getJourneyCompletions() == 0, "corrupt save has no inherited journey");

            GameSession retry = new GameSession();
            check(!retry.register(name), "second registration after quarantine is new");
            check(retry.getRegisterStatus() == GameSession.RegisterStatus.NEW,
                    "quarantine prevents repeating the same error");
        } finally {
            restore(file, data);
            for (File q : quarantineFiles(file)) {
                if (!quarantinesBefore.contains(q)) q.delete();
            }
        }
    }

    private static void testLegacySaveOnlyMatchesOwner() throws Exception {
        String owner = "Legacy Owner 8f46";
        String other = "Legacy Other 8f46";
        File legacy = new File("saves", "ecoquest_save.txt");
        File ownerFile = profileFile(owner);
        File otherFile = profileFile(other);
        byte[] legacyBackup = backup(legacy);
        byte[] ownerBackup = backup(ownerFile);
        byte[] otherBackup = backup(otherFile);
        try {
            delete(ownerFile);
            delete(otherFile);
            write(legacy, "player.name=" + owner + "\n"
                    + "player.ecoPoints=55\n"
                    + "progress.unlockedLevel=2\n"
                    + "progress.completedLevels=1\n"
                    + "achievements=first_steps\n");

            GameSession otherSession = new GameSession();
            check(!otherSession.load(), "load() ignores an unrelated legacy save");
            check("Eco Hero".equals(otherSession.getProfile().getName()),
                    "unrelated load leaves the current profile untouched");
            check(!otherSession.register(other), "unrelated player is not restored from legacy");
            check(otherSession.getCompletedLevelCount() == 0,
                    "unrelated player inherits no legacy progress");

            GameSession ownerSession = new GameSession();
            check(ownerSession.register(owner), "matching legacy save restores");
            check(ownerSession.getProfile().getTotalEcoPoints() == 55,
                    "matching legacy eco points restore");
            check(ownerSession.getCompletedLevelCount() == 1,
                    "matching legacy completion restores");
            check(ownerSession.getUnlockedLevel() == 2, "matching legacy unlock restores");
        } finally {
            restore(legacy, legacyBackup);
            restore(ownerFile, ownerBackup);
            restore(otherFile, otherBackup);
        }
    }

    private static void testAppDataDefaultSavePath() {
        String prev = System.getProperty("ecoquest.saveDir");
        try {
            System.clearProperty("ecoquest.saveDir");
            File base = SaveManager.getBaseSaveDir();
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("win")) {
                String path = base.getPath().toLowerCase();
                check(path.contains("appdata") && path.endsWith("ecoquest"),
                        "Windows default save dir lives in AppData/Roaming/EcoQuest: " + base.getPath());
            }
            check(!base.getAbsolutePath().equals(new File("saves").getAbsolutePath()),
                    "default save dir is outside the installation/working folder");
        } finally {
            if (prev != null) System.setProperty("ecoquest.saveDir", prev);
        }
    }

    private static void testJourneyRestartCelebratesAgain() throws Exception {
        String name = "Journey Again 91a";
        File file = profileFile(name);
        byte[] backup = backup(file);
        try {
            delete(file);
            GameSession s = new GameSession();
            s.register(name);
            for (int n = 1; n <= 4; n++) {
                s.applyMissionResult(n, new MissionResult("World " + n, true, 150 * n, 50, 100, "win"));
            }
            check(s.isAllWorldsCompleted(), "journey 1 completes");
            check(s.getJourneyCompletions() == 1, "journey 1 counted");
            check(s.getMissionsWon() == 4, "journey 1 mission wins tracked");
            check(s.save(), "journey 1 saves");

            GameSession reloaded = new GameSession();
            check(reloaded.register(name), "journey 1 restores");
            check(reloaded.getMissionsWon() == 4, "mission win count restored");
            reloaded.resetJourneyKeepPlayer();
            check(!reloaded.isAllWorldsCompleted(), "new journey clears active completion flag");
            check(reloaded.getJourneyCompletions() == 1, "new journey preserves prior journey count");
            for (int n = 1; n <= 4; n++) {
                reloaded.applyMissionResult(n, new MissionResult("World " + n, true, 200 * n, 60, 100, "win2"));
            }
            check(reloaded.isAllWorldsCompleted(), "journey 2 completes");
            check(reloaded.getJourneyCompletions() == 2, "journey 2 increments journey count");
        } finally {
            restore(file, backup);
        }
    }

    private static MissionState start(EnvironmentLevel level) {
        MissionState mission = new MissionState(level.getName(), level.getTimeLimitSeconds());
        level.setupMission(mission);
        return mission;
    }

    private static void collect(EnvironmentLevel level, GameMap map, MissionState mission,
                                Inventory inv, String id, int count) {
        int collected = 0;
        for (GameObject o : map.getObjects()) {
            if (collected >= count) break;
            if (o instanceof CollectibleItem) {
                CollectibleItem item = (CollectibleItem) o;
                if (id.equals(item.getItemId()) && item.isActive()) {
                    boolean handled = level.handleCollect(item, mission, inv);
                    check(handled, "collect handled: " + id);
                    check(!item.isActive(), "item removed after collect: " + id);
                    collected++;
                }
            }
        }
        check(collected == count, "collected " + count + " x " + id + " (got " + collected + ")");
    }

    private static void deposit(EnvironmentLevel level, GameMap map, MissionState mission,
                                Inventory inv, String stationKind, String acceptedId, int count) {
        int done = 0;
        for (GameObject o : map.getObjects()) {
            if (done >= count) break;
            if (o instanceof DepositStation) {
                DepositStation station = (DepositStation) o;
                if (stationKind.equals(station.getKind())
                        && acceptedId.equals(station.getAcceptedItemId())) {
                    while (done < count && inv.has(acceptedId, 1)) {
                        level.handleStationInteraction(station, mission, inv);
                        done++;
                    }
                }
            }
        }
        check(done == count, "deposited " + count + " x " + acceptedId);
    }

    private static void applyStage(ForestStage stage, ForestTool tool, int col, int row) {
        String problem = stage.validate(tool, col, row);
        check(problem == null, "forest plan accepts " + tool.getLabel() + " at "
                + col + "," + row + (problem == null ? "" : " (" + problem + ")"));
        check(stage.apply(tool, col, row), "forest plan applies " + tool.getLabel() + " at "
                + col + "," + row);
    }

    private static boolean hasGoal(ForestStage stage, ForestGoal.Type type) {
        for (ForestGoal goal : stage.getGoals()) {
            if (goal.getType() == type) return true;
        }
        return false;
    }

    private static Object categoryOfObjective(MissionState mission, String id) {
        for (int i = 0; i < mission.getObjectives().size(); i++) {
            if (mission.getObjectives().get(i).getId().equals(id)) {
                return mission.getObjectives().get(i);
            }
        }
        return null;
    }

    private static File profileFile(String name) {
        return new File(SaveManager.getProfileSaveLocation(name));
    }

    private static byte[] backup(File file) throws IOException {
        return file.exists() ? Files.readAllBytes(file.toPath()) : null;
    }

    private static void restore(File file, byte[] data) throws IOException {
        if (data == null) {
            delete(file);
            return;
        }
        write(file, data);
    }

    private static void write(File file, String text) throws IOException {
        write(file, text.getBytes(Charset.forName("UTF-8")));
    }

    private static void write(File file, byte[] data) throws IOException {
        File dir = file.getParentFile();
        if (dir != null) dir.mkdirs();
        Files.write(file.toPath(), data);
    }

    private static void delete(File file) {
        if (file.exists() && !file.delete()) {
            throw new RuntimeException("Could not delete test file: " + file);
        }
    }

    private static List<File> quarantineFiles(File profile) {
        List<File> result = new ArrayList<File>();
        File dir = profile.getParentFile();
        if (dir == null) return result;
        File[] files = dir.listFiles();
        if (files == null) return result;
        for (int i = 0; i < files.length; i++) {
            if (files[i].getName().startsWith(profile.getName() + ".corrupt-")) {
                result.add(files[i]);
            }
        }
        return result;
    }

    private static boolean notEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static boolean contains(String value, String expected) {
        return value != null && value.toLowerCase().contains(expected.toLowerCase());
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new RuntimeException("FAILED: " + message);
    }
}
