package ui;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom-painted Swing button with the EcoQuest visual language.
 *
 * <p>Variants let screens express hierarchy without extra styling code:
 * primary actions, secondary cards, quiet navigation, danger actions and
 * sunlight accents.</p>
 */
public class EcoButton extends JButton {

    public enum Variant {
        PRIMARY, SECONDARY, GHOST, DARK, DANGER, SUN, LINK
    }

    private final Variant variant;
    private GlyphIcon.Glyph glyph;
    private boolean active;

    public EcoButton(String text) {
        this(text, Variant.PRIMARY);
    }

    public EcoButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        setFont(UiTheme.BUTTON);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new java.awt.Insets(0, 0, 0, 0));
    }

    public EcoButton(String text, Variant variant, GlyphIcon.Glyph glyph) {
        this(text, variant);
        this.glyph = glyph;
    }

    public void setGlyph(GlyphIcon.Glyph glyph) {
        this.glyph = glyph;
        repaint();
    }

    public void setActive(boolean active) {
        this.active = active;
        repaint();
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics metrics = getFontMetrics(getFont());
        int textWidth = getText() == null ? 0 : metrics.stringWidth(getText());
        int iconWidth = glyph == null ? 0 : 18;
        int gap = glyph == null || getText() == null || getText().isEmpty() ? 0 : 8;
        int width = Math.max(48, textWidth + iconWidth + gap + 36);
        return new Dimension(width, 44);
    }

    /**
     * Swing caches the default button minimum/maximum size before
     * {@link #setFont(Font)} runs in the constructor. Those cached values use
     * the old, narrower font, so BoxLayout constrains the button and clips the
     * real label. Report sizes based on the current font instead, while still
     * honoring an explicitly assigned maximum (used by full-width buttons).
     */
    @Override
    public Dimension getMinimumSize() {
        return isMinimumSizeSet() ? super.getMinimumSize() : getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return isMaximumSizeSet() ? super.getMaximumSize() : getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int arc = Math.min(16, height);
        boolean hover = getModel().isRollover() && isEnabled();
        boolean down = getModel().isArmed() && getModel().isPressed() && isEnabled();

        Color fill = fillColor(hover, down);
        Color border = borderColor(hover);
        Color foreground = foregroundColor();

        if (variant == Variant.PRIMARY || variant == Variant.SUN) {
            g2.setColor(UiTheme.alpha(UiTheme.FOREST_950, 22));
            g2.fill(new RoundRectangle2D.Double(1, 3, width - 2, height - 3,
                    arc, arc));
        }

        if (fill != null) {
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Double(0, 0, width - 1, height - 2,
                    arc, arc));
        }

        if (border != null) {
            g2.setColor(border);
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, width - 2, height - 3,
                    arc, arc));
        }

        if (hasFocus()) {
            g2.setColor(UiTheme.alpha(UiTheme.EMERALD, 150));
            g2.draw(new RoundRectangle2D.Double(2.5, 2.5, width - 6, height - 7,
                    arc, arc));
        }

        FontMetrics metrics = g2.getFontMetrics(getFont());
        String text = getText() == null ? "" : getText();
        int iconWidth = glyph == null ? 0 : 18;
        int gap = glyph == null || text.isEmpty() ? 0 : 8;
        int contentWidth = iconWidth + gap + metrics.stringWidth(text);
        int startX = Math.max(10, (width - contentWidth) / 2);

        if (glyph != null) {
            int iconY = (height - 2 - 18) / 2;
            GlyphIcon.paint(g2, glyph, startX, iconY, 18, foreground);
        }

        if (!text.isEmpty()) {
            g2.setColor(foreground);
            g2.setFont(getFont());
            int baseline = (height - 2 - metrics.getHeight()) / 2
                    + metrics.getAscent();
            g2.drawString(text, startX + iconWidth + gap, baseline);
        }

        g2.dispose();
    }

    private Color fillColor(boolean hover, boolean down) {
        if (!isEnabled()) {
            if (variant == Variant.GHOST || variant == Variant.LINK) {
                return null;
            }
            return new Color(0xE3EDE6);
        }
        if (down) {
            switch (variant) {
                case PRIMARY:
                    return UiTheme.FOREST_950;
                case SUN:
                    return new Color(0xD89A22);
                case DANGER:
                    return UiTheme.DANGER;
                case DARK:
                    return Color.BLACK;
                case SECONDARY:
                    return UiTheme.MINT_DEEP;
                case GHOST:
                case LINK:
                    return UiTheme.MINT;
                default:
                    return UiTheme.MINT_DEEP;
            }
        }
        if (variant == Variant.PRIMARY) {
            return hover ? UiTheme.FOREST_800 : UiTheme.FOREST_700;
        }
        if (variant == Variant.SUN) {
            return hover ? new Color(0xE9AA30) : UiTheme.SUN;
        }
        if (variant == Variant.DARK) {
            return hover ? UiTheme.FOREST_800 : UiTheme.FOREST_900;
        }
        if (variant == Variant.DANGER) {
            if (down) {
                return UiTheme.DANGER;
            }
            return hover ? new Color(0xF7DCDC) : UiTheme.PAPER;
        }
        if (variant == Variant.SECONDARY) {
            if (active) {
                return UiTheme.MINT;
            }
            return hover ? UiTheme.MINT : UiTheme.PAPER;
        }
        if (variant == Variant.GHOST || variant == Variant.LINK) {
            return hover || active ? UiTheme.alpha(UiTheme.MINT_DEEP, 160) : null;
        }
        return UiTheme.PAPER;
    }

    private Color borderColor(boolean hover) {
        if (!isEnabled()) {
            return variant == Variant.GHOST || variant == Variant.LINK
                    ? null : UiTheme.LINE;
        }
        switch (variant) {
            case PRIMARY:
            case DARK:
            case SUN:
                return null;
            case DANGER:
                return UiTheme.alpha(UiTheme.DANGER, 130);
            case GHOST:
            case LINK:
                return null;
            default:
                return active ? UiTheme.EMERALD : (hover ? UiTheme.EMERALD : UiTheme.LINE);
        }
    }

    private Color foregroundColor() {
        if (!isEnabled()) {
            return UiTheme.MUTED;
        }
        switch (variant) {
            case PRIMARY:
            case DARK:
            case SUN:
                return UiTheme.WHITE;
            case DANGER:
                return getModel().isPressed() && getModel().isArmed()
                        ? UiTheme.WHITE : UiTheme.DANGER;
            case LINK:
                return UiTheme.FOREST_700;
            default:
                return UiTheme.FOREST_800;
        }
    }
}
