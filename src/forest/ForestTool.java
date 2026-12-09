package forest;

/**
 * Restoration tools available on the Forest Guardian board.
 */
public enum ForestTool {
    PINE("Pine", 3, ForestSpecies.PINE, "Plant pine on Dry Soil."),
    OAK("Oak", 4, ForestSpecies.OAK, "Plant oak on Rich Soil."),
    WILLOW("Willow", 4, ForestSpecies.WILLOW, "Plant willow on Wetland within 2 tiles of water."),
    HABITAT("Habitat", 4, null, "Build a habitat near 2 trees and water."),
    WATER("Water", 3, null, "Create a new water source on empty land."),
    RESTORE("Restore", 3, null, "Repair Damaged Land."),
    REMOVE("Remove", 0, null, "Remove a feature for a partial RP refund.");

    private final String label;
    private final int restorationCost;
    private final ForestSpecies species;
    private final String description;

    ForestTool(String label, int restorationCost, ForestSpecies species, String description) {
        this.label = label;
        this.restorationCost = restorationCost;
        this.species = species;
        this.description = description;
    }

    public String getLabel() { return label; }
    public int getRestorationCost() { return restorationCost; }
    public ForestSpecies getSpecies() { return species; }
    public String getDescription() { return description; }
    public boolean isTree() { return species != null; }

    public String getButtonLabel() {
        if (this == REMOVE) return "Remove  0 RP";
        return label + "  " + restorationCost + " RP";
    }
}
