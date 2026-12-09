package achievements;

/**
 * A single unlockable achievement.
 */
public class Achievement {
    private final String id;
    private final String name;
    private final String description;
    private boolean unlocked;

    public Achievement(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isUnlocked() { return unlocked; }
    public void unlock() { unlocked = true; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }
}
