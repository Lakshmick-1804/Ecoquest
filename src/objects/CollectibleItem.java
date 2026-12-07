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
        Color c = new Color(120, 120, 120);
        if ("trash".equals(kind)) c = new Color(150, 150, 150);
        else if ("plastic".equals(kind)) c = new Color(120, 200, 230);
        else if ("seed".equals(kind)) c = new Color(150, 210, 90);
        else if ("sapling".equals(kind)) c = new Color(74, 160, 80);
        else if ("water_can".equals(kind)) c = new Color(80, 160, 220);
        else if ("repair_kit".equals(kind)) c = new Color(220, 150, 70);
        else if ("compost".equals(kind)) c = new Color(140, 100, 60);

        g.setColor(new Color(0,0,0,35));
        g.fillOval(sx + 2, sy + 18, 24, 8);
        g.setColor(c);
        g.fillRoundRect(sx + 4, sy + 4, 20, 20, 8, 8);
        g.setColor(c.darker());
        g.drawRoundRect(sx + 4, sy + 4, 20, 20, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11));
        String icon = "★";
        if ("trash".equals(kind) || "plastic".equals(kind)) icon = "T";
        else if ("seed".equals(kind)) icon = "S";
        else if ("sapling".equals(kind)) icon = "P";
        else if ("water_can".equals(kind)) icon = "W";
        else if ("repair_kit".equals(kind)) icon = "R";
        else if ("tool".equals(kind)) icon = "G";
        g.drawString(icon, sx + 10, sy + 19);
    }
}
