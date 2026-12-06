package exceptions;

/**
 * Thrown when a caller asks for a mission id that does not exist.
 */
public class MissionNotFoundException extends EcoQuestException {

    private static final long serialVersionUID = 1L;

    private final String missionId;

    public MissionNotFoundException(String missionId) {
        super("No mission exists with id '" + missionId + "'.");
        this.missionId = missionId;
    }

    public String getMissionId() {
        return missionId;
    }
}
