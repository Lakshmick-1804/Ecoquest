package ui;

import levels.EnvironmentLevel;
import missions.MissionManager;
import ui.components.EcoButton;
import ui.components.IllustrationPanel;
import ui.components.RoundedPanel;
import utilities.EcoTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Game dashboard screen.
 *
 * <p>Shows the player's current progress using live values from
 * {@link MissionManager}: total eco-points, overall environmental health,
 * mission completion, and per-level status.</p>
 */
@SuppressWarnings({"serial", "this-escape"})
public class GameDashboardScreen extends JPanel implements Screen {

    private final EcoQuestAppFrame app;
    private final JLabel playerLabel = new JLabel();
    private final JLabel pointsValue = new JLabel("0");
    private final JLabel healthValue = new JLabel("0%");
    private final JLabel completionValue = new JLabel("0%");
    private final JLabel missionValue = new JLabel("0/0");
    private final JProgressBar healthBar = new JProgressBar(0, 100);
    private final JProgressBar completionBar = new JProgressBar(0, 100);
    private final JPanel levelsPanel = new JPanel();
    private final JLabel statusLabel = new JLabel(" ");

    public GameDashboardScreen(EcoQuestAppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(EcoTheme.CREAM);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Game Dashboard");
        title.setFont(EcoTheme.HEADING_FONT);
        title.setForeground(EcoTheme.FOREST_DARK);
        playerLabel.setFont(EcoTheme.BODY_FONT);
        playerLabel.setForeground(EcoTheme.MUTED_TEXT);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(playerLabel);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        nav.setOpaque(false);
        JButton levelsBtn = EcoButton.primary("Play Levels");
        levelsBtn.addActionListener(e -> app.showScreen(ScreenName.LEVELS));
        JButton achievementsBtn = EcoButton.secondary("Achievements");
        achievementsBtn.addActionListener(e -> app.showScreen(ScreenName.ACHIEVEMENTS));
        JButton menuBtn = EcoButton.secondary("Main Menu");
        menuBtn.addActionListener(e -> app.showScreen(ScreenName.MAIN_MENU));
        nav.add(levelsBtn);
        nav.add(achievementsBtn);
        nav.add(menuBtn);
        header.add(titleBox, BorderLayout.WEST);
        header.add(nav, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 16));
        stats.setOpaque(false);
        stats.add(statCard("Eco-Points", pointsValue, "Total points earned", EcoTheme.FOREST));
        stats.add(statCard("World Health", healthValue, "Average level health", EcoTheme.WATER));
        stats.add(statCard("Completion", completionValue, "Missions completed", EcoTheme.LEAF));
        stats.add(statCard("Missions", missionValue, "Completed / total", new Color(150, 120, 70)));

        JPanel bars = new RoundedPanel(new GridLayout(1, 2, 18, 0), EcoTheme.WHITE, new Color(220, 232, 221), 22);
        bars.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        bars.add(barBlock("Environmental health", healthBar, new Color(88, 170, 120)));
        bars.add(barBlock("Overall mission progress", completionBar, new Color(95, 150, 210)));

        levelsPanel.setOpaque(false);
        levelsPanel.setLayout(new GridLayout(1, 4, 14, 14));
        JScrollPane levelScroll = new JScrollPane(levelsPanel);
        levelScroll.setBorder(BorderFactory.createEmptyBorder());
        levelScroll.setOpaque(false);
        levelScroll.getViewport().setOpaque(false);
        levelScroll.setPreferredSize(new Dimension(100, 260));

        JPanel center = new JPanel(new BorderLayout(14, 14));
        center.setOpaque(false);
        center.add(stats, BorderLayout.NORTH);
        center.add(bars, BorderLayout.CENTER);

        JPanel lower = new JPanel(new BorderLayout(14, 10));
        lower.setOpaque(false);
        JLabel levelsTitle = new JLabel("Level overview");
        levelsTitle.setFont(EcoTheme.CARD_TITLE_FONT);
        levelsTitle.setForeground(EcoTheme.FOREST_DARK);
        lower.add(levelsTitle, BorderLayout.NORTH);
        lower.add(levelScroll, BorderLayout.CENTER);
        statusLabel.setFont(EcoTheme.SMALL_FONT);
        statusLabel.setForeground(EcoTheme.MUTED_TEXT);
        lower.add(statusLabel, BorderLayout.SOUTH);

        JPanel main = new JPanel(new BorderLayout(16, 16));
        main.setOpaque(false);
        main.add(center, BorderLayout.NORTH);
        main.add(lower, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(main, BorderLayout.CENTER);
        add(root, BorderLayout.CENTER);
    }

    private JPanel statCard(String label, JLabel value, String hint, Color accent) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(6, 6), EcoTheme.WHITE, new Color(220, 232, 221), 22);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel name = new JLabel(label);
        name.setFont(EcoTheme.SMALL_FONT);
        name.setForeground(EcoTheme.MUTED_TEXT);
        value.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 30));
        value.setForeground(accent);
        JLabel hintLabel = new JLabel(hint);
        hintLabel.setFont(EcoTheme.SMALL_FONT);
        hintLabel.setForeground(EcoTheme.MUTED_TEXT);
        card.add(name, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(hintLabel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel barBlock(String label, JProgressBar bar, Color color) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setOpaque(false);
        JLabel name = new JLabel(label);
        name.setFont(EcoTheme.BODY_BOLD_FONT);
        name.setForeground(EcoTheme.TEXT);
        bar.setStringPainted(true);
        bar.setFont(EcoTheme.SMALL_FONT);
        bar.setForeground(color);
        bar.setBackground(new Color(232, 238, 232));
        bar.setBorderPainted(false);
        panel.add(name, BorderLayout.NORTH);
        panel.add(bar, BorderLayout.CENTER);
        return panel;
    }

    @Override
    public String getScreenName() {
        return ScreenName.DASHBOARD;
    }

    @Override
    public void onShow() {
        if (!app.hasSession()) {
            playerLabel.setText("No active player. Register to start.");
            pointsValue.setText("0");
            healthValue.setText("0%");
            completionValue.setText("0%");
            missionValue.setText("0/0");
            healthBar.setValue(0);
            healthBar.setString("0%");
            completionBar.setValue(0);
            completionBar.setString("0%");
            levelsPanel.removeAll();
            statusLabel.setText("Register a player to see game progress.");
            revalidate();
            repaint();
            return;
        }

        MissionManager manager = app.getMissionManager();
        playerLabel.setText("Welcome, " + app.getSession().getPlayerName() + " — keep restoring the planet!");
        pointsValue.setText(String.valueOf(manager.getTotalEcoPoints()));
        healthValue.setText(manager.getOverallHealth() + "%");
        completionValue.setText(manager.getCompletionPercentage() + "%");
        missionValue.setText(manager.getCompletedMissionCount() + "/" + manager.getTotalMissionCount());

        healthBar.setValue(manager.getOverallHealth());
        healthBar.setString(manager.getOverallHealth() + "% (" + manager.getOverallHealthStatus() + ")");
        completionBar.setValue(manager.getCompletionPercentage());
        completionBar.setString(manager.getCompletionPercentage() + "% complete");

        levelsPanel.removeAll();
        List<EnvironmentLevel> levels = manager.getLevels();
        levelsPanel.setLayout(new GridLayout(1, Math.max(1, levels.size()), 14, 14));
        for (EnvironmentLevel level : levels) {
            levelsPanel.add(createLevelCard(level, manager));
        }

        if (manager.isGameCompleted()) {
            statusLabel.setText("All missions complete! EcoQuest world status: " + manager.getOverallHealthStatus() + ".");
        } else {
            statusLabel.setText("Tip: open Level Selection to start or continue your next mission.");
        }
        revalidate();
        repaint();
    }

    private JPanel createLevelCard(EnvironmentLevel level, MissionManager manager) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(8, 8), EcoTheme.WHITE, new Color(220, 232, 221), 20);
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        IllustrationPanel image = new IllustrationPanel("/images/" + level.getLevelKey() + ".png", level.getLevelKey());
        image.setPreferredSize(new Dimension(160, 110));

        JLabel name = new JLabel("<html><b>Level " + level.getLevelNumber() + ":</b> " + level.getLevelName() + "</html>");
        name.setFont(EcoTheme.SMALL_FONT);
        name.setForeground(EcoTheme.TEXT);

        boolean unlocked = manager.isLevelUnlocked(level.getLevelNumber());
        int completion = 0;
        try {
            completion = manager.getLevelCompletionPercentage(level.getLevelNumber());
        } catch (Exception ignored) {
            completion = 0;
        }
        String state = unlocked ? (completion == 100 ? "Completed" : "Unlocked") : "Locked";
        JLabel meta = new JLabel("<html>Health: " + level.getEnvironmentalHealth() + "%<br/>"
                + "Progress: " + completion + "%<br/>Status: " + state + "</html>");
        meta.setFont(EcoTheme.SMALL_FONT);
        meta.setForeground(EcoTheme.MUTED_TEXT);

        card.add(image, BorderLayout.NORTH);
        card.add(name, BorderLayout.CENTER);
        card.add(meta, BorderLayout.SOUTH);
        return card;
    }
}
