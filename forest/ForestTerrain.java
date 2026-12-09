package forest;

import java.awt.Color;

/**
 * Terrain types used by the Forest Guardian strategy board.
 */
public enum ForestTerrain {
    DRY("Dry Soil", "DRY", new Color(211, 188, 135)),
    RICH("Rich Soil", "RICH", new Color(137, 98, 61)),
    WET("Wetland", "WET", new Color(78, 145, 119)),
    DAMAGED("Damaged Land", "DAMAGE", new Color(121, 112, 94)),
    WATER("Water", "WATER", new Color(76, 151, 204)),
    ROCK("Rock", "ROCK", new Color(126, 129, 124));

    private final String label;
    private final String shortLabel;
    private final Color color;

    ForestTerrain(String label, String shortLabel, Color color) {
        this.label = label;
        this.shortLabel = shortLabel;
        this.color = color;
    }

    public String getLabel() { return label; }
    public String getShortLabel() { return shortLabel; }
    public Color getColor() { return color; }

    public boolean isPlantable() {
        return this == DRY || this == RICH || this == WET;
    }

    public boolean supports(ForestSpecies species) {
        return species != null && species.getSoil() == this;
    }
}
