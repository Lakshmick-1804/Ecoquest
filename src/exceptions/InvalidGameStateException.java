package exceptions;

/**
 * Thrown when a method is called in a state where it does not make sense, for
 * example completing a mission while another mission is still active.
 */
public class InvalidGameStateException extends EcoQuestException {

    private static final long serialVersionUID = 1L;

    public InvalidGameStateException(String message) {
        super(message);
    }
}
