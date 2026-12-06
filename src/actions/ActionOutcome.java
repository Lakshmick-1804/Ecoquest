package actions;

/**
 * The result of performing one environmental action.
 *
 * <p>This object is immutable. If the game has to adjust the health impact
 * because a level is already at 100% health, it creates a new outcome with
 * {@link #withHealthImpact(int)}.</p>
 */
public final class ActionOutcome {

    private final String actionId;
    private final String actionName;
    private final int ecoPoints;
    private final int healthImpact;
    private final int energyCost;
    private final int comboStreak;
    private final boolean preferred;
    private final String message;

    public ActionOutcome(String actionId,
                         String actionName,
                         int ecoPoints,
                         int healthImpact,
                         int energyCost,
                         int comboStreak,
                         boolean preferred,
                         String message) {
        if (actionId == null || actionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Action id cannot be blank.");
        }
        if (actionName == null || actionName.trim().isEmpty()) {
            throw new IllegalArgumentException("Action name cannot be blank.");
        }
        if (ecoPoints < 0) {
            throw new IllegalArgumentException("Eco-points cannot be negative.");
        }
        if (energyCost < 0) {
            throw new IllegalArgumentException("Energy cost cannot be negative.");
        }
        if (comboStreak < 0) {
            throw new IllegalArgumentException("Combo streak cannot be negative.");
        }

        this.actionId = actionId;
        this.actionName = actionName;
        this.ecoPoints = ecoPoints;
        this.healthImpact = healthImpact;
        this.energyCost = energyCost;
        this.comboStreak = Math.min(comboStreak, 4);
        this.preferred = preferred;
        this.message = message == null ? "" : message;
    }

    public String getActionId() {
        return actionId;
    }

    public String getActionName() {
        return actionName;
    }

    public int getEcoPoints() {
        return ecoPoints;
    }

    public int getHealthImpact() {
        return healthImpact;
    }

    public int getEnergyCost() {
        return energyCost;
    }

    public int getComboStreak() {
        return comboStreak;
    }

    public boolean isPreferred() {
        return preferred;
    }

    public String getMessage() {
        return message;
    }

    /**
     * Returns a copy of this outcome with the actual (clamped) health impact.
     */
    public ActionOutcome withHealthImpact(int newHealthImpact) {
        return new ActionOutcome(actionId, actionName, ecoPoints, newHealthImpact,
                energyCost, comboStreak, preferred, message);
    }

    public String getSummary() {
        return message + " (+" + ecoPoints + " eco-points, "
                + (healthImpact >= 0 ? "+" : "") + healthImpact + " health, "
                + energyCost + " energy)";
    }

    @Override
    public String toString() {
        return getSummary();
    }
}
