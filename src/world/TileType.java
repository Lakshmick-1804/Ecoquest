package world;

import java.awt.Color;

/**
 * Tile types used by the tile map.
 */
public enum TileType {
    GRASS(false, new Color(108, 171, 92)),
    DARK_GRASS(false, new Color(88, 150, 76)),
    DIRT(false, new Color(166, 126, 86)),
    SAND(false, new Color(228, 210, 156)),
    WATER(true, new Color(74, 153, 201)),
    DEEP_WATER(true, new Color(52, 126, 184)),
    TREE(true, new Color(52, 118, 64)),
    ROCK(true, new Color(130, 130, 126)),
    WALL(true, new Color(120, 98, 78)),
    PATH(false, new Color(196, 176, 132)),
    FLOOR(false, new Color(214, 203, 182)),
    BRIDGE(false, new Color(150, 112, 72)),
    BUSH(true, new Color(66, 132, 72));

    private final boolean solid;
    private final Color color;

    TileType(boolean solid, Color color) {
        this.solid = solid;
        this.color = color;
    }

    public boolean isSolid() { return solid; }
    public Color getColor() { return color; }
}
