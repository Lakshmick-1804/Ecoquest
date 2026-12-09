package missions;

/**
 * One gameplay objective (e.g. collect 5 trash, plant 3 trees).
 */
public class MissionObjective {
    private final String id;
    private final String description;
    private final int target;
    private int current;
    private final boolean bonus;

    public MissionObjective(String id, String description, int target, boolean bonus) {
        this.id = id;
        this.description = description;
        this.target = Math.max(1, target);
        this.bonus = bonus;
    }

    public String getId() { return id; }
    public String getDescription() { return description; }
    public int getTarget() { return target; }
    public int getCurrent() { return current; }
    public boolean isBonus() { return bonus; }
    public boolean isComplete() { return current >= target; }

    public void addProgress(int amount) {
        if (amount > 0) current = Math.min(target, current + amount);
    }

    public void setCurrent(int value) {
        current = Math.max(0, Math.min(target, value));
    }

    public String getProgressText() { return current + "/" + target; }
}
