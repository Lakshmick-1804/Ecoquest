package entity;

import utilities.ImageLoader;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * The controllable player character.
 */
public class PlayerEntity {
    private static BufferedImage sprite;
    private static boolean spriteChecked;

    private double x;
    private double y;
    private final int width = 28;
    private final int height = 32;
    private double speed = 3.0;
    private String direction = "down"; // up, down, left, right
    private int animTick = 0;
    private boolean moving = false;

    public PlayerEntity(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public void setPosition(double x, double y) { this.x = x; this.y = y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public double getSpeed() { return speed; }
    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }
    public boolean isMoving() { return moving; }
    public void setMoving(boolean moving) { this.moving = moving; }
    public void tickAnim() { animTick++; }

    public Rectangle getBounds() { return new Rectangle((int) x, (int) y, width, height); }

    public void tickIdle() { moving = false; }

    private static BufferedImage optionalSprite() {
        if (!spriteChecked) {
            spriteChecked = true;
            sprite = ImageLoader.load("assets/player.png");
        }
        return sprite;
    }

    public void draw(Graphics2D g, int screenX, int screenY) {
        int bob = (moving && ((animTick / 6) % 2 == 0)) ? -2 : 0;
        // shadow
        g.setColor(new Color(0, 0, 0, 45));
        g.fillOval(screenX + 2, screenY + height - 4, width - 4, 8);

        // Optional sprite asset; procedural art is the guaranteed fallback.
        BufferedImage img = optionalSprite();
        if (img != null) {
            g.drawImage(img, screenX + 1, screenY + bob - 4, width - 2, height, null);
            return;
        }

        // body
        g.setColor(new Color(66, 133, 91));
        g.fillRoundRect(screenX + 4, screenY + 10 + bob, width - 8, 18, 8, 8);
        // head
        g.setColor(new Color(242, 210, 170));
        g.fillOval(screenX + 5, screenY + bob, 18, 18);
        // hat/hair
        g.setColor(new Color(74, 52, 38));
        g.fillArc(screenX + 4, screenY - 2 + bob, 20, 16, 0, 180);
        // eyes
        g.setColor(new Color(40, 40, 40));
        int ex = "left".equals(direction) ? -2 : ("right".equals(direction) ? 2 : 0);
        g.fillOval(screenX + 9 + ex, screenY + 7 + bob, 2, 2);
        g.fillOval(screenX + 15 + ex, screenY + 7 + bob, 2, 2);
        // backpack
        g.setColor(new Color(150, 110, 60));
        int bx = "left".equals(direction) ? width - 8 : 1;
        g.fillRoundRect(screenX + bx, screenY + 12 + bob, 7, 12, 4, 4);
        // legs
        g.setColor(new Color(70, 80, 110));
        int leg = (moving && ((animTick / 6) % 2 == 0)) ? 2 : 0;
        g.fillRect(screenX + 8, screenY + 26, 4, 6 + leg);
        g.fillRect(screenX + 16, screenY + 26, 4, 6 - (leg / 2));
    }
}
