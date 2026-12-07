package ui;

import missions.MissionResult;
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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * Results and score screen.
 *
 * <p>Displays the {@link MissionResult} returned by
 * {@code MissionManager.completeMission()}. This is the handoff point where the
 * UI can also forward awarded points/health to the teammate-owned Player or
 * ProgressManager module.</p>
 */
@SuppressWarnings({"serial", "this-escape"})
public class ResultsScoreScreen extends JPanel implements Screen {

    private final EcoQuestAppFrame app;
    private MissionResult result;

    private final JLabel titleLabel = new JLabel("Mission Results");
    private final JLabel summaryLabel = new JLabel("Complete a mission to see your results.");
    private final JLabel scoreLabel = new JLabel("-");
    private final JLabel rewardLabel = new JLabel("-");
    private final JLabel totalLabel = new JLabel("-");
    private final JLabel gradeLabel = new JLabel("-");
    private final JLabel healthLabel = new JLabel("-");
    private final JLabel unlockLabel = new JLabel("-");
    private final IllustrationPanel illustration = new IllustrationPanel("/images/nature.png", "nature");

    public ResultsScoreScreen(EcoQuestAppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(EcoTheme.CREAM);
        buildUi();
    }

    public void setResult(MissionResult result) {
        this.result = result;
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));

        titleLabel.setFont(EcoTheme.HEADING_FONT);
        titleLabel.setForeground(EcoTheme.FOREST_DARK);
        summaryLabel.setFont(EcoTheme.BODY_FONT);
        summaryLabel.setForeground(EcoTheme.MUTED_TEXT);
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(6));
        header.add(summaryLabel);

        RoundedPanel main = new RoundedPanel(new BorderLayout(18, 18), EcoTheme.WHITE, new Color(220, 232, 221), 24);
        main.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        illustration.setPreferredSize(new Dimension(320, 280));

        JPanel stats = new JPanel(new GridLayout(3, 2, 14, 14));
        stats.setOpaque(false);
        stats.add(stat("Mission score", scoreLabel));
        stats.add(stat("Completion reward", rewardLabel));
        stats.add(stat("Total eco-points", totalLabel));
        stats.add(stat("Grade", gradeLabel));
        stats.add(stat("Level health", healthLabel));
        stats.add(stat("Unlocked", unlockLabel));

        JPanel center = new JPanel(new BorderLayout(18, 18));
        center.setOpaque(false);
        center.add(illustration, BorderLayout.WEST);
        center.add(stats, BorderLayout.CENTER);
        main.add(center, BorderLayout.CENTER);

        JButton next = EcoButton.primary("Choose Next Mission");
        next.addActionListener(e -> app.showScreen(ScreenName.LEVELS));
        JButton dashboard = EcoButton.secondary("Dashboard");
        dashboard.addActionListener(e -> app.showScreen(ScreenName.DASHBOARD));
        JButton achievements = EcoButton.secondary("Achievements");
        achievements.addActionListener(e -> app.showScreen(ScreenName.ACHIEVEMENTS));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(next);
        buttons.add(dashboard);
        buttons.add(achievements);

        root.add(header, BorderLayout.NORTH);
        root.add(main, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        add(root, BorderLayout.CENTER);
    }

    private JPanel stat(String name, JLabel value) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(6, 6), new Color(247, 251, 246), new Color(224, 234, 223), 18);
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JLabel n = new JLabel(name);
        n.setFont(EcoTheme.SMALL_FONT);
        n.setForeground(EcoTheme.MUTED_TEXT);
        value.setFont(EcoTheme.CARD_TITLE_FONT);
        value.setForeground(EcoTheme.FOREST_DARK);
        card.add(n, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    @Override
    public String getScreenName() {
        return ScreenName.RESULTS;
    }

    @Override
    public void onShow() {
        MissionResult r = result != null ? result : app.getSession().getLastResult();
        if (r == null) {
            titleLabel.setText("Mission Results");
            summaryLabel.setText("No mission result yet. Complete a mission to see your score.");
            scoreLabel.setText("-");
            rewardLabel.setText("-");
            totalLabel.setText("-");
            gradeLabel.setText("-");
            healthLabel.setText("-");
            unlockLabel.setText("-");
            illustration.setIllustration("/images/nature.png", "nature");
            return;
        }

        titleLabel.setText("Mission Complete: " + r.getMissionTitle());
        summaryLabel.setText(r.getSummary());
        scoreLabel.setText(r.getScore() + " / " + r.getTargetScore());
        rewardLabel.setText("+" + r.getCompletionReward() + " (total awarded " + r.getTotalAwarded() + ")");
        totalLabel.setText(String.valueOf(r.getTotalEcoPoints()));
        gradeLabel.setText(r.getGrade().getLabel());
        healthLabel.setText(r.getLevelHealth() + "% (" + r.getLevel().getHealthStatus() + ")");
        unlockLabel.setText(r.getUnlockedLevelNames().isEmpty() ? "No new level"
                : String.join(", ", r.getUnlockedLevelNames()));
        illustration.setIllustration("/images/" + r.getLevel().getLevelKey() + ".png", r.getLevel().getLevelKey());
    }
}
