package ui;

import exceptions.LevelLockedException;
import exceptions.LevelNotFoundException;
import exceptions.MissionNotFoundException;
import levels.EnvironmentLevel;
import missions.Mission;
import missions.MissionManager;
import missions.MissionStatus;
import ui.components.EcoButton;
import ui.components.IllustrationPanel;
import ui.components.RoundedPanel;
import utilities.EcoTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;

/**
 * Level selection screen.
 *
 * <p>Lists the four EcoQuest levels and their missions using the real
 * {@link MissionManager}. Locked levels/missions are visible but cannot be
 * started, and the UI shows the unlock reason from game logic.</p>
 */
@SuppressWarnings({"serial", "this-escape"})
public class LevelSelectionScreen extends JPanel implements Screen {

    private final EcoQuestAppFrame app;
    private final DefaultListModel<EnvironmentLevel> levelModel = new DefaultListModel<EnvironmentLevel>();
    private final JList<EnvironmentLevel> levelList = new JList<EnvironmentLevel>(levelModel);
    private final JPanel missionsPanel = new JPanel();
    private final JLabel levelTitle = new JLabel("Select a level");
    private final JLabel levelInfo = new JLabel(" ");
    private final IllustrationPanel levelImage = new IllustrationPanel("/images/nature.png", "nature");
    private final JLabel statusLabel = new JLabel(" ");

    public LevelSelectionScreen(EcoQuestAppFrame app) {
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
        JLabel title = new JLabel("Level Selection");
        title.setFont(EcoTheme.HEADING_FONT);
        title.setForeground(EcoTheme.FOREST_DARK);
        JLabel subtitle = new JLabel("Pick a level, review its missions, and start your next eco challenge.");
        subtitle.setFont(EcoTheme.BODY_FONT);
        subtitle.setForeground(EcoTheme.MUTED_TEXT);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitle);

        JButton back = EcoButton.secondary("Back to Dashboard");
        back.addActionListener(e -> app.showScreen(ScreenName.DASHBOARD));
        header.add(titleBox, BorderLayout.WEST);
        header.add(back, BorderLayout.EAST);

        levelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        levelList.setCellRenderer(new LevelCellRenderer());
        levelList.setBackground(EcoTheme.WHITE);
        levelList.setFixedCellHeight(56);
        levelList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedLevel();
            }
        });
        JScrollPane levelScroll = new JScrollPane(levelList);
        levelScroll.setBorder(BorderFactory.createLineBorder(new Color(220, 232, 221)));
        levelScroll.setPreferredSize(new Dimension(280, 400));

        RoundedPanel left = new RoundedPanel(new BorderLayout(10, 10), EcoTheme.WHITE, new Color(220, 232, 221), 22);
        left.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JLabel leftTitle = new JLabel("Levels");
        leftTitle.setFont(EcoTheme.CARD_TITLE_FONT);
        leftTitle.setForeground(EcoTheme.FOREST_DARK);
        left.add(leftTitle, BorderLayout.NORTH);
        left.add(levelScroll, BorderLayout.CENTER);

        RoundedPanel right = new RoundedPanel(new BorderLayout(14, 14), EcoTheme.WHITE, new Color(220, 232, 221), 22);
        right.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel detailTop = new JPanel(new BorderLayout(14, 14));
        detailTop.setOpaque(false);
        levelImage.setPreferredSize(new Dimension(260, 170));
        JPanel infoBox = new JPanel();
        infoBox.setOpaque(false);
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        levelTitle.setFont(EcoTheme.CARD_TITLE_FONT);
        levelTitle.setForeground(EcoTheme.FOREST_DARK);
        levelInfo.setFont(EcoTheme.BODY_FONT);
        levelInfo.setForeground(EcoTheme.MUTED_TEXT);
        infoBox.add(levelTitle);
        infoBox.add(Box.createVerticalStrut(8));
        infoBox.add(levelInfo);
        detailTop.add(levelImage, BorderLayout.WEST);
        detailTop.add(infoBox, BorderLayout.CENTER);

        missionsPanel.setOpaque(false);
        missionsPanel.setLayout(new BoxLayout(missionsPanel, BoxLayout.Y_AXIS));
        JScrollPane missionScroll = new JScrollPane(missionsPanel);
        missionScroll.setBorder(BorderFactory.createEmptyBorder());
        missionScroll.getViewport().setBackground(EcoTheme.WHITE);
        missionScroll.getVerticalScrollBar().setUnitIncrement(16);

        statusLabel.setFont(EcoTheme.SMALL_FONT);
        statusLabel.setForeground(EcoTheme.MUTED_TEXT);

        right.add(detailTop, BorderLayout.NORTH);
        right.add(missionScroll, BorderLayout.CENTER);
        right.add(statusLabel, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(18, 18));
        center.setOpaque(false);
        center.add(left, BorderLayout.WEST);
        center.add(right, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        add(root, BorderLayout.CENTER);
    }

    @Override
    public String getScreenName() {
        return ScreenName.LEVELS;
    }

    @Override
    public void onShow() {
        levelModel.clear();
        missionsPanel.removeAll();
        if (!app.hasSession()) {
            statusLabel.setText("Register a player first.");
            levelTitle.setText("No active session");
            levelInfo.setText("Go to Player Registration to create a session.");
            return;
        }
        MissionManager manager = app.getMissionManager();
        for (EnvironmentLevel level : manager.getLevels()) {
            levelModel.addElement(level);
        }
        if (!levelModel.isEmpty()) {
            levelList.setSelectedIndex(0);
        }
        showSelectedLevel();
    }

    private void showSelectedLevel() {
        missionsPanel.removeAll();
        EnvironmentLevel selected = levelList.getSelectedValue();
        if (selected == null || !app.hasSession()) {
            levelTitle.setText("Select a level");
            levelInfo.setText(" ");
            missionsPanel.revalidate();
            missionsPanel.repaint();
            return;
        }

        MissionManager manager = app.getMissionManager();
        boolean unlocked = manager.isLevelUnlocked(selected.getLevelNumber());
        int completion = 0;
        try {
            completion = manager.getLevelCompletionPercentage(selected.getLevelNumber());
        } catch (LevelNotFoundException ignored) {
            completion = 0;
        }

        levelTitle.setText("Level " + selected.getLevelNumber() + ": " + selected.getLevelName());
        levelImage.setIllustration("/images/" + selected.getLevelKey() + ".png", selected.getLevelKey());
        String lockText = unlocked ? "Unlocked" : "Locked (needs " + selected.getRequiredPointsToUnlock() + " eco-points and previous level complete)";
        levelInfo.setText("<html><b>Theme:</b> " + escape(selected.getTheme())
                + "<br/><b>Health:</b> " + selected.getEnvironmentalHealth() + "% (" + selected.getHealthStatus() + ")"
                + "<br/><b>Progress:</b> " + completion + "%"
                + "<br/><b>Status:</b> " + lockText
                + "<br/><br/>" + escape(selected.getDescription()) + "</html>");

        for (Mission mission : selected.getMissions()) {
            missionsPanel.add(createMissionCard(selected, mission, manager, unlocked));
            missionsPanel.add(Box.createVerticalStrut(10));
        }

        statusLabel.setText(unlocked ? "Select a mission to begin." : "This level is locked. Complete earlier missions to unlock it.");
        missionsPanel.revalidate();
        missionsPanel.repaint();
    }

    private JPanel createMissionCard(EnvironmentLevel level, Mission mission, MissionManager manager, boolean levelUnlocked) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(10, 8), new Color(249, 252, 248), new Color(224, 234, 223), 18);
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        MissionStatus status;
        try {
            status = manager.getMissionStatus(mission.getMissionId());
        } catch (MissionNotFoundException e) {
            status = MissionStatus.LOCKED;
        }

        JLabel name = new JLabel(mission.getTitle() + "  [" + status.getLabel() + "]");
        name.setFont(EcoTheme.BODY_BOLD_FONT);
        name.setForeground(EcoTheme.FOREST_DARK);
        JLabel details = new JLabel("<html>" + escape(mission.getDescription())
                + "<br/><b>Objective:</b> " + escape(mission.getObjectiveDescription())
                + "<br/><b>Energy:</b> " + mission.getEnergyBudget()
                + " &nbsp; <b>Difficulty:</b> " + mission.getDifficulty().getLabel()
                + " &nbsp; <b>Reward:</b> " + mission.getBaseReward() + "</html>");
        details.setFont(EcoTheme.SMALL_FONT);
        details.setForeground(EcoTheme.MUTED_TEXT);

        JButton play = EcoButton.primary(status == MissionStatus.COMPLETED ? "Completed" : "Start Mission");
        play.setEnabled(levelUnlocked && status != MissionStatus.COMPLETED);
        if (status == MissionStatus.COMPLETED) {
            play.setToolTipText("This mission is already completed.");
        }
        play.addActionListener(e -> startMission(level, mission));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(name, BorderLayout.CENTER);
        top.add(play, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);
        return card;
    }

    private void startMission(EnvironmentLevel level, Mission mission) {
        MissionManager manager = app.getMissionManager();
        try {
            manager.startMission(mission.getMissionId());
            app.showMission(mission.getMissionId());
        } catch (LevelLockedException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Level locked", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            // If mission is already active, allow opening it; otherwise show message.
            if (manager.getCurrentMission() != null
                    && mission.getMissionId().equals(manager.getCurrentMission().getMissionId())) {
                app.showMission(mission.getMissionId());
                return;
            }
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot start mission", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @SuppressWarnings({"serial", "this-escape"})
    private class LevelCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof EnvironmentLevel) {
                EnvironmentLevel level = (EnvironmentLevel) value;
                boolean unlocked = app.hasSession() && app.getMissionManager().isLevelUnlocked(level.getLevelNumber());
                String lock = unlocked ? "" : " (locked)";
                label.setText("Level " + level.getLevelNumber() + ": " + level.getLevelName() + lock);
                label.setFont(EcoTheme.BODY_FONT);
                label.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                if (!unlocked) {
                    label.setForeground(isSelected ? Color.WHITE : new Color(140, 140, 140));
                }
            }
            return label;
        }
    }
}
