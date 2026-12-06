package exceptions;

/**
 * Thrown when a player tries to start a mission that has already been
 * completed. Completed missions are protected from being farmed for rewards.
 */
public class MissionAlreadyCompletedException extends EcoQuestException {

    private static final long serialVersionUID = 1L;

    private final String missionId;

    public MissionAlreadyCompletedException(String missionId, String missionTitle) {
        super("Mission '" + missionTitle + "' (" + missionId + ") is already complete.");
        this.missionId = missionId;
    }

    public String getMissionId() {
        return missionId;
    }
}
