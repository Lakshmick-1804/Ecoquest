package actions;

import levels.EnvironmentLevel;

/**
 * Immutable snapshot of everything an action needs to calculate its result.
 *
 * <p>The context is created by {@code MissionManager}. Keeping the calculation
 * inputs in a small object means the {@link EcoAction} implementations do not
 * need to know about missions, game progression, or the UI.</p>
 */
public final class ActionContext {

    private final EnvironmentLevel level;
    private final String missionId;
    private final int missionTargetScore;
    private final int currentMissionScore;
    private final double difficultyMultiplier;
    private final double levelScoringMultiplier;
    private final int previousUsesOfAction;
    private final int comboStreak;
    private final String previousActionId;
    private final boolean preferredAction;

    public ActionContext(EnvironmentLevel level,
                         String missionId,
                         int missionTargetScore,
                         int currentMissionScore,
                         double difficultyMultiplier,
                         double levelScoringMultiplier,
                         int previousUsesOfAction,
                         int comboStreak,
                         String previousActionId,
                         boolean preferredAction) {
        if (level == null) {
            throw new IllegalArgumentException("Level cannot be null.");
        }
        if (missionId == null || missionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mission id cannot be blank.");
        }
        if (missionTargetScore <= 0) {
            throw new IllegalArgumentException("Mission target score must be positive.");
        }
        if (currentMissionScore < 0) {
            throw new IllegalArgumentException("Current mission score cannot be negative.");
        }
        if (difficultyMultiplier <= 0.0 || levelScoringMultiplier <= 0.0) {
            throw new IllegalArgumentException("Scoring multipliers must be positive.");
        }
        if (previousUsesOfAction < 0) {
            throw new IllegalArgumentException("Previous uses cannot be negative.");
        }
        if (comboStreak < 0) {
            throw new IllegalArgumentException("Combo streak cannot be negative.");
        }

        this.level = level;
        this.missionId = missionId;
        this.missionTargetScore = missionTargetScore;
        this.currentMissionScore = currentMissionScore;
        this.difficultyMultiplier = difficultyMultiplier;
        this.levelScoringMultiplier = levelScoringMultiplier;
        this.previousUsesOfAction = previousUsesOfAction;
        this.comboStreak = Math.min(comboStreak, 4);
        this.previousActionId = previousActionId;
        this.preferredAction = preferredAction;
    }

    public EnvironmentLevel getLevel() {
        return level;
    }

    public String getMissionId() {
        return missionId;
    }

    public int getMissionTargetScore() {
        return missionTargetScore;
    }

    public int getCurrentMissionScore() {
        return currentMissionScore;
    }

    public double getDifficultyMultiplier() {
        return difficultyMultiplier;
    }

    public double getLevelScoringMultiplier() {
        return levelScoringMultiplier;
    }

    public int getPreviousUsesOfAction() {
        return previousUsesOfAction;
    }

    public int getComboStreak() {
        return comboStreak;
    }

    public String getPreviousActionId() {
        return previousActionId;
    }

    public boolean isPreferredAction() {
        return preferredAction;
    }

    /**
     * Actions are more valuable while the level is badly damaged.
     */
    public double getUrgencyMultiplier() {
        int health = level.getEnvironmentalHealth();
        if (health < 30) {
            return 1.20;
        }
        if (health < 40) {
            return 1.15;
        }
        if (health < 60) {
            return 1.05;
        }
        return 1.00;
    }

    /**
     * Repeating the same action has diminishing returns.
     */
    public double getRepetitionMultiplier() {
        return Math.max(0.40, 1.00 - (0.15 * previousUsesOfAction));
    }

    /**
     * Alternating different actions builds a combo.
     */
    public double getComboMultiplier() {
        return 1.00 + (0.05 * Math.min(comboStreak, 4));
    }

    /**
     * A mission can highlight actions that are especially useful for its
     * environmental problem.
     */
    public double getPreferredMultiplier() {
        return preferredAction ? 1.20 : 1.00;
    }

    public double getMissionProgressRatio() {
        return Math.min(1.0, (double) currentMissionScore / (double) missionTargetScore);
    }
}
