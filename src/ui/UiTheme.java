package ui;

import javax.swing.UIManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Central visual language for EcoQuest.
 *
 * <p>All colours, fonts, radii and surface helpers live here. Screens use the
 * constants instead of inventing local colours, which keeps the nine screens
 * visually consistent.</p>
 */
public final class UiTheme {

    // ------------------------------------------------------------------
    // Palette - forest greens, fresh mint, warm cream and small water/sun
    // accents. The palette deliberately stays natural rather than clinical.
    // ------------------------------------------------------------------
    public static final Color FOREST_950 = new Color(0x0A2B1D);
    public static final Color FOREST_900 = new Color(0x103D29);
    public static final Color FOREST_850 = new Color(0x155035);
    public static final Color FOREST_800 = new Color(0x1C6442);
    public static final Color FOREST_700 = new Color(0x247A51);
    public static final Color EMERALD = new Color(0x2F9463);
    public static final Color LEAF = new Color(0x62B96A);
    public static final Color LIME = new Color(0xA9D66E);
    public static final Color MINT = new Color(0xE8F6EC);
    public static final Color MINT_DEEP = new Color(0xD5EEDD);
    public static final Color MINT_LINE = new Color(0xCDE5D5);
    public static final Color CREAM = new Color(0xF7FAF2);
    public static final Color PAPER = new Color(0xFFFEFA);
    public static final Color WHITE = Color.WHITE;

    public static final Color INK = new Color(0x15382A);
    public static final Color INK_SOFT = new Color(0x4D6B5B);
    public static final Color MUTED = new Color(0x7C9185);
    public static final Color LINE = new Color(0xDCE9DF);

    public static final Color SKY = new Color(0x2C86C8);
    public static final Color WATER = new Color(0x2D9CB0);
    public static final Color SAND = new Color(0xE8D3A1);
    public static final Color SUN = new Color(0xF3B83F);
    public static final Color GOLD = new Color(0xD3A135);
    public static final Color CORAL = new Color(0xE36F5D);
    public static final Color DANGER = new Color(0xC34D4D);
    public static final Color DANGER_SOFT = new Color(0xFBEAEA);

    public static final Color SHADOW = new Color(12, 58, 34, 28);
    public static final Color SHADOW_STRONG = new Color(12, 58, 34, 52);
    public static final Color OVERLAY = new Color(8, 40, 25, 176);

    // ------------------------------------------------------------------
    // Typography
    // ------------------------------------------------------------------
    public static final String FAMILY = chooseFamily(
            "Segoe UI", "Inter", "Helvetica Neue", "Arial", "SansSerif");

    public static final Font DISPLAY = new Font(FAMILY, Font.BOLD, 54);
    public static final Font HERO = new Font(FAMILY, Font.BOLD, 40);
    public static final Font H1 = new Font(FAMILY, Font.BOLD, 30);
    public static final Font H2 = new Font(FAMILY, Font.BOLD, 22);
    public static final Font H3 = new Font(FAMILY, Font.BOLD, 17);
    public static final Font BODY = new Font(FAMILY, Font.PLAIN, 14);
    public static final Font BODY_BOLD = new Font(FAMILY, Font.BOLD, 14);
    public static final Font SMALL = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font SMALL_BOLD = new Font(FAMILY, Font.BOLD, 12);
    public static final Font TINY = new Font(FAMILY, Font.PLAIN, 11);
    public static final Font TINY_BOLD = new Font(FAMILY, Font.BOLD, 11);
    public static final Font BUTTON = new Font(FAMILY, Font.BOLD, 14);

    // ------------------------------------------------------------------
    // Spacing and radii
    // ------------------------------------------------------------------
    public static final int RADIUS_LARGE = 26;
    public static final int RADIUS = 18;
    public static final int RADIUS_SMALL = 12;
    public static final int PAGE_GAP = 30;

    private UiTheme() {
    }

    private static String chooseFamily(String... candidates) {
        try {
            String[] installed = GraphicsEnvironment
                    .getLocalGraphicsEnvironment()
                    .getAvailableFontFamilyNames();
            for (String candidate : candidates) {
                for (String font : installed) {
                    if (font.equalsIgnoreCase(candidate)) {
                        return font;
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // Headless or restricted environments fall back to the logical font.
        }
        return Font.SANS_SERIF;
    }

    /**
     * Applies a small set of UI defaults so native controls (text fields,
     * scrollbars, dialogs and tooltips) match the custom-painted panels.
     */
    public static void applyGlobalDefaults() {
        UIManager.put("Label.font", BODY);
        UIManager.put("Label.foreground", INK);
        UIManager.put("Panel.background", CREAM);
        UIManager.put("OptionPane.background", PAPER);
        UIManager.put("OptionPane.messageForeground", INK);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", BUTTON);
        UIManager.put("TextField.font", BODY);
        UIManager.put("TextArea.font", BODY);
        UIManager.put("ToolTip.font", SMALL);
        UIManager.put("ToolTip.background", FOREST_950);
        UIManager.put("ToolTip.foreground", WHITE);
        UIManager.put("ToolTip.border", javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("ScrollBar.width", 11);
        UIManager.put("ScrollBar.thumb", MINT_DEEP);
        UIManager.put("ScrollBar.track", new Color(0, 0, 0, 0));
        UIManager.put("ScrollBar.thumbDarkShadow", MINT_DEEP);
        UIManager.put("ScrollBar.thumbHighlight", MINT_DEEP);
        UIManager.put("ScrollBar.thumbShadow", MINT_DEEP);
    }

    /**
     * Paints the soft eco background used behind every screen.
     *
     * @param g2 graphics context
     * @param width component width
     * @param height component height
     */
    public static void paintAppBackground(Graphics2D g2, int width, int height) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setPaint(new GradientPaint(
                0, 0, new Color(0xF2FAF3),
                width, height, new Color(0xFAFCF5)));
        g2.fillRect(0, 0, width, height);

        // Large translucent organic shapes give the background depth without
        // competing with the content.
        g2.setColor(alpha(LIME, 26));
        g2.fill(new Ellipse2D.Double(width * 0.72, -height * 0.25,
                width * 0.55, height * 0.72));
        g2.setColor(alpha(EMERALD, 16));
        g2.fill(new Ellipse2D.Double(-width * 0.18, height * 0.55,
                width * 0.55, height * 0.65));

        // Fine wave lines at the bottom, like flowing water.
        g2.setStroke(new BasicStroke(1.1f));
        for (int i = 0; i < 5; i++) {
            g2.setColor(alpha(FOREST_700, 14 - i * 2));
            int y = (int) (height * 0.78 + i * 16);
            g2.drawArc(-80, y, width + 160, 90, 0, 180);
        }
    }

    /**
     * Paints a rounded paper surface with an optional soft shadow.
     */
    public static void paintSurface(Graphics2D g2,
                                    int x, int y, int width, int height,
                                    int arc, Color fill, Color border,
                                    boolean shadow) {
        if (shadow) {
            for (int i = 5; i >= 1; i--) {
                g2.setColor(alpha(FOREST_950, 4 + (6 - i) * 2));
                g2.fill(new RoundRectangle2D.Double(
                        x - i, y - i + 4, width + i * 2, height + i * 2,
                        arc + i, arc + i));
            }
        }
        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Double(x, y, width, height, arc, arc));
        if (border != null) {
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Double(
                    x + 0.5, y + 0.5, width - 1, height - 1, arc, arc));
        }
    }

    public static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, Math.min(255, alpha)));
    }

    public static Color mix(Color first, Color second, float ratio) {
        float clamped = Math.max(0f, Math.min(1f, ratio));
        int red = Math.round(first.getRed() + (second.getRed() - first.getRed()) * clamped);
        int green = Math.round(first.getGreen() + (second.getGreen() - first.getGreen()) * clamped);
        int blue = Math.round(first.getBlue() + (second.getBlue() - first.getBlue()) * clamped);
        return new Color(red, green, blue);
    }

    /**
     * Colour for a 0-100 environmental-health value.
     */
    public static Color healthColor(int health) {
        if (health >= 75) {
            return EMERALD;
        }
        if (health >= 50) {
            return SUN;
        }
        if (health >= 30) {
            return new Color(0xE08A45);
        }
        return DANGER;
    }

    /**
     * A small leaf application icon drawn with Java2D, so the frontend does not
     * depend on an external icon file.
     */
    public static BufferedImage createAppIcon(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(FOREST_900);
        g2.fillRoundRect(0, 0, size, size, size / 3, size / 3);
        GlyphIcon.paint(g2, GlyphIcon.Glyph.LEAF,
                size * 0.22, size * 0.18, size * 0.58, LIME);
        g2.dispose();
        return image;
    }
}
