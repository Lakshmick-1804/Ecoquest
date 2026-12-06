package exceptions;

/**
 * Thrown when a caller asks for a level number that does not exist.
 */
public class LevelNotFoundException extends EcoQuestException {

    private static final long serialVersionUID = 1L;

    private final int levelNumber;

    public LevelNotFoundException(int levelNumber) {
        super("No level exists with number " + levelNumber + ".");
        this.levelNumber = levelNumber;
    }

    public int getLevelNumber() {
        return levelNumber;
    }
}
