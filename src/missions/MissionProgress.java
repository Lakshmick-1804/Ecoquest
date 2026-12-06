package missions;

import actions.ActionOutcome;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Mutable progress for one attempt at one mission.
 *
 * <p>Mission definitions are immutable, so all changing values (score, energy,
 * combo, action usage, status) live here. The manager creates a fresh progress
 * object whenever a mission starts.</p>
 */
public final class MissionProgress {

    private final Mission mission;
    private final int initialLevelHealth;
    private final int energyBudget;
    private final Map<String, Integer> actionUseCounts;
    private final Set<String> usedActionIds;

    private int score;
    private int energyRemaining;
    private int actionsPerformed;
    private int healthGained;
    private int comboStreak;
    private String previousActionId;
    private MissionStatus status;

    public MissionProgress(Mission mission, int initialLevelHealth) {
        if (mission == null) {
            throw new IllegalArgumentException("Mission cannot be null.");
        }
        if (initialLevelHealth < 0 || initialLevelHealth > 100) {
            throw new IllegalArgumentException("Initial health must be between 0 and 100.");
        }
        this.mission = mission;
        this.initialLevelHealth = initialLevelHealth;
        this.energyBudget = mission.getEnergyBudget();
        this.energyRemaining = mission.getEnergyBudget();
        this.actionUseCounts = new LinkedHashMap<>();
        this.usedActionIds = new LinkedHashSet<>();
        this.status = MissionStatus.ACTIVE;
    }

    public Mission getMission() {
        return mission;
    }

    public int getInitialLevelHealth() {
        return initialLevelHealth;
    }

    public int getScore() {
        return score;
    }

    public int getEnergyBudget() {
        return energyBudget;
    }

    public int getEnergyRemaining() {
        return energyRemaining;
    }

    public int getEnergySpent() {
        return energyBudget - energyRemaining;
    }

    public int getActionsPerformed() {
        return actionsPerformed;
    }

    public int getHealthGained() {
        return healthGained;
    }

    public int getComboStreak() {
        return comboStreak;
    }

    public String getPreviousActionId() {
        return previousActionId;
    }

    public Set<String> getUsedActionIds() {
        return Collections.unmodifiableSet(usedActionIds);
    }

    public Map<String, Integer> getActionUseCounts() {
        return Collections.unmodifiableMap(actionUseCounts);
    }

    public int getActionUseCount(String actionId) {
        Integer count = actionUseCounts.get(actionId);
        return count == null ? 0 : count;
    }

    public MissionStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == MissionStatus.ACTIVE;
    }

    public boolean isCompleted() {
        return status == MissionStatus.COMPLETED;
    }

    public boolean isFailed() {
        return status == MissionStatus.FAILED;
    }

    public boolean isObjectiveMet() {
        return mission.isObjectiveMet(score, usedActionIds);
    }

    public java.util.List<String> getMissingRequiredActions() {
        return mission.getMissingRequiredActions(usedActionIds);
    }

    public int getProgressPercent() {
        return Math.min(100, (int) Math.round(100.0 * score / mission.getTargetScore()));
    }

    /**
     * Records a successfully executed action. Called by MissionManager after
     * the action has been validated and the level health has been updated.
     */
    void recordAction(ActionOutcome outcome, int actualHealthImpact) {
        if (outcome == null) {
            throw new IllegalArgumentException("Action outcome cannot be null.");
        }
        if (status != MissionStatus.ACTIVE) {
            throw new IllegalStateException("Cannot record actions for a mission in state " + status + ".");
        }
        if (outcome.getEnergyCost() > energyRemaining) {
            throw new IllegalStateException("Action costs more energy than the mission has left.");
        }

        energyRemaining -= outcome.getEnergyCost();
        score += outcome.getEcoPoints();
        actionsPerformed++;
        healthGained += Math.max(0, actualHealthImpact);

        Integer oldCount = actionUseCounts.get(outcome.getActionId());
        actionUseCounts.put(outcome.getActionId(), oldCount == null ? 1 : oldCount + 1);
        usedActionIds.add(outcome.getActionId());

        if (previousActionId == null) {
            comboStreak = 1;
        } else if (previousActionId.equals(outcome.getActionId())) {
            comboStreak = 0;
        } else {
            comboStreak = Math.min(4, comboStreak + 1);
        }
        previousActionId = outcome.getActionId();

        if (energyRemaining == 0 && !isObjectiveMet()) {
            status = MissionStatus.FAILED;
        }
    }

    void addBonusHealth(int health) {
        if (health > 0) {
            healthGained += health;
        }
    }

    void markCompleted() {
        if (!isObjectiveMet()) {
            throw new IllegalStateException("Cannot complete a mission whose objective is not met.");
        }
        status = MissionStatus.COMPLETED;
    }

    void markFailed() {
        status = MissionStatus.FAILED;
    }

    void markAbandoned() {
        status = MissionStatus.ABANDONED;
    }

    @Override
    public String toString() {
        return mission.getTitle() + ": " + score + '/' + mission.getTargetScore()
                + " points, " + energyRemaining + '/' + energyBudget + " energy, "
                + status.getLabel();
    }
}
