package levels;

import actions.CleanRiver;
import actions.EcoAction;
import actions.RecycleWaste;
import actions.SaveWater;
import missions.Difficulty;
import missions.Mission;
import missions.MissionProgress;

import java.util.Arrays;

/**
 * Level 4 - Water Warriors.
 *
 * <p>Theme: drought, leaking infrastructure, and a contaminated reservoir.
 * Water conservation is the signature action, supported by cleanup and
 * recycling.</p>
 */
public class WaterLevel extends EnvironmentLevel {

    @SuppressWarnings("this-escape")
    public WaterLevel() {
        super(4,
                "water",
                "Water Warriors",
                "Reservoir and watershed",
                "The region is facing its worst drought in a century. Broken pipes "
                        + "are draining the reservoir while upstream pollution threatens the drinking water.",
                "Secure the watershed for the next generation by conserving every drop, "
                        + "cleaning the reservoir, and stopping waste at the source.",
                64,
                3000);

        EcoAction save = new SaveWater();
        EcoAction clean = new CleanRiver();
        EcoAction recycle = new RecycleWaste();

        addAvailableAction(save);
        addAvailableAction(clean);
        addAvailableAction(recycle);

        addMission(new Mission(
                "WATER-1",
                "Leak Hunt",
                "Broken pipes are draining the town reservoir faster than the winter rains can refill it.",
                "Find and fix the leaks before the reserve drops below the emergency line.",
                Difficulty.EASY,
                200,
                8,
                120,
                Arrays.asList(SaveWater.ACTION_ID, CleanRiver.ACTION_ID),
                Arrays.asList(SaveWater.ACTION_ID),
                Arrays.asList(save, clean, recycle)));

        addMission(new Mission(
                "WATER-2",
                "Community Reservoir",
                "Upstream pollution is contaminating the drinking water supply.",
                "Protect the reservoir with conservation, cleanup, and recycling.",
                Difficulty.MEDIUM,
                280,
                10,
                175,
                Arrays.asList(SaveWater.ACTION_ID, CleanRiver.ACTION_ID, RecycleWaste.ACTION_ID),
                Arrays.asList(SaveWater.ACTION_ID, CleanRiver.ACTION_ID),
                Arrays.asList(save, clean, recycle)));

        addMission(new Mission(
                "WATER-3",
                "Water Warrior Legacy",
                "The drought has reached crisis point, and every sector is competing for water.",
                "Unite every water-saving tactic to secure the watershed for the next generation.",
                Difficulty.HARD,
                320,
                12,
                260,
                Arrays.asList(SaveWater.ACTION_ID, CleanRiver.ACTION_ID, RecycleWaste.ACTION_ID),
                Arrays.asList(SaveWater.ACTION_ID, CleanRiver.ACTION_ID, RecycleWaste.ACTION_ID),
                Arrays.asList(save, clean, recycle)));
    }

    @Override
    public double getScoringMultiplier(EcoAction action) {
        double multiplier;
        switch (action.getActionId()) {
            case SaveWater.ACTION_ID:
                multiplier = 1.35;
                break;
            case CleanRiver.ACTION_ID:
                multiplier = 1.15;
                break;
            case RecycleWaste.ACTION_ID:
                multiplier = 1.05;
                break;
            default:
                multiplier = 0.85;
                break;
        }
        if (getEnvironmentalHealth() < 70 && SaveWater.ACTION_ID.equals(action.getActionId())) {
            multiplier += 0.10;
        }
        if (getEnvironmentalHealth() < 50) {
            multiplier += 0.05;
        }
        return multiplier;
    }

    @Override
    public int calculateMissionReward(Mission mission, MissionProgress progress) {
        int reward = mission.getBaseReward();
        reward += progress.getActionUseCount(SaveWater.ACTION_ID) * 10;
        reward += progress.getEnergyRemaining() * 5;
        reward += Math.max(0, progress.getHealthGained()) * 2;
        reward += Math.max(0, progress.getScore() - mission.getTargetScore()) / 2;
        return reward;
    }

    @Override
    public String getScoringRuleDescription() {
        return "Water saving is 35% more valuable, rising to 45% while the watershed "
                + "is below 70% health. Cleanup gets a 15% bonus. Completion rewards "
                + "every Save Water action, leftover energy, and restored health.";
    }
}
