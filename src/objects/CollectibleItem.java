package objects;

import game.GameEngine;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Item that can be picked up by the player (E key).
 */
public class CollectibleItem extends GameObject {
    private final String itemId;
    private final String itemName;
    private final int amount;
    private final int scoreValue;
    private final int healthValue;
    private final String kind; // trash, seed, sapling, water_can, repair_kit, recyclables etc.

    public CollectibleItem(String kind, String itemId, String itemName, double x, double y, int amount, int scoreValue, int healthValue) {
        super(x, y, 28, 28, false);
        this.kind = kind;
        this.itemId = itemId;
        this.itemName = itemName;
        this.amount = amount;
        this.scoreValue = scoreValue;
        this.healthValue = healthValue;
    }

    public String getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public String getKind() { return kind; }
    public int getAmount() { return amount; }

    @Override
    public String getPrompt() { return "Press E to collect " + itemName; }

    @Override
    public void interact(GameEngine engine) {
        engine.collectItem(this);
    }

    public int getScoreValue() { return scoreValue; }
    public int getHealthValue() { return healthValue; }

    @Override
    public void draw(Graphics2D g, int sx, int sy) {
        if (!active) return;
        WasteCategory waste = WasteCategory.fromItemId(itemId);
        Color c = waste != null ? waste.getColor() : fallbackColor();
        String icon = waste != null ? waste.getIcon() : fallbackIcon();

        g.setColor(new Color(0,0,0,35));
        g.fillOval(sx + 2, sy + 18, 24, 8);
        g.setColor(c);
        g.fillRoundRect(sx + 4, sy + 4, 20, 20, 8, 8);
        g.setColor(c.darker());
        g.drawRoundRect(sx + 4, sy + 4, 20, 20, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11));
        g.drawString(icon, sx + 10, sy + 19);
    }

    private Color fallbackColor() {
        if ("seed".equals(kind) || "sapling".equals(kind)) return new Color(74, 160, 80);
        if ("pine_seed".equals(kind)) return new Color(56, 132, 72);
        if ("oak_seed".equals(kind)) return new Color(184, 142, 62);
        if ("fern_seed".equals(kind)) return new Color(76, 168, 142);
        if ("branch".equals(kind)) return new Color(142, 102, 62);
        if ("water_can".equals(kind)) return new Color(80, 160, 220);
        if ("repair_kit".equals(kind)) return new Color(220, 150, 70);
        if ("tool".equals(kind)) return new Color(214, 182, 84);
        if ("compost".equals(kind)) return new Color(140, 100, 60);
        return new Color(120, 120, 120);
    }

    private String fallbackIcon() {
        if ("seed".equals(kind) || "sapling".equals(kind)) return "S";
        if ("pine_seed".equals(kind)) return "P";
        if ("oak_seed".equals(kind)) return "O";
        if ("fern_seed".equals(kind)) return "F";
        if ("branch".equals(kind)) return "B";
        if ("water_can".equals(kind)) return "W";
        if ("repair_kit".equals(kind)) return "R";
        if ("tool".equals(kind)) return "G";
        return "*";
    }
}
