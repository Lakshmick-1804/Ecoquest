package actions;

import levels.EnvironmentLevel;

/**
 * Sorts, recycles, and removes waste before it reaches the environment.
 */
public class RecycleWaste extends AbstractEcoAction {

    public static final String ACTION_ID = "recycle_waste";

    public RecycleWaste() {
        super(ACTION_ID,
                "Recycle Waste",
                "Sort recyclable material and stop waste from leaking into the environment.",
                22,
                2,
                3);
    }

    @Override
    public boolean isApplicableTo(EnvironmentLevel level) {
        return level != null;
    }

    @Override
    protected double getLevelEffectiveness(EnvironmentLevel level) {
        switch (level.getLevelKey()) {
            case "beach":
                return 1.70;
            case "forest":
                return 1.00;
            case "water":
                return 0.90;
            case "river":
                return 0.75;
            default:
                return 0.60;
        }
    }

    @Override
    protected int calculatePoints(ActionContext context) {
        int points = super.calculatePoints(context);
        // Sorting waste straight after a river cleanup is much more effective.
        if (CleanRiver.ACTION_ID.equals(context.getPreviousActionId())) {
            points = (int) Math.round(points * 1.15);
        }
        return points;
    }

    @Override
    protected int calculateHealthImpact(ActionContext context) {
        int health = super.calculateHealthImpact(context);
        if (context.getLevel().getEnvironmentalHealth() < 45) {
            health += 1;
        }
        return health;
    }

    @Override
    protected String buildMessage(ActionContext context, int points, int health) {
        return "Recycle Waste kept material out of "
                + context.getLevel().getLevelName() + " and earned " + points + " eco-points.";
    }
}
