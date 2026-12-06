package ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Rounded progress bar used for scores, energy, mission completion and
 * environmental health.
 */
public class EcoProgressBar extends JComponent {

    private int maximum = 100;
    private int value;
    private Color startColor = UiTheme.EMERALD;
    private Color endColor = UiTheme.LEAF;
    private Color trackColor = UiTheme.MINT_DEEP;
    private String caption = "";
    private boolean showText = true;

    public EcoProgressBar() {
        setOpaque(false);
    }

    public EcoProgressBar(int maximum, int value) {
        this();
        this.maximum = Math.max(1, maximum);
        this.value = value;
    }

    public void setMaximum(int maximum) {
        this.maximum = Math.max(1, maximum);
        repaint();
    }

    public void setValue(int value) {
        this.value = value;
        repaint();
    }

    public int getValue() {
        return value;
    }

    public void setColors(Color startColor, Color endColor) {
        this.startColor = startColor;
        this.endColor = endColor;
        repaint();
    }

    public void setTrackColor(Color trackColor) {
        this.trackColor = trackColor;
        repaint();
    }

    public void setCaption(String caption) {
        this.caption = caption == null ? "" : caption;
        repaint();
    }

    public void setShowText(boolean showText) {
        this.showText = showText;
        repaint();
    }

    public void setHealthValue(int health) {
        this.maximum = 100;
        this.value = health;
        this.startColor = UiTheme.healthColor(health);
        this.endColor = UiTheme.mix(UiTheme.healthColor(health), UiTheme.LIME, 0.35f);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(160, 24);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int barHeight = Math.min(height, 24);
        int y = (height - barHeight) / 2;
        int arc = barHeight;

        g2.setColor(trackColor);
        g2.fill(new RoundRectangle2D.Double(0, y, width - 1, barHeight - 1, arc, arc));

        double ratio = Math.max(0, Math.min(1, (double) value / (double) maximum));
        int fillWidth = (int) Math.round((width - 1) * ratio);
        if (fillWidth > 0) {
            g2.setPaint(new GradientPaint(0, y, startColor, width, y, endColor));
            g2.fill(new RoundRectangle2D.Double(0, y, Math.max(fillWidth, barHeight),
                    barHeight - 1, arc, arc));
        }

        if (showText) {
            String percent = (int) Math.round(ratio * 100) + "%";
            String left = caption.isEmpty() ? "" : caption;
            g2.setFont(UiTheme.TINY_BOLD);
            FontMetrics metrics = g2.getFontMetrics();
            int baseline = y + (barHeight - metrics.getHeight()) / 2 + metrics.getAscent();

            Color textColor = ratio > 0.55 ? UiTheme.WHITE : UiTheme.INK;
            g2.setColor(textColor);
            if (!left.isEmpty()) {
                g2.drawString(left, 10, baseline);
            }
            int percentWidth = metrics.stringWidth(percent);
            g2.drawString(percent, width - percentWidth - 10, baseline);
        }

        g2.dispose();
    }
}
