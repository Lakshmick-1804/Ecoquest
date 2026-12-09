package game;

import entity.PlayerEntity;
import objects.GameObject;
import world.GameMap;

import java.awt.Rectangle;
import java.util.List;

/**
 * Collision detection for tile map and solid objects.
 */
public class CollisionManager {

    public boolean canMove(PlayerEntity player, double newX, double newY, GameMap map) {
        Rectangle bounds = new Rectangle((int) newX, (int) newY, player.getWidth(), player.getHeight());
        if (bounds.x < 0 || bounds.y < 0 || bounds.x + bounds.width > map.getPixelWidth() || bounds.y + bounds.height > map.getPixelHeight()) {
            return false;
        }
        if (map.isBlockedRect(bounds.x, bounds.y, bounds.width, bounds.height)) return false;
        List<GameObject> objects = map.getObjects();
        for (int i = 0; i < objects.size(); i++) {
            GameObject obj = objects.get(i);
            if (!obj.isActive() || !obj.isSolid()) continue;
            if (bounds.intersects(obj.getBounds())) return false;
        }
        return true;
    }
}
