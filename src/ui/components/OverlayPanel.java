package ui.components;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Managed modal overlay: dims the whole screen, draws a centred card above the
 * game artwork and blocks interaction with everything underneath. Screens add
 * their own action buttons as children of this panel so those buttons are also
 * painted above the dimmed board.
 */
public class OverlayPanel extends JPanel {
    private static final int DESIGN_WIDTH = 1000;
    private static final int DESIGN_HEIGHT = 700;

    private String title = "";
    private String subtitle = "";
    private String footer = "";
    private List<String> lines = Collections.emptyList();
    private Color accent = new Color(66, 138, 82);
    private int cardWidth = 520;
    private int cardHeight = 380;

    public OverlayPanel() {
        setLayout(null);
        setOpaque(false);
        setVisible(false);
        addMouseListener(new MouseAdapter() { });
        addMouseMotionListener(new MouseMotionAdapter() { });
    }

    public void showOverlay(String title, String subtitle, List<String> lines,
                            String footer, Color accent, int cardWidth, int cardHeight) {
        this.title = title == null ? "" : title;
        this.subtitle = subtitle == null ? "" : subtitle;
        this.lines = lines == null ? new ArrayList<String>() : new ArrayList<String>(lines);
        this.footer = footer == null ? "" : footer;
        this.accent = accent == null ? new Color(66, 138, 82) : accent;
        this.cardWidth = Math.max(360, Math.min(DESIGN_WIDTH - 80, cardWidth));
        this.cardHeight = Math.max(220, Math.min(DESIGN_HEIGHT - 80, cardHeight));
        setVisible(true);
        Container parent = getParent();
        if (parent != null) parent.setComponentZOrder(this, 0);
        repaint();
    }

    public void hideOverlay() {
        setVisible(false);
    }

    public int getCardWidth() { return cardWidth; }
    public int getCardHeight() { return cardHeight; }
    public int getCardX() { return (DESIGN_WIDTH - cardWidth) / 2; }
    public int getCardY() { return (DESIGN_HEIGHT - cardHeight) / 2; }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.scale(getWidth() / (double) DESIGN_WIDTH, getHeight() / (double) DESIGN_HEIGHT);

        g.setColor(new Color(12, 24, 17, 190));
        g.fillRect(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);

        int x = getCardX();
        int y = getCardY();
        g.setColor(new Color(0, 0, 0, 70));
        g.fillRoundRect(x + 4, y + 7, cardWidth, cardHeight, 22, 22);
        g.setColor(new Color(252, 250, 242));
        g.fillRoundRect(x, y, cardWidth, cardHeight, 22, 22);
        g.setColor(accent);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x, y, cardWidth, cardHeight, 22, 22);
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40));
        g.fillRoundRect(x, y, cardWidth, 74, 22, 22);

        int pad = 28;
        g.setFont(new Font("Georgia", Font.BOLD, 28));
        g.setColor(accent.darker());
        g.drawString(fit(title, g.getFontMetrics(), cardWidth - pad * 2), x + pad, y + 42);

        g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.setColor(new Color(76, 92, 78));
        g.drawString(fit(subtitle, g.getFontMetrics(), cardWidth - pad * 2), x + pad, y + 66);

        g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        int lineY = y + 106;
        int maxY = y + cardHeight - 106;
        int textMaxW = cardWidth - pad * 2;
        FontMetrics lineFm = g.getFontMetrics();
        for (int i = 0; i < lines.size() && lineY <= maxY; i++) {
            boolean alert = i == 0 && lines.get(i).startsWith("!");
            g.setColor(alert ? new Color(166, 72, 58) : new Color(48, 64, 52));
            String line = lines.get(i);
            if (line.startsWith("!")) line = line.substring(1);
            List<String> wrapped = wrapText(line, lineFm, textMaxW);
            for (int wIdx = 0; wIdx < wrapped.size() && lineY <= maxY; wIdx++) {
                g.drawString(wrapped.get(wIdx), x + pad, lineY);
                lineY += 20;
            }
            lineY += 2;
        }

        if (footer != null && !footer.isEmpty()) {
            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g.setColor(new Color(112, 124, 112));
            g.drawString(fit(footer, g.getFontMetrics(), cardWidth - pad * 2),
                    x + pad, y + cardHeight - 18);
        }
        g.dispose();
    }

    private List<String> wrapText(String text, FontMetrics fm, int maxWidth) {
        List<String> result = new ArrayList<String>();
        if (text == null || text.isEmpty()) return result;
        String[] words = text.split(" ");
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String candidate = current.length() == 0 ? words[i] : current + " " + words[i];
            if (fm.stringWidth(candidate) > maxWidth && current.length() > 0) {
                result.add(current.toString());
                current = new StringBuilder(words[i]);
            } else {
                current = new StringBuilder(candidate);
            }
        }
        if (current.length() > 0) result.add(current.toString());
        return result;
    }

    private String fit(String text, FontMetrics fm, int maxWidth) {
        if (text == null) return "";
        if (fm.stringWidth(text) <= maxWidth) return text;
        String ellipsis = "...";
        int end = text.length();
        while (end > 0 && fm.stringWidth(text.substring(0, end) + ellipsis) > maxWidth) {
            end--;
        }
        return text.substring(0, end) + ellipsis;
    }
}
