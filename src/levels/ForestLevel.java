package levels;

import missions.MissionState;
import objects.CollectibleItem;
import objects.DepositStation;
import player.Inventory;
import world.GameMap;
import world.TileType;

/**
 * Level 2: Forest Guardian - restore forest by planting saplings.
 */
public class ForestLevel extends EnvironmentLevel {

    public ForestLevel() {
        super(2, "Forest Guardian",
                "Explore the forest, collect saplings, and plant them in damaged areas to restore wildlife habitat.",
                190);
    }

    @Override
    public GameMap createMap() {
        GameMap map = new GameMap(42, 30);
        map.fill(TileType.GRASS);
        addBorderWalls(map, TileType.TREE);
        // forest paths and clearings
        fillRect(map, 1, 1, 40, 28, TileType.GRASS);
        for (int r = 1; r < 29; r++) { map.setTile(10, r, TileType.PATH); map.setTile(28, r, TileType.PATH); }
        for (int c = 1; c < 41; c++) { map.setTile(c, 10, TileType.PATH); map.setTile(c, 20, TileType.PATH); }
        // dense trees
        int[][] trees = {{3,3},{5,4},{7,2},{14,3},{16,5},{20,2},{24,4},{33,3},{36,5},{38,2},{3,14},{6,16},{15,14},{18,16},{23,14},{35,15},{37,17},{4,24},{7,26},{15,24},{22,26},{33,24},{37,26}};
        for (int i = 0; i < trees.length; i++) map.setTile(trees[i][0], trees[i][1], TileType.TREE);
        for (int c = 12; c < 26; c += 3) { map.setTile(c, 7, TileType.BUSH); map.setTile(c, 23, TileType.BUSH); }
        // damaged dirt patches (visual) - passable
        fillRect(map, 12, 12, 15, 14, TileType.DIRT);
        fillRect(map, 20, 12, 23, 14, TileType.DIRT);
        fillRect(map, 31, 12, 34, 14, TileType.DIRT);
        fillRect(map, 12, 17, 14, 18, TileType.DIRT);
        fillRect(map, 24, 17, 26, 18, TileType.DIRT);

        map.setSpawn(2 * 40, 2 * 40);

        // planting spots
        map.addObject(new DepositStation("plant1", "Planting Spot", "plant", "sapling", "plant_trees", 13 * 40, 13 * 40));
        map.addObject(new DepositStation("plant2", "Planting Spot", "plant", "sapling", "plant_trees", 21 * 40, 13 * 40));
        map.addObject(new DepositStation("plant3", "Planting Spot", "plant", "sapling", "plant_trees", 32 * 40, 13 * 40));
        map.addObject(new DepositStation("plant4", "Planting Spot", "plant", "sapling", "plant_trees", 13 * 40, 17 * 40));
        map.addObject(new DepositStation("plant5", "Planting Spot", "plant", "sapling", "plant_trees", 25 * 40, 17 * 40));

        // saplings to collect
        int[][] sap = {{4,6},{8,6},{14,6},{20,6},{26,6},{34,6},{6,22},{18,22},{30,22}};
        for (int i = 0; i < sap.length; i++) {
            map.addObject(new CollectibleItem("sapling", "sapling", "Sapling", sap[i][0] * 40 + 6, sap[i][1] * 40 + 6, 1, 10, 2));
        }
        // water cans
        int[][] water = {{2,12},{38,12},{2,27}};
        for (int i = 0; i < water.length; i++) {
            map.addObject(new CollectibleItem("water_can", "water_can", "Water Can", water[i][0] * 40 + 6, water[i][1] * 40 + 6, 1, 8, 1));
        }
        // bonus seeds
        map.addObject(new CollectibleItem("seed", "seed", "Native Seeds", 38 * 40 + 6, 26 * 40 + 6, 1, 15, 0));
        return map;
    }

    @Override
    public void setupMission(MissionState mission) {
        mission.addObjective(objective("plant_trees", "Plant saplings in damaged areas", 5, false));
        mission.addObjective(objective("collect_water", "Collect water cans for the forest", 2, false));
        mission.addObjective(objective("seeds_bonus", "Find native seeds (bonus)", 1, true));
    }

    @Override
    public boolean handleCollect(CollectibleItem item, MissionState mission, Inventory inventory) {
        String id = item.getItemId();
        if ("sapling".equals(id) || "water_can".equals(id) || "seed".equals(id)) {
            if (!inventory.addItem(id, item.getItemName(), item.getAmount())) {
                mission.setMessage("Inventory full! Plant saplings or use items first.");
                return true;
            }
            item.setActive(false);
            mission.addScore(item.getScoreValue());
            mission.heal(item.getHealthValue());
            if ("water_can".equals(id)) {
                progress(mission, "collect_water", 1);
                mission.setMessage("Water can collected. Keep it for forest restoration.");
            } else if ("seed".equals(id)) {
                progress(mission, "seeds_bonus", 1);
                mission.setMessage("Native seeds found! Bonus objective complete.");
            } else {
                mission.setMessage("Sapling collected. Plant it on a damaged soil patch (Press E).");
            }
            mission.checkCompletion();
            return true;
        }
        return false;
    }

    @Override
    public boolean handleStationInteraction(DepositStation station, MissionState mission, Inventory inventory) {
        if ("plant".equals(station.getKind())) {
            if (inventory.has("sapling", 1)) {
                inventory.removeItem("sapling", 1);
                mission.addScore(20);
                mission.heal(4);
                progress(mission, "plant_trees", 1);
                // turn spot into a planted marker by moving station off-map-ish / deactivating
                station.setActive(false);
                mission.setMessage("Tree planted! The forest is recovering.");
                mission.checkCompletion();
                return true;
            }
            mission.setMessage("You need a sapling to plant here.");
            return true;
        }
        return false;
    }

    private void progress(MissionState mission, String id, int amount) {
        for (int i = 0; i < mission.getObjectives().size(); i++) {
            if (mission.getObjectives().get(i).getId().equals(id)) mission.getObjectives().get(i).addProgress(amount);
        }
    }
}
