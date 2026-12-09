package forest;

import java.awt.Color;

/**
 * Native tree species with different soil, water and spacing requirements.
 */
public enum ForestSpecies {
    PINE("Pine", "Pine", ForestTerrain.DRY, 3, 5, new Color(47, 116, 70),
            "Dry Soil. Cannot touch another tree orthogonally."),
    OAK("Oak", "Oak", ForestTerrain.RICH, 4, 7, new Color(86, 139, 62),
            "Rich Soil. Needs room for a broad canopy."),
    WILLOW("Willow", "Willow", ForestTerrain.WET, 4, 6, new Color(50, 142, 119),
            "Wetland. Must be within 2 tiles of water.");

    private final String label;
    private final String shortLabel;
    private final ForestTerrain soil;
    private final int restorationCost;
    private final int healthValue;
    private final Color color;
    private final String rule;

    ForestSpecies(String label, String shortLabel, ForestTerrain soil, int restorationCost,
                  int healthValue, Color color, String rule) {
        this.label = label;
        this.shortLabel = shortLabel;
        this.soil = soil;
        this.restorationCost = restorationCost;
        this.healthValue = healthValue;
        this.color = color;
        this.rule = rule;
    }

    public String getLabel() { return label; }
    public String getShortLabel() { return shortLabel; }
    public ForestTerrain getSoil() { return soil; }
    public int getRestorationCost() { return restorationCost; }
    public int getHealthValue() { return healthValue; }
    public Color getColor() { return color; }
    public String getRule() { return rule; }
    public boolean requiresWater() { return this == WILLOW; }
}
