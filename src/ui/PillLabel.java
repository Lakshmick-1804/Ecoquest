package ui;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Small rounded status pill used for tags such as "Preferred", "Easy",
 * "Locked" and "Completed".
 */
public class PillLabel extends JLabel {

    private Color pillColor;
    private final int padX;
    private final int padY;
    private final int arc;

    public PillLabel(String text, Color pillColor, Color textColor) {
        this(text, pillColor, textColor, 10, 5, 12);
    }

    public PillLabel(String text, Color pillColor, Color textColor,
                     int padX, int padY, int arc) {
        super(text);
        this.pillColor = pillColor;
        this.padX = padX;
        this.padY = padY;
        this.arc = arc;
        setForeground(textColor);
        setFont(UiTheme.TINY_BOLD);
        setOpaque(false);
    }

    public void setPillColor(Color pillColor) {
        this.pillColor = pillColor;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics metrics = getFontMetrics(getFont());
        return new Dimension(metrics.stringWidth(getText()) + padX * 2 + 2,
                metrics.getHeight() + padY * 2);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(pillColor);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1,
                arc, arc));
        g2.dispose();
        super.paintComponent(graphics);
    }
}
