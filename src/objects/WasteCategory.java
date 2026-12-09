package objects;

import java.awt.Color;

/**
 * Single source of truth for the waste types used by River Rescue.
 *
 * The collectible, its recycling station, the minimap marker, the inventory
 * entry and the HUD objective row all read the same colour and labels from here.
 */
public enum WasteCategory {
    TRASH("trash", "River Trash", "T", "deposit_trash", new Color(82, 90, 92)),
    PLASTIC("plastic", "Plastic Waste", "P", "deposit_plastic", new Color(236, 138, 42));

    private final String itemId;
    private final String displayName;
    private final String icon;
    private final String objectiveId;
    private final Color color;

    WasteCategory(String itemId, String displayName, String icon, String objectiveId, Color color) {
        this.itemId = itemId;
        this.displayName = displayName;
        this.icon = icon;
        this.objectiveId = objectiveId;
        this.color = color;
    }

    public String getItemId() { return itemId; }
    public String getDisplayName() { return displayName; }
    public String getIcon() { return icon; }
    public String getObjectiveId() { return objectiveId; }
    public Color getColor() { return color; }

    public static WasteCategory fromItemId(String id) {
        for (WasteCategory category : values()) {
            if (category.itemId.equals(id)) return category;
        }
        return null;
    }

    public static WasteCategory fromObjectiveId(String id) {
        for (WasteCategory category : values()) {
            if (category.objectiveId.equals(id)) return category;
        }
        return null;
    }
}
