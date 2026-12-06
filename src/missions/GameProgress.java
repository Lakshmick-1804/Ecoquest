package missions;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Overall progression for one player/session.
 *
 * <p>This is game-session data, not the teammate-owned {@code Player} profile.
 * The UI can copy {@link #getTotalEcoPoints()} and level health values into the
 * Player/ProgressManager classes after listening to game events.</p>
 */
public final class GameProgress {

    private final String playerId;
    private final Set<String> completedMissionIds;
    private final Map<String, Integer> bestScores;
    private final Set<Integer> unlockedLevelNumbers;

    private int totalEcoPoints;
    private int missionsCompleted;
    private int actionsPerformed;

    public GameProgress(String playerId, int startingEcoPoints) {
        if (playerId == null || playerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Player id cannot be blank.");
        }
        if (startingEcoPoints < 0) {
            throw new IllegalArgumentException("Starting eco-points cannot be negative.");
        }
        this.playerId = playerId.trim();
        this.totalEcoPoints = startingEcoPoints;
        this.completedMissionIds = new LinkedHashSet<>();
        this.bestScores = new LinkedHashMap<>();
        this.unlockedLevelNumbers = new LinkedHashSet<>();
        this.missionsCompleted = 0;
        this.actionsPerformed = 0;
    }

    public String getPlayerId() {
        return playerId;
    }

    public int getTotalEcoPoints() {
        return totalEcoPoints;
    }

    public int getMissionsCompleted() {
        return missionsCompleted;
    }

    public int getActionsPerformed() {
        return actionsPerformed;
    }

    public Set<String> getCompletedMissionIds() {
        return Collections.unmodifiableSet(completedMissionIds);
    }

    public boolean isMissionCompleted(String missionId) {
        return completedMissionIds.contains(missionId);
    }

    public Map<String, Integer> getBestScores() {
        return Collections.unmodifiableMap(bestScores);
    }

    public int getBestScore(String missionId) {
        Integer best = bestScores.get(missionId);
        return best == null ? 0 : best;
    }

    public int getAverageBestScore() {
        if (bestScores.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (Integer score : bestScores.values()) {
            total += score;
        }
        return total / bestScores.size();
    }

    public Set<Integer> getUnlockedLevelNumbers() {
        return Collections.unmodifiableSet(unlockedLevelNumbers);
    }

    public boolean isLevelUnlocked(int levelNumber) {
        return unlockedLevelNumbers.contains(levelNumber);
    }

    void addEcoPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Eco-points awarded cannot be negative.");
        }
        totalEcoPoints += points;
    }

    void recordMissionCompletion(String missionId, int score) {
        if (completedMissionIds.contains(missionId)) {
            throw new IllegalStateException("Mission already recorded as complete: " + missionId);
        }
        completedMissionIds.add(missionId);
        missionsCompleted++;
        Integer oldBest = bestScores.get(missionId);
        if (oldBest == null || score > oldBest) {
            bestScores.put(missionId, score);
        }
    }

    void recordAction() {
        actionsPerformed++;
    }

    void unlockLevel(int levelNumber) {
        if (levelNumber > 0) {
            unlockedLevelNumbers.add(levelNumber);
        }
    }

    @Override
    public String toString() {
        return "GameProgress[player=" + playerId
                + ", ecoPoints=" + totalEcoPoints
                + ", missions=" + missionsCompleted
                + ", actions=" + actionsPerformed + "]";
    }
}
