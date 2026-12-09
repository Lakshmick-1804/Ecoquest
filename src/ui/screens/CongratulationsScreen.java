package ui.screens;

import achievements.Achievement;
import game.GameSession;
import levels.LevelCatalog;
import player.PlayerProfile;
import ui.EcoQuestFrame;
import ui.components.EcoButton;
import utilities.EcoTheme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Full-screen celebration shown when the fourth world is completed.
 */
public class CongratulationsScreen extends BaseScreen {

    public CongratulationsScreen(final EcoQuestFrame frame) {
        super(frame);

        EcoButton replay = new EcoButton("Replay a World", EcoButton.Style.SECONDARY);
        replay.setBounds(60, 628, 190, 48);
        replay.setFont(new Font("Segoe UI", Font.BOLD, 14));
        replay.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.goToWorldMap();
            }
        });
        add(replay);

        EcoButton playAgain = new EcoButton("Play All Worlds Again", EcoButton.Style.GOLD);
        playAgain.setBounds(262, 628, 250, 48);
        playAgain.setFont(new Font("Segoe UI", Font.BOLD, 14));
        playAgain.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.confirmPlayAllWorldsAgain();
            }
        });
        add(playAgain);

        EcoButton menu = new EcoButton("Main Menu", EcoButton.Style.SECONDARY);
        menu.setBounds(524, 628, 170, 48);
        menu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        menu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.quitToMenu();
            }
        });
        add(menu);

        EcoButton exit = new EcoButton("Exit Game", EcoButton.Style.DANGER);
        exit.setBounds(706, 628, 170, 48);
        exit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        exit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.exitGame();
            }
        });
        add(exit);
    }

    @Override
    public void onShow() {
        repaint();
    }

    @Override
    protected void paintDesign(Graphics2D g) {
        GameSession session = frame.getSession();
        PlayerProfile profile = session.getProfile();
        String name = profile.getName();

        drawTitle(g, "Congratulations, " + fit(name, g.getFontMetrics(EcoTheme.H1), 820) + "!",
                60, 72, EcoTheme.H1, new Color(30, 84, 52));
        g.setFont(new Font("Segoe UI", Font.BOLD, 15));
        g.setColor(new Color(44, 92, 58));
        g.drawString("You completed all four EcoQuest worlds and became an EcoQuest Champion! Thank you for protecting the environment.",
                62, 102);

        drawWorldCard(g, session);
        drawAchievementCard(g, session, profile);

        g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g.setColor(new Color(60, 84, 66));
        g.drawString("Progress is saved automatically when a mission finishes. "
                        + "Replaying a world never erases your completion record.",
                62, 622);
    }

    private void drawWorldCard(Graphics2D g, GameSession session) {
        int x = 60;
        int y = 126;
        int w = 600;
        int h = 478;
        drawCard(g, x, y, w, h);

        g.setColor(new Color(64, 140, 82));
        g.fillRoundRect(x + 24, y + 22, 552, 38, 12, 12);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g.drawString("FOUR-WORLD JOURNEY COMPLETE", x + 42, y + 47);
        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String journeys = "Journeys completed: " + session.getJourneyCompletions();
        g.drawString(journeys, x + w - 40 - g.getFontMetrics().stringWidth(journeys), y + 46);

        int rowY = y + 82;
        for (int i = 1; i <= LevelCatalog.COUNT; i++) {
            boolean complete = session.isLevelCompleted(i);
            g.setColor(complete ? new Color(238, 249, 232) : new Color(248, 249, 244));
            g.fillRoundRect(x + 24, rowY, 552, 62, 12, 12);
            g.setColor(complete ? new Color(126, 190, 132) : new Color(210, 220, 206));
            g.drawRoundRect(x + 24, rowY, 552, 62, 12, 12);

            g.setColor(LevelCatalog.accent(i));
            g.fillOval(x + 38, rowY + 12, 38, 38);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 18));
            String icon = LevelCatalog.icon(i);
            FontMetrics ifm = g.getFontMetrics();
            g.drawString(icon, x + 38 + 19 - ifm.stringWidth(icon) / 2, rowY + 38);

            g.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g.setColor(new Color(40, 70, 46));
            g.drawString("World " + i + ": " + LevelCatalog.title(i), x + 88, rowY + 24);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g.setColor(new Color(88, 104, 88));
            g.drawString(fit(LevelCatalog.objectiveSummary(i), g.getFontMetrics(), 340),
                    x + 88, rowY + 43);

            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.setColor(complete ? new Color(44, 132, 66) : new Color(160, 120, 70));
            String status = complete ? "Complete" : "Not completed";
            int statusW = g.getFontMetrics().stringWidth(status);
            int statusX = x + 560 - statusW;
            if (complete) {
                g.setStroke(new BasicStroke(2f));
                g.drawPolyline(new int[] {statusX - 15, statusX - 11, statusX - 5},
                        new int[] {rowY + 34, rowY + 38, rowY + 30}, 3);
                g.setStroke(new BasicStroke(1f));
            }
            g.drawString(status, statusX, rowY + 38);
            rowY += 72;
        }

        g.setColor(new Color(226, 236, 218));
        g.fillRoundRect(x + 24, y + 384, 552, 70, 12, 12);
        drawBigStat(g, "TOTAL MISSION SCORE", String.valueOf(session.getTotalMissionScore()),
                x + 44, y + 414);
        drawBigStat(g, "ECO POINTS", String.valueOf(session.getProfile().getTotalEcoPoints()),
                x + 218, y + 414);
        drawBigStat(g, "BEST MISSION", String.valueOf(session.getBestMissionScore()),
                x + 392, y + 414);
    }

    private void drawAchievementCard(Graphics2D g, GameSession session, PlayerProfile profile) {
        int x = 688;
        int y = 126;
        int w = 252;
        int h = 478;
        drawCard(g, x, y, w, h);

        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(new Color(42, 82, 52));
        g.drawString("ACHIEVEMENTS", x + 20, y + 30);
        String count = session.getAchievements().getUnlockedCount() + " / "
                + session.getAchievements().getAll().size();
        g.drawString(count, x + w - 20 - g.getFontMetrics().stringWidth(count), y + 30);

        int rowY = y + 54;
        List<Achievement> all = new ArrayList<Achievement>(session.getAchievements().getAll());
        for (int i = 0; i < all.size(); i++) {
            Achievement a = all.get(i);
            boolean unlocked = a.isUnlocked();
            g.setColor(unlocked ? new Color(236, 248, 230) : new Color(248, 249, 244));
            g.fillRoundRect(x + 16, rowY, w - 32, 34, 9, 9);
            g.setColor(unlocked ? new Color(126, 190, 132) : new Color(214, 222, 210));
            g.drawRoundRect(x + 16, rowY, w - 32, 34, 9, 9);

            g.setColor(unlocked ? new Color(48, 132, 68) : new Color(164, 170, 160));
            if (unlocked) {
                g.setStroke(new BasicStroke(1.8f));
                g.drawPolyline(new int[] {x + 25, x + 28, x + 34},
                        new int[] {rowY + 18, rowY + 21, rowY + 13}, 3);
                g.setStroke(new BasicStroke(1f));
            } else {
                g.fillOval(x + 27, rowY + 15, 5, 5);
            }
            g.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g.setColor(unlocked ? new Color(44, 74, 50) : new Color(150, 156, 146));
            g.drawString(fit(a.getName(), g.getFontMetrics(), w - 66), x + 42, rowY + 15);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 8));
            g.setColor(unlocked ? new Color(96, 116, 96) : new Color(174, 178, 170));
            g.drawString(fit(a.getDescription(), g.getFontMetrics(), w - 66), x + 42, rowY + 27);
            rowY += 39;
        }

        g.setColor(new Color(226, 236, 218));
        g.fillRoundRect(x + 16, y + 382, w - 32, 74, 12, 12);
        g.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g.setColor(new Color(64, 100, 70));
        g.drawString("PLAYER", x + 28, y + 402);
        g.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g.setColor(new Color(36, 74, 46));
        g.drawString(fit(profile.getName(), g.getFontMetrics(), w - 56), x + 28, y + 420);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g.setColor(new Color(88, 108, 90));
        g.drawString("Best journey: " + session.getBestJourneyScore(), x + 28, y + 438);
        g.drawString("Worlds: " + session.getCompletedLevelCount() + " / " + LevelCatalog.COUNT,
                x + 28, y + 452);
    }

    private void drawBigStat(Graphics2D g, String label, String value, int x, int y) {
        g.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g.setColor(new Color(94, 112, 96));
        g.drawString(label, x, y);
        g.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g.setColor(new Color(38, 86, 52));
        g.drawString(value, x, y + 24);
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
