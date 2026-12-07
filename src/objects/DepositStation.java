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
        if ("recycle".equals(kind)) base = new Color(70, 140, 110);
        g.setColor(base);
        g.fillRoundRect(sx, sy + 6, width, height - 6, 8, 8);
        g.setColor(base.darker());
        g.drawRoundRect(sx, sy + 6, width, height - 6, 8, 8);
        g.setColor(new Color(255,255,255,180));
        g.fillRoundRect(sx + 6, sy, width - 12, 12, 6, 6);
        g.setColor(base.darker());
        g.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11));
        String label = "BIN";
        if ("repair".equals(kind)) label = "FIX";
        if ("water".equals(kind)) label = "H2O";
        if ("plant".equals(kind)) label = "SOIL";
        g.drawString(label, sx + 10, sy + 34);
    }
}
