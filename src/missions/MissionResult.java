package missions;

import levels.EnvironmentLevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reward summary returned by {@code MissionManager.completeMission()}.
 */
public final class MissionResult {

    private final Mission mission;
    private final EnvironmentLevel level;
    private final int score;
    private final int completionReward;
    private final int totalEcoPoints;
    private final int remainingEnergy;
    private final int healthGained;
    private final int levelHealth;
    private final PerformanceGrade grade;
    private final List<String> unlockedLevelNames;
    private final String message;

    public MissionResult(Mission mission,
                         EnvironmentLevel level,
                         int score,
                         int completionReward,
                         int totalEcoPoints,
                         int remainingEnergy,
                         int healthGained,
                         int levelHealth,
                         PerformanceGrade grade,
                         List<String> unlockedLevelNames,
                         String message) {
        if (mission == null || level == null) {
            throw new IllegalArgumentException("Mission and level cannot be null.");
        }
        if (score < 0 || completionReward < 0 || totalEcoPoints < 0) {
            throw new IllegalArgumentException("Scores and rewards cannot be negative.");
        }
        if (grade == null) {
            throw new IllegalArgumentException("Grade cannot be null.");
        }
        this.mission = mission;
        this.level = level;
        this.score = score;
        this.completionReward = completionReward;
        this.totalEcoPoints = totalEcoPoints;
        this.remainingEnergy = remainingEnergy;
        this.healthGained = healthGained;
        this.levelHealth = levelHealth;
        this.grade = grade;
        this.unlockedLevelNames = unlockedLevelNames == null
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<>(unlockedLevelNames));
        this.message = message == null ? "" : message;
    }

    public Mission getMission() {
        return mission;
    }

    public EnvironmentLevel getLevel() {
        return level;
    }

    public String getMissionId() {
        return mission.getMissionId();
    }

    public String getMissionTitle() {
        return mission.getTitle();
    }

    public int getLevelNumber() {
        return level.getLevelNumber();
    }

    public String getLevelName() {
        return level.getLevelName();
    }

    public int getScore() {
        return score;
    }

    public int getTargetScore() {
        return mission.getTargetScore();
    }

    public int getCompletionReward() {
        return completionReward;
    }

    public int getTotalAwarded() {
        return score + completionReward;
    }

    public int getTotalEcoPoints() {
        return totalEcoPoints;
    }

    public int getRemainingEnergy() {
        return remainingEnergy;
    }

    public int getHealthGained() {
        return healthGained;
    }

    public int getLevelHealth() {
        return levelHealth;
    }

    public PerformanceGrade getGrade() {
        return grade;
    }

    public List<String> getUnlockedLevelNames() {
        return unlockedLevelNames;
    }

    public String getMessage() {
        return message;
    }

    public String getSummary() {
        StringBuilder text = new StringBuilder();
        text.append(mission.getTitle()).append(" complete! ")
                .append("Score ").append(score).append('/').append(mission.getTargetScore())
                .append(", reward +").append(completionReward)
                .append(", total eco-points ").append(totalEcoPoints)
                .append(", grade ").append(grade.getLabel()).append('.');
        if (!unlockedLevelNames.isEmpty()) {
            text.append(" Unlocked: ").append(String.join(", ", unlockedLevelNames)).append('.');
        }
        return text.toString();
    }

    @Override
    public String toString() {
        return getSummary();
    }
}
