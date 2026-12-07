package ui;

import levels.EnvironmentLevel;
import missions.GameProgress;
import missions.MissionManager;
import ui.components.EcoButton;
import ui.components.RoundedPanel;
import utilities.EcoTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Achievements screen.
 *
 * <p>Displays achievement badges based on current game progress. The teammate's
 * {@code achievements.Achievement} / {@code ProgressManager} classes are not
 * recreated here. Instead, this screen reads progress from
 * {@link MissionManager}/{@link GameProgress} and renders UI cards; when the
 * achievements module is ready, it can be plugged in behind the same screen.</p>
 */
@SuppressWarnings({"serial", "this-escape"})
public class AchievementsScreen extends JPanel implements Screen {

    private final EcoQuestAppFrame app;
    private final JPanel cardsPanel = new JPanel(new GridLayout(0, 2, 14, 14));
    private final JLabel summaryLabel = new JLabel(" ");

    public AchievementsScreen(EcoQuestAppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(EcoTheme.CREAM);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Achievements");
        title.setFont(EcoTheme.HEADING_FONT);
        title.setForeground(EcoTheme.FOREST_DARK);
        summaryLabel.setFont(EcoTheme.BODY_FONT);
        summaryLabel.setForeground(EcoTheme.MUTED_TEXT);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(summaryLabel);

        JButton back = EcoButton.secondary("Back to Dashboard");
        back.addActionListener(e -> app.showScreen(ScreenName.DASHBOARD));
        header.add(titleBox, BorderLayout.WEST);
        header.add(back, BorderLayout.EAST);

        cardsPanel.setOpaque(false);
        JScrollPane scroll = new JScrollPane(cardsPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(EcoTheme.CREAM);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JLabel note = new JLabel("UI preview: badges are derived from MissionManager progress and can be connected to the achievements module later.");
        note.setFont(EcoTheme.SMALL_FONT);
        note.setForeground(EcoTheme.MUTED_TEXT);

        root.add(header, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(note, BorderLayout.SOUTH);
        add(root, BorderLayout.CENTER);
    }

    @Override
    public String getScreenName() {
        return ScreenName.ACHIEVEMENTS;
    }

    @Override
    public void onShow() {
        cardsPanel.removeAll();
        if (!app.hasSession()) {
            summaryLabel.setText("Register a player to track achievements.");
            cardsPanel.add(makeCard("No player yet", "Register to start earning achievements.", "🔒", false));
            revalidate();
            repaint();
            return;
        }

        MissionManager manager = app.getMissionManager();
        GameProgress progress = manager.getProgress();
        List<AchievementView> achievements = buildAchievements(manager, progress);

        int unlocked = 0;
        for (AchievementView a : achievements) {
            if (a.unlocked) {
                unlocked++;
            }
            cardsPanel.add(makeCard(a.title, a.description, a.icon, a.unlocked));
        }
        summaryLabel.setText(unlocked + " of " + achievements.size() + " achievements unlocked for " + app.getSession().getPlayerName() + ".");
        revalidate();
        repaint();
    }

    private List<AchievementView> buildAchievements(MissionManager manager, GameProgress progress) {
        List<AchievementView> list = new ArrayList<AchievementView>();
        int completed = progress.getMissionsCompleted();
        int points = progress.getTotalEcoPoints();

        list.add(new AchievementView("First Green Step", "Complete your first mission.", "🌱", completed >= 1));
        list.add(new AchievementView("Eco Learner", "Complete 3 missions.", "📗", completed >= 3));
        list.add(new AchievementView("Point Collector", "Earn 1000 eco-points.", "💰", points >= 1000));
        list.add(new AchievementView("Eco Champion", "Earn 5000 eco-points.", "👑", points >= 5000));

        for (EnvironmentLevel level : manager.getLevels()) {
            boolean done = isLevelComplete(manager, level);
            list.add(new AchievementView(level.getLevelName() + " Master",
                    "Complete all missions in " + level.getLevelName() + ".",
                    iconForLevel(level.getLevelKey()), done));
        }

        list.add(new AchievementView("Planet Restorer", "Complete every mission in EcoQuest.", "🌍", manager.isGameCompleted()));
        return list;
    }

    private boolean isLevelComplete(MissionManager manager, EnvironmentLevel level) {
        try {
            return manager.getLevelCompletionPercentage(level.getLevelNumber()) == 100;
        } catch (Exception ex) {
            return false;
        }
    }

    private String iconForLevel(String key) {
        if ("river".equals(key)) return "🌊";
        if ("forest".equals(key)) return "🌳";
        if ("beach".equals(key)) return "🏖";
        if ("water".equals(key)) return "💧";
        return "🌿";
    }

    private JPanel makeCard(String title, String description, String icon, boolean unlocked) {
        Color bg = unlocked ? EcoTheme.WHITE : new Color(245, 246, 244);
        Color border = unlocked ? new Color(190, 220, 190) : new Color(220, 224, 220);
        RoundedPanel card = new RoundedPanel(new BorderLayout(12, 8), bg, border, 20);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new java.awt.Font("Segoe UI Emoji", java.awt.Font.PLAIN, 30));
        iconLabel.setPreferredSize(new Dimension(48, 48));

        JLabel name = new JLabel(title);
        name.setFont(EcoTheme.CARD_TITLE_FONT);
        name.setForeground(unlocked ? EcoTheme.FOREST_DARK : new Color(110, 120, 110));
        JLabel desc = new JLabel("<html>" + description + "</html>");
        desc.setFont(EcoTheme.BODY_FONT);
        desc.setForeground(EcoTheme.MUTED_TEXT);
        JLabel status = new JLabel(unlocked ? "Unlocked" : "Locked");
        status.setFont(EcoTheme.SMALL_FONT);
        status.setForeground(unlocked ? new Color(50, 130, 75) : new Color(150, 120, 90));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(name);
        text.add(Box.createVerticalStrut(4));
        text.add(desc);
        text.add(Box.createVerticalStrut(8));
        text.add(status);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private static final class AchievementView {
        final String title;
        final String description;
        final String icon;
        final boolean unlocked;

        AchievementView(String title, String description, String icon, boolean unlocked) {
            this.title = title;
            this.description = description;
            this.icon = icon;
            this.unlocked = unlocked;
        }
    }
}
