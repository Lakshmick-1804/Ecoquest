package ui.screens;

import levels.LevelCatalog;
import missions.MissionResult;
import ui.EcoQuestFrame;
import ui.components.EcoButton;
import utilities.EcoTheme;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Post-mission summary with navigation options.
 */
public class MissionResultsScreen extends BaseScreen {
    private MissionResult result;
    private int levelNumber = 1;
    private List<String> unlockedNames = Collections.emptyList();

    private final EcoButton nextButton;

    public MissionResultsScreen(final EcoQuestFrame frame) {
        super(frame);

        nextButton = new EcoButton("Next Mission");
        nextButton.setBounds(64, 608, 212, 50);
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.goToNextLevel();
            }
        });
        add(nextButton);

        EcoButton retry = new EcoButton("Retry Mission", EcoButton.Style.SECONDARY);
        retry.setBounds(292, 608, 212, 50);
        retry.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.restartLevel();
            }
        });
        add(retry);

        EcoButton world = new EcoButton("World Map", EcoButton.Style.SECONDARY);
        world.setBounds(520, 608, 212, 50);
        world.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.goToWorldMap();
            }
        });
        add(world);

        EcoButton menu = new EcoButton("Main Menu", EcoButton.Style.SECONDARY);
        menu.setBounds(748, 608, 188, 50);
        menu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.quitToMenu();
            }
        });
        add(menu);
    }

    public void showResult(MissionResult result, int levelNumber, List<String> unlockedNames) {
        this.result = result;
        this.levelNumber = levelNumber;
        this.unlockedNames = unlockedNames == null ? Collections.<String>emptyList() : new ArrayList<String>(unlockedNames);

        boolean canAdvance = result != null && result.isWon() && levelNumber < LevelCatalog.COUNT
                && frame.getSession().getUnlockedLevel() >= levelNumber + 1;
        nextButton.setVisible(canAdvance);
        repaint();
    }

    @Override
    public void onShow() {
        if (result != null) {
            boolean canAdvance = result.isWon() && levelNumber < LevelCatalog.COUNT
                    && frame.getSession().getUnlockedLevel() >= levelNumber + 1;
            nextButton.setVisible(canAdvance);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();

        drawTitle(g, "Mission Results", 60, 80, EcoTheme.H1, EcoTheme.FOREST_DARK);

        drawCard(g, 100, 104, 800, 478);

        if (result == null) {
            g.setFont(EcoTheme.BODY);
            g.setColor(EcoTheme.MUTED);
            g.drawString("No mission has been completed yet.", 140, 180);
            g.dispose();
            return;
        }

        boolean won = result.isWon();
        Color statusColor = won ? new Color(46, 130, 68) : new Color(178, 66, 54);

        g.setFont(new Font("Georgia", Font.BOLD, 34));
        g.setColor(statusColor);
        String status = won ? "Mission Complete" : "Mission Failed";
        g.drawString(status, 142, 168);

        g.setFont(EcoTheme.BODY_B);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Level " + levelNumber + "  •  " + result.getLevelName(), 144, 196);

        g.setColor(new Color(224, 234, 216));
        g.fillRect(140, 214, 720, 2);

        drawStatBox(g, 140, 238, 224, 96, "Mission Score", String.valueOf(result.getScore()));
        drawStatBox(g, 388, 238, 224, 96, "Eco Points Earned", String.valueOf(result.getEcoPointsEarned()));
        drawStatBox(g, 636, 238, 224, 96, "Health Remaining", result.getHealth() + "%");

        g.setFont(EcoTheme.BODY_B);
        g.setColor(EcoTheme.FOREST_DARK);
        g.drawString("Summary", 142, 372);

        g.setFont(EcoTheme.BODY);
        g.setColor(EcoTheme.TEXT);
        List<String> lines = wrap(result.getSummary(), g.getFontMetrics(), 700);
        int y = 396;
        for (int i = 0; i < Math.min(3, lines.size()); i++) {
            g.drawString(lines.get(i), 142, y);
            y += 22;
        }

        if (!unlockedNames.isEmpty()) {
            g.setColor(new Color(252, 244, 214));
            g.fillRoundRect(140, 456, 720, 50, 14, 14);
            g.setColor(new Color(186, 142, 52));
            g.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g.drawString("ACHIEVEMENT UNLOCKED", 158, 476);
            g.setColor(new Color(92, 76, 34));
            g.setFont(EcoTheme.BODY);
            g.drawString(join(unlockedNames), 158, 496);
        }

        // Total eco points footer
        g.setFont(EcoTheme.SMALL);
        g.setColor(EcoTheme.MUTED);
        String total = "Total eco-points: " + frame.getSession().getProfile().getTotalEcoPoints();
        FontMetrics fm = g.getFontMetrics();
        g.drawString(total, 880 - fm.stringWidth(total), 574);

        g.dispose();
    }

    private void drawStatBox(Graphics2D g, int x, int y, int w, int h, String label, String value) {
        g.setColor(new Color(234, 242, 226));
        g.fillRoundRect(x, y, w, h, 16, 16);
        g.setColor(new Color(206, 222, 198));
        g.drawRoundRect(x, y, w, h, 16, 16);

        g.setFont(new Font("Segoe UI", Font.BOLD, 30));
        g.setColor(new Color(38, 92, 56));
        g.drawString(value, x + 20, y + 48);

        g.setFont(EcoTheme.SMALL);
        g.setColor(EcoTheme.MUTED);
        g.drawString(label, x + 20, y + 74);
    }

    private String join(List<String> names) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) sb.append("  •  ");
            sb.append(names.get(i));
        }
        return sb.toString();
    }

    private List<String> wrap(String text, FontMetrics fm, int maxWidth) {
        List<String> result = new ArrayList<String>();
        if (text == null) return result;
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
