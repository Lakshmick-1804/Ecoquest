package actions;

import exceptions.ActionException;
import levels.EnvironmentLevel;

/**
 * Common behaviour of every environmental action in EcoQuest.
 *
 * <p>The UI works with this interface rather than with concrete action
 * classes. {@code MissionManager} also stores actions as {@code EcoAction}
 * references, so the correct subclass implementation is selected at runtime
 * (runtime polymorphism).</p>
 */
public interface EcoAction {

    /**
     * Stable id used by the UI, missions, and save data.
     */
    String getActionId();

    /**
     * Player-facing name.
     */
    String getName();

    /**
     * Short description shown in the action panel.
     */
    String getDescription();

    /**
     * Points before level, mission, and combo multipliers.
     */
    int getBasePoints();

    /**
     * Energy consumed from the mission budget.
     */
    int getEnergyCost();

    /**
     * Health restored before level effectiveness is applied.
     */
    int getBaseHealthImpact();

    /**
     * Whether this action makes sense in the given level.
     */
    boolean isApplicableTo(EnvironmentLevel level);

    /**
     * Calculates and returns the result of the action.
     *
     * @throws ActionException if the action cannot be performed
     */
    ActionOutcome execute(ActionContext context) throws ActionException;
}
