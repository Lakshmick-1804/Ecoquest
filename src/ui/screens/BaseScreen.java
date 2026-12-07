package ui.screens;

import ui.EcoQuestFrame;
import utilities.EcoTheme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Shared scenic background and painting helpers for menu screens.
 */
public abstract class BaseScreen extends JPanel {
    protected final EcoQuestFrame frame;

    protected BaseScreen(EcoQuestFrame frame) {
        this.frame = frame;
        setLayout(null);
        setPreferredSize(new Dimension(EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT));
        setOpaque(true);
    }

    public void onShow() {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        paintScene(g, getWidth(), getHeight());
        g.dispose();
    }

    protected void paintScene(Graphics2D g, int w, int h) {
        g.setPaint(new GradientPaint(0, 0, new Color(168, 214, 232), 0, h * 0.66f, new Color(230, 242, 212)));
        g.fillRect(0, 0, w, h);

        // Sun
        g.setColor(new Color(255, 248, 214, 90));
        g.fillOval(w - 235, 32, 170, 170);
        g.setColor(new Color(255, 244, 196));
        g.fillOval(w - 205, 62, 110, 110);

        // Clouds
        g.setColor(new Color(255, 255, 255, 120));
        g.fillOval(110, 86, 150, 44);
        g.fillOval(160, 66, 90, 56);
        g.fillOval(520, 52, 120, 38);
        g.fillOval(562, 38, 74, 44);

        // Distant hills
        g.setColor(new Color(138, 186, 128));
        g.fillOval(-160, (int) (h * 0.52), 560, 300);
        g.fillOval(360, (int) (h * 0.48), 620, 330);
        g.fillOval(760, (int) (h * 0.55), 420, 260);

        // Ground
        g.setColor(new Color(104, 166, 100));
        g.fillRect(0, (int) (h * 0.66), w, h);
        g.setColor(new Color(92, 152, 90));
        g.fillRect(0, (int) (h * 0.66) + 24, w, h);

        // Tree line
        drawTree(g, 44, h - 150, 1.1);
        drawTree(g, 118, h - 120, 0.85);
        drawTree(g, 864, h - 160, 1.15);
        drawTree(g, 934, h - 118, 0.8);

        // Pond bottom-left
        g.setColor(new Color(92, 158, 204, 170));
        g.fillOval(-90, h - 96, 300, 110);
        g.setColor(new Color(255, 255, 255, 70));
        g.drawArc(-40, h - 70, 180, 36, 10, 150);

        // Floating leaves
        g.setColor(new Color(96, 168, 92, 160));
        g.fillOval(w - 340, 250, 16, 9);
        g.fillOval(250, 210, 14, 8);
        g.fillOval(w - 170, 360, 12, 7);
    }

    protected void drawTree(Graphics2D g, int x, int y, double scale) {
        int trunkH = (int) (52 * scale);
        int trunkW = (int) (12 * scale);
        g.setColor(new Color(112, 82, 52));
        g.fillRoundRect(x - trunkW / 2, y - trunkH, trunkW, trunkH, 4, 4);
        g.setColor(new Color(58, 126, 66));
        g.fillOval(x - (int) (34 * scale), y - trunkH - (int) (34 * scale), (int) (68 * scale), (int) (54 * scale));
        g.setColor(new Color(76, 148, 82));
        g.fillOval(x - (int) (26 * scale), y - trunkH - (int) (48 * scale), (int) (52 * scale), (int) (44 * scale));
    }

    protected void drawTitle(Graphics2D g, String title, int x, int y, Font font, Color color) {
        g.setFont(font);
        g.setColor(new Color(20, 52, 34, 70));
        g.drawString(title, x + 3, y + 3);
        g.setColor(color);
        g.drawString(title, x, y);
    }

    protected void drawSubtitle(Graphics2D g, String text, int x, int y, int width) {
        g.setFont(EcoTheme.BODY);
        g.setColor(new Color(38, 62, 46));
        FontMetrics fm = g.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (int i = 0; i < words.length; i++) {
            String candidate = line.length() == 0 ? words[i] : line + " " + words[i];
            if (fm.stringWidth(candidate) > width && line.length() > 0) {
                g.drawString(line.toString(), x, lineY);
                line = new StringBuilder(words[i]);
                lineY += 22;
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) g.drawString(line.toString(), x, lineY);
    }

    protected void drawCard(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 40));
        g.fillRoundRect(x + 3, y + 5, w, h, 24, 24);
        g.setColor(new Color(252, 250, 242, 246));
        g.fillRoundRect(x, y, w, h, 24, 24);
        g.setColor(new Color(96, 154, 104));
        g.setStroke(new BasicStroke(1.6f));
        g.drawRoundRect(x, y, w, h, 24, 24);
        g.setStroke(new BasicStroke(1f));
    }

    protected void drawChip(Graphics2D g, String text, int x, int y, Color color) {
        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 28;
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 48));
        g.fillRoundRect(x, y, w, 30, 15, 15);
        g.setColor(color);
        g.drawRoundRect(x, y, w, 30, 15, 15);
        g.drawString(text, x + 14, y + 20);
    }
}
