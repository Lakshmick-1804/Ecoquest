package ui.screens;

import levels.LevelCatalog;
import ui.EcoQuestFrame;
import ui.components.EcoButton;
import utilities.EcoTheme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Level/world selection with unlock progression.
 */
public class WorldSelectionScreen extends BaseScreen {
    private final List<LevelCard> cards = new ArrayList<LevelCard>();

    public WorldSelectionScreen(final EcoQuestFrame frame) {
        super(frame);

        int[] xs = {60, 520};
        int[] ys = {150, 388};
        for (int i = 1; i <= LevelCatalog.COUNT; i++) {
            int index = i - 1;
            LevelCard card = new LevelCard(frame, i);
            card.setBounds(xs[index % 2], ys[index / 2], 420, 220);
            add(card);
            cards.add(card);
        }

        EcoButton back = new EcoButton("Back", EcoButton.Style.SECONDARY);
        back.setBounds(60, 638, 140, 42);
        back.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showScreen("menu");
            }
        });
        add(back);
    }

    @Override
    public void onShow() {
        for (LevelCard card : cards) card.refresh();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();

        drawTitle(g, "Choose Your Mission", 60, 84, EcoTheme.H1, EcoTheme.FOREST_DARK);
        g.setFont(EcoTheme.BODY);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Complete a mission to unlock the next environment.", 62, 114);

        g.setFont(EcoTheme.SMALL);
        g.setColor(new Color(44, 76, 52));
        String progress = "Worlds unlocked: " + frame.getSession().getUnlockedLevel() + " / 4";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(progress, 940 - fm.stringWidth(progress), 84);

        g.dispose();
    }

    private class LevelCard extends JPanel {
        private final EcoQuestFrame frame;
        private final int levelNumber;
        private final EcoButton play;

        LevelCard(final EcoQuestFrame frame, final int levelNumber) {
            this.frame = frame;
            this.levelNumber = levelNumber;
            setLayout(null);
            setOpaque(false);

            play = new EcoButton("Play");
            play.setBounds(276, 150, 120, 40);
            play.setFont(new Font("Segoe UI", Font.BOLD, 14));
            play.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    frame.startLevel(levelNumber);
                }
            });
            add(play);
        }

        void refresh() {
            boolean unlocked = frame.getSession().isLevelUnlocked(levelNumber);
            play.setEnabled(unlocked);
            play.setText(unlocked ? "Play" : "Locked");
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Color accent = LevelCatalog.accent(levelNumber);
            boolean unlocked = frame.getSession().isLevelUnlocked(levelNumber);

            g.setColor(new Color(0, 0, 0, 38));
            g.fillRoundRect(3, 5, w, h, 24, 24);
            g.setColor(new Color(252, 250, 242, 246));
            g.fillRoundRect(0, 0, w, h, 24, 24);

            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), unlocked ? 255 : 120));
            g.fillRoundRect(0, 0, w, 6, 6, 6);

            g.setColor(unlocked ? accent : new Color(176, 184, 174));
            g.setStroke(new BasicStroke(1.6f));
            g.drawRoundRect(0, 0, w - 1, h - 1, 24, 24);

            if (!unlocked) {
                g.setColor(new Color(245, 242, 232, 150));
                g.fillRoundRect(0, 0, w, h, 24, 24);
            }

            g.setColor(unlocked ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40) : new Color(210, 216, 206));
            g.fillOval(22, 20, 56, 56);
            g.setColor(unlocked ? accent : new Color(150, 158, 148));
            g.fillOval(22, 20, 56, 56);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 26));
            String icon = LevelCatalog.icon(levelNumber);
            FontMetrics ifm = g.getFontMetrics();
            g.drawString(icon, 22 + 28 - ifm.stringWidth(icon) / 2, 20 + 38);

            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.setColor(unlocked ? new Color(70, 100, 76) : new Color(130, 138, 128));
            g.drawString("MISSION " + levelNumber, 94, 38);

            g.setFont(EcoTheme.H2);
            g.setColor(unlocked ? EcoTheme.FOREST_DARK : new Color(120, 126, 118));
            g.drawString(LevelCatalog.title(levelNumber), 94, 64);

            g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g.setColor(unlocked ? new Color(74, 88, 76) : new Color(146, 152, 142));
            List<String> lines = wrap(LevelCatalog.tagline(levelNumber), g.getFontMetrics(), 366);
            int y = 102;
            int maxLines = Math.min(3, lines.size());
            for (int i = 0; i < maxLines; i++) {
                g.drawString(lines.get(i), 24, y);
                y += 17;
            }

            // Objective chip
            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            String summary = LevelCatalog.objectiveSummary(levelNumber);
            FontMetrics sfm = g.getFontMetrics();
            int chipW = sfm.stringWidth(summary) + 24;
            g.setColor(unlocked ? new Color(228, 238, 220) : new Color(238, 238, 232));
            g.fillRoundRect(24, 160, chipW, 26, 13, 13);
            g.setColor(unlocked ? new Color(62, 112, 72) : new Color(150, 156, 146));
            g.drawString(summary, 36, 178);

            if (!unlocked) {
                g.setFont(EcoTheme.SMALL);
                g.setColor(new Color(120, 128, 118));
                g.drawString("Complete mission " + (levelNumber - 1) + " to unlock", 24, 206);
            }

            g.dispose();
        }

        private List<String> wrap(String text, FontMetrics fm, int maxWidth) {
            List<String> result = new ArrayList<String>();
            StringBuilder current = new StringBuilder();
            String[] words = text.split(" ");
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
    }
}
