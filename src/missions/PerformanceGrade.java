package missions;

/**
 * Grade awarded for a completed mission based on how far the player exceeded
 * the target score.
 */
public enum PerformanceGrade {

    S("S - Legendary", 1.35),
    A("A - Excellent", 1.20),
    B("B - Great", 1.05),
    C("C - Complete", 1.00),
    D("D - Incomplete", 0.00);

    private final String label;
    private final double minimumRatio;

    PerformanceGrade(String label, double minimumRatio) {
        this.label = label;
        this.minimumRatio = minimumRatio;
    }

    public String getLabel() {
        return label;
    }

    public double getMinimumRatio() {
        return minimumRatio;
    }

    public static PerformanceGrade forScore(int score, int targetScore) {
        if (targetScore <= 0) {
            throw new IllegalArgumentException("Target score must be positive.");
        }
        double ratio = (double) score / (double) targetScore;
        if (ratio >= S.minimumRatio) {
            return S;
        }
        if (ratio >= A.minimumRatio) {
            return A;
        }
        if (ratio >= B.minimumRatio) {
            return B;
        }
        if (ratio >= C.minimumRatio) {
            return C;
        }
        return D;
    }

    @Override
    public String toString() {
        return label;
    }
}
