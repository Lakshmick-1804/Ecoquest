package forest;

import java.util.ArrayList;
import java.util.List;

/**
 * Complete state and rules for one Forest Guardian restoration stage.
 *
 * This class deliberately has no dependency on the character game engine,
 * movement, maps, inventory or waste-collection systems. Restoration Points
 * (RP) are the only currency, and the model never allows RP below zero.
 */
public class ForestStage {
    public static final int COLS = 9;
    public static final int ROWS = 6;
    public static final int COUNT = 2;
    public static final int TILE_SIZE = 62;

    private final int number;
    private final String title;
    private final String brief;
    private final ForestTile[] tiles;
    private final List<ForestGoal> goals = new ArrayList<ForestGoal>();
    private final int startingRestorationPoints;

    private int restorationPoints;
    private int actionCount;
    private int lastCol = -1;
    private int lastRow = -1;
    private boolean complete;
    private String message;

    private ForestStage(int number, String title, String brief, int restorationPoints,
                        String[] terrainRows) {
        this.number = number;
        this.title = title;
        this.brief = brief;
        this.startingRestorationPoints = restorationPoints;
        this.restorationPoints = restorationPoints;
        this.tiles = new ForestTile[COLS * ROWS];
        for (int r = 0; r < ROWS; r++) {
            String row = terrainRows[r];
            if (row.length() != COLS) {
                throw new IllegalArgumentException("Stage row must contain " + COLS + " tiles: " + row);
            }
            for (int c = 0; c < COLS; c++) {
                tiles[index(c, r)] = new ForestTile(terrainFor(row.charAt(c)));
            }
        }
        this.message = "Select a tool, then click a tile to restore the forest.";
    }

    public static ForestStage create(int stageNumber) {
        switch (stageNumber) {
            case 1: return createStageOne();
            case 2: return createStageTwo();
            default: return null;
        }
    }

    private static ForestStage createStageOne() {
        ForestStage stage = new ForestStage(1, "First Regrowth",
                "Bring life back to a small damaged clearing.",
                30,
                new String[] {
                        "ddrrrwwdd",
                        "ddrrdwwdd",
                        "drrrwwwxd",
                        "drr#wwwdd",
                        "ddrrwwxdd",
                        "ddr~wwddd"
                });
        stage.fixedTree(0, 0, ForestSpecies.PINE);
        stage.fixedTree(3, 0, ForestSpecies.OAK);
        stage.goals.add(new ForestGoal(ForestGoal.Type.PINE, 2, "Plant 2 pines on Dry Soil"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.OAK, 2, "Plant 2 oaks on Rich Soil"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.TREES, 4, "Plant 4 new trees"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.RESTORED, 2, "Restore both damaged patches"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.HEALTH, 45, "Reach 45% ecosystem health"));
        return stage;
    }

    private static ForestStage createStageTwo() {
        ForestStage stage = new ForestStage(2, "Living Mosaic",
                "Plan a richer, connected home for all three native species.",
                55,
                new String[] {
                        "dddrrrwww",
                        "ddxrrrxww",
                        "drrrrwwww",
                        "d#rrrwwxw",
                        "ddrrwww#w",
                        "d~~rwwwwx"
                });
        stage.fixedTree(0, 0, ForestSpecies.PINE);
        stage.fixedTree(4, 0, ForestSpecies.OAK);
        stage.fixedTree(4, 4, ForestSpecies.WILLOW);
        stage.goals.add(new ForestGoal(ForestGoal.Type.PINE, 2, "Plant 2 pines on Dry Soil"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.OAK, 2, "Plant 2 oaks on Rich Soil"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.WILLOW, 2, "Plant 2 willows within 2 tiles of water"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.RESTORED, 2, "Restore 2 damaged patches"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.WATER_SOURCES, 1, "Create 1 new water source"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.HABITATS, 2, "Build 2 wildlife habitats"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.BIODIVERSITY, 55, "Reach 55% biodiversity"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.HEALTH, 65, "Reach 65% ecosystem health"));
        stage.goals.add(new ForestGoal(ForestGoal.Type.CONNECTED_HABITATS, 2,
                "Link both habitats within 4 tiles"));
        return stage;
    }

    private static ForestTerrain terrainFor(char code) {
        switch (code) {
            case 'd': return ForestTerrain.DRY;
            case 'r': return ForestTerrain.RICH;
            case 'w': return ForestTerrain.WET;
            case 'x': return ForestTerrain.DAMAGED;
            case '~': return ForestTerrain.WATER;
            case '#': return ForestTerrain.ROCK;
            default: return ForestTerrain.DRY;
        }
    }

    private static int index(int col, int row) {
        return row * COLS + col;
    }

    private void fixedTree(int col, int row, ForestSpecies species) {
        tiles[index(col, row)].placeTree(species, true);
    }

    public int getNumber() { return number; }
    public String getTitle() { return title; }
    public String getBrief() { return brief; }
    public int getStartingRestorationPoints() { return startingRestorationPoints; }
    public int getRestorationPoints() { return restorationPoints; }
    public int getActionCount() { return actionCount; }
    public int getLastCol() { return lastCol; }
    public int getLastRow() { return lastRow; }
    public boolean isComplete() { return complete; }
    public String getMessage() { return message; }
    public List<ForestGoal> getGoals() { return goals; }

    public ForestTile getTile(int col, int row) {
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return null;
        return tiles[index(col, row)];
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean canAfford(ForestTool tool) {
        if (tool == null) return false;
        if (tool == ForestTool.REMOVE) return true;
        return restorationPoints >= tool.getRestorationCost();
    }

    public String validate(ForestTool tool, int col, int row) {
        if (complete) return "This stage is already complete.";
        if (tool == null) return "Choose a restoration tool first.";
        ForestTile tile = getTile(col, row);
        if (tile == null) return "Choose a tile on the board.";

        switch (tool) {
            case PINE:
            case OAK:
            case WILLOW:
                return validateTree(tool.getSpecies(), tile, col, row);
            case HABITAT:
                return validateHabitat(tile, col, row);
            case WATER:
                return validateWaterSource(tile);
            case RESTORE:
                return validateRestore(tile);
            case REMOVE:
                return validateRemove(tile);
            default:
                return "Unknown restoration tool.";
        }
    }

    private String validateTree(ForestSpecies species, ForestTile tile, int col, int row) {
        if (tile.hasContent()) return "This tile is already in use - remove its feature first.";
        if (tile.getTerrain() != species.getSoil()) {
            return species.getLabel() + " needs " + species.getSoil().getLabel() + ".";
        }
        if (hasOrthogonalTreeNeighbor(col, row)) {
            return "Too close to another tree - trees need a 1-tile gap.";
        }
        if (species.requiresWater() && !hasWaterWithin(col, row, 2)) {
            return "Willow needs water within 2 tiles.";
        }
        return validateCost(species.getRestorationCost());
    }

    private String validateHabitat(ForestTile tile, int col, int row) {
        if (tile.hasContent()) return "This tile is already in use - remove its feature first.";
        if (!tile.getTerrain().isPlantable()) {
            return "Habitat needs healthy land - not water, rock or damaged soil.";
        }
        if (treeCountWithin(col, row, 2) < 2) {
            return "Habitat needs 2 trees within 2 tiles.";
        }
        if (!hasWaterWithin(col, row, 3)) {
            return "Habitat needs water within 3 tiles.";
        }
        return validateCost(ForestTool.HABITAT.getRestorationCost());
    }

    private String validateWaterSource(ForestTile tile) {
        if (tile.hasContent()) return "This tile is already in use - remove its feature first.";
        if (tile.getTerrain() == ForestTerrain.WATER) return "Water already exists here.";
        if (tile.getTerrain() == ForestTerrain.ROCK) return "Water cannot be placed on rock.";
        return validateCost(ForestTool.WATER.getRestorationCost());
    }

    private String validateRestore(ForestTile tile) {
        if (tile.hasContent()) return "Remove the feature before restoring this soil.";
        if (tile.getTerrain() != ForestTerrain.DAMAGED) {
            return "Restore only works on Damaged Land.";
        }
        return validateCost(ForestTool.RESTORE.getRestorationCost());
    }

    private String validateRemove(ForestTile tile) {
        if (!tile.hasContent()) return "Nothing to remove here.";
        if (tile.isLockedTree()) return "Mature trees are permanent.";
        return null;
    }

    private String validateCost(int cost) {
        if (restorationPoints < cost) {
            return "Not enough RP: needs " + cost + ", you have " + restorationPoints + ".";
        }
        return null;
    }

    public boolean apply(ForestTool tool, int col, int row) {
        String problem = validate(tool, col, row);
        if (problem != null) {
            message = problem;
            return false;
        }

        ForestTile tile = getTile(col, row);
        switch (tool) {
            case PINE:
            case OAK:
            case WILLOW:
                spend(tool.getRestorationCost());
                tile.placeTree(tool.getSpecies(), false);
                message = tool.getSpecies().getLabel() + " planted on "
                        + tool.getSpecies().getSoil().getLabel() + ".";
                break;
            case HABITAT:
                spend(tool.getRestorationCost());
                tile.placeHabitat();
                message = "Wildlife habitat built. Biodiversity is rising.";
                break;
            case WATER:
                spend(tool.getRestorationCost());
                tile.placeWaterSource();
                message = "New water source created. Nearby willows and habitats benefit.";
                break;
            case RESTORE:
                spend(tool.getRestorationCost());
                tile.restore();
                message = "Damaged Land restored to Rich Soil.";
                break;
            case REMOVE:
                message = removeContent(tile);
                break;
            default:
                return false;
        }

        actionCount++;
        lastCol = col;
        lastRow = row;
        updateCompletion();
        return true;
    }

    private String removeContent(ForestTile tile) {
        if (tile.hasTree()) {
            ForestSpecies species = tile.removeTree();
            int refund = Math.max(1, species.getRestorationCost() / 2);
            restorationPoints += refund;
            return species.getLabel() + " removed. Recovered " + refund + " RP.";
        }
        if (tile.hasHabitat()) {
            tile.removeHabitat();
            int refund = Math.max(1, ForestTool.HABITAT.getRestorationCost() / 2);
            restorationPoints += refund;
            return "Habitat removed. Recovered " + refund + " RP.";
        }
        if (tile.hasWaterSource()) {
            tile.removeWaterSource();
            int refund = Math.max(1, ForestTool.WATER.getRestorationCost() / 2);
            restorationPoints += refund;
            return "Water source removed. Recovered " + refund + " RP.";
        }
        return "Nothing to remove here.";
    }

    private void spend(int restoration) {
        restorationPoints = Math.max(0, restorationPoints - restoration);
    }

    private void updateCompletion() {
        if (complete) return;
        for (int i = 0; i < goals.size(); i++) {
            if (!goals.get(i).isComplete(this)) return;
        }
        complete = true;
        message = "Stage complete! Your restoration plan is balanced and self-sustaining.";
    }

    public boolean hasOrthogonalTreeNeighbor(int col, int row) {
        return hasTreeAt(col - 1, row) || hasTreeAt(col + 1, row)
                || hasTreeAt(col, row - 1) || hasTreeAt(col, row + 1);
    }

    private boolean hasTreeAt(int col, int row) {
        ForestTile tile = getTile(col, row);
        return tile != null && tile.hasTree();
    }

    public boolean hasWaterWithin(int col, int row, int radius) {
        for (int r = Math.max(0, row - radius); r <= Math.min(ROWS - 1, row + radius); r++) {
            for (int c = Math.max(0, col - radius); c <= Math.min(COLS - 1, col + radius); c++) {
                if (tiles[index(c, r)].getTerrain() == ForestTerrain.WATER) return true;
            }
        }
        return false;
    }

    public int treeCountWithin(int col, int row, int radius) {
        int count = 0;
        for (int r = Math.max(0, row - radius); r <= Math.min(ROWS - 1, row + radius); r++) {
            for (int c = Math.max(0, col - radius); c <= Math.min(COLS - 1, col + radius); c++) {
                if (tiles[index(c, r)].hasTree()) count++;
            }
        }
        return count;
    }

    public int getPlacedTreeCount() {
        int count = 0;
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i].hasTree() && !tiles[i].isLockedTree()) count++;
        }
        return count;
    }

    public int getPlantedSpeciesCount(ForestSpecies species) {
        int count = 0;
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i].hasTree() && !tiles[i].isLockedTree()
                    && tiles[i].getTree() == species) count++;
        }
        return count;
    }

    public int getHabitatCount() {
        int count = 0;
        for (int i = 0; i < tiles.length; i++) if (tiles[i].hasHabitat()) count++;
        return count;
    }

    public int getWaterSourceCount() {
        int count = 0;
        for (int i = 0; i < tiles.length; i++) if (tiles[i].hasWaterSource()) count++;
        return count;
    }

    public int getRestoredCount() {
        int count = 0;
        for (int i = 0; i < tiles.length; i++) if (tiles[i].isRestored()) count++;
        return count;
    }

    public int getDamagedRemaining() {
        int count = 0;
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i].getTerrain() == ForestTerrain.DAMAGED) count++;
        }
        return count;
    }

    public int getHealth() {
        int health = 20;
        for (int i = 0; i < tiles.length; i++) {
            ForestTile tile = tiles[i];
            if (tile.hasTree()) health += tile.getTree().getHealthValue();
            if (tile.hasHabitat()) health += 6;
            if (tile.hasWaterSource()) health += 3;
            if (tile.isRestored()) health += 2;
            if (tile.getTerrain() == ForestTerrain.DAMAGED) health -= 4;
        }
        return clamp(health);
    }

    public int getBiodiversity() {
        boolean pine = false;
        boolean oak = false;
        boolean willow = false;
        for (int i = 0; i < tiles.length; i++) {
            ForestSpecies species = tiles[i].getTree();
            if (species == ForestSpecies.PINE) pine = true;
            if (species == ForestSpecies.OAK) oak = true;
            if (species == ForestSpecies.WILLOW) willow = true;
        }
        int unique = (pine ? 1 : 0) + (oak ? 1 : 0) + (willow ? 1 : 0);
        int value = unique * 12;
        value += getHabitatCount() * 10;
        value += getWaterSourceCount() * 3;
        if (unique == 3) value += 8;
        value += getConnectedHabitats() * 2;
        return clamp(value);
    }

    public int getConnectedHabitats() {
        List<int[]> habitats = new ArrayList<int[]>();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (tiles[index(c, r)].hasHabitat()) habitats.add(new int[] {c, r});
            }
        }
        int connected = 0;
        for (int i = 0; i < habitats.size(); i++) {
            boolean linked = false;
            for (int j = 0; j < habitats.size(); j++) {
                if (i == j) continue;
                int dc = Math.abs(habitats.get(i)[0] - habitats.get(j)[0]);
                int dr = Math.abs(habitats.get(i)[1] - habitats.get(j)[1]);
                if (Math.max(dc, dr) <= 4) {
                    linked = true;
                    break;
                }
            }
            if (linked) connected++;
        }
        return connected;
    }

    public int getScore() {
        return getHealth() * 3 + getBiodiversity() * 2 + getPlacedTreeCount() * 10
                + getHabitatCount() * 15 + getRestoredCount() * 8 + getWaterSourceCount() * 5;
    }

    public String getMetricsLine() {
        return "Biodiversity " + getBiodiversity() + "%   Ecosystem "
                + getHealth() + "%   Trees " + getPlacedTreeCount();
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}
