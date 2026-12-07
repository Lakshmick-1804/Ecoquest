package ui;

import actions.ActionOutcome;
import actions.EcoAction;
import exceptions.ActionException;
import exceptions.InvalidGameStateException;
import exceptions.LevelLockedException;
import exceptions.MissionAlreadyCompletedException;
import exceptions.MissionNotActiveException;
import exceptions.MissionNotCompleteException;
import exceptions.MissionNotFoundException;
import levels.EnvironmentLevel;
import missions.Mission;
import missions.MissionManager;
import missions.MissionProgress;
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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Mission gameplay screen.
 *
 * <p>This screen is the main gameplay UI. It calls {@link MissionManager} to
 * start missions, perform actions, complete/fail/restart missions, and reads
 * live progress values for display. It does not implement game rules itself;
 * all rules come from the game-logic module.</p>
 */
@SuppressWarnings({"serial", "this-escape"})
public class MissionScreen extends JPanel implements Screen {

    private final EcoQuestAppFrame app;
    private String requestedMissionId;

    private final JLabel titleLabel = new JLabel("Mission");
    private final JLabel levelLabel = new JLabel(" ");
    private final JLabel objectiveLabel = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel scoreValue = new JLabel("0");
    private final JLabel energyValue = new JLabel("0");
    private final JLabel comboValue = new JLabel("0");
    private final JLabel healthValue = new JLabel("0%");
    private final JProgressBar scoreBar = new JProgressBar(0, 100);
    private final JProgressBar energyBar = new JProgressBar(0, 100);
    private final JProgressBar healthBar = new JProgressBar(0, 100);
    private final JPanel actionsPanel = new JPanel();
    private final JTextArea logArea = new JTextArea(8, 30);
    private final IllustrationPanel illustration = new IllustrationPanel("/images/nature.png", "nature");
    private final JButton completeButton = EcoButton.primary("Complete Mission");
    private final JButton restartButton = EcoButton.secondary("Restart");
    private final JButton abandonButton = EcoButton.danger("Abandon");

    public MissionScreen(EcoQuestAppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(EcoTheme.CREAM);
        buildUi();
    }

    public void setRequestedMissionId(String requestedMissionId) {
        this.requestedMissionId = requestedMissionId;
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new BorderLayout(12, 12));
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titleLabel.setFont(EcoTheme.HEADING_FONT);
        titleLabel.setForeground(EcoTheme.FOREST_DARK);
        levelLabel.setFont(EcoTheme.BODY_FONT);
        levelLabel.setForeground(EcoTheme.MUTED_TEXT);
        objectiveLabel.setFont(EcoTheme.BODY_FONT);
        objectiveLabel.setForeground(EcoTheme.TEXT);
        titles.add(titleLabel);
        titles.add(Box.createVerticalStrut(4));
        titles.add(levelLabel);
        titles.add(Box.createVerticalStrut(6));
        titles.add(objectiveLabel);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nav.setOpaque(false);
        JButton levels = EcoButton.secondary("Levels");
        levels.addActionListener(e -> app.showScreen(ScreenName.LEVELS));
        JButton dashboard = EcoButton.secondary("Dashboard");
        dashboard.addActionListener(e -> app.showScreen(ScreenName.DASHBOARD));
        nav.add(levels);
        nav.add(dashboard);
        header.add(titles, BorderLayout.CENTER);
        header.add(nav, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 12));
        stats.setOpaque(false);
        stats.add(statCard("Mission Score", scoreValue, scoreBar, new Color(88, 160, 100)));
        stats.add(statCard("Energy Left", energyValue, energyBar, new Color(225, 170, 60)));
        stats.add(statCard("Combo", comboValue, null, EcoTheme.WATER));
        stats.add(statCard("Level Health", healthValue, healthBar, new Color(70, 150, 190)));

        RoundedPanel left = new RoundedPanel(new BorderLayout(10, 10), EcoTheme.WHITE, new Color(220, 232, 221), 22);
        left.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JLabel actionTitle = new JLabel("Choose an eco-action");
        actionTitle.setFont(EcoTheme.CARD_TITLE_FONT);
        actionTitle.setForeground(EcoTheme.FOREST_DARK);
        actionsPanel.setOpaque(false);
        actionsPanel.setLayout(new GridLayout(0, 1, 10, 10));
        JScrollPane actionScroll = new JScrollPane(actionsPanel);
        actionScroll.setBorder(BorderFactory.createEmptyBorder());
        actionScroll.getViewport().setBackground(EcoTheme.WHITE);
        actionScroll.getVerticalScrollBar().setUnitIncrement(16);
        left.add(actionTitle, BorderLayout.NORTH);
        left.add(actionScroll, BorderLayout.CENTER);

        RoundedPanel right = new RoundedPanel(new BorderLayout(10, 10), EcoTheme.WHITE, new Color(220, 232, 221), 22);
        right.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        illustration.setPreferredSize(new Dimension(320, 180));
        JLabel logTitle = new JLabel("Mission log");
        logTitle.setFont(EcoTheme.CARD_TITLE_FONT);
        logTitle.setForeground(EcoTheme.FOREST_DARK);
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(EcoTheme.SMALL_FONT);
        logArea.setBackground(new Color(248, 251, 247));
        logArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createLineBorder(new Color(228, 236, 228)));
        right.add(illustration, BorderLayout.NORTH);
        JPanel logBox = new JPanel(new BorderLayout(6, 6));
        logBox.setOpaque(false);
        logBox.add(logTitle, BorderLayout.NORTH);
        logBox.add(logScroll, BorderLayout.CENTER);
        right.add(logBox, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(1, 2, 16, 16));
        center.setOpaque(false);
        center.add(left);
        center.add(right);

        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setOpaque(false);
        statusLabel.setFont(EcoTheme.BODY_BOLD_FONT);
        statusLabel.setForeground(EcoTheme.FOREST_DARK);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        completeButton.addActionListener(e -> completeMission());
        restartButton.addActionListener(e -> restartMission());
        abandonButton.addActionListener(e -> abandonMission());
        buttons.add(restartButton);
        buttons.add(abandonButton);
        buttons.add(completeButton);
        bottom.add(statusLabel, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);
        root.add(stats, BorderLayout.BEFORE_FIRST_LINE);
        root.add(center, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        // Layout fix: header+stats at top together.
        JPanel top = new JPanel(new BorderLayout(12, 12));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(stats, BorderLayout.SOUTH);
        root.remove(header);
        root.remove(stats);
        root.add(top, BorderLayout.NORTH);

        add(root, BorderLayout.CENTER);
    }

    private JPanel statCard(String label, JLabel value, JProgressBar bar, Color accent) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(6, 6), EcoTheme.WHITE, new Color(220, 232, 221), 20);
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel name = new JLabel(label);
        name.setFont(EcoTheme.SMALL_FONT);
        name.setForeground(EcoTheme.MUTED_TEXT);
        value.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 26));
        value.setForeground(accent);
        card.add(name, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        if (bar != null) {
            bar.setStringPainted(true);
            bar.setForeground(accent);
            bar.setBackground(new Color(232, 238, 232));
            bar.setBorderPainted(false);
            bar.setFont(EcoTheme.SMALL_FONT);
            card.add(bar, BorderLayout.SOUTH);
        } else {
            JLabel hint = new JLabel("Mix actions for combos");
            hint.setFont(EcoTheme.SMALL_FONT);
            hint.setForeground(EcoTheme.MUTED_TEXT);
            card.add(hint, BorderLayout.SOUTH);
        }
        return card;
    }

    @Override
    public String getScreenName() {
        return ScreenName.MISSION;
    }

    @Override
    public void onShow() {
        if (!app.hasSession()) {
            titleLabel.setText("No active session");
            objectiveLabel.setText("Register a player first.");
            actionsPanel.removeAll();
            statusLabel.setText(" ");
            return;
        }
        MissionManager manager = app.getMissionManager();
        try {
            ensureMissionStarted(manager);
        } catch (Exception ex) {
            statusLabel.setForeground(EcoTheme.DANGER);
            statusLabel.setText(ex.getMessage());
        }
        refresh();
    }

    private void ensureMissionStarted(MissionManager manager)
            throws MissionNotFoundException, LevelLockedException, MissionAlreadyCompletedException, InvalidGameStateException {
        Mission current = manager.getCurrentMission();
        if (current != null) {
            // If a different mission was requested, keep current one active and show it.
            if (requestedMissionId != null && !requestedMissionId.equals(current.getMissionId())) {
                statusLabel.setForeground(EcoTheme.WARNING);
                statusLabel.setText("Finish or abandon the active mission before starting a different one.");
            }
            requestedMissionId = current.getMissionId();
            return;
        }

        if (requestedMissionId != null) {
            Mission mission = manager.startMission(requestedMissionId);
            logArea.setText("");
            appendLog("Mission started: " + mission.getTitle());
            appendLog(mission.getChallenge());
        }
    }

    private void refresh() {
        actionsPanel.removeAll();
        if (!app.hasSession()) {
            revalidate();
            repaint();
            return;
        }
        MissionManager manager = app.getMissionManager();
        Mission mission = manager.getCurrentMission();
        EnvironmentLevel level = manager.getCurrentLevel();
        MissionProgress progress = manager.getCurrentMissionProgress();

        if (mission == null || level == null || progress == null) {
            titleLabel.setText("No mission active");
            levelLabel.setText("Choose a mission from Level Selection.");
            objectiveLabel.setText(" ");
            scoreValue.setText("0");
            energyValue.setText("0");
            comboValue.setText("0");
            healthValue.setText(manager.getOverallHealth() + "%");
            scoreBar.setValue(0);
            scoreBar.setString("No mission");
            energyBar.setValue(0);
            energyBar.setString("No mission");
            healthBar.setValue(manager.getOverallHealth());
            healthBar.setString(manager.getOverallHealth() + "%");
            completeButton.setEnabled(false);
            restartButton.setEnabled(false);
            abandonButton.setEnabled(false);
            statusLabel.setForeground(EcoTheme.MUTED_TEXT);
            statusLabel.setText("No active mission.");
            revalidate();
            repaint();
            return;
        }

        titleLabel.setText(mission.getTitle());
        levelLabel.setText("Level " + level.getLevelNumber() + ": " + level.getLevelName() + "  |  Difficulty: " + mission.getDifficulty().getLabel());
        objectiveLabel.setText("<html><b>Objective:</b> " + escape(mission.getObjectiveDescription())
                + "<br/><b>Challenge:</b> " + escape(mission.getChallenge()) + "</html>");
        illustration.setIllustration("/images/" + level.getLevelKey() + ".png", level.getLevelKey());

        scoreValue.setText(progress.getScore() + " / " + mission.getTargetScore());
        energyValue.setText(progress.getEnergyRemaining() + " / " + mission.getEnergyBudget());
        comboValue.setText(String.valueOf(progress.getComboStreak()));
        healthValue.setText(level.getEnvironmentalHealth() + "%");

        scoreBar.setMaximum(Math.max(1, mission.getTargetScore()));
        scoreBar.setValue(Math.min(progress.getScore(), mission.getTargetScore()));
        scoreBar.setString(progress.getProgressPercent() + "% of target");

        energyBar.setMaximum(Math.max(1, mission.getEnergyBudget()));
        energyBar.setValue(Math.max(0, progress.getEnergyRemaining()));
        energyBar.setString(progress.getEnergyRemaining() + " energy left");

        healthBar.setValue(level.getEnvironmentalHealth());
        healthBar.setString(level.getEnvironmentalHealth() + "% (" + level.getHealthStatus() + ")");

        List<EcoAction> actions = mission.getAvailableActions();
        for (EcoAction action : actions) {
            actionsPanel.add(createActionCard(action, mission, progress));
        }

        boolean canAct = progress.isActive();
        completeButton.setEnabled(canAct && progress.isObjectiveMet());
        restartButton.setEnabled(true);
        abandonButton.setEnabled(true);

        if (progress.isFailed()) {
            statusLabel.setForeground(EcoTheme.DANGER);
            statusLabel.setText("Mission failed: energy ran out before the objective was met. Restart or abandon.");
        } else if (progress.isObjectiveMet()) {
            statusLabel.setForeground(new Color(34, 120, 66));
            statusLabel.setText("Objective met! You can complete the mission to claim rewards.");
        } else {
            statusLabel.setForeground(EcoTheme.FOREST_DARK);
            statusLabel.setText("Choose the best action for this environment. Remaining required actions: "
                    + missingRequiredText(progress));
        }

        revalidate();
        repaint();
    }

    private JPanel createActionCard(EcoAction action, Mission mission, MissionProgress progress) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(8, 6), new Color(248, 252, 247), new Color(223, 234, 222), 18);
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        boolean preferred = mission.isPreferredAction(action.getActionId());
        boolean required = mission.isRequiredAction(action.getActionId());
        String tag = preferred ? "  [Preferred]" : "";
        if (required) {
            tag += "  [Required]";
        }
        JLabel name = new JLabel(action.getName() + tag);
        name.setFont(EcoTheme.BODY_BOLD_FONT);
        name.setForeground(EcoTheme.FOREST_DARK);

        JLabel desc = new JLabel("<html>" + escape(action.getDescription())
                + "<br/><span style='color:#6b7d70'>Energy cost: " + action.getEnergyCost()
                + " | Base points: " + action.getBasePoints()
                + " | Base health: +" + action.getBaseHealthImpact() + "</span></html>");
        desc.setFont(EcoTheme.SMALL_FONT);
        desc.setForeground(EcoTheme.MUTED_TEXT);

        JButton doAction = EcoButton.primary("Do Action");
        doAction.setEnabled(progress.isActive());
        doAction.addActionListener(e -> performAction(action.getActionId()));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(name, BorderLayout.CENTER);
        top.add(doAction, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);
        card.add(desc, BorderLayout.CENTER);
        return card;
    }

    private void performAction(String actionId) {
        MissionManager manager = app.getMissionManager();
        try {
            ActionOutcome outcome = manager.performAction(actionId);
            appendLog(outcome.getSummary());
            if (outcome.getComboStreak() > 1) {
                appendLog("Combo streak: " + outcome.getComboStreak() + " (mix actions for bonus points). ");
            }
            refresh();
        } catch (MissionNotActiveException | ActionException | InvalidGameStateException ex) {
            appendLog("Action failed: " + ex.getMessage());
            statusLabel.setForeground(EcoTheme.DANGER);
            statusLabel.setText(ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action not allowed", JOptionPane.WARNING_MESSAGE);
            refresh();
        } catch (Exception ex) {
            appendLog("Unexpected error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void completeMission() {
        MissionManager manager = app.getMissionManager();
        try {
            MissionResult result = manager.completeMission();
            appendLog("MISSION COMPLETED: " + result.getSummary());
            app.showResults(result);
        } catch (MissionNotActiveException | MissionNotCompleteException ex) {
            statusLabel.setForeground(EcoTheme.DANGER);
            statusLabel.setText(ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot complete mission", JOptionPane.WARNING_MESSAGE);
            refresh();
        }
    }

    private void restartMission() {
        MissionManager manager = app.getMissionManager();
        if (manager.getCurrentMission() == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Restart this mission? Current attempt score will be discarded and health changes rolled back.",
                "Restart mission",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            String id = manager.getCurrentMission().getMissionId();
            manager.restartMission();
            requestedMissionId = id;
            logArea.setText("");
            appendLog("Mission restarted.");
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Restart failed", JOptionPane.ERROR_MESSAGE);
            refresh();
        }
    }

    private void abandonMission() {
        MissionManager manager = app.getMissionManager();
        if (manager.getCurrentMission() == null) {
            app.showScreen(ScreenName.LEVELS);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Abandon this mission? Current attempt score will be discarded and health changes rolled back.",
                "Abandon mission",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            manager.abandonMission();
            appendLog("Mission abandoned.");
            requestedMissionId = null;
            app.showScreen(ScreenName.LEVELS);
        } catch (MissionNotActiveException ex) {
            app.showScreen(ScreenName.LEVELS);
        }
    }

    private void appendLog(String message) {
        if (message == null || message.trim().isEmpty()) {
            return;
        }
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private String missingRequiredText(MissionProgress progress) {
        List<String> missing = progress.getMissingRequiredActions();
        if (missing.isEmpty()) {
            return "none";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < missing.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(missing.get(i));
        }
        return sb.toString();
    }

    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
