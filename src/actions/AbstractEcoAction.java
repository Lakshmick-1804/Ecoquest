package actions;

import exceptions.ActionException;
import exceptions.ActionNotApplicableException;
import levels.EnvironmentLevel;

/**
 * Shared implementation for all concrete eco-actions.
 *
 * <p>This is the abstraction layer for actions. Concrete actions only provide
 * their identity, base values, level effectiveness, and optional scoring
 * tweaks. The common validation and scoring pipeline lives here (template
 * method pattern).</p>
 */
public abstract class AbstractEcoAction implements EcoAction {

    private final String actionId;
    private final String name;
    private final String description;
    private final int basePoints;
    private final int energyCost;
    private final int baseHealthImpact;

    protected AbstractEcoAction(String actionId,
                                String name,
                                String description,
                                int basePoints,
                                int energyCost,
                                int baseHealthImpact) {
        if (actionId == null || actionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Action id cannot be blank.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Action name cannot be blank.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Action description cannot be blank.");
        }
        if (basePoints <= 0) {
            throw new IllegalArgumentException("Base points must be positive.");
        }
        if (energyCost < 0) {
            throw new IllegalArgumentException("Energy cost cannot be negative.");
        }
        if (baseHealthImpact < 0) {
            throw new IllegalArgumentException("Health impact cannot be negative.");
        }

        this.actionId = actionId;
        this.name = name;
        this.description = description;
        this.basePoints = basePoints;
        this.energyCost = energyCost;
        this.baseHealthImpact = baseHealthImpact;
    }

    @Override
    public final String getActionId() {
        return actionId;
    }

    @Override
    public final String getName() {
        return name;
    }

    @Override
    public final String getDescription() {
        return description;
    }

    @Override
    public final int getBasePoints() {
        return basePoints;
    }

    @Override
    public final int getEnergyCost() {
        return energyCost;
    }

    @Override
    public final int getBaseHealthImpact() {
        return baseHealthImpact;
    }

    /**
     * Template method: validates applicability, calculates points and health,
     * then packages the result. Subclasses customise the calculation through
     * the protected hooks below.
     */
    @Override
    public ActionOutcome execute(ActionContext context) throws ActionException {
        if (context == null) {
            throw new IllegalArgumentException("Action context cannot be null.");
        }
        if (!isApplicableTo(context.getLevel())) {
            throw new ActionNotApplicableException(actionId, name,
                    context.getLevel().getLevelName());
        }

        int points = calculatePoints(context);
        int health = calculateHealthImpact(context);
        String message = buildMessage(context, points, health);

        return new ActionOutcome(actionId, name, points, health, energyCost,
                context.getComboStreak(), context.isPreferredAction(), message);
    }

    /**
     * Default scoring formula.
     *
     * <pre>
     * base
     *   x level effectiveness
     *   x level-specific scoring rule
     *   x mission difficulty
     *   x urgency (damaged levels are more urgent)
     *   x repetition penalty
     *   x combo bonus
     *   x preferred-action bonus
     * </pre>
     */
    protected int calculatePoints(ActionContext context) {
        double multiplier = getLevelEffectiveness(context.getLevel())
                * context.getLevelScoringMultiplier()
                * context.getDifficultyMultiplier()
                * context.getUrgencyMultiplier()
                * context.getRepetitionMultiplier()
                * context.getComboMultiplier()
                * context.getPreferredMultiplier();

        return Math.max(1, (int) Math.round(getBasePoints() * multiplier));
    }

    /**
     * Default health formula. Health impact is scaled by how effective the
     * action is in the current level.
     */
    protected int calculateHealthImpact(ActionContext context) {
        double multiplier = getLevelEffectiveness(context.getLevel());
        return Math.max(0, (int) Math.round(getBaseHealthImpact() * multiplier));
    }

    /**
     * How effective this action is in a particular level. For example,
     * planting trees is very effective in the forest and useless in a lake.
     */
    protected abstract double getLevelEffectiveness(EnvironmentLevel level);

    protected String buildMessage(ActionContext context, int points, int health) {
        return name + " earned " + points + " eco-points and restored "
                + health + " health in " + context.getLevel().getLevelName() + ".";
    }
}
