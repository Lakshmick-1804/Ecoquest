package forest;

/**
 * A single interactive tile on the Forest Guardian restoration board.
 */
public class ForestTile {
    private ForestTerrain terrain;
    private ForestSpecies tree;
    private boolean lockedTree;
    private boolean habitat;
    private boolean waterSource;
    private boolean restored;
    private ForestTerrain terrainBeforeWater;

    public ForestTile(ForestTerrain terrain) {
        this.terrain = terrain;
    }

    public ForestTerrain getTerrain() { return terrain; }
    public ForestSpecies getTree() { return tree; }
    public boolean hasTree() { return tree != null; }
    public boolean isLockedTree() { return lockedTree; }
    public boolean hasHabitat() { return habitat; }
    public boolean hasWaterSource() { return waterSource; }
    public boolean isRestored() { return restored; }

    public boolean hasContent() {
        return tree != null || habitat || waterSource;
    }

    public void placeTree(ForestSpecies species, boolean locked) {
        this.tree = species;
        this.lockedTree = locked;
    }

    public ForestSpecies removeTree() {
        ForestSpecies removed = tree;
        tree = null;
        lockedTree = false;
        return removed;
    }

    public void placeHabitat() {
        habitat = true;
    }

    public void removeHabitat() {
        habitat = false;
    }

    public void placeWaterSource() {
        terrainBeforeWater = terrain;
        terrain = ForestTerrain.WATER;
        waterSource = true;
    }

    public void removeWaterSource() {
        waterSource = false;
        terrain = terrainBeforeWater == null ? ForestTerrain.DRY : terrainBeforeWater;
        terrainBeforeWater = null;
    }

    public void restore() {
        if (terrain == ForestTerrain.DAMAGED) {
            terrain = ForestTerrain.RICH;
            restored = true;
        }
    }
}
