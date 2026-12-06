package exceptions;

/**
 * Thrown when a player does not have enough eco-points for an operation.
 *
 * <p>This is a player-profile exception, so it extends the common
 * {@link EcoQuestException} directly. It is not a mission-action exception.</p>
 */
public class InsufficientEcoPointsException extends EcoQuestException {

    private static final long serialVersionUID = 1L;

    private final int requiredPoints;
    private final int availablePoints;

    /**
     * Creates an exception for a general eco-point spend.
     *
     * @param requiredPoints  eco-points needed for the operation
     * @param availablePoints eco-points the player currently has
     */
    public InsufficientEcoPointsException(int requiredPoints, int availablePoints) {
        this(null, requiredPoints, availablePoints);
    }

    /**
     * Creates an exception with a short reason, such as "unlock level 3".
     *
     * @param reason          what the player was trying to do
     * @param requiredPoints  eco-points needed for the operation
     * @param availablePoints eco-points the player currently has
     */
    public InsufficientEcoPointsException(String reason,
                                          int requiredPoints,
                                          int availablePoints) {
        super(buildMessage(reason, requiredPoints, availablePoints));
        this.requiredPoints = requiredPoints;
        this.availablePoints = availablePoints;
    }

    private static String buildMessage(String reason,
                                       int requiredPoints,
                                       int availablePoints) {
        String prefix = "Not enough eco-points.";
        if (reason != null && !reason.trim().isEmpty()) {
            prefix = "Not enough eco-points for '" + reason.trim() + "'.";
        }
        return prefix + " Required: " + requiredPoints
                + ", available: " + availablePoints + ".";
    }

    public int getRequiredPoints() {
        return requiredPoints;
    }

    public int getAvailablePoints() {
        return availablePoints;
    }
}
