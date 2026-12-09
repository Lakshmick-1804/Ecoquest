package ui.screens;

import player.PlayerProfile;
import ui.EcoQuestFrame;
import ui.components.EcoButton;
import utilities.EcoTheme;

import javax.swing.JLabel;
import javax.swing.SwingWorker;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Central hub menu.
 */
public class MainMenuScreen extends BaseScreen {
    private final JLabel status;

    public MainMenuScreen(final EcoQuestFrame frame) {
        super(frame);

        int x = 540;
        int y = 160;
        int w = 320;
        int h = 52;
        int gap = 14;

        EcoButton play = new EcoButton("Play Missions");
        play.setBounds(x, y, w, h);
        play.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showScreen("world");
            }
        });
        add(play);

        EcoButton howToPlay = new EcoButton("How to Play", EcoButton.Style.SECONDARY);
        howToPlay.setBounds(x, y + (h + gap), w, h);
        howToPlay.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showScreen("howto");
            }
        });
        add(howToPlay);

        EcoButton achievements = new EcoButton("Achievements", EcoButton.Style.SECONDARY);
        achievements.setBounds(x, y + 2 * (h + gap), w, h);
        achievements.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showScreen("achievements");
            }
        });
        add(achievements);

        EcoButton settings = new EcoButton("Settings", EcoButton.Style.SECONDARY);
        settings.setBounds(x, y + 3 * (h + gap), w, h);
        settings.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showScreen("settings");
            }
        });
        add(settings);

        EcoButton save = new EcoButton("Save Progress", EcoButton.Style.GOLD);
        save.setBounds(x, y + 4 * (h + gap), 153, h);
        save.setFont(new Font("Segoe UI", Font.BOLD, 14));
        save.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                status.setForeground(EcoTheme.MUTED);
                status.setText("Saving...");
                new SwingWorker<Boolean, Void>() {
                    @Override
                    protected Boolean doInBackground() {
                        return frame.getSession().save();
                    }

                    @Override
                    protected void done() {
                        boolean ok;
                        try {
                            ok = get();
                        } catch (Exception ex) {
                            ok = false;
                        }
                        status.setForeground(ok ? new Color(40, 112, 60) : EcoTheme.DANGER);
                        status.setText(ok ? "Progress saved for this player." : "Could not save progress.");
                    }
                }.execute();
            }
        });
        add(save);

        EcoButton load = new EcoButton("Load Progress", EcoButton.Style.GOLD);
        load.setBounds(x + 167, y + 4 * (h + gap), 153, h);
        load.setFont(new Font("Segoe UI", Font.BOLD, 14));
        load.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean ok = frame.loadProgress();
                status.setForeground(ok ? new Color(40, 112, 60) : EcoTheme.DANGER);
                status.setText(ok ? "Progress loaded for " + frame.getSession().getProfile().getName() + "."
                        : frame.getSession().hadLoadError()
                        ? "Saved progress could not be read. A backup was kept." : "No save file found.");
                repaint();
            }
        });
        add(load);

        EcoButton quit = new EcoButton("Quit", EcoButton.Style.DANGER);
        quit.setBounds(x, y + 5 * (h + gap), w, h);
        quit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.exitGame();
            }
        });
        add(quit);

        status = new JLabel(" ");
        status.setBounds(x, y + 6 * (h + gap) + 6, 340, 24);
        status.setFont(EcoTheme.SMALL);
        status.setForeground(new Color(40, 112, 60));
        add(status);
    }

    @Override
    public void onShow() {
        status.setText(" ");
        repaint();
    }

    @Override
    protected void paintDesign(Graphics2D g) {
        drawTitle(g, "EcoQuest", 60, 96, EcoTheme.TITLE, new Color(30, 84, 52));
        g.setFont(new Font("Georgia", Font.ITALIC, 17));
        g.setColor(new Color(46, 92, 58));
        g.drawString("Main Menu", 64, 124);

        // Profile card
        int x = 60;
        int y = 160;
        int w = 400;
        int h = 420;
        drawCard(g, x, y, w, h);

        PlayerProfile profile = frame.getSession().getProfile();
        String name = profile.getName();

        g.setColor(new Color(64, 132, 86));
        g.fillOval(x + 30, y + 28, 78, 78);
        g.setColor(new Color(238, 246, 230));
        g.setFont(new Font("Georgia", Font.BOLD, 32));
        FontMetrics fm = g.getFontMetrics();
        String initial = name.isEmpty() ? "E" : name.substring(0, 1).toUpperCase();
        g.drawString(initial, x + 30 + 39 - fm.stringWidth(initial) / 2, y + 28 + 52);

        g.setColor(EcoTheme.FOREST_DARK);
        g.setFont(EcoTheme.H1);
        g.drawString(name, x + 128, y + 60);
        g.setFont(EcoTheme.SMALL);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Environmental Adventurer", x + 130, y + 84);

        g.setColor(new Color(230, 238, 220));
        g.fillRoundRect(x + 28, y + 128, w - 56, 120, 16, 16);
        drawStat(g, "Eco Points", String.valueOf(profile.getTotalEcoPoints()), x + 48, y + 164);
        drawStat(g, "Missions Completed", String.valueOf(profile.getLevelsCompleted()), x + 48, y + 210);
        drawStat(g, "Achievements", frame.getSession().getAchievements().getUnlockedCount() + " / "
                + frame.getSession().getAchievements().getAll().size(), x + 204, y + 164);

        int unlocked = frame.getSession().getUnlockedLevel();
        g.setColor(EcoTheme.TEXT);
        g.setFont(EcoTheme.BODY_B);
        g.drawString("Worlds unlocked", x + 48, y + 292);
        g.setFont(EcoTheme.SMALL);
        g.setColor(EcoTheme.MUTED);
        g.drawString(unlocked + " of 4 environments available", x + 48, y + 314);
        for (int i = 0; i < 4; i++) {
            g.setColor(i < unlocked ? new Color(64, 144, 88) : new Color(190, 198, 188));
            g.fillRoundRect(x + 48 + i * 66, y + 330, 54, 12, 6, 6);
        }

        g.setColor(new Color(226, 236, 218));
        g.fillRoundRect(x + 28, y + 362, w - 56, 34, 12, 12);
        g.setColor(new Color(54, 100, 64));
        g.setFont(EcoTheme.SMALL);
        g.drawString("Tip: deposit collected items at matching stations.", x + 42, y + 384);

        drawChip(g, "WASD Move", 60, 614, new Color(52, 120, 74));
        drawChip(g, "E Interact", 188, 614, new Color(52, 120, 74));
        drawChip(g, "I Inventory", 316, 614, new Color(52, 120, 74));
    }

    private void drawStat(Graphics2D g, String label, String value, int x, int y) {
        g.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g.setColor(new Color(36, 84, 52));
        g.drawString(value, x, y);
        g.setFont(EcoTheme.SMALL);
        g.setColor(EcoTheme.MUTED);
        g.drawString(label, x, y + 18);
    }
}
