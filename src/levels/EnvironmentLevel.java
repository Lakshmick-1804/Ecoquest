package levels;

import actions.EcoAction;
import missions.Mission;
import missions.MissionProgress;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Abstract base class for all four EcoQuest levels.
 *
 * <p>It owns the data every level shares (name, story, health, missions,
 * available actions) and defines two abstract scoring hooks. Each concrete
 * level supplies its own mission set, action effectiveness, and reward
 * formula.</p>
 */
public abstract class EnvironmentLevel {

    private final int levelNumber;
    private final String levelKey;
    private final String levelName;
    private final String theme;
    private final String description;
    private final String challenge;
    private final int initialHealth;
    private final int requiredPointsToUnlock;
    private final List<Mission> missions;
    private final List<EcoAction> availableActions;

    private int environmentalHealth;

    protected EnvironmentLevel(int levelNumber,
                               String levelKey,
                               String levelName,
                               String theme,
                               String description,
                               String challenge,
                               int initialHealth,
                               int requiredPointsToUnlock) {
        if (levelNumber <= 0) {
            throw new IllegalArgumentException("Level number must be positive.");
        }
        if (levelKey == null || levelKey.trim().isEmpty()) {
            throw new IllegalArgumentException("Level key cannot be blank.");
        }
        if (levelName == null || levelName.trim().isEmpty()) {
            throw new IllegalArgumentException("Level name cannot be blank.");
        }
        if (theme == null || theme.trim().isEmpty()) {
            throw new IllegalArgumentException("Level theme cannot be blank.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Level description cannot be blank.");
        }
        if (challenge == null || challenge.trim().isEmpty()) {
            throw new IllegalArgumentException("Level challenge cannot be blank.");
        }
        if (initialHealth < 0 || initialHealth > 100) {
            throw new IllegalArgumentException("Initial health must be between 0 and 100.");
        }
        if (requiredPointsToUnlock < 0) {
            throw new IllegalArgumentException("Unlock requirement cannot be negative.");
        }

        this.levelNumber = levelNumber;
        this.levelKey = levelKey;
        this.levelName = levelName;
        this.theme = theme;
        this.description = description;
        this.challenge = challenge;
        this.initialHealth = initialHealth;
        this.environmentalHealth = initialHealth;
        this.requiredPointsToUnlock = requiredPointsToUnlock;
        this.missions = new ArrayList<>();
        this.availableActions = new ArrayList<>();
    }

    protected final void addAvailableAction(EcoAction action) {
        if (action == null) {
            throw new IllegalArgumentException("Action cannot be null.");
        }
        if (findAction(action.getActionId()) != null) {
            throw new IllegalStateException("Duplicate action in level " + levelNumber
                    + ": " + action.getActionId());
        }
        availableActions.add(action);
    }

    protected final void addMission(Mission mission) {
        if (mission == null) {
            throw new IllegalArgumentException("Mission cannot be null.");
        }
        if (findMission(mission.getMissionId()) != null) {
            throw new IllegalStateException("Duplicate mission in level " + levelNumber
                    + ": " + mission.getMissionId());
        }
        for (EcoAction action : mission.getAvailableActions()) {
            if (findAction(action.getActionId()) == null) {
                throw new IllegalStateException("Mission " + mission.getMissionId()
                        + " uses action '" + action.getActionId()
                        + "' which is not registered on level " + levelNumber + ".");
            }
        }
        missions.add(mission);
    }

    public final int getLevelNumber() {
        return levelNumber;
    }

    public final String getLevelKey() {
        return levelKey;
    }

    public final String getLevelName() {
        return levelName;
    }

    public final String getTheme() {
        return theme;
    }

    public final String getDescription() {
        return description;
    }

    public final String getChallenge() {
        return challenge;
    }

    public final int getInitialHealth() {
        return initialHealth;
    }

    public final int getRequiredPointsToUnlock() {
        return requiredPointsToUnlock;
    }

    public final int getEnvironmentalHealth() {
        return environmentalHealth;
    }

    public final List<Mission> getMissions() {
        return Collections.unmodifiableList(missions);
    }

    public final List<EcoAction> getAvailableActions() {
        return Collections.unmodifiableList(availableActions);
    }

    public final Mission findMission(String missionId) {
        if (missionId == null) {
            return null;
        }
        for (Mission mission : missions) {
            if (mission.getMissionId().equals(missionId)) {
                return mission;
            }
        }
        return null;
    }

    public final EcoAction findAction(String actionId) {
        if (actionId == null) {
            return null;
        }
        for (EcoAction action : availableActions) {
            if (action.getActionId().equals(actionId)) {
                return action;
            }
        }
        return null;
    }

    public final boolean hasAction(String actionId) {
        return findAction(actionId) != null;
    }

    /**
     * Applies a health change, clamped to the 0-100 range.
     *
     * @return the actual change that was applied
     */
    public final int applyHealthImpact(int delta) {
        int oldHealth = environmentalHealth;
        int newHealth = Math.max(0, Math.min(100, oldHealth + delta));
        environmentalHealth = newHealth;
        return newHealth - oldHealth;
    }

    public final boolean isRestored() {
        return environmentalHealth >= 75;
    }

    public final String getHealthStatus() {
        if (environmentalHealth >= 90) {
            return "Thriving";
        }
        if (environmentalHealth >= 75) {
            return "Healthy";
        }
        if (environmentalHealth >= 60) {
            return "Recovering";
        }
        if (environmentalHealth >= 40) {
            return "Fragile";
        }
        return "Critical";
    }

    public final String getHealthGrade() {
        if (environmentalHealth >= 95) {
            return "A+";
        }
        if (environmentalHealth >= 90) {
            return "A";
        }
        if (environmentalHealth >= 80) {
            return "B";
        }
        if (environmentalHealth >= 70) {
            return "C";
        }
        if (environmentalHealth >= 60) {
            return "D";
        }
        return "F";
    }

    public final String getHealthBar() {
        int filled = (int) Math.round(environmentalHealth / 5.0);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 20; i++) {
            bar.append(i < filled ? '#' : '.');
        }
        bar.append("] ").append(environmentalHealth).append('%');
        return bar.toString();
    }

    public final int getTotalTargetScore() {
        int total = 0;
        for (Mission mission : missions) {
            total += mission.getTargetScore();
        }
        return total;
    }

    public final int getTotalEnergyBudget() {
        int total = 0;
        for (Mission mission : missions) {
            total += mission.getEnergyBudget();
        }
        return total;
    }

    public final int getMissionCount() {
        return missions.size();
    }

    public String getLevelBriefing() {
        return "LEVEL " + levelNumber + " - " + levelName + '\n'
                + description + '\n'
                + "Challenge: " + challenge;
    }

    /**
     * Level-specific scoring rule applied on top of the action's base
     * calculation. For example, river cleanup actions are worth more in the
     * River Rescue level.
     */
    public abstract double getScoringMultiplier(EcoAction action);

    /**
     * Level-specific completion reward formula. Each level rewards the style
     * of play that fits its theme.
     */
    public abstract int calculateMissionReward(Mission mission, MissionProgress progress);

    /**
     * Human-readable explanation of the level's scoring rule, useful in the UI.
     */
    public abstract String getScoringRuleDescription();

    @Override
    public String toString() {
        return "Level " + levelNumber + ": " + levelName
                + " [health " + environmentalHealth + "%, "
                + missions.size() + " missions]";
    }
}
