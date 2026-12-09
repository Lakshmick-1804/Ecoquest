package ocean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A coastal zone with an environmental risk and the measures that solve it.
 */
public class CoastalZone {
    private final String name;
    private final String risk;
    private final String description;
    private final List<CoastalMeasure> acceptedMeasures;
    private CoastalMeasure placedMeasure;

    public CoastalZone(String name, String risk, String description, CoastalMeasure... accepted) {
        this.name = name;
        this.risk = risk;
        this.description = description;
        List<CoastalMeasure> list = new ArrayList<CoastalMeasure>();
        for (int i = 0; i < accepted.length; i++) {
            if (accepted[i] != null) list.add(accepted[i]);
        }
        this.acceptedMeasures = Collections.unmodifiableList(list);
    }

    public String getName() { return name; }
    public String getRisk() { return risk; }
    public String getDescription() { return description; }
    public List<CoastalMeasure> getAcceptedMeasures() { return acceptedMeasures; }
    public CoastalMeasure getPlacedMeasure() { return placedMeasure; }
    public boolean isProtected() { return placedMeasure != null; }

    public boolean accepts(CoastalMeasure measure) {
        return measure != null && acceptedMeasures.contains(measure);
    }

    public void place(CoastalMeasure measure) {
        this.placedMeasure = measure;
    }

    public CoastalMeasure remove() {
        CoastalMeasure old = placedMeasure;
        placedMeasure = null;
        return old;
    }

    public String getAcceptedLabels() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < acceptedMeasures.size(); i++) {
            if (i > 0) sb.append(" or ");
            sb.append(acceptedMeasures.get(i).getLabel());
        }
        return sb.toString();
    }
}
