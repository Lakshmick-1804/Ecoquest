package levels;

import missions.MissionObjective;
import missions.MissionState;
import objects.CollectibleItem;
import objects.DepositStation;
import world.GameMap;
import world.TileType;

/**
 * Base class for playable 2D levels.
 */
public abstract class EnvironmentLevel {
    protected final int levelNumber;
    protected final String name;
    protected final String description;
    protected final int timeLimitSeconds;

    protected EnvironmentLevel(int levelNumber, String name, String description, int timeLimitSeconds) {
        this.levelNumber = levelNumber;
        this.name = name;
        this.description = description;
        this.timeLimitSeconds = timeLimitSeconds;
    }

    public int getLevelNumber() { return levelNumber; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getTimeLimitSeconds() { return timeLimitSeconds; }

    public abstract GameMap createMap();
    public abstract void setupMission(MissionState mission);

    /** Hook for level-specific interaction rules. Return true if handled. */
    public boolean handleStationInteraction(DepositStation station, MissionState mission, player.Inventory inventory) {
        return false;
    }

    /** Hook for level-specific collection rules. Return true if handled. */
    public boolean handleCollect(CollectibleItem item, MissionState mission, player.Inventory inventory) {
        return false;
    }

    protected void addBorderWalls(GameMap map, TileType type) {
        for (int c = 0; c < map.getCols(); c++) { map.setTile(c, 0, type); map.setTile(c, map.getRows() - 1, type); }
        for (int r = 0; r < map.getRows(); r++) { map.setTile(0, r, type); map.setTile(map.getCols() - 1, r, type); }
    }

    protected void fillRect(GameMap map, int c1, int r1, int c2, int r2, TileType type) {
        for (int r = r1; r <= r2; r++) for (int c = c1; c <= c2; c++) map.setTile(c, r, type);
    }

    protected MissionObjective objective(String id, String desc, int target, boolean bonus) {
        return new MissionObjective(id, desc, target, bonus);
    }
}
