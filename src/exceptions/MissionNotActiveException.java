package exceptions;

/**
 * Thrown when an operation requires an active mission but none is running.
 */
public class MissionNotActiveException extends EcoQuestException {

    private static final long serialVersionUID = 1L;

    public MissionNotActiveException(String message) {
        super(message);
    }
}
