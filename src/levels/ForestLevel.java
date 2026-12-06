package levels;

import actions.EcoAction;
import actions.PlantTrees;
import actions.RecycleWaste;
import actions.SaveWater;
import missions.Difficulty;
import missions.Mission;
import missions.MissionProgress;

import java.util.Arrays;

/**
 * Level 2 - Forest Guardian.
 *
 * <p>Theme: illegal logging, mudslides, and habitat loss. Tree planting is the
 * signature action, supported by recycling the logging camps and protecting
 * the watershed.</p>
 */
public class ForestLevel extends EnvironmentLevel {

    @SuppressWarnings("this-escape")
    public ForestLevel() {
        super(2,
                "forest",
                "Forest Guardian",
                "Ancient woodland and watershed",
                "The ancient woodland is being cut faster than it can regrow. "
                        + "Without roots to hold the soil, the hillsides are turning into mudslides.",
                "Rebuild the forest canopy, clear the logging camps, and keep the "
                        + "watershed alive for the species that call it home.",
                58,
                800);

        EcoAction plant = new PlantTrees();
        EcoAction recycle = new RecycleWaste();
        EcoAction save = new SaveWater();

        addAvailableAction(plant);
        addAvailableAction(recycle);
        addAvailableAction(save);

        addMission(new Mission(
                "FOREST-1",
                "Roots of Recovery",
                "A hillside cleared by illegal logging is sliding into the river after every storm.",
                "Replant the slope and protect the new saplings with careful water use.",
                Difficulty.EASY,
                190,
                9,
                100,
                Arrays.asList(PlantTrees.ACTION_ID, SaveWater.ACTION_ID),
                Arrays.asList(PlantTrees.ACTION_ID),
                Arrays.asList(plant, recycle, save)));

        addMission(new Mission(
                "FOREST-2",
                "The Logging Alert",
                "Chainsaws are working inside the protected grove, and the camp is dumping waste.",
                "Restore the canopy and clear the logging camp's waste before the grove is lost.",
                Difficulty.MEDIUM,
                210,
                11,
                150,
                Arrays.asList(PlantTrees.ACTION_ID, RecycleWaste.ACTION_ID),
                Arrays.asList(PlantTrees.ACTION_ID, RecycleWaste.ACTION_ID),
                Arrays.asList(plant, recycle, save)));

        addMission(new Mission(
                "FOREST-3",
                "Canopy Guardian",
                "The last old-growth corridor is under threat, and the watershed is drying up.",
                "Rebuild the canopy, recycle the camp's waste, and keep the watershed alive.",
                Difficulty.HARD,
                250,
                13,
                210,
                Arrays.asList(PlantTrees.ACTION_ID, RecycleWaste.ACTION_ID, SaveWater.ACTION_ID),
                Arrays.asList(PlantTrees.ACTION_ID, RecycleWaste.ACTION_ID, SaveWater.ACTION_ID),
                Arrays.asList(plant, recycle, save)));
    }

    @Override
    public double getScoringMultiplier(EcoAction action) {
        double multiplier = 1.00;
        switch (action.getActionId()) {
            case PlantTrees.ACTION_ID:
                multiplier = 1.30;
                break;
            case RecycleWaste.ACTION_ID:
                multiplier = 1.10;
                break;
            case SaveWater.ACTION_ID:
                multiplier = 1.00;
                break;
            default:
                multiplier = 0.90;
                break;
        }
        if (getEnvironmentalHealth() < 60 && PlantTrees.ACTION_ID.equals(action.getActionId())) {
            multiplier += 0.15;
        }
        if (getEnvironmentalHealth() < 40) {
            multiplier += 0.10;
        }
        return multiplier;
    }

    @Override
    public int calculateMissionReward(Mission mission, MissionProgress progress) {
        int reward = mission.getBaseReward();
        reward += progress.getActionUseCount(PlantTrees.ACTION_ID) * 10;
        reward += Math.max(0, progress.getHealthGained()) * 3;
        reward += progress.getEnergyRemaining() * 4;
        reward += Math.max(0, progress.getScore() - mission.getTargetScore()) / 2;
        return reward;
    }

    @Override
    public String getScoringRuleDescription() {
        return "Tree planting is 30% more valuable, rising to 45% while the forest "
                + "is below 60% health. Recycling gets a 10% bonus. Completion "
                + "rewards every tree planted, the health restored, and leftover energy.";
    }
}
