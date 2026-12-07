package levels;

import java.awt.Color;

/**
 * Level metadata and factory used by menus without duplicating class names.
 */
public final class LevelCatalog {
    public static final int COUNT = 4;

    private LevelCatalog() { }

    public static EnvironmentLevel create(int levelNumber) {
        switch (levelNumber) {
            case 1: return new RiverLevel();
            case 2: return new ForestLevel();
            case 3: return new BeachLevel();
            case 4: return new WaterLevel();
            default: return null;
        }
    }

    public static String title(int levelNumber) {
        switch (levelNumber) {
            case 1: return "River Rescue";
            case 2: return "Forest Guardian";
            case 3: return "Plastic-Free Planet";
            case 4: return "Water Warriors";
            default: return "Unknown";
        }
    }

    public static String tagline(int levelNumber) {
        switch (levelNumber) {
            case 1: return "Clean the polluted riverbank and sort waste at recycling stations.";
            case 2: return "Collect saplings and replant damaged forest clearings.";
            case 3: return "Clear the beach and sort plastic and metal into the right bins.";
            case 4: return "Repair leaks and deliver water across a drought-stricken region.";
            default: return "";
        }
    }

    public static String objectiveSummary(int levelNumber) {
        switch (levelNumber) {
            case 1: return "Deposit 6 trash + 5 plastic";
            case 2: return "Plant 5 saplings + collect water";
            case 3: return "Sort 6 plastic + 5 metal";
            case 4: return "Repair 4 leaks + deliver water";
            default: return "";
        }
    }

    public static Color accent(int levelNumber) {
        switch (levelNumber) {
            case 1: return new Color(70, 142, 196);
            case 2: return new Color(68, 150, 92);
            case 3: return new Color(216, 180, 86);
            case 4: return new Color(64, 170, 184);
            default: return new Color(110, 160, 120);
        }
    }

    public static String icon(int levelNumber) {
        switch (levelNumber) {
            case 1: return "≈";
            case 2: return "♣";
            case 3: return "☀";
            case 4: return "◈";
            default: return "•";
        }
    }
}
