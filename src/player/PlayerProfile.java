package player;

/**
 * Player session/profile data for the current run.
 */
public class PlayerProfile {
    private String name;
    private int totalEcoPoints;
    private int levelsCompleted;

    public PlayerProfile(String name) {
        setName(name);
    }

    public String getName() { return name; }

    public void setName(String name) {
        String n = name == null ? "" : name.trim();
        this.name = n.isEmpty() ? "Eco Hero" : n;
    }

    public int getTotalEcoPoints() { return totalEcoPoints; }
    public void addEcoPoints(int points) { if (points > 0) totalEcoPoints += points; }
    public void spendOrLosePoints(int points) { totalEcoPoints = Math.max(0, totalEcoPoints - Math.max(0, points)); }
    public void setTotalEcoPoints(int totalEcoPoints) { this.totalEcoPoints = Math.max(0, totalEcoPoints); }

    public int getLevelsCompleted() { return levelsCompleted; }
    public void markLevelCompleted() { levelsCompleted++; }
    public void setLevelsCompleted(int levelsCompleted) { this.levelsCompleted = Math.max(0, levelsCompleted); }
}
