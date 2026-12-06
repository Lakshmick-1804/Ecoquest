package exceptions;

/**
 * Parent of all failures that can happen while an {@code EcoAction} is being
 * performed.
 */
public class ActionException extends EcoQuestException {

    private static final long serialVersionUID = 1L;

    public ActionException(String message) {
        super(message);
    }

    public ActionException(String message, Throwable cause) {
        super(message, cause);
    }
}
