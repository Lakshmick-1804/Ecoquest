package forest;

/**
 * One restoration goal for a Forest Guardian stage.
 */
public class ForestGoal {
    public enum Type {
        PINE, OAK, WILLOW, TREES, HABITATS, WATER_SOURCES, RESTORED,
        BIODIVERSITY, HEALTH, CONNECTED_HABITATS
    }

    private final Type type;
    private final int target;
    private final String description;

    public ForestGoal(Type type, int target, String description) {
        this.type = type;
        this.target = Math.max(1, target);
        this.description = description;
    }

    public Type getType() { return type; }
    public int getTarget() { return target; }
    public String getDescription() { return description; }

    public int getCurrent(ForestStage stage) {
        switch (type) {
            case PINE: return stage.getPlantedSpeciesCount(ForestSpecies.PINE);
            case OAK: return stage.getPlantedSpeciesCount(ForestSpecies.OAK);
            case WILLOW: return stage.getPlantedSpeciesCount(ForestSpecies.WILLOW);
            case TREES: return stage.getPlacedTreeCount();
            case HABITATS: return stage.getHabitatCount();
            case WATER_SOURCES: return stage.getWaterSourceCount();
            case RESTORED: return stage.getRestoredCount();
            case BIODIVERSITY: return stage.getBiodiversity();
            case HEALTH: return stage.getHealth();
            case CONNECTED_HABITATS: return stage.getConnectedHabitats();
            default: return 0;
        }
    }

    public boolean isComplete(ForestStage stage) {
        return getCurrent(stage) >= target;
    }

    public String getProgressText(ForestStage stage) {
        return Math.min(getCurrent(stage), target) + "/" + target;
    }
}
