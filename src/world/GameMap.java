package world;

import objects.GameObject;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Tile-based map with interactive objects.
 */
public class GameMap {
    public static final int TILE_SIZE = 40;

    private final int cols;
    private final int rows;
    private final TileType[][] tiles;
    private final List<GameObject> objects = new ArrayList<GameObject>();
    private int spawnX;
    private int spawnY;

    public GameMap(int cols, int rows) {
        this.cols = cols;
        this.rows = rows;
        this.tiles = new TileType[rows][cols];
        fill(TileType.GRASS);
        this.spawnX = TILE_SIZE * 2;
        this.spawnY = TILE_SIZE * 2;
    }

    public int getCols() { return cols; }
    public int getRows() { return rows; }
    public int getPixelWidth() { return cols * TILE_SIZE; }
    public int getPixelHeight() { return rows * TILE_SIZE; }
    public int getSpawnX() { return spawnX; }
    public int getSpawnY() { return spawnY; }
    public void setSpawn(int x, int y) { this.spawnX = x; this.spawnY = y; }
    public List<GameObject> getObjects() { return objects; }
    public void addObject(GameObject object) { objects.add(object); }

    public void fill(TileType type) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) tiles[r][c] = type;
        }
    }

    public void setTile(int c, int r, TileType type) {
        if (c >= 0 && c < cols && r >= 0 && r < rows) tiles[r][c] = type;
    }

    public TileType getTile(int c, int r) {
        if (c < 0 || c >= cols || r < 0 || r >= rows) return TileType.WALL;
        return tiles[r][c];
    }

    public boolean isSolidPixel(int px, int py) {
        int c = px / TILE_SIZE;
        int r = py / TILE_SIZE;
        return getTile(c, r).isSolid();
    }

    public boolean isBlockedRect(int x, int y, int w, int h) {
        // Check corners and middle points.
        return isSolidPixel(x, y) || isSolidPixel(x + w - 1, y)
                || isSolidPixel(x, y + h - 1) || isSolidPixel(x + w - 1, y + h - 1)
                || isSolidPixel(x + w / 2, y + h / 2);
    }

    public void draw(Graphics2D g, int camX, int camY, int viewW, int viewH) {
        int startCol = Math.max(0, camX / TILE_SIZE);
        int endCol = Math.min(cols - 1, (camX + viewW) / TILE_SIZE + 1);
        int startRow = Math.max(0, camY / TILE_SIZE);
        int endRow = Math.min(rows - 1, (camY + viewH) / TILE_SIZE + 1);

        for (int r = startRow; r <= endRow; r++) {
            for (int c = startCol; c <= endCol; c++) {
                TileType t = tiles[r][c];
                int x = c * TILE_SIZE - camX;
                int y = r * TILE_SIZE - camY;
                g.setColor(t.getColor());
                g.fillRect(x, y, TILE_SIZE, TILE_SIZE);

                // simple texture/detail
                g.setColor(new Color(0, 0, 0, 15));
                g.drawRect(x, y, TILE_SIZE, TILE_SIZE);
                if (t == TileType.WATER || t == TileType.DEEP_WATER) {
                    g.setColor(new Color(255, 255, 255, 50));
                    g.drawLine(x + 4, y + 12, x + 18, y + 12);
                    g.drawLine(x + 20, y + 24, x + 34, y + 24);
                } else if (t == TileType.TREE) {
                    g.setColor(new Color(90, 60, 35));
                    g.fillRect(x + 16, y + 20, 8, 16);
                    g.setColor(new Color(44, 104, 56));
                    g.fillOval(x + 6, y + 4, 28, 24);
                } else if (t == TileType.BUSH) {
                    g.setColor(new Color(50, 110, 58));
                    g.fillOval(x + 5, y + 12, 30, 20);
                } else if (t == TileType.ROCK) {
                    g.setColor(new Color(140, 140, 136));
                    g.fillOval(x + 4, y + 10, 32, 22);
                    g.setColor(new Color(110, 110, 108));
                    g.drawOval(x + 4, y + 10, 32, 22);
                } else if (t == TileType.SAND) {
                    g.setColor(new Color(210, 190, 140));
                    g.fillOval(x + 6, y + 8, 4, 3);
                    g.fillOval(x + 25, y + 24, 3, 2);
                }
            }
        }

        for (GameObject obj : objects) {
            if (!obj.isActive()) continue;
            int sx = (int) obj.getX() - camX;
            int sy = (int) obj.getY() - camY;
            if (sx < -100 || sy < -100 || sx > viewW + 100 || sy > viewH + 100) continue;
            obj.draw(g, sx, sy);
        }
    }
}
