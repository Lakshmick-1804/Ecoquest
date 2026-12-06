package exceptions;

/**
 * Base class for every checked exception thrown by the EcoQuest game logic.
 *
 * <p>Using a common parent lets the Swing UI catch all game-logic failures in
 * one place while still allowing specific failures to be handled individually.</p>
 */
public class EcoQuestException extends Exception {

    private static final long serialVersionUID = 1L;

    public EcoQuestException(String message) {
        super(message);
    }

    public EcoQuestException(String message, Throwable cause) {
        super(message, cause);
    }
}
