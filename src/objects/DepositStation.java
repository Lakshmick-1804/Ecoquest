package objects;

import game.GameEngine;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Station where player deposits/sorts/uses items (recycling bin, planting zone marker, repair station).
 */
public class DepositStation extends GameObject {
    private final String stationId;
    private final String name;
    private final String acceptedItemId;
    private final String objectiveId;
    private final String kind; // recycle, plant, repair, water

    public DepositStation(String stationId, String name, String kind, String acceptedItemId, String objectiveId, double x, double y) {
        super(x, y, 44, 44, true);
        this.stationId = stationId;
        this.name = name;
        this.kind = kind;
        this.acceptedItemId = acceptedItemId;
        this.objectiveId = objectiveId;
    }

    public String getStationId() { return stationId; }
    public String getName() { return name; }
    public String getAcceptedItemId() { return acceptedItemId; }
    public String getObjectiveId() { return objectiveId; }
    public String getKind() { return kind; }

    /** Returns the shared waste category for recycling stations, or null for other stations. */
    public WasteCategory getWasteCategory() {
        if (!"recycle".equals(kind)) return null;
        return WasteCategory.fromItemId(acceptedItemId);
    }

    @Override
    public String getPrompt() {
        if ("plant".equals(kind)) return "Press E to plant a sapling here";
        if ("repair".equals(kind)) return "Press E to repair leak (needs repair kit)";
        if ("water".equals(kind)) return "Press E to deliver water";
        return "Press E to deposit item at " + name;
    }

    @Override
    public void interact(GameEngine engine) {
        engine.interactWithStation(this);
    }

    @Override
    public void draw(Graphics2D g, int sx, int sy) {
        if ("plant".equals(kind)) {
            g.setColor(new Color(150, 110, 70));
            g.fillOval(sx + 4, sy + 14, 36, 22);
            g.setColor(new Color(110, 80, 50));
            g.drawOval(sx + 4, sy + 14, 36, 22);
            g.setColor(new Color(90, 170, 80));
            g.fillRect(sx + 20, sy + 6, 4, 16);
            return;
        }
        Color base = new Color(90, 150, 95);
        if ("repair".equals(kind)) base = new Color(200, 150, 70);
        if ("water".equals(kind)) base = new Color(80, 150, 210);

        WasteCategory waste = getWasteCategory();
        String label = "BIN";
        String icon = "";
        if (waste != null) {
            base = waste.getColor();
            label = waste.getItemId().toUpperCase();
            icon = waste.getIcon();
        } else if ("repair".equals(kind)) {
            label = "FIX";
        } else if ("water".equals(kind)) {
            label = "H2O";
        } else if ("plant".equals(kind)) {
            label = "SOIL";
        }

        g.setColor(new Color(0, 0, 0, 35));
        g.fillOval(sx + 3, sy + 32, width - 6, 9);
        g.setColor(base);
        g.fillRoundRect(sx, sy + 6, width, height - 6, 8, 8);
        g.setColor(base.darker());
        g.drawRoundRect(sx, sy + 6, width, height - 6, 8, 8);

        // Lid uses the same waste colour but a lighter shade.
        g.setColor(base.brighter());
        g.fillRoundRect(sx + 4, sy, width - 8, 13, 6, 6);
        g.setColor(base.darker());
        g.drawRoundRect(sx + 4, sy, width - 8, 13, 6, 6);

        g.setColor(new Color(255, 255, 255, 220));
        g.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 15));
        if (!icon.isEmpty()) g.drawString(icon, sx + 8, sy + 33);

        g.setColor(Color.WHITE);
        g.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 8));
        java.awt.FontMetrics fm = g.getFontMetrics();
        g.drawString(label, sx + width / 2 - fm.stringWidth(label) / 2, sy + 40);
    }
}
