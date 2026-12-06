package ui;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

/**
 * A rounded, optionally shadowed surface used for cards and panels.
 */
public class RoundedPanel extends JPanel {

    private Color panelColor;
    private Color borderColor;
    private int arc;
    private boolean shadow;

    public RoundedPanel() {
        this(new BorderLayout(), UiTheme.PAPER, UiTheme.LINE, UiTheme.RADIUS, true);
    }

    public RoundedPanel(LayoutManager layout) {
        this(layout, UiTheme.PAPER, UiTheme.LINE, UiTheme.RADIUS, true);
    }

    public RoundedPanel(Color panelColor, int arc) {
        this(new BorderLayout(), panelColor, null, arc, false);
    }

    public RoundedPanel(Color panelColor, int arc, boolean shadow) {
        this(new BorderLayout(), panelColor, null, arc, shadow);
    }

    public RoundedPanel(Color panelColor, Color borderColor, int arc, boolean shadow) {
        this(new BorderLayout(), panelColor, borderColor, arc, shadow);
    }

    public RoundedPanel(LayoutManager layout, Color panelColor,
                        Color borderColor, int arc, boolean shadow) {
        super(layout);
        this.panelColor = panelColor;
        this.borderColor = borderColor;
        this.arc = arc;
        this.shadow = shadow;
        setOpaque(false);
    }

    public void setPanelColor(Color panelColor) {
        this.panelColor = panelColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setArc(int arc) {
        this.arc = arc;
        repaint();
    }

    public void setShadow(boolean shadow) {
        this.shadow = shadow;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        int width = getWidth();
        int height = getHeight();
        UiTheme.paintSurface(g2, 0, 0, width - 1, height - 1,
                arc, panelColor, borderColor, shadow);
        g2.dispose();
    }
}
