package exceptions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Thrown when {@code completeMission()} is called before the mission's score
 * target or required actions have been met.
 */
public class MissionNotCompleteException extends EcoQuestException {

    private static final long serialVersionUID = 1L;

    private final String missionId;
    private final int currentScore;
    private final int targetScore;
    private final ArrayList<String> missingActions;

    public MissionNotCompleteException(String missionId, int currentScore,
                                       int targetScore, List<String> missingActions) {
        super(buildMessage(missionId, currentScore, targetScore, missingActions));
        this.missionId = missionId;
        this.currentScore = currentScore;
        this.targetScore = targetScore;
        this.missingActions = new ArrayList<>(missingActions);
    }

    private static String buildMessage(String missionId, int currentScore,
                                       int targetScore, List<String> missingActions) {
        StringBuilder message = new StringBuilder();
        message.append("Mission '").append(missionId).append("' is not complete. ")
                .append("Score: ").append(currentScore).append('/').append(targetScore).append('.');
        if (!missingActions.isEmpty()) {
            message.append(" Required actions still missing: ").append(missingActions).append('.');
        }
        return message.toString();
    }

    public String getMissionId() {
        return missionId;
    }

    public int getCurrentScore() {
        return currentScore;
    }

    public int getTargetScore() {
        return targetScore;
    }

    public List<String> getMissingActions() {
        return Collections.unmodifiableList(missingActions);
    }
}
