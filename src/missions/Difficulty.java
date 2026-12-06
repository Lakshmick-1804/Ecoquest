package missions;

/**
 * Mission difficulty. The multiplier feeds into the action scoring formula so
 * harder missions are worth more per successful action.
 */
public enum Difficulty {

    EASY("Easy", 1.00),
    MEDIUM("Medium", 1.15),
    HARD("Hard", 1.30);

    private final String label;
    private final double multiplier;

    Difficulty(String label, double multiplier) {
        this.label = label;
        this.multiplier = multiplier;
    }

    public String getLabel() {
        return label;
    }

    public double getMultiplier() {
        return multiplier;
    }

    @Override
    public String toString() {
        return label;
    }
}
