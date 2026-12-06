package exceptions;

/**
 * Thrown when a mission does not have enough energy left to perform an action.
 */
public class InsufficientEnergyException extends ActionException {

    private static final long serialVersionUID = 1L;

    private final int requiredEnergy;
    private final int availableEnergy;

    public InsufficientEnergyException(String actionName, int requiredEnergy, int availableEnergy) {
        super("Not enough energy for '" + actionName + "'. Required: "
                + requiredEnergy + ", available: " + availableEnergy + ".");
        this.requiredEnergy = requiredEnergy;
        this.availableEnergy = availableEnergy;
    }

    public int getRequiredEnergy() {
        return requiredEnergy;
    }

    public int getAvailableEnergy() {
        return availableEnergy;
    }
}
