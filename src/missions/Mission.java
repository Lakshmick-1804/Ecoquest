package missions;

import actions.EcoAction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Immutable definition of a mission.
 *
 * <p>A mission is data, not mutable progress. The current score, energy, and
 * action history are stored separately in {@link MissionProgress}. This means
 * the same mission definition can safely be reused by multiple game sessions.</p>
 */
public final class Mission {

    private final String missionId;
    private final String title;
    private final String description;
    private final String challenge;
    private final Difficulty difficulty;
    private final int targetScore;
    private final int energyBudget;
    private final int baseReward;
    private final Set<String> preferredActionIds;
    private final Set<String> requiredActionIds;
    private final List<EcoAction> availableActions;
    private final Map<String, EcoAction> actionsById;

    public Mission(String missionId,
                   String title,
                   String description,
                   String challenge,
                   Difficulty difficulty,
                   int targetScore,
                   int energyBudget,
                   int baseReward,
                   List<String> preferredActionIds,
                   List<String> requiredActionIds,
                   List<EcoAction> availableActions) {
        if (missionId == null || missionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mission id cannot be blank.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Mission title cannot be blank.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Mission description cannot be blank.");
        }
        if (challenge == null || challenge.trim().isEmpty()) {
            throw new IllegalArgumentException("Mission challenge cannot be blank.");
        }
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty cannot be null.");
        }
        if (targetScore <= 0) {
            throw new IllegalArgumentException("Target score must be positive.");
        }
        if (energyBudget <= 0) {
            throw new IllegalArgumentException("Energy budget must be positive.");
        }
        if (baseReward < 0) {
            throw new IllegalArgumentException("Base reward cannot be negative.");
        }
        if (availableActions == null || availableActions.isEmpty()) {
            throw new IllegalArgumentException("A mission must offer at least one action.");
        }

        this.missionId = missionId;
        this.title = title;
        this.description = description;
        this.challenge = challenge;
        this.difficulty = difficulty;
        this.targetScore = targetScore;
        this.energyBudget = energyBudget;
        this.baseReward = baseReward;
        this.availableActions = Collections.unmodifiableList(new ArrayList<>(availableActions));
        this.actionsById = new LinkedHashMap<>();

        for (EcoAction action : availableActions) {
            if (action == null) {
                throw new IllegalArgumentException("Available actions cannot contain null.");
            }
            if (actionsById.containsKey(action.getActionId())) {
                throw new IllegalArgumentException("Duplicate action in mission: "
                        + action.getActionId());
            }
            actionsById.put(action.getActionId(), action);
        }

        this.preferredActionIds = copyIds(preferredActionIds);
        this.requiredActionIds = copyIds(requiredActionIds);

        for (String id : this.preferredActionIds) {
            if (!actionsById.containsKey(id)) {
                throw new IllegalArgumentException("Preferred action '" + id
                        + "' is not available in mission " + missionId + ".");
            }
        }
        for (String id : this.requiredActionIds) {
            if (!actionsById.containsKey(id)) {
                throw new IllegalArgumentException("Required action '" + id
                        + "' is not available in mission " + missionId + ".");
            }
        }
    }

    private static Set<String> copyIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.unmodifiableSet(new LinkedHashSet<String>());
        }
        Set<String> result = new LinkedHashSet<>();
        for (String id : ids) {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("Action ids cannot be blank.");
            }
            result.add(id);
        }
        return Collections.unmodifiableSet(result);
    }

    public String getMissionId() {
        return missionId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getChallenge() {
        return challenge;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getTargetScore() {
        return targetScore;
    }

    public int getEnergyBudget() {
        return energyBudget;
    }

    public int getBaseReward() {
        return baseReward;
    }

    public Set<String> getPreferredActionIds() {
        return preferredActionIds;
    }

    public Set<String> getRequiredActionIds() {
        return requiredActionIds;
    }

    public List<EcoAction> getAvailableActions() {
        return availableActions;
    }

    public EcoAction findAction(String actionId) {
        if (actionId == null) {
            return null;
        }
        return actionsById.get(actionId);
    }

    public boolean hasAction(String actionId) {
        return findAction(actionId) != null;
    }

    public boolean isPreferredAction(String actionId) {
        return preferredActionIds.contains(actionId);
    }

    public boolean isRequiredAction(String actionId) {
        return requiredActionIds.contains(actionId);
    }

    /**
     * A mission is complete when the score target is reached and every required
     * action has been used at least once.
     */
    public boolean isObjectiveMet(int score, Set<String> usedActionIds) {
        if (score < targetScore) {
            return false;
        }
        if (usedActionIds == null) {
            return requiredActionIds.isEmpty();
        }
        return usedActionIds.containsAll(requiredActionIds);
    }

    public List<String> getMissingRequiredActions(Set<String> usedActionIds) {
        List<String> missing = new ArrayList<>();
        for (String requiredId : requiredActionIds) {
            if (usedActionIds == null || !usedActionIds.contains(requiredId)) {
                missing.add(requiredId);
            }
        }
        return Collections.unmodifiableList(missing);
    }

    public String getObjectiveDescription() {
        StringBuilder text = new StringBuilder();
        text.append("Reach ").append(targetScore).append(" eco-points");
        if (!requiredActionIds.isEmpty()) {
            text.append(" and use: ");
            boolean first = true;
            for (String id : requiredActionIds) {
                if (!first) {
                    text.append(", ");
                }
                EcoAction action = actionsById.get(id);
                text.append(action == null ? id : action.getName());
                first = false;
            }
        }
        return text.toString();
    }

    @Override
    public String toString() {
        return title + " [" + missionId + ", " + difficulty.getLabel()
                + ", target " + targetScore + ", energy " + energyBudget + "]";
    }
}
