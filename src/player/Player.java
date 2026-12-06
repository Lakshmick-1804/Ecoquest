package player;

import exceptions.InsufficientEcoPointsException;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Serializable profile for one EcoQuest player.
 *
 * <p>This class stores only durable player information: name, eco-points,
 * completed mission ids, unlocked level numbers, environmental health, game
 * completion status, and unlocked achievements. The live game engine
 * ({@code MissionManager}, {@code GameProgress}, missions, levels, and actions)
 * remains outside this class.</p>
 */
public class Player implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int FIRST_LEVEL_NUMBER = 1;
    private static final int MIN_HEALTH = 0;
    private static final int MAX_HEALTH = 100;

    private String name;
    private int ecoPoints;
    private LinkedHashSet<String> completedMissionIds;
    private LinkedHashSet<Integer> unlockedLevels;
    private LinkedHashMap<Integer, Integer> levelEnvironmentalHealth;
    private boolean gameCompleted;
    private EnumSet<Achievement> unlockedAchievements;

    /**
     * Creates a new player with zero eco-points.
     *
     * @param name the player's name
     */
    public Player(String name) {
        this(name, 0);
    }

    /**
     * Creates a new player with an optional starting eco-point total.
     *
     * @param name              the player's name
     * @param startingEcoPoints eco-points already owned by the player
     */
    public Player(String name, int startingEcoPoints) {
        this.name = validateName(name);
        if (startingEcoPoints < 0) {
            throw new IllegalArgumentException("Starting eco-points cannot be negative.");
        }

        this.ecoPoints = startingEcoPoints;
        this.completedMissionIds = new LinkedHashSet<>();
        this.unlockedLevels = new LinkedHashSet<>();
        this.unlockedLevels.add(FIRST_LEVEL_NUMBER);
        this.levelEnvironmentalHealth = new LinkedHashMap<>();
        this.gameCompleted = false;
        this.unlockedAchievements = EnumSet.noneOf(Achievement.class);
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be null or blank.");
        }
        return name.trim();
    }

    public String getName() {
        return name;
    }

    public int getEcoPoints() {
        return ecoPoints;
    }

    /**
     * Adds eco-points to the player's total.
     *
     * @param points eco-points to add
     */
    public void addEcoPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Eco-points to add cannot be negative.");
        }
        if (points > Integer.MAX_VALUE - ecoPoints) {
            throw new IllegalArgumentException("Eco-points would exceed the maximum value.");
        }
        ecoPoints += points;
    }

    /**
     * Replaces the player's total with an authoritative total from the game
     * engine. This avoids double-counting rewards when synchronizing.
     *
     * @param authoritativeTotal the authoritative eco-point total
     */
    public void synchronizeEcoPoints(int authoritativeTotal) {
        if (authoritativeTotal < 0) {
            throw new IllegalArgumentException("Eco-points cannot be negative.");
        }
        ecoPoints = authoritativeTotal;
    }

    /**
     * Spends eco-points from the player's total.
     *
     * @param points eco-points to spend
     * @throws InsufficientEcoPointsException when the player cannot afford it
     */
    public void spendEcoPoints(int points) throws InsufficientEcoPointsException {
        if (points < 0) {
            throw new IllegalArgumentException("Eco-points to spend cannot be negative.");
        }
        if (points > ecoPoints) {
            throw new InsufficientEcoPointsException(
                    "the requested purchase", points, ecoPoints);
        }
        ecoPoints -= points;
    }

    public int getCompletedMissionCount() {
        return completedMissionIds.size();
    }

    /**
     * Returns a defensive copy of the completed mission ids.
     *
     * @return an unmodifiable copy of the completed mission ids
     */
    public Set<String> getCompletedMissionIds() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(completedMissionIds));
    }

    public boolean isMissionCompleted(String missionId) {
        if (missionId == null || missionId.trim().isEmpty()) {
            return false;
        }
        return completedMissionIds.contains(missionId.trim());
    }

    /**
     * Marks a mission as completed. Marking the same mission again has no
     * additional effect.
     *
     * @param missionId the mission id to record
     */
    public void markMissionCompleted(String missionId) {
        completedMissionIds.add(validateMissionId(missionId));
    }

    /**
     * Returns whether every supplied mission id has been completed.
     *
     * @param missionIds mission ids to check
     * @return {@code true} when all supplied missions are complete
     */
    public boolean hasCompletedAllMissions(String... missionIds) {
        if (missionIds == null || missionIds.length == 0) {
            return false;
        }
        for (String missionId : missionIds) {
            if (!isMissionCompleted(missionId)) {
                return false;
            }
        }
        return true;
    }

    private static String validateMissionId(String missionId) {
        if (missionId == null || missionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Mission id cannot be null or blank.");
        }
        return missionId.trim();
    }

    /**
     * Unlocks a level for this player. Unlocking the same level again has no
     * additional effect.
     *
     * @param levelNumber the positive level number
     */
    public void unlockLevel(int levelNumber) {
        unlockedLevels.add(validateLevelNumber(levelNumber));
    }

    public boolean isLevelUnlocked(int levelNumber) {
        return levelNumber >= FIRST_LEVEL_NUMBER && unlockedLevels.contains(levelNumber);
    }

    /**
     * Returns a defensive copy of the unlocked level numbers.
     *
     * @return an unmodifiable copy of the unlocked level numbers
     */
    public Set<Integer> getUnlockedLevels() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(unlockedLevels));
    }

    private static int validateLevelNumber(int levelNumber) {
        if (levelNumber < FIRST_LEVEL_NUMBER) {
            throw new IllegalArgumentException("Level number must be positive.");
        }
        return levelNumber;
    }

    /**
     * Stores the environmental health for one level, clamped to 0-100.
     *
     * @param levelNumber the positive level number
     * @param health      the environmental health value
     */
    public void setLevelEnvironmentalHealth(int levelNumber, int health) {
        validateLevelNumber(levelNumber);
        levelEnvironmentalHealth.put(levelNumber, clampHealth(health));
    }

    /**
     * Returns the stored environmental health for one level, or 0 if no value
     * has been stored yet.
     *
     * @param levelNumber the positive level number
     * @return the environmental health for that level
     */
    public int getLevelEnvironmentalHealth(int levelNumber) {
        validateLevelNumber(levelNumber);
        Integer health = levelEnvironmentalHealth.get(levelNumber);
        return health == null ? 0 : health;
    }

    public boolean hasLevelEnvironmentalHealth(int levelNumber) {
        return levelNumber >= FIRST_LEVEL_NUMBER
                && levelEnvironmentalHealth.containsKey(levelNumber);
    }

    /**
     * Returns a defensive copy of the stored level health values.
     *
     * @return an unmodifiable copy of level number to environmental health
     */
    public Map<Integer, Integer> getLevelEnvironmentalHealth() {
        return Collections.unmodifiableMap(
                new LinkedHashMap<>(levelEnvironmentalHealth));
    }

    /**
     * Calculates the average environmental progress across all stored levels.
     *
     * @return environmental progress from 0 to 100
     */
    public int getOverallEnvironmentalProgress() {
        if (levelEnvironmentalHealth.isEmpty()) {
            return 0;
        }

        int total = 0;
        int count = 0;
        for (Integer health : levelEnvironmentalHealth.values()) {
            if (health != null) {
                total += health;
                count++;
            }
        }
        if (count == 0) {
            return 0;
        }
        return (int) Math.round((double) total / count);
    }

    private static int clampHealth(int health) {
        if (health < MIN_HEALTH) {
            return MIN_HEALTH;
        }
        if (health > MAX_HEALTH) {
            return MAX_HEALTH;
        }
        return health;
    }

    public boolean isGameCompleted() {
        return gameCompleted;
    }

    public void setGameCompleted(boolean gameCompleted) {
        this.gameCompleted = gameCompleted;
    }

    public boolean hasAchievement(Achievement achievement) {
        return achievement != null && unlockedAchievements.contains(achievement);
    }

    /**
     * Returns a defensive copy of the unlocked achievements.
     *
     * @return an unmodifiable copy of the unlocked achievements
     */
    public Set<Achievement> getUnlockedAchievements() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(unlockedAchievements));
    }

    /**
     * Checks every achievement against the player's saved progress and records
     * the newly unlocked ones.
     *
     * @return the achievements unlocked by this call, in enum order
     */
    public List<Achievement> evaluateAchievements() {
        List<Achievement> newlyUnlocked = new ArrayList<>();
        for (Achievement achievement : Achievement.values()) {
            if (!unlockedAchievements.contains(achievement)
                    && achievement.isSatisfiedBy(this)) {
                unlockedAchievements.add(achievement);
                newlyUnlocked.add(achievement);
            }
        }
        return Collections.unmodifiableList(newlyUnlocked);
    }

    /**
     * Re-validates and repairs a player loaded from a save file.
     *
     * @param inputStream the stream being read
     * @throws IOException            when the saved data cannot be read
     * @throws ClassNotFoundException when a saved class cannot be found
     */
    private void readObject(ObjectInputStream inputStream)
            throws IOException, ClassNotFoundException {
        inputStream.defaultReadObject();

        if (name == null || name.trim().isEmpty()) {
            throw new InvalidObjectException("Player name in the save file is missing.");
        }
        name = name.trim();

        if (ecoPoints < 0) {
            ecoPoints = 0;
        }

        if (completedMissionIds == null) {
            completedMissionIds = new LinkedHashSet<>();
        } else {
            LinkedHashSet<String> validMissionIds = new LinkedHashSet<>();
            for (String missionId : completedMissionIds) {
                if (missionId != null && !missionId.trim().isEmpty()) {
                    validMissionIds.add(missionId.trim());
                }
            }
            completedMissionIds = validMissionIds;
        }

        if (unlockedLevels == null) {
            unlockedLevels = new LinkedHashSet<>();
        } else {
            LinkedHashSet<Integer> validLevels = new LinkedHashSet<>();
            for (Integer levelNumber : unlockedLevels) {
                if (levelNumber != null && levelNumber >= FIRST_LEVEL_NUMBER) {
                    validLevels.add(levelNumber);
                }
            }
            unlockedLevels = validLevels;
        }
        unlockedLevels.add(FIRST_LEVEL_NUMBER);

        if (levelEnvironmentalHealth == null) {
            levelEnvironmentalHealth = new LinkedHashMap<>();
        } else {
            LinkedHashMap<Integer, Integer> validHealth = new LinkedHashMap<>();
            for (Map.Entry<Integer, Integer> entry : levelEnvironmentalHealth.entrySet()) {
                Integer levelNumber = entry.getKey();
                Integer health = entry.getValue();
                if (levelNumber != null
                        && levelNumber >= FIRST_LEVEL_NUMBER
                        && health != null) {
                    validHealth.put(levelNumber, clampHealth(health));
                }
            }
            levelEnvironmentalHealth = validHealth;
        }

        if (unlockedAchievements == null) {
            unlockedAchievements = EnumSet.noneOf(Achievement.class);
        } else {
            EnumSet<Achievement> validAchievements =
                    EnumSet.noneOf(Achievement.class);
            for (Achievement achievement : unlockedAchievements) {
                if (achievement != null) {
                    validAchievements.add(achievement);
                }
            }
            unlockedAchievements = validAchievements;
        }
    }

    @Override
    public String toString() {
        return "Player[name=" + name
                + ", ecoPoints=" + ecoPoints
                + ", missions=" + completedMissionIds.size()
                + ", levels=" + unlockedLevels.size()
                + ", achievements=" + unlockedAchievements.size()
                + ", gameCompleted=" + gameCompleted + "]";
    }
}
