package exceptions;

/**
 * Thrown when a level has not been unlocked yet.
 */
public class LevelLockedException extends EcoQuestException {

    private static final long serialVersionUID = 1L;

    private final int levelNumber;
    private final String levelName;
    private final int requiredEcoPoints;
    private final int currentEcoPoints;

    public LevelLockedException(int levelNumber, String levelName,
                                int requiredEcoPoints, int currentEcoPoints) {
        super("Level " + levelNumber + " (" + levelName + ") is locked. "
                + "Complete the previous level and earn " + requiredEcoPoints
                + " eco-points. Current total: " + currentEcoPoints + ".");
        this.levelNumber = levelNumber;
        this.levelName = levelName;
        this.requiredEcoPoints = requiredEcoPoints;
        this.currentEcoPoints = currentEcoPoints;
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public String getLevelName() {
        return levelName;
    }

    public int getRequiredEcoPoints() {
        return requiredEcoPoints;
    }

    public int getCurrentEcoPoints() {
        return currentEcoPoints;
    }
}
