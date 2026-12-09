package energy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Complete, Swing-free model for the Sustainable Energy Planner.
 *
 * The player assigns a limited set of renewable source cards to four districts.
 * Each district has a demand and one source that performs unusually well there.
 * The plan is valid when every district demand is met, the budget is respected
 * and the total environmental impact stays low.
 */
public class EnergyBoard {
    public static final int DISTRICT_COUNT = 4;
    public static final int START_BUDGET = 12;
    public static final int MAX_IMPACT = 4;
    public static final int TIME_LIMIT_SECONDS = 180;

    private final List<EnergyDistrict> districts = new ArrayList<EnergyDistrict>();
    private final int[] available = new int[EnergySource.values().length];
    private final int budget = START_BUDGET;
    private int spent;
    private int impact;
    private int lastDistrictIndex = -1;
    private String message;
    private boolean goalMet;

    public EnergyBoard() {
        districts.add(new EnergyDistrict("Sunny Acres", 4, EnergySource.SOLAR,
                "Open fields and rooftops make this the best solar site."));
        districts.add(new EnergyDistrict("Windy Ridge", 4, EnergySource.WIND,
                "Exposed ridge lines catch strong, steady wind."));
        districts.add(new EnergyDistrict("River Town", 5, EnergySource.HYDRO,
                "The fast river can drive a community hydro turbine."));
        districts.add(new EnergyDistrict("Geothermal Springs", 3, EnergySource.GEOTHERMAL,
                "Hot springs provide reliable heat for a geothermal plant."));

        // Limited source cards make the plan a real allocation puzzle.
        available[EnergySource.SOLAR.ordinal()] = 2;
        available[EnergySource.WIND.ordinal()] = 2;
        available[EnergySource.HYDRO.ordinal()] = 1;
        available[EnergySource.GEOTHERMAL.ordinal()] = 1;

        message = "Assign one source to each district, then submit the plan.";
        recalculate();
    }

    public List<EnergyDistrict> getDistricts() {
        return Collections.unmodifiableList(districts);
    }

    public EnergyDistrict getDistrict(int index) {
        if (index < 0 || index >= districts.size()) return null;
        return districts.get(index);
    }

    public int getDistrictCount() { return districts.size(); }
    public int getBudget() { return budget; }
    public int getSpent() { return spent; }
    public int getRemainingBudget() { return Math.max(0, budget - spent); }
    public int getImpact() { return impact; }
    public int getMaxImpact() { return MAX_IMPACT; }
    public int getTimeLimitSeconds() { return TIME_LIMIT_SECONDS; }
    public int getLastDistrictIndex() { return lastDistrictIndex; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message == null ? "" : message; }
    public boolean isGoalMet() { return goalMet; }

    public int getAvailableCount(EnergySource source) {
        if (source == null) return 0;
        return available[source.ordinal()];
    }

    public int getTotalAvailable(EnergySource source) {
        if (source == null) return 0;
        int total = 2;
        if (source == EnergySource.HYDRO || source == EnergySource.GEOTHERMAL) total = 1;
        return total;
    }

    public int getTotalSupply() {
        int total = 0;
        for (int i = 0; i < districts.size(); i++) total += districts.get(i).getSupply();
        return total;
    }

    public int getTotalDemand() {
        int total = 0;
        for (int i = 0; i < districts.size(); i++) total += districts.get(i).getDemand();
        return total;
    }

    public int getMetDemandCount() {
        int count = 0;
        for (int i = 0; i < districts.size(); i++) if (districts.get(i).isDemandMet()) count++;
        return count;
    }

    public boolean isAllDemandsMet() {
        return getMetDemandCount() == districts.size();
    }

    public boolean isAssignmentComplete() {
        for (int i = 0; i < districts.size(); i++) if (!districts.get(i).isAssigned()) return false;
        return true;
    }

    public String assign(int districtIndex, EnergySource source) {
        EnergyDistrict district = getDistrict(districtIndex);
        if (district == null) return "Choose a district first.";

        EnergySource old = district.getAssignedSource();
        if (old == source) {
            district.assign(null);
            if (old != null) available[old.ordinal()]++;
            lastDistrictIndex = districtIndex;
            recalculate();
            message = old.getLabel() + " removed from " + district.getName() + ".";
            return message;
        }

        if (source != null) {
            if (available[source.ordinal()] <= 0) {
                message = "No " + source.getLabel() + " cards left. Remove one from another district first.";
                return message;
            }
            int newSpent = spent - (old == null ? 0 : old.getCost()) + source.getCost();
            if (newSpent > budget) {
                message = "That would cost " + newSpent + " of your " + budget
                        + " budget. Remove or swap another source first.";
                return message;
            }
            if (old != null) available[old.ordinal()]++;
            available[source.ordinal()]--;
            district.assign(source);
            message = source.getLabel() + " assigned to " + district.getName()
                    + " (+" + district.getSupply() + " supply).";
        } else if (old != null) {
            district.assign(null);
            available[old.ordinal()]++;
            message = old.getLabel() + " removed from " + district.getName() + ".";
        }

        lastDistrictIndex = districtIndex;
        recalculate();
        return message;
    }

    public boolean submit() {
        recalculate();
        if (goalMet) {
            message = "Plan submitted. Every district has clean power and the grid is balanced!";
        } else if (!isAssignmentComplete()) {
            message = "Assign a source to every district before submitting. "
                    + getMetDemandCount() + " of " + districts.size() + " demands are met.";
        } else if (!isAllDemandsMet()) {
            message = "Some districts still have a shortfall. Total supply is "
                    + getTotalSupply() + " but demand is " + getTotalDemand() + ".";
        } else if (impact > MAX_IMPACT) {
            message = "Every district has power, but environmental impact is " + impact
                    + ". Keep it at " + MAX_IMPACT + " or below.";
        } else {
            message = "The grid is balanced, but the plan is not complete yet.";
        }
        return goalMet;
    }

    public void reset() {
        for (int i = 0; i < districts.size(); i++) districts.get(i).assign(null);
        available[EnergySource.SOLAR.ordinal()] = 2;
        available[EnergySource.WIND.ordinal()] = 2;
        available[EnergySource.HYDRO.ordinal()] = 1;
        available[EnergySource.GEOTHERMAL.ordinal()] = 1;
        spent = 0;
        impact = 0;
        lastDistrictIndex = -1;
        goalMet = false;
        message = "Plan reset. Assign sources to the four districts.";
    }

    public int getScore() {
        int surplus = Math.max(0, getTotalSupply() - getTotalDemand());
        return getMetDemandCount() * 100 + surplus * 8 + getRemainingBudget() * 10
                + (goalMet ? 150 : 0) + Math.max(0, (MAX_IMPACT - impact) * 10);
    }

    public int getEcoPoints() {
        return Math.max(40, getScore() / 3);
    }

    public int getGridHealth() {
        if (goalMet) return 100;
        int health = 45 + getMetDemandCount() * 12 - impact * 5;
        return Math.max(0, Math.min(100, health));
    }

    public String getGoalSummary() {
        return "Meet all 4 district demands, stay within the 12 budget and keep impact at "
                + MAX_IMPACT + " or below.";
    }

    private void recalculate() {
        spent = 0;
        impact = 0;
        for (int i = 0; i < districts.size(); i++) {
            EnergySource source = districts.get(i).getAssignedSource();
            if (source != null) {
                spent += source.getCost();
                impact += source.getImpact();
            }
        }
        goalMet = isAllDemandsMet() && spent <= budget && impact <= MAX_IMPACT;
    }
}
