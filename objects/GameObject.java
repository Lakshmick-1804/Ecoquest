package objects;

import entity.PlayerEntity;
import game.GameEngine;

import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Base class for interactive/drawable world objects.
 */
public abstract class GameObject {
    protected double x;
    protected double y;
    protected int width;
    protected int height;
    protected boolean solid;
    protected boolean active = true;

    protected GameObject(double x, double y, int width, int height, boolean solid) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.solid = solid;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isSolid() { return solid; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Rectangle getBounds() { return new Rectangle((int) x, (int) y, width, height); }

    public boolean isNear(PlayerEntity player, int distance) {
        Rectangle p = player.getBounds();
        Rectangle b = getBounds();
        int cx = b.x + b.width / 2;
        int cy = b.y + b.height / 2;
        int px = p.x + p.width / 2;
        int py = p.y + p.height / 2;
        int dx = cx - px;
        int dy = cy - py;
        return dx * dx + dy * dy <= distance * distance;
    }

    public String getPrompt() { return ""; }
    public void interact(GameEngine engine) { }

    public abstract void draw(Graphics2D g, int screenX, int screenY);
}
