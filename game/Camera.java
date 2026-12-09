package game;

import entity.PlayerEntity;
import world.GameMap;

/**
 * Camera for scrolling the view over a larger map.
 */
public class Camera {
    private int x;
    private int y;

    public void update(PlayerEntity player, GameMap map, int viewW, int viewH) {
        x = (int) (player.getX() + player.getWidth() / 2.0 - viewW / 2.0);
        y = (int) (player.getY() + player.getHeight() / 2.0 - viewH / 2.0);
        int maxX = Math.max(0, map.getPixelWidth() - viewW);
        int maxY = Math.max(0, map.getPixelHeight() - viewH);
        if (x < 0) x = 0;
        if (y < 0) y = 0;
        if (x > maxX) x = maxX;
        if (y > maxY) y = maxY;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}
