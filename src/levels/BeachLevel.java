package levels;

import actions.CleanRiver;
import actions.EcoAction;
import actions.PlantTrees;
import actions.RecycleWaste;
import missions.Difficulty;
import missions.Mission;
import missions.MissionProgress;

import java.util.Arrays;

/**
 * Level 3 - Plastic-Free Planet.
 *
 * <p>Theme: plastic pollution on a nesting beach. Recycling is the signature
 * action, with shoreline cleanup and dune planting as support.</p>
 */
public class BeachLevel extends EnvironmentLevel {

    @SuppressWarnings("this-escape")
    public BeachLevel() {
        super(3,
                "beach",
                "Plastic-Free Planet",
                "Coastal shoreline and turtle nesting beach",
                "A tide of bottles, bags, and microplastics has buried the turtle "
                        + "nesting beach. The sand is heating up and the hatchlings cannot reach the sea.",
                "Clear the plastic, clean the waterline, and restore the dunes before "
                        + "the next nesting season.",
                36,
                2000);

        EcoAction recycle = new RecycleWaste();
        EcoAction clean = new CleanRiver();
        EcoAction plant = new PlantTrees();

        addAvailableAction(recycle);
        addAvailableAction(clean);
        addAvailableAction(plant);

        addMission(new Mission(
                "BEACH-1",
                "Plastic Pickup",
                "A tide of bottles and bags has buried the turtle nesting beach.",
                "Clear the plastic before the next high tide carries it back into the ocean.",
                Difficulty.EASY,
                200,
                8,
                110,
                Arrays.asList(RecycleWaste.ACTION_ID, CleanRiver.ACTION_ID),
                Arrays.asList(RecycleWaste.ACTION_ID),
                Arrays.asList(recycle, clean, plant)));

        addMission(new Mission(
                "BEACH-2",
                "Turtle Nest Rescue",
                "Microplastics are heating the sand and endangering the hatchlings.",
                "Clear the debris, clean the shoreline, and shade the nests with native plants.",
                Difficulty.MEDIUM,
                250,
                10,
                160,
                Arrays.asList(RecycleWaste.ACTION_ID, CleanRiver.ACTION_ID, PlantTrees.ACTION_ID),
                Arrays.asList(RecycleWaste.ACTION_ID, CleanRiver.ACTION_ID),
                Arrays.asList(recycle, clean, plant)));

        addMission(new Mission(
                "BEACH-3",
                "Zero-Waste Shoreline",
                "A beach festival left behind a mountain of waste and trampled dunes.",
                "Sort and recycle the waste, clean the waterline, and restore the dunes.",
                Difficulty.HARD,
                270,
                13,
                230,
                Arrays.asList(RecycleWaste.ACTION_ID, CleanRiver.ACTION_ID, PlantTrees.ACTION_ID),
                Arrays.asList(RecycleWaste.ACTION_ID, CleanRiver.ACTION_ID, PlantTrees.ACTION_ID),
                Arrays.asList(recycle, clean, plant)));
    }

    @Override
    public double getScoringMultiplier(EcoAction action) {
        double multiplier;
        switch (action.getActionId()) {
            case RecycleWaste.ACTION_ID:
                multiplier = 1.40;
                break;
            case CleanRiver.ACTION_ID:
                multiplier = 1.15;
                break;
            case PlantTrees.ACTION_ID:
                multiplier = 1.00;
                break;
            default:
                multiplier = 0.85;
                break;
        }
        if (getEnvironmentalHealth() < 45) {
            if (RecycleWaste.ACTION_ID.equals(action.getActionId())) {
                multiplier += 0.15;
            } else if (CleanRiver.ACTION_ID.equals(action.getActionId())) {
                multiplier += 0.10;
            } else {
                multiplier += 0.05;
            }
        }
        if (getEnvironmentalHealth() < 30) {
            multiplier += 0.05;
        }
        return multiplier;
    }

    @Override
    public int calculateMissionReward(Mission mission, MissionProgress progress) {
        int reward = mission.getBaseReward();
        reward += progress.getActionUseCount(RecycleWaste.ACTION_ID) * 10;
        reward += Math.max(0, progress.getScore() - mission.getTargetScore()) / 2;
        reward += progress.getEnergyRemaining() * 4;
        reward += Math.max(0, progress.getHealthGained()) * 2;
        return reward;
    }

    @Override
    public String getScoringRuleDescription() {
        return "Recycling is 40% more valuable, rising to 55% while the beach is "
                + "below 45% health. Shoreline cleanup gets a smaller bonus. "
                + "Completion rewards every recycling action and extra score above the target.";
    }
}
