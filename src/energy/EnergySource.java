package energy;

import java.awt.Color;

/**
 * One renewable energy source card available in the Sustainable Energy Planner.
 */
public enum EnergySource {
    SOLAR("Solar", 3, 2, 0, "Rooftop and field panels. Clean, but needs daylight.",
            new Color(232, 178, 62)),
    WIND("Wind", 3, 2, 0, "Turbines on exposed ridges. Clean and steady.",
            new Color(86, 168, 172)),
    HYDRO("Hydro", 6, 4, 2, "A river turbine. Powerful, with a habitat impact.",
            new Color(64, 126, 190)),
    GEOTHERMAL("Geothermal", 5, 4, 1, "Heat from deep underground. Reliable baseload power.",
            new Color(198, 112, 70));

    private final String label;
    private final int output;
    private final int cost;
    private final int impact;
    private final String description;
    private final Color color;

    EnergySource(String label, int output, int cost, int impact, String description, Color color) {
        this.label = label;
        this.output = output;
        this.cost = cost;
        this.impact = impact;
        this.description = description;
        this.color = color;
    }

    public String getLabel() { return label; }
    public int getOutput() { return output; }
    public int getCost() { return cost; }
    public int getImpact() { return impact; }
    public String getDescription() { return description; }
    public Color getColor() { return color; }

    public String getShortLabel() {
        switch (this) {
            case SOLAR: return "SOL";
            case WIND: return "WIN";
            case HYDRO: return "HYD";
            case GEOTHERMAL: return "GEO";
            default: return label;
        }
    }
}
