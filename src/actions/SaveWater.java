package actions;

import levels.EnvironmentLevel;

/**
 * Repairs leaks, improves irrigation, and reduces unnecessary water use.
 */
public class SaveWater extends AbstractEcoAction {

    public static final String ACTION_ID = "save_water";

    public SaveWater() {
        super(ACTION_ID,
                "Save Water",
                "Repair leaks, improve irrigation, and cut wasteful water use.",
                24,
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
            case "water":
                return 1.75;
            case "river":
                return 1.20;
            case "forest":
                return 0.85;
            case "beach":
                return 0.60;
            default:
                return 0.50;
        }
    }

    @Override
    protected int calculatePoints(ActionContext context) {
        int points = super.calculatePoints(context);
        // Large water-security missions reward serious conservation work.
        if (context.getMissionTargetScore() >= 250) {
            points = (int) Math.round(points * 1.10);
        }
        return points;
    }

    @Override
    protected int calculateHealthImpact(ActionContext context) {
        int health = super.calculateHealthImpact(context);
        if (context.getLevel().getEnvironmentalHealth() < 50) {
            health += 1;
        }
        return health;
    }

    @Override
    protected String buildMessage(ActionContext context, int points, int health) {
        return "Save Water protected the watershed in "
                + context.getLevel().getLevelName() + " and earned " + points + " eco-points.";
    }
}
