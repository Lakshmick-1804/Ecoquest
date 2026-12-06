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
 * Level 1 - River Rescue.
 *
 * <p>Theme: stopping sewage, farm runoff, and illegal dumping in the Silver
 * Current. Cleanup and water conservation are especially valuable here.</p>
 */
public class RiverLevel extends EnvironmentLevel {

    @SuppressWarnings("this-escape")
    public RiverLevel() {
        super(1,
                "river",
                "River Rescue",
                "Flowing water and riverbanks",
                "The Silver Current is the lifeblood of the valley, but sewage pipes, "
                        + "fertiliser runoff, and illegal dumping are suffocating it.",
                "Restore the river's oxygen levels and protect the communities and "
                        + "wildlife that depend on clean water.",
                42,
                0);

        EcoAction clean = new CleanRiver();
        EcoAction save = new SaveWater();
        EcoAction recycle = new RecycleWaste();

        addAvailableAction(clean);
        addAvailableAction(save);
        addAvailableAction(recycle);

        addMission(new Mission(
                "RIVER-1",
                "Sewage Shutdown",
                "A cracked sewer pipe is leaking raw waste into the Silver Current near the old bridge.",
                "Neutralise the discharge and restore oxygen levels before the fish kill spreads.",
                Difficulty.EASY,
                180,
                8,
                90,
                Arrays.asList(CleanRiver.ACTION_ID, SaveWater.ACTION_ID),
                Arrays.asList(CleanRiver.ACTION_ID),
                Arrays.asList(clean, save, recycle)));

        addMission(new Mission(
                "RIVER-2",
                "Current of Change",
                "Fertiliser runoff has triggered a massive algae bloom downstream.",
                "Break the algae cycle by cleaning the water and cutting wasteful irrigation.",
                Difficulty.MEDIUM,
                220,
                10,
                130,
                Arrays.asList(CleanRiver.ACTION_ID, SaveWater.ACTION_ID, RecycleWaste.ACTION_ID),
                Arrays.asList(CleanRiver.ACTION_ID, SaveWater.ACTION_ID),
                Arrays.asList(clean, save, recycle)));

        addMission(new Mission(
                "RIVER-3",
                "Guardian of the River",
                "Illegal dumping has returned under cover of night, and the riverbank is collapsing.",
                "Run a full restoration patrol: clean the water, recycle the waste, and conserve water.",
                Difficulty.HARD,
                240,
                12,
                180,
                Arrays.asList(CleanRiver.ACTION_ID, SaveWater.ACTION_ID, RecycleWaste.ACTION_ID),
                Arrays.asList(CleanRiver.ACTION_ID, SaveWater.ACTION_ID, RecycleWaste.ACTION_ID),
                Arrays.asList(clean, save, recycle)));
    }

    @Override
    public double getScoringMultiplier(EcoAction action) {
        double multiplier = 1.00;
        switch (action.getActionId()) {
            case CleanRiver.ACTION_ID:
                multiplier = 1.25;
                break;
            case SaveWater.ACTION_ID:
                multiplier = 1.10;
                break;
            case RecycleWaste.ACTION_ID:
                multiplier = 1.00;
                break;
            default:
                multiplier = 0.90;
                break;
        }
        if (getEnvironmentalHealth() < 50) {
            if (CleanRiver.ACTION_ID.equals(action.getActionId())
                    || RecycleWaste.ACTION_ID.equals(action.getActionId())) {
                multiplier += 0.10;
            }
        }
        return multiplier;
    }

    @Override
    public int calculateMissionReward(Mission mission, MissionProgress progress) {
        int reward = mission.getBaseReward();
        reward += progress.getEnergyRemaining() * 6;
        reward += progress.getActionUseCount(CleanRiver.ACTION_ID) * 8;
        reward += Math.max(0, progress.getHealthGained()) * 2;
        reward += Math.max(0, progress.getScore() - mission.getTargetScore()) / 2;
        return reward;
    }

    @Override
    public String getScoringRuleDescription() {
        return "River cleanup is 25% more valuable, and water saving gets a 10% "
                + "bonus. While the river is below 50% health, cleanup and recycling "
                + "earn an extra 10%. Completion rewards remaining energy and every "
                + "Clean the River action.";
    }
}
