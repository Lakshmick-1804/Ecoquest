package ocean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Complete, Swing-free model for the Coastal Protection Planner.
 *
 * The player has one limited protection budget and must match protective
 * measures to coastal zones. There is no timer: the challenge is planning and
 * spending the budget wisely.
 */
public class CoastalBoard {
    public static final int ZONE_COUNT = 6;
    public static final int START_BUDGET = 18;
    public static final int BASE_HEALTH = 25;
    public static final int GOAL_ZONES = 5;
    public static final int GOAL_HEALTH = 70;

    private final List<CoastalZone> zones = new ArrayList<CoastalZone>();
    private int budget = START_BUDGET;
    private int spent;
    private int lastZoneIndex = -1;
    private String message;
    private boolean goalMet;

    public CoastalBoard() {
        zones.add(new CoastalZone("North Beach", "Coastal erosion",
                "Wind and waves are pulling sand away from the dunes.",
                CoastalMeasure.DUNE_FENCE, CoastalMeasure.MANGROVE));
        zones.add(new CoastalZone("Coral Shallows", "Coral bleaching",
                "Warm water has bleached the reef and few corals survive.",
                CoastalMeasure.CORAL_NURSERY));
        zones.add(new CoastalZone("River Mouth", "Farm runoff",
                "Fertiliser runoff is choking the estuary with algae.",
                CoastalMeasure.WETLAND_FILTER));
        zones.add(new CoastalZone("Fishing Harbour", "Plastic litter",
                "Floating plastic gathers around the busy harbour walls.",
                CoastalMeasure.CLEANUP_SKIMMER));
        zones.add(new CoastalZone("Mangrove Bay", "Storm surge",
                "Storms surge straight into the bay without a natural buffer.",
                CoastalMeasure.MANGROVE, CoastalMeasure.OYSTER_REEF));
        zones.add(new CoastalZone("Sea Grass Meadow", "Anchor damage",
                "Boat anchors are tearing up the protected seagrass beds.",
                CoastalMeasure.BUOY_FIELD));
        message = "Choose a protection measure, then click a coastal zone to place it.";
    }

    public List<CoastalZone> getZones() {
        return Collections.unmodifiableList(zones);
    }

    public CoastalZone getZone(int index) {
        if (index < 0 || index >= zones.size()) return null;
        return zones.get(index);
    }

    public int getZoneCount() { return zones.size(); }
    public int getBudget() { return budget; }
    public int getSpent() { return spent; }
    public int getRemainingBudget() { return Math.max(0, budget - spent); }
    public int getLastZoneIndex() { return lastZoneIndex; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message == null ? "" : message; }
    public boolean isGoalMet() { return goalMet; }

    public int getProtectedCount() {
        int count = 0;
        for (int i = 0; i < zones.size(); i++) if (zones.get(i).isProtected()) count++;
        return count;
    }

    public int getHealth() {
        int health = BASE_HEALTH;
        for (int i = 0; i < zones.size(); i++) {
            CoastalMeasure measure = zones.get(i).getPlacedMeasure();
            if (measure != null) health += measure.getHealth();
        }
        return Math.max(0, Math.min(100, health));
    }

    public int getScore() {
        return getProtectedCount() * 100 + getHealth() * 2 + getRemainingBudget() * 8
                + (isGoalMet() ? 100 : 0);
    }

    public int getEcoPoints() {
        return Math.max(40, getScore() / 3);
    }

    public String placementProblem(CoastalMeasure measure, int zoneIndex) {
        CoastalZone zone = getZone(zoneIndex);
        if (zone == null) return "Choose a coastal zone on the map.";
        if (measure == null) return "Choose a protection measure first.";
        if (zone.isProtected()) {
            return zone.getName() + " is already protected. Right-click to remove that measure.";
        }
        if (!zone.accepts(measure)) {
            return measure.getLabel() + " does not solve " + zone.getRisk().toLowerCase()
                    + " at " + zone.getName() + ". Try " + zone.getAcceptedLabels() + ".";
        }
        if (getRemainingBudget() < measure.getCost()) {
            return "Not enough budget: " + measure.getLabel() + " costs " + measure.getCost()
                    + ", you have " + getRemainingBudget() + ".";
        }
        return null;
    }

    public boolean place(CoastalMeasure measure, int zoneIndex) {
        String problem = placementProblem(measure, zoneIndex);
        if (problem != null) {
            message = problem;
            return false;
        }
        CoastalZone zone = zones.get(zoneIndex);
        zone.place(measure);
        spent += measure.getCost();
        lastZoneIndex = zoneIndex;
        message = measure.getLabel() + " protects " + zone.getName() + " (+"
                + measure.getHealth() + " coastal health).";
        updateGoal();
        return true;
    }

    public boolean remove(int zoneIndex) {
        CoastalZone zone = getZone(zoneIndex);
        if (zone == null || !zone.isProtected()) return false;
        CoastalMeasure old = zone.remove();
        spent = Math.max(0, spent - old.getCost());
        lastZoneIndex = zoneIndex;
        message = old.getLabel() + " removed from " + zone.getName()
                + ". " + old.getCost() + " budget recovered.";
        updateGoal();
        return true;
    }

    public void reset() {
        for (int i = 0; i < zones.size(); i++) zones.get(i).remove();
        spent = 0;
        lastZoneIndex = -1;
        goalMet = false;
        message = "Plan reset. Choose a measure and start protecting the coast.";
    }

    public void submit() {
        updateGoal();
        if (goalMet) {
            message = "Plan submitted. The coast is protected and the budget is balanced!";
        } else if (getProtectedCount() < GOAL_ZONES) {
            message = "Protect at least " + GOAL_ZONES + " zones before submitting. Right now "
                    + getProtectedCount() + " are protected.";
        } else {
            message = "Coastal health is " + getHealth() + "%. Reach at least "
                    + GOAL_HEALTH + " before submitting.";
        }
    }

    private void updateGoal() {
        goalMet = getProtectedCount() >= GOAL_ZONES && getHealth() >= GOAL_HEALTH;
    }

    public String getGoalSummary() {
        return "Protect " + GOAL_ZONES + " of " + zones.size() + " zones and reach "
                + GOAL_HEALTH + "% coastal health.";
    }
}
