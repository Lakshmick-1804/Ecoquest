package ocean;

import java.awt.Color;

/**
 * One protection measure the player can place on the coastal planning map.
 */
public enum CoastalMeasure {
    DUNE_FENCE("Dune Fence", 3, 10,
            "Traps blowing sand and rebuilds an eroded dune line.",
            new Color(206, 174, 116)),
    MANGROVE("Mangrove Buffer", 3, 12,
            "Absorbs storm surge and stabilises muddy shorelines.",
            new Color(62, 138, 88)),
    CORAL_NURSERY("Coral Nursery", 5, 18,
            "Grows heat-resistant coral fragments on a damaged reef.",
            new Color(226, 126, 138)),
    WETLAND_FILTER("Wetland Filter", 4, 14,
            "Filters farm runoff before it reaches the river mouth.",
            new Color(96, 158, 120)),
    CLEANUP_SKIMMER("Cleanup Skimmer", 3, 10,
            "Collects floating plastic from a busy harbour.",
            new Color(60, 144, 164)),
    OYSTER_REEF("Oyster Reef", 4, 14,
            "Breaks incoming waves and creates a living breakwater.",
            new Color(164, 142, 108)),
    BUOY_FIELD("Protected Buoy Field", 3, 10,
            "Keeps anchors and boat traffic away from seagrass.",
            new Color(74, 132, 190));

    private final String label;
    private final int cost;
    private final int health;
    private final String description;
    private final Color color;

    CoastalMeasure(String label, int cost, int health, String description, Color color) {
        this.label = label;
        this.cost = cost;
        this.health = health;
        this.description = description;
        this.color = color;
    }

    public String getLabel() { return label; }
    public int getCost() { return cost; }
    public int getHealth() { return health; }
    public String getDescription() { return description; }
    public Color getColor() { return color; }

    public String getShortLabel() {
        switch (this) {
            case DUNE_FENCE: return "Dune";
            case MANGROVE: return "Mangrove";
            case CORAL_NURSERY: return "Coral";
            case WETLAND_FILTER: return "Wetland";
            case CLEANUP_SKIMMER: return "Skimmer";
            case OYSTER_REEF: return "Oyster";
            case BUOY_FIELD: return "Buoys";
            default: return label;
        }
    }
}
