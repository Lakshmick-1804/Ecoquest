package levels;

import missions.MissionState;
import objects.CollectibleItem;
import objects.DepositStation;
import player.Inventory;
import world.GameMap;
import world.TileType;

/**
 * Level 3: Plastic-Free Planet - beach cleanup and sorting.
 */
public class BeachLevel extends EnvironmentLevel {

    public BeachLevel() {
        super(3, "Plastic-Free Planet",
                "Clean the beach, sort plastic and metal waste, and protect the marine ecosystem.",
                190);
    }

    @Override
    public GameMap createMap() {
        GameMap map = new GameMap(42, 30);
        map.fill(TileType.SAND);
        addBorderWalls(map, TileType.ROCK);
        // ocean
        fillRect(map, 0, 0, 41, 8, TileType.DEEP_WATER);
        fillRect(map, 0, 9, 41, 10, TileType.WATER);
        // beach path
        fillRect(map, 1, 20, 40, 21, TileType.PATH);
        fillRect(map, 8, 10, 9, 28, TileType.PATH);
        fillRect(map, 32, 10, 33, 28, TileType.PATH);
        // some greenery
        for (int c = 2; c < 40; c += 6) { map.setTile(c, 26, TileType.BUSH); map.setTile(c + 1, 27, TileType.TREE); }
        map.setTile(5, 24, TileType.ROCK); map.setTile(20, 24, TileType.ROCK); map.setTile(38, 24, TileType.ROCK);

        map.setSpawn(3 * 40, 15 * 40);

        // stations
        map.addObject(new DepositStation("plastic_bin", "Plastic Recycling Bin", "recycle", "plastic", "sort_plastic", 12 * 40, 22 * 40));
        map.addObject(new DepositStation("metal_bin", "Metal Recycling Bin", "recycle", "metal", "sort_metal", 26 * 40, 22 * 40));

        // plastic waste
        int[][] plastic = {{3,12},{6,14},{10,13},{14,15},{18,12},{22,14},{28,12},{35,14},{38,13},{16,17}};
        for (int i = 0; i < plastic.length; i++) {
            map.addObject(new CollectibleItem("plastic", "plastic", "Plastic Bottle", plastic[i][0] * 40 + 6, plastic[i][1] * 40 + 6, 1, 10, 1));
        }
        // metal waste
        int[][] metal = {{4,16},{9,18},{13,17},{20,18},{24,16},{30,18},{34,16},{37,18}};
        for (int i = 0; i < metal.length; i++) {
            map.addObject(new CollectibleItem("metal", "metal", "Metal Can", metal[i][0] * 40 + 6, metal[i][1] * 40 + 6, 1, 10, 1));
        }
        // bonus
        map.addObject(new CollectibleItem("tool", "tool", "Cleanup Net", 20 * 40 + 6, 25 * 40 + 6, 1, 20, 0));
        return map;
    }

    @Override
    public void setupMission(MissionState mission) {
        mission.addObjective(objective("sort_plastic", "Sort plastic waste into Plastic Bin", 6, false));
        mission.addObjective(objective("sort_metal", "Sort metal waste into Metal Bin", 5, false));
        mission.addObjective(objective("net_bonus", "Find the cleanup net (bonus)", 1, true));
    }

    @Override
    public boolean handleCollect(CollectibleItem item, MissionState mission, Inventory inventory) {
        String id = item.getItemId();
        if ("plastic".equals(id) || "metal".equals(id) || "tool".equals(id)) {
            if (!inventory.addItem(id, item.getItemName(), item.getAmount())) {
                mission.setMessage("Inventory full! Sort items at the correct station.");
                return true;
            }
            item.setActive(false);
            mission.addScore(item.getScoreValue());
            if ("tool".equals(id)) {
                progress(mission, "net_bonus", 1);
                mission.setMessage("Cleanup net found! You can clean faster now.");
            } else {
                mission.setMessage("Collected " + item.getItemName() + ". Sort it into the correct bin.");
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
            progress(mission, station.getObjectiveId(), 1);
            mission.setMessage("Correctly sorted " + accepted + "! Beach is cleaner.");
            mission.checkCompletion();
            return true;
        }
        // wrong item penalty
        String other = "plastic".equals(accepted) ? "metal" : "plastic";
        if (inventory.has(other, 1)) {
            mission.penalize(8);
            mission.setMessage("Wrong bin! " + other + " does not belong here. -8 points.");
            return true;
        }
        mission.setMessage("You need " + accepted + " to use this bin.");
        return true;
    }

    private void progress(MissionState mission, String id, int amount) {
        for (int i = 0; i < mission.getObjectives().size(); i++) {
            if (mission.getObjectives().get(i).getId().equals(id)) mission.getObjectives().get(i).addProgress(amount);
        }
    }
}
