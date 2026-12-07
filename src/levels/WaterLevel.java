package levels;

import missions.MissionState;
import objects.CollectibleItem;
import objects.DepositStation;
import player.Inventory;
import world.GameMap;
import world.TileType;

/**
 * Level 4: Water Warriors - fix leaks and conserve water.
 */
public class WaterLevel extends EnvironmentLevel {

    public WaterLevel() {
        super(4, "Water Warriors",
                "Explore the drought-hit area, repair leaks, and deliver water to the reservoir.",
                210);
    }

    @Override
    public GameMap createMap() {
        GameMap map = new GameMap(42, 30);
        map.fill(TileType.DIRT);
        addBorderWalls(map, TileType.ROCK);
        // dry land with some grass patches
        fillRect(map, 2, 2, 39, 27, TileType.DIRT);
        fillRect(map, 3, 3, 10, 8, TileType.GRASS);
        fillRect(map, 30, 3, 39, 8, TileType.GRASS);
        fillRect(map, 3, 22, 12, 27, TileType.GRASS);
        // reservoir
        fillRect(map, 17, 11, 24, 17, TileType.WATER);
        fillRect(map, 18, 12, 23, 16, TileType.DEEP_WATER);
        // paths
        for (int c = 1; c < 41; c++) { map.setTile(c, 10, TileType.PATH); map.setTile(c, 20, TileType.PATH); }
        for (int r = 1; r < 29; r++) { map.setTile(12, r, TileType.PATH); map.setTile(28, r, TileType.PATH); }
        // obstacles
        int[][] rocks = {{5,13},{7,15},{35,14},{33,24},{15,5},{25,5},{9,25}};
        for (int i = 0; i < rocks.length; i++) map.setTile(rocks[i][0], rocks[i][1], TileType.ROCK);
        for (int c = 4; c < 39; c += 7) map.setTile(c, 28, TileType.BUSH);

        map.setSpawn(2 * 40, 5 * 40);

        // leak repair points
        map.addObject(new DepositStation("leak1", "Leaking Pipe", "repair", "repair_kit", "repair_leaks", 6 * 40, 12 * 40));
        map.addObject(new DepositStation("leak2", "Leaking Pipe", "repair", "repair_kit", "repair_leaks", 35 * 40, 12 * 40));
        map.addObject(new DepositStation("leak3", "Broken Pump", "repair", "repair_kit", "repair_leaks", 6 * 40, 24 * 40));
        map.addObject(new DepositStation("leak4", "Cracked Canal", "repair", "repair_kit", "repair_leaks", 35 * 40, 24 * 40));

        // water delivery station
        map.addObject(new DepositStation("reservoir", "Reservoir Station", "water", "water_can", "deliver_water", 20 * 40, 18 * 40));

        // repair kits
        int[][] kits = {{4,4},{8,7},{14,4},{24,4},{36,6},{14,24},{24,24},{38,26}};
        for (int i = 0; i < kits.length; i++) {
            map.addObject(new CollectibleItem("repair_kit", "repair_kit", "Repair Kit", kits[i][0] * 40 + 6, kits[i][1] * 40 + 6, 1, 12, 1));
        }
        // water cans
        int[][] cans = {{3,7},{30,6},{4,26},{31,26},{16,8}};
        for (int i = 0; i < cans.length; i++) {
            map.addObject(new CollectibleItem("water_can", "water_can", "Water Can", cans[i][0] * 40 + 6, cans[i][1] * 40 + 6, 1, 8, 1));
        }
        // bonus valve
        map.addObject(new CollectibleItem("tool", "tool", "Valve Tool", 38 * 40 + 6, 3 * 40 + 6, 1, 20, 0));
        return map;
    }

    @Override
    public void setupMission(MissionState mission) {
        mission.addObjective(objective("repair_leaks", "Repair leaking water sources", 4, false));
        mission.addObjective(objective("deliver_water", "Deliver water cans to reservoir", 3, false));
        mission.addObjective(objective("valve_bonus", "Find the valve tool (bonus)", 1, true));
    }

    @Override
    public boolean handleCollect(CollectibleItem item, MissionState mission, Inventory inventory) {
        String id = item.getItemId();
        if ("repair_kit".equals(id) || "water_can".equals(id) || "tool".equals(id)) {
            if (!inventory.addItem(id, item.getItemName(), item.getAmount())) {
                mission.setMessage("Inventory full! Use repair kits or deliver water first.");
                return true;
            }
            item.setActive(false);
            mission.addScore(item.getScoreValue());
            mission.heal(item.getHealthValue());
            if ("tool".equals(id)) {
                progress(mission, "valve_bonus", 1);
                mission.setMessage("Valve tool found! Bonus objective complete.");
            } else if ("repair_kit".equals(id)) {
                mission.setMessage("Repair kit collected. Find a leaking source and press E to repair.");
            } else {
                mission.setMessage("Water can collected. Deliver it to the reservoir station.");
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
            mission.addScore(20);
            mission.heal(3);
            progress(mission, station.getObjectiveId(), 1);
            if ("repair".equals(station.getKind())) {
                station.setActive(false); // repaired
                mission.setMessage("Leak repaired! Water saved.");
            } else {
                mission.setMessage("Water delivered to reservoir. Community supply improved.");
            }
            mission.checkCompletion();
            return true;
        }
        mission.setMessage("You need " + accepted + " for this action.");
        return true;
    }

    private void progress(MissionState mission, String id, int amount) {
        for (int i = 0; i < mission.getObjectives().size(); i++) {
            if (mission.getObjectives().get(i).getId().equals(id)) mission.getObjectives().get(i).addProgress(amount);
        }
    }
}
