package exceptions;

/**
 * Thrown when the UI asks for an action that is not part of the active
 * mission.
 */
public class InvalidActionException extends ActionException {

    private static final long serialVersionUID = 1L;

    private final String actionId;
    private final String missionId;

    public InvalidActionException(String actionId, String missionId) {
        super("Action '" + actionId + "' is not available in mission '" + missionId + "'.");
        this.actionId = actionId;
        this.missionId = missionId;
    }

    public String getActionId() {
        return actionId;
    }

    public String getMissionId() {
        return missionId;
    }
}
