package ui.components;

import utilities.EcoTheme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * A simple rounded card panel used across the UI.
 */
@SuppressWarnings({"serial", "this-escape"})
public class RoundedPanel extends JPanel {

    private Color backgroundColor;
    private Color borderColor;
    private int arc;

    public RoundedPanel(LayoutManager layout, Color backgroundColor, Color borderColor, int arc) {
        super(layout);
        this.backgroundColor = backgroundColor;
        this.borderColor = borderColor;
        this.arc = arc;
        setOpaque(false);
    }

    public RoundedPanel(LayoutManager layout) {
        this(layout, EcoTheme.WHITE, new Color(220, 232, 221), 24);
    }

    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public Dimension getPreferredSize() {
        return super.getPreferredSize();
    }
}
