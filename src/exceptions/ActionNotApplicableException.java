package exceptions;

/**
 * Thrown when an action is used in a level where it cannot help the
 * environment (for example, planting trees in the middle of a reservoir).
 */
public class ActionNotApplicableException extends ActionException {

    private static final long serialVersionUID = 1L;

    private final String actionId;
    private final String levelName;

    public ActionNotApplicableException(String actionId, String actionName, String levelName) {
        super("The action '" + actionName + "' cannot be used in " + levelName + ".");
        this.actionId = actionId;
        this.levelName = levelName;
    }

    public String getActionId() {
        return actionId;
    }

    public String getLevelName() {
        return levelName;
    }
}
