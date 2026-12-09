package levels;

import instructions.GameInstructions;

import java.awt.Color;

/**
 * Level metadata, factories and shared per-game instruction content.
 */
public final class LevelCatalog {
    public static final int COUNT = 4;

    private LevelCatalog() { }

    /**
     * Only River Rescue still uses the character engine. Forest, Coastal and
     * Energy have their own dedicated model and screen, so they return null.
     */
    public static EnvironmentLevel create(int levelNumber) {
        return levelNumber == 1 ? new RiverLevel() : null;
    }

    public static boolean isActionLevel(int levelNumber) {
        return levelNumber == 1;
    }

    public static boolean isStrategyLevel(int levelNumber) {
        return levelNumber == 2;
    }

    public static boolean isCoastalLevel(int levelNumber) {
        return levelNumber == 3;
    }

    public static boolean isEnergyLevel(int levelNumber) {
        return levelNumber == 4;
    }

    public static String title(int levelNumber) {
        switch (levelNumber) {
            case 1: return "River Rescue";
            case 2: return "Forest Guardian";
            case 3: return "Coastal Guardians";
            case 4: return "Energy Guardians";
            default: return "Unknown";
        }
    }

    public static String tagline(int levelNumber) {
        switch (levelNumber) {
            case 1: return "Clean the polluted riverbank and sort waste at colour-matched recycling stations.";
            case 2: return "Plan a two-stage forest restoration without overspending Restoration Points.";
            case 3: return "Spend a coastal protection budget wisely across six threatened zones.";
            case 4: return "Allocate clean energy sources to four districts before the planning clock runs out.";
            default: return "";
        }
    }

    public static String objectiveSummary(int levelNumber) {
        switch (levelNumber) {
            case 1: return "Deposit 6 trash + 5 plastic";
            case 2: return "Complete 2 restoration stages";
            case 3: return "Protect 5 zones + 70 health";
            case 4: return "Meet all 4 demands + budget";
            default: return "";
        }
    }

    public static Color accent(int levelNumber) {
        switch (levelNumber) {
            case 1: return new Color(52, 132, 190);
            case 2: return new Color(68, 150, 92);
            case 3: return new Color(34, 150, 184);
            case 4: return new Color(192, 130, 52);
            default: return new Color(110, 160, 120);
        }
    }

    public static String icon(int levelNumber) {
        switch (levelNumber) {
            case 1: return "≈";
            case 2: return "♣";
            case 3: return "◌";
            case 4: return "\u2666";
            default: return "•";
        }
    }

    public static GameInstructions instructions(int levelNumber) {
        switch (levelNumber) {
            case 1: return riverInstructions();
            case 2: return forestInstructions();
            case 3: return coastalInstructions();
            case 4: return energyInstructions();
            default: return null;
        }
    }

    private static GameInstructions riverInstructions() {
        GameInstructions.Builder b = new GameInstructions.Builder(1, "River Rescue",
                "Clean the riverbank before the timer or river health runs out.",
                "Collect river trash and plastic waste from both banks, then deposit each type in its matching colour-coded recycling station.")
                .timed(true)
                .visual(GameInstructions.Visual.RIVER_COLORS)
                .control("W A S D / Arrows", "Move around the riverbank and across the bridge.")
                .control("E", "Collect a nearby item or use the nearest recycling station.")
                .control("I", "Open or close the 8-slot inventory.")
                .control("ESC", "Pause or resume. R restarts, M quits to the menu while paused.")
                .step("Explore the north and south banks. Water blocks walking, so use the bridge.")
                .step("Press E beside River Trash (dark grey, T) or Plastic Waste (orange, P) to pick it up.")
                .step("Carry each item to the station with the same colour and letter, then press E.")
                .step("Deposit 6 trash and 5 plastic to complete the main objectives.")
                .step("The golden Cleaning Tool is optional and worth bonus score.")
                .rule("Each station only accepts its own waste type.")
                .rule("A wrong station wastes time and reduces river health.")
                .rule("You cannot pick up items when the 8-slot pack is full.")
                .rule("Water is solid; cross the river on the bridge.")
                .resource("Time: 180 seconds, starting only after Start Game.")
                .resource("River health: 100. Wrong deposits and hazards lower it.")
                .resource("Inventory: 8 slots, shared by trash, plastic and the tool.")
                .resource("Targets: 6 trash, 5 plastic, plus an optional cleaning tool.")
                .scoring("+10 for River Trash, +12 for Plastic Waste, +20 for the Cleaning Tool.")
                .scoring("+15 for every correct deposit; each deposit also heals 2 river health.")
                .scoring("Finish all required objectives to gain 2 bonus points per remaining second.")
                .special("Shared colour system: item, bin, minimap marker, inventory entry and HUD row always match.")
                .special("Dark grey trash and orange plastic are deliberately different from water, grass and sand.")
                .win("Deposit 6 trash and 5 plastic before the timer expires.")
                .lose("River health reaches zero, or time runs out before the required deposits are complete.")
                .note("The cleaning tool is a bonus objective. It does not need to be deposited.");
        return b.build();
    }

    private static GameInstructions forestInstructions() {
        GameInstructions.Builder b = new GameInstructions.Builder(2, "Forest Guardian",
                "A two-stage, untimed ecosystem planning puzzle.",
                "Restore a damaged forest by planting native trees, creating water sources and placing wildlife habitats on matching soil without overspending Restoration Points (RP).")
                .timed(false)
                .visual(GameInstructions.Visual.FOREST_LEGEND)
                .control("Mouse / tool button", "Choose a restoration tool, then left-click a board tile.")
                .control("Hover", "Preview the action and read the exact valid or invalid reason.")
                .control("Right-click", "Remove a tree, habitat or created water source for a partial RP refund.")
                .control("Rules (?) button", "Open the in-game rules table at any time.")
                .control("No timer", "There is no time limit; plan carefully.")
                .step("Read the stage goals in the right-hand panel.")
                .step("Choose a tool. Its RP cost is shown on the button and in the tile preview.")
                .step("Click a valid tile and watch the RP bar, biodiversity and ecosystem health update.")
                .step("Remove a mistake with right-click; the refund is shown in the message bar.")
                .step("Complete Stage 1, then use the Stage 2 briefing to plan a richer ecosystem.")
                .rule("Pine needs Dry Soil and costs 3 RP.")
                .rule("Oak needs Rich Soil and costs 4 RP.")
                .rule("Willow needs Wet Soil, costs 4 RP, and must be within 2 tiles of water.")
                .rule("Trees need a one-tile orthogonal gap from every other tree.")
                .rule("Habitat costs 4 RP, needs 2 trees within 2 tiles and water within 3 tiles.")
                .rule("Create Water costs 3 RP on an empty tile that is not water or rock.")
                .rule("Restore costs 3 RP on Damaged Land; restored soil becomes Rich Soil.")
                .rule("Rock, existing water, occupied tiles and mismatched soil cannot be planted.")
                .resource("Exactly two stages: Stage 1 basic restoration; Stage 2 ecosystem planning.")
                .resource("Stage 1 RP budget: 30. Stage 2 RP budget: 55.")
                .resource("RP can never go below zero. Unaffordable tools stay disabled.")
                .resource("There is no timer and no failure state. Restart a stage if your plan gets stuck.")
                .scoring("Score uses ecosystem health, biodiversity, planted trees, habitats, restored land and created water.")
                .scoring("Biodiversity rewards all three species, habitats, created water and connected habitats.")
                .scoring("Removing a feature refunds part of its RP cost; the exact refund appears in the message bar.")
                .special("Biodiversity = unique species, habitats, created water, an all-three-species bonus and habitat connections.")
                .special("Ecosystem health starts from the existing forest, then rises with trees, habitats, water and restored land.")
                .special("Stage 2 adds habitats, created water, all three species, biodiversity, health and a simple connectivity goal.")
                .win("Complete every goal in Stage 1, then every goal in Stage 2.")
                .lose("There is no lose condition. Overspending is impossible because the model blocks unaffordable actions.")
                .note("Stage 1 teaches soil matching, spacing and restoration. Stage 2 adds habitats, water planning and biodiversity.");
        return b.build();
    }

    private static GameInstructions coastalInstructions() {
        GameInstructions.Builder b = new GameInstructions.Builder(3, "Coastal Guardians",
                "A calm, untimed coastal protection planning puzzle.",
                "Protect at least five of the six coastal zones and reach 70% coastal health without spending more than the 18-point protection budget.")
                .timed(false)
                .visual(GameInstructions.Visual.COASTAL_PLAN)
                .control("Mouse", "Hover a zone to inspect its risk; click a measure chip to select it.")
                .control("Left-click a zone", "Place the selected measure if it matches the zone and fits the budget.")
                .control("Right-click a zone", "Remove its measure and recover the full budget cost.")
                .control("Reset Plan", "Clear every placement and return the full budget.")
                .control("Submit Plan", "Check the goals. If they are met, save your result and unlock the next world.")
                .control("No timer", "There is no countdown and no failure state; plan at your own pace.")
                .step("Read the six zone cards. Each one names a risk and the measures that solve it.")
                .step("Select a measure from the bottom palette. Its budget cost and health value are shown.")
                .step("Click the matching zone. Invalid choices explain exactly why they do not work.")
                .step("Watch the protected-zone count and coastal health in the Plan Status panel.")
                .step("You cannot afford every zone, so decide which five give the strongest coast.")
                .step("When both goals are green, press Submit Plan.")
                .rule("A measure only works on the zones listed on the zone card.")
                .rule("Each zone can hold one measure. Right-click to remove and refund it.")
                .rule("A placement is blocked if it costs more than the remaining budget.")
                .rule("The total budget is 18. Protect five zones to satisfy the first goal.")
                .rule("Coastal health starts at 25 and rises with every protected zone.")
                .rule("Protect five zones and reach 70% health to win.")
                .resource("Budget: 18 points, shared by every placed measure.")
                .resource("Zones: 6, each with one environmental risk.")
                .resource("Base coastal health: 25. Goal health: 70.")
                .resource("No timer and no losing condition.")
                .scoring("+100 per protected zone, +2 per health point and +8 per unspent budget point.")
                .scoring("A completed plan also earns a +100 completion bonus.")
                .scoring("Removing a measure refunds its full cost, so experiments are free.")
                .special("This game is about matching measures to risks and then living within a shared budget.")
                .special("There is no avatar, movement, inventory, debris or real-time current in this world.")
                .special("Hover the map or use the Zone Inspector to read every risk before spending.")
                .win("Protect at least 5 zones and reach at least 70% coastal health, then Submit Plan.")
                .lose("There is no lose condition. You may reset and replan as often as you like.")
                .note("A five-zone plan can fit inside 18 points, but not every combination does. Check the costs before submitting.");
        return b.build();
    }

    private static GameInstructions energyInstructions() {
        GameInstructions.Builder b = new GameInstructions.Builder(4, "Energy Guardians",
                "A timed Sustainable Energy Planner.",
                "Assign the limited renewable source cards to four districts so every demand is met, the 12-point budget is respected and environmental impact stays at 4 or below.")
                .timed(true)
                .visual(GameInstructions.Visual.ENERGY_GRID)
                .control("Click a source chip", "Assign that source to the district row. Click the selected chip again to remove it.")
                .control("Submit Plan", "Check the grid. A balanced plan saves the result and unlocks completion.")
                .control("Reset Plan", "Clear all assignments and return every source card to the deck.")
                .control("ESC", "Pause or resume. The timer stops while the pause panel is open.")
                .step("Each district row shows its demand, its preferred source (+1 supply) and a live supply bar.")
                .step("Use the source cards: two Solar, two Wind, one Hydro and one Geothermal.")
                .step("Solar and Wind are cheap with no impact. Hydro is powerful but costs 4 and adds 2 impact.")
                .step("Geothermal is strong and reliable, costing 4 with 1 impact.")
                .step("Assign one source to every district. Remove or swap sources when a demand is short.")
                .step("When every demand is green, impact is 4 or less and the budget fits, press Submit Plan.")
                .rule("Each district can hold one source at a time.")
                .rule("Source cards are limited: Solar x2, Wind x2, Hydro x1, Geothermal x1.")
                .rule("Assigning a source costs its budget value even if the district is still short.")
                .rule("A district's preferred source gives +1 supply there.")
                .rule("Demand is met only when the district's supply is at least its demand.")
                .rule("The plan needs all four demands met, total spent within 12, and impact <= 4.")
                .resource("Planning time: 180 seconds, starting only after Start Game.")
                .resource("Budget: 12 points. Environmental impact limit: 4.")
                .resource("District demands: 4, 4, 5 and 3 (16 total).")
                .resource("Source deck: Solar x2, Wind x2, Hydro x1, Geothermal x1.")
                .scoring("+100 for every district demand met, +8 per surplus supply and +10 per unspent budget point.")
                .scoring("A 150-point completion bonus and up to 40 points for low environmental impact.")
                .scoring("The timer only ends the planning phase; it does not change the score rules.")
                .special("This is an allocation and balancing puzzle: choose which scarce source goes where.")
                .special("Site bonuses make the same card stronger in its preferred district.")
                .special("The live supply bar and district checklist show the effect of every change immediately.")
                .win("Meet all four demands, stay within the 12 budget and keep impact at 4 or below before time runs out.")
                .lose("The planning clock reaches zero before a valid plan is submitted.")
                .note("There is more than one valid plan. Start with the scarce Hydro and Geothermal cards, then balance the rest.");
        return b.build();
    }
}
