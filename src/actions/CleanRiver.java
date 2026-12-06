package actions;

import levels.EnvironmentLevel;

/**
 * Removes rubbish, plastic, and chemical pollution from water and shorelines.
 */
public class CleanRiver extends AbstractEcoAction {

    public static final String ACTION_ID = "clean_river";

    public CleanRiver() {
        super(ACTION_ID,
                "Clean the River",
                "Remove plastic, rubbish, and chemical waste from the water and riverbanks.",
                26,
                2,
                5);
    }

    @Override
    public boolean isApplicableTo(EnvironmentLevel level) {
        if (level == null) {
            return false;
        }
        String key = level.getLevelKey();
        return "river".equals(key) || "beach".equals(key) || "water".equals(key);
    }

    @Override
    protected double getLevelEffectiveness(EnvironmentLevel level) {
        switch (level.getLevelKey()) {
            case "river":
                return 1.50;
            case "beach":
                return 1.10;
            case "water":
                return 1.30;
            default:
                return 0.50;
        }
    }

    @Override
    protected int calculatePoints(ActionContext context) {
        int points = super.calculatePoints(context);
        // Early in a mission, stopping the source of pollution is urgent.
        if (context.getMissionProgressRatio() < 0.50) {
            points = (int) Math.round(points * 1.10);
        }
        return points;
    }

    @Override
    protected int calculateHealthImpact(ActionContext context) {
        int health = super.calculateHealthImpact(context);
        if (context.getLevel().getEnvironmentalHealth() < 40) {
            health += 2;
        }
        return health;
    }

    @Override
    protected String buildMessage(ActionContext context, int points, int health) {
        return "Clean the River removed pollution from "
                + context.getLevel().getLevelName() + " and earned " + points + " eco-points.";
    }
}
