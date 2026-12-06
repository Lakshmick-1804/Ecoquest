package actions;

import levels.EnvironmentLevel;

/**
 * Replants native trees and restores green corridors.
 */
public class PlantTrees extends AbstractEcoAction {

    public static final String ACTION_ID = "plant_trees";

    public PlantTrees() {
        super(ACTION_ID,
                "Plant Trees",
                "Replant native trees and restore the green corridors that hold soil and water.",
                30,
                3,
                7);
    }

    @Override
    public boolean isApplicableTo(EnvironmentLevel level) {
        if (level == null) {
            return false;
        }
        String key = level.getLevelKey();
        return "river".equals(key) || "forest".equals(key) || "beach".equals(key);
    }

    @Override
    protected double getLevelEffectiveness(EnvironmentLevel level) {
        switch (level.getLevelKey()) {
            case "forest":
                return 1.60;
            case "river":
                return 0.70;
            case "beach":
                return 0.85;
            default:
                return 0.00;
        }
    }

    @Override
    protected int calculatePoints(ActionContext context) {
        int points = super.calculatePoints(context);
        // Restoring a badly damaged landscape has extra value.
        if (context.getLevel().getEnvironmentalHealth() < 50) {
            points = (int) Math.round(points * 1.10);
        }
        return points;
    }

    @Override
    protected int calculateHealthImpact(ActionContext context) {
        int health = super.calculateHealthImpact(context);
        // A varied restoration plan creates a stronger habitat.
        if (context.getComboStreak() >= 2) {
            health += 2;
        }
        return health;
    }

    @Override
    protected String buildMessage(ActionContext context, int points, int health) {
        return "Plant Trees restored the habitat in "
                + context.getLevel().getLevelName() + " and earned " + points + " eco-points.";
    }
}
