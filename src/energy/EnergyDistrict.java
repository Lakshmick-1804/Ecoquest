package energy;

/**
 * One district on the community energy grid.
 */
public class EnergyDistrict {
    private final String name;
    private final int demand;
    private final EnergySource preferredSource;
    private final String description;
    private EnergySource assignedSource;

    public EnergyDistrict(String name, int demand, EnergySource preferredSource, String description) {
        this.name = name;
        this.demand = demand;
        this.preferredSource = preferredSource;
        this.description = description;
    }

    public String getName() { return name; }
    public int getDemand() { return demand; }
    public EnergySource getPreferredSource() { return preferredSource; }
    public String getDescription() { return description; }
    public EnergySource getAssignedSource() { return assignedSource; }
    public boolean isAssigned() { return assignedSource != null; }

    public void assign(EnergySource source) { this.assignedSource = source; }

    public int getSupply() {
        if (assignedSource == null) return 0;
        return assignedSource.getOutput()
                + (assignedSource == preferredSource ? 1 : 0);
    }

    public boolean isDemandMet() {
        return assignedSource != null && getSupply() >= demand;
    }
}
