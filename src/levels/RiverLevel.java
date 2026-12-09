package levels;

import missions.MissionState;
import objects.CollectibleItem;
import objects.DepositStation;
import objects.WasteCategory;
import player.Inventory;
import world.GameMap;
import world.TileType;

/**
 * Level 1: River Rescue - clean polluted riverbank.
 */
public class RiverLevel extends EnvironmentLevel {

    public RiverLevel() {
        super(1, "River Rescue",
                "Explore the polluted riverbank, collect waste, and deposit it at recycling stations.",
                180);
    }

    @Override
    public GameMap createMap() {
        GameMap map = new GameMap(42, 30);
        map.fill(TileType.GRASS);
        addBorderWalls(map, TileType.TREE);
        // river
        fillRect(map, 0, 12, 41, 17, TileType.WATER);
        fillRect(map, 0, 13, 41, 16, TileType.DEEP_WATER);
        // banks/path
        fillRect(map, 0, 11, 41, 11, TileType.DIRT);
        fillRect(map, 0, 18, 41, 18, TileType.DIRT);
        fillRect(map, 8, 1, 9, 28, TileType.PATH);
        fillRect(map, 30, 1, 31, 28, TileType.PATH);
        fillRect(map, 1, 8, 40, 9, TileType.PATH);
        // bridge
        fillRect(map, 18, 11, 21, 18, TileType.BRIDGE);
        // scenery
        for (int c = 2; c < 40; c += 4) { map.setTile(c, 2, TileType.TREE); map.setTile(c + 1, 4, TileType.BUSH); }
        for (int c = 3; c < 40; c += 5) { map.setTile(c, 25, TileType.TREE); map.setTile(c, 27, TileType.BUSH); }
        map.setTile(5, 6, TileType.ROCK); map.setTile(35, 6, TileType.ROCK); map.setTile(12, 22, TileType.ROCK);
        map.setTile(26, 22, TileType.ROCK);

        map.setSpawn(2 * GameMap.TILE_SIZE, 6 * GameMap.TILE_SIZE);

        // stations
        WasteCategory trashCategory = WasteCategory.TRASH;
        WasteCategory plasticCategory = WasteCategory.PLASTIC;
        map.addObject(new DepositStation("bin1", trashCategory.getDisplayName() + " Bin", "recycle",
                trashCategory.getItemId(), trashCategory.getObjectiveId(), 10 * 40, 6 * 40));
        map.addObject(new DepositStation("bin2", plasticCategory.getDisplayName() + " Bin", "recycle",
                plasticCategory.getItemId(), plasticCategory.getObjectiveId(), 33 * 40, 6 * 40));

        // collectibles (trash/plastic)
        int[][] trash = {{4,7},{6,10},{12,6},{14,7},{16,5},{24,6},{27,8},{35,10},{37,7},{11,20}};
        for (int i = 0; i < trash.length; i++) {
            map.addObject(new CollectibleItem(trashCategory.getItemId(), trashCategory.getItemId(),
                    trashCategory.getDisplayName(), trash[i][0] * 40 + 6, trash[i][1] * 40 + 6, 1, 10, 1));
        }
        int[][] plastic = {{5,22},{7,24},{13,24},{20,22},{25,24},{29,22},{34,24},{36,21}};
        for (int i = 0; i < plastic.length; i++) {
            map.addObject(new CollectibleItem(plasticCategory.getItemId(), plasticCategory.getItemId(),
                    plasticCategory.getDisplayName(), plastic[i][0] * 40 + 6, plastic[i][1] * 40 + 6, 1, 12, 1));
        }
        // cleaning tool (bonus)
        map.addObject(new CollectibleItem("tool", "tool", "Cleaning Tool", 20 * 40 + 6, 20 * 40 + 6, 1, 20, 0));
        return map;
    }

    @Override
    public void setupMission(MissionState mission) {
        mission.addObjective(objective(WasteCategory.TRASH.getObjectiveId(),
                "Deposit river trash at recycling bin", 6, false));
        mission.addObjective(objective(WasteCategory.PLASTIC.getObjectiveId(),
                "Sort and deposit plastic waste", 5, false));
        mission.addObjective(objective("tool_bonus", "Collect the cleaning tool (bonus)", 1, true));
    }

    @Override
    public boolean handleCollect(CollectibleItem item, MissionState mission, Inventory inventory) {
        String id = item.getItemId();
        if (WasteCategory.TRASH.getItemId().equals(id)
                || WasteCategory.PLASTIC.getItemId().equals(id) || "tool".equals(id)) {
            if (!inventory.addItem(id, item.getItemName(), item.getAmount())) {
                mission.setMessage("Inventory full! Deposit items at a station before collecting more.");
                return true;
            }
            item.setActive(false);
            mission.addScore(item.getScoreValue());
            mission.heal(item.getHealthValue());
            if ("tool".equals(id)) {
                mission.getObjectives().get(2).addProgress(1);
                mission.setMessage("Cleaning tool collected! Bonus progress earned.");
            } else {
                mission.setMessage("Collected " + item.getItemName() + ". Carry it to the correct station.");
            }
            mission.checkCompletion();
            return true;
        }
        return false;
    }

    @Override
    public boolean handleStationInteraction(DepositStation station, MissionState mission, Inventory inventory) {
        String accepted = station.getAcceptedItemId();
        if (inventory.has(accepted, 1)) {
            inventory.removeItem(accepted, 1);
            mission.addScore(15);
            mission.heal(2);
            // find objective
            for (int i = 0; i < mission.getObjectives().size(); i++) {
                if (mission.getObjectives().get(i).getId().equals(station.getObjectiveId())) {
                    mission.getObjectives().get(i).addProgress(1);
                }
            }
            mission.setMessage("Deposited " + accepted + " correctly! River health improved.");
            mission.checkCompletion();
            return true;
        }
        mission.setMessage("You need " + accepted + " in your inventory to use this station.");
        mission.penalize(2);
        return true;
    }
}
