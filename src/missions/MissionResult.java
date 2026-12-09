package missions;

/**
 * Result shown after a mission ends.
 */
public class MissionResult {
    private final String levelName;
    private final boolean won;
    private final int score;
    private final int ecoPointsEarned;
    private final int health;
    private final String summary;

    public MissionResult(String levelName, boolean won, int score, int ecoPointsEarned, int health, String summary) {
        this.levelName = levelName;
        this.won = won;
        this.score = score;
        this.ecoPointsEarned = ecoPointsEarned;
        this.health = health;
        this.summary = summary;
    }

    public String getLevelName() { return levelName; }
    public boolean isWon() { return won; }
    public int getScore() { return score; }
    public int getEcoPointsEarned() { return ecoPointsEarned; }
    public int getHealth() { return health; }
    public String getSummary() { return summary; }
}
