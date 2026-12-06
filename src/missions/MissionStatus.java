package missions;

/**
 * The lifecycle state of a mission from the UI's point of view.
 */
public enum MissionStatus {

    LOCKED("Locked"),
    AVAILABLE("Available"),
    ACTIVE("In progress"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    ABANDONED("Abandoned");

    private final String label;

    MissionStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
