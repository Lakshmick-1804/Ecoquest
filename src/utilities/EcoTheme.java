package utilities;

import java.awt.Color;
import java.awt.Font;

/**
 * Central visual theme for the EcoQuest Swing frontend.
 *
 * <p>Keeping colours and fonts in one place makes every screen consistent and
 * makes later visual tweaks easy. The palette uses green/white/natural tones to
 * match the environmental theme.</p>
 */
public final class EcoTheme {

    // Brand / nature palette.
    public static final Color FOREST_DARK = new Color(24, 74, 52);
    public static final Color FOREST = new Color(45, 122, 79);
    public static final Color LEAF = new Color(111, 179, 97);
    public static final Color MOSS = new Color(214, 235, 208);
    public static final Color SAND = new Color(246, 242, 230);
    public static final Color CREAM = new Color(251, 249, 243);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(34, 49, 39);
    public static final Color MUTED_TEXT = new Color(90, 108, 96);
    public static final Color DANGER = new Color(176, 72, 58);
    public static final Color WARNING = new Color(196, 139, 33);
    public static final Color WATER = new Color(78, 153, 190);

    // Fonts. Uses common Java logical/family names so the UI works on Windows.
    public static final Font TITLE_FONT = new Font("Georgia", Font.BOLD, 42);
    public static final Font SUBTITLE_FONT = new Font("Segoe UI", Font.PLAIN, 18);
    public static final Font HEADING_FONT = new Font("Georgia", Font.BOLD, 28);
    public static final Font CARD_TITLE_FONT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font BODY_BOLD_FONT = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 15);

    private EcoTheme() {
        // Utility class.
    }

    /** Returns a softer version of a colour for backgrounds. */
    public static Color soften(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
