package ui.components;

import utilities.EcoTheme;

import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Flat, rounded button used across the EcoQuest menus.
 */
public class EcoButton extends JButton {
    public enum Style { PRIMARY, SECONDARY, DANGER, GOLD }

    private final Style style;

    public EcoButton(String text) {
        this(text, Style.PRIMARY);
    }

    public EcoButton(String text, Style style) {
        super(text);
        this.style = style;
        setFont(new Font("Segoe UI", Font.BOLD, 16));
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int arc = 18;

        Color base = baseColor();
        boolean hover = getModel().isRollover() && isEnabled();
        boolean pressed = getModel().isPressed() && isEnabled();
        if (!isEnabled()) base = new Color(150, 160, 150);
        else if (pressed) base = base.darker();
        else if (hover) base = base.brighter();

        g.setColor(new Color(0, 0, 0, 40));
        g.fillRoundRect(2, 4, w - 4, h - 4, arc, arc);

        g.setColor(base);
        g.fillRoundRect(0, 0, w - 2, h - 4, arc, arc);

        if (hover && isEnabled()) {
            g.setColor(new Color(255, 255, 255, 45));
            g.fillRoundRect(4, 3, w - 10, h / 2 - 2, arc, arc);
        }

        g.setColor(base.darker());
        g.setStroke(new BasicStroke(1.4f));
        g.drawRoundRect(0, 0, w - 2, h - 4, arc, arc);

        g.setFont(getFont());
        g.setColor(isEnabled() ? getForeground() : new Color(245, 245, 245));
        java.awt.FontMetrics fm = g.getFontMetrics();
        String text = getText();
        int tx = w / 2 - fm.stringWidth(text) / 2;
        int ty = (h - 4) / 2 + fm.getAscent() / 2 - 1;
        g.drawString(text, tx, ty);
        g.dispose();
    }

    private Color baseColor() {
        switch (style) {
            case SECONDARY: return EcoTheme.FOREST;
            case DANGER: return EcoTheme.DANGER;
            case GOLD: return new Color(200, 156, 58);
            case PRIMARY:
            default: return new Color(64, 132, 86);
        }
    }
}
