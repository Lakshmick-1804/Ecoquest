package ui.components;

import utilities.EcoTheme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Factory/helpers for styled Swing buttons so screens stay visually consistent.
 */
public final class EcoButton {

    private EcoButton() {
    }

    public static JButton primary(String text) {
        return create(text, EcoTheme.FOREST, Color.WHITE, EcoTheme.FOREST_DARK);
    }

    public static JButton secondary(String text) {
        return create(text, EcoTheme.MOSS, EcoTheme.FOREST_DARK, new Color(186, 216, 181));
    }

    public static JButton danger(String text) {
        return create(text, new Color(194, 88, 72), Color.WHITE, new Color(160, 60, 48));
    }

    public static JButton ghost(String text) {
        JButton button = create(text, new Color(255, 255, 255, 210), EcoTheme.FOREST_DARK, new Color(210, 225, 210));
        return button;
    }

    private static JButton create(String text, Color bg, Color fg, Color hoverBg) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getModel().isPressed() ? hoverBg.darker()
                        : (getModel().isRollover() ? hoverBg : bg);
                if (!isEnabled()) {
                    fill = new Color(205, 212, 205);
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(EcoTheme.BUTTON_FONT);
        button.setForeground(fg);
        button.setBackground(bg);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(10, 18, 10, 18));
        button.setPreferredSize(new Dimension(Math.max(140, button.getPreferredSize().width + 24), 42));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.repaint();
            }
        });
        return button;
    }

    public static void styleAsCardAction(JButton button) {
        button.setFont(EcoTheme.SMALL_FONT);
        button.setPreferredSize(new Dimension(120, 36));
    }
}
