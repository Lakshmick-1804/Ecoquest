package ui;

import actions.ActionOutcome;
import actions.EcoAction;
import exceptions.EcoQuestException;
import levels.EnvironmentLevel;
import missions.Mission;
import missions.MissionProgress;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen 6 - the live mission screen.
 *
 * <p>This is the only screen that mutates game state. It forwards action
 * clicks to {@link GameSession#performAction(String)}, shows the returned
 * {@link ActionOutcome} in a mission log, and reads score, energy, combo and
 * objective state straight from the backend {@code MissionProgress}.</p>
 */
public class MissionScreen extends BaseScreen {

    private final List<String> actionLog = new ArrayList<>();
    private String logMissionId;
    private JScrollPane pageScroll;
    private int desiredScroll = -1;

    public MissionScreen(ScreenHost host) {
        super(host);
    }

    @Override
    protected void build() {
        if (!session.hasPlayer()) {
            host.showScreen(ScreenId.REGISTRATION);
            return;
        }

        add(header(ScreenId.MISSION), BorderLayout.NORTH);
        JPanel body = body();

        Mission mission = session.getActiveMission();
        MissionProgress progress = session.getActiveProgress();
        EnvironmentLevel level = session.getActiveLevel();

        if (mission == null || progress == null || level == null) {
            body.add(buildEmptyState(), BorderLayout.CENTER);
            add(body, BorderLayout.CENTER);
            return;
        }

        if (!mission.getMissionId().equals(logMissionId)) {
            logMissionId = mission.getMissionId();
            actionLog.clear();
            actionLog.add("Mission started: " + mission.getTitle()
                    + ". You have " + progress.getEnergyRemaining() + " energy.");
        }

        JPanel content = UiComponents.vertical();
        content.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        content.add(buildHero(mission, level, progress));
        content.add(UiComponents.spacer(0, 14));
        content.add(buildObjectiveCard(mission, progress));
        content.add(UiComponents.spacer(0, 18));
        content.add(buildActionSection(mission, progress));
        content.add(UiComponents.spacer(0, 18));
        content.add(buildBottomRow(mission, progress));

        pageScroll = UiComponents.scroll(content);
        body.add(pageScroll, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        if (desiredScroll > 0) {
            int target = desiredScroll;
            desiredScroll = -1;
            SwingUtilities.invokeLater(() -> pageScroll.getVerticalScrollBar()
                    .setValue(Math.min(target,
                            pageScroll.getVerticalScrollBar().getMaximum())));
        }
    }

    private JPanel buildEmptyState() {
        RoundedPanel card = UiComponents.card();
        card.setLayout(new BorderLayout());
        JPanel content = UiComponents.vertical();
        content.add(UiComponents.label("No mission is active", UiTheme.H1, UiTheme.INK));
        content.add(UiComponents.spacer(0, 8));
        JTextArea text = UiComponents.body(
                "Choose a region and start a mission from the adventure map. "
                        + "Your mission will stay active while you browse other screens.",
                UiTheme.BODY, UiTheme.INK_SOFT);
        text.setMaximumSize(new Dimension(560, 60));
        content.add(text);
        content.add(UiComponents.spacer(0, 18));
        EcoButton map = new EcoButton("Open Adventure Map", EcoButton.Variant.PRIMARY,
                GlyphIcon.Glyph.MAP);
        map.setAlignmentX(LEFT_ALIGNMENT);
        map.addActionListener(event -> host.showScreen(ScreenId.LEVEL_SELECT));
        content.add(map);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildHero(Mission mission, EnvironmentLevel level,
                             MissionProgress progress) {
        RoundedPanel hero = new RoundedPanel(UiTheme.FOREST_900,
                UiTheme.RADIUS_LARGE, true);
        hero.setLayout(new BorderLayout(20, 0));
        hero.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 26));
        hero.setAlignmentX(LEFT_ALIGNMENT);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        JPanel text = UiComponents.vertical();
        JLabel kicker = UiComponents.label(
                "LEVEL " + level.getLevelNumber() + "  •  " + level.getLevelName().toUpperCase()
                        + "  •  " + mission.getDifficulty().getLabel().toUpperCase(),
                UiTheme.TINY_BOLD, UiTheme.LIME);
        kicker.setAlignmentX(LEFT_ALIGNMENT);
        text.add(kicker);
        text.add(UiComponents.spacer(0, 7));

        JLabel title = UiComponents.label(mission.getTitle(), UiTheme.HERO, UiTheme.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);
        text.add(title);
        text.add(UiComponents.spacer(0, 6));

        JTextArea description = UiComponents.body(mission.getDescription(),
                UiTheme.SMALL, new Color(0xD9EEDF));
        description.setAlignmentX(LEFT_ALIGNMENT);
        description.setMaximumSize(new Dimension(620, 42));
        text.add(description);
        text.add(UiComponents.spacer(0, 10));

        JTextArea challenge = UiComponents.body("Challenge: " + mission.getChallenge(),
                UiTheme.SMALL_BOLD, new Color(0xF4E5AC));
        challenge.setAlignmentX(LEFT_ALIGNMENT);
        challenge.setMaximumSize(new Dimension(620, 40));
        text.add(challenge);
        text.add(UiComponents.spacer(0, 13));

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(LEFT_ALIGNMENT);
        chips.add(new PillLabel("Target " + mission.getTargetScore() + " points",
                new Color(255, 255, 255, 32), UiTheme.WHITE));
        chips.add(new PillLabel(progress.getActionUseCounts().size() + " actions used",
                new Color(255, 255, 255, 32), UiTheme.WHITE));
        chips.add(new PillLabel("Objective " + progress.getProgressPercent() + "%",
                new Color(255, 255, 255, 32), UiTheme.LIME));
        text.add(chips);

        hero.add(text, BorderLayout.CENTER);
        hero.add(buildLiveStats(mission, progress), BorderLayout.EAST);
        return hero;
    }

    private JPanel buildLiveStats(Mission mission, MissionProgress progress) {
        JPanel stats = new JPanel(new GridLayout(3, 1, 0, 8));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(200, 200));

        stats.add(liveStat("MISSION SCORE",
                progress.getScore() + " / " + mission.getTargetScore(),
                UiTheme.WHITE, progress.getProgressPercent(),
                progress.getScore() >= mission.getTargetScore()));
        stats.add(liveStat("ENERGY LEFT",
                progress.getEnergyRemaining() + " / " + progress.getEnergyBudget(),
                UiTheme.LIME, progress.getEnergyBudget() == 0 ? 0
                        : progress.getEnergyRemaining() * 100 / progress.getEnergyBudget(),
                progress.getEnergyRemaining() > 0));
        stats.add(liveStat("COMBO STREAK",
                progress.getComboStreak() + "x",
                UiTheme.SUN, progress.getComboStreak() * 25,
                progress.getComboStreak() > 0));
        return stats;
    }

    private JPanel liveStat(String label, String value, Color valueColor,
                            int percent, boolean healthy) {
        RoundedPanel card = new RoundedPanel(new Color(255, 255, 255, 26), 12, false);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UiComponents.label(label, UiTheme.TINY_BOLD, new Color(0xCBE8D3)),
                BorderLayout.WEST);
        top.add(UiComponents.label(value, UiTheme.H3, valueColor), BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        EcoProgressBar bar = new EcoProgressBar(100, Math.max(0, Math.min(100, percent)));
        bar.setColors(healthy ? valueColor : UiTheme.DANGER,
                healthy ? UiTheme.LIME : UiTheme.CORAL);
        bar.setTrackColor(new Color(255, 255, 255, 30));
        bar.setShowText(false);
        bar.setPreferredSize(new Dimension(160, 9));
        card.add(bar, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildObjectiveCard(Mission mission, MissionProgress progress) {
        RoundedPanel card = UiComponents.card();
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleBlock = UiComponents.vertical();
        titleBlock.add(UiComponents.label("Mission objective", UiTheme.H3, UiTheme.INK));
        JTextArea objective = UiComponents.body(mission.getObjectiveDescription(),
                UiTheme.SMALL, UiTheme.INK_SOFT);
        objective.setMaximumSize(new Dimension(720, 36));
        titleBlock.add(objective);
        header.add(titleBlock, BorderLayout.WEST);

        String statusText;
        Color statusBackground;
        Color statusForeground;
        if (progress.isFailed()) {
            statusText = "Out of energy";
            statusBackground = UiTheme.DANGER_SOFT;
            statusForeground = UiTheme.DANGER;
        } else if (progress.isObjectiveMet()) {
            statusText = "Objective met";
            statusBackground = new Color(0xDFF5E4);
            statusForeground = UiTheme.FOREST_700;
        } else {
            statusText = "In progress";
            statusBackground = new Color(0xFFF3D6);
            statusForeground = new Color(0x876414);
        }
        header.add(new PillLabel(statusText, statusBackground, statusForeground),
                BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JPanel center = UiComponents.vertical();
        center.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        EcoProgressBar objectiveBar = new EcoProgressBar(mission.getTargetScore(),
                progress.getScore());
        objectiveBar.setCaption("Score toward target");
        objectiveBar.setAlignmentX(LEFT_ALIGNMENT);
        objectiveBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        objectiveBar.setPreferredSize(new Dimension(600, 24));
        center.add(objectiveBar);
        center.add(UiComponents.spacer(0, 10));

        JPanel required = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        required.setOpaque(false);
        required.setAlignmentX(LEFT_ALIGNMENT);
        if (mission.getRequiredActionIds().isEmpty()) {
            required.add(new PillLabel("No required actions - reach the target score",
                    UiTheme.MINT, UiTheme.FOREST_700));
        } else {
            required.add(UiComponents.label("Required:", UiTheme.TINY_BOLD,
                    UiTheme.INK_SOFT));
            for (String actionId : mission.getRequiredActionIds()) {
                EcoAction action = mission.findAction(actionId);
                boolean used = progress.getUsedActionIds().contains(actionId);
                String name = action == null ? actionId : action.getName();
                required.add(new PillLabel((used ? "✓ " : "• ") + name,
                        used ? new Color(0xDFF5E4) : new Color(0xFFF0D2),
                        used ? UiTheme.FOREST_700 : new Color(0x876414)));
            }
        }
        center.add(required);

        if (progress.isFailed()) {
            center.add(UiComponents.spacer(0, 10));
            center.add(UiComponents.banner(
                    "The energy budget ran out before the objective was met. "
                            + "Restart the attempt or abandon it from the panel below.",
                    UiTheme.DANGER_SOFT, UiTheme.DANGER, GlyphIcon.Glyph.X));
        } else if (progress.isObjectiveMet()) {
            center.add(UiComponents.spacer(0, 10));
            center.add(UiComponents.banner(
                    "Objective complete! Claim the mission reward to bank your score "
                            + "and restore the region.",
                    new Color(0xDFF5E4), UiTheme.FOREST_700, GlyphIcon.Glyph.CHECK));
        }

        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildActionSection(Mission mission, MissionProgress progress) {
        JPanel section = UiComponents.vertical();
        section.setAlignmentX(LEFT_ALIGNMENT);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        JPanel text = UiComponents.vertical();
        text.add(UiComponents.label("Take action", UiTheme.H2, UiTheme.INK));
        text.add(UiComponents.label(
                "Every action spends energy. Preferred actions earn bonus points; "
                        + "repeating the same action breaks your combo.",
                UiTheme.SMALL, UiTheme.MUTED));
        header.add(text, BorderLayout.WEST);
        header.add(new PillLabel(progress.getEnergyRemaining() + " energy left",
                progress.getEnergyRemaining() > 0 ? UiTheme.MINT : UiTheme.DANGER_SOFT,
                progress.getEnergyRemaining() > 0 ? UiTheme.FOREST_700 : UiTheme.DANGER),
                BorderLayout.EAST);
        section.add(header);
        section.add(UiComponents.spacer(0, 11));

        List<EcoAction> actions = mission.getAvailableActions();
        int columns = actions.size() <= 2 ? Math.max(1, actions.size()) : 3;
        JPanel grid = new JPanel(new GridLayout(0, columns, 14, 14));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                ((actions.size() + columns - 1) / columns) * 266));

        boolean missionActive = progress.isActive();
        for (EcoAction action : actions) {
            grid.add(new ActionCard(action, mission, progress, missionActive,
                    () -> performAction(action.getActionId())));
        }
        section.add(grid);
        return section;
    }

    private JPanel buildBottomRow(Mission mission, MissionProgress progress) {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);

        row.add(buildLogCard(), BorderLayout.CENTER);
        row.add(buildControlCard(mission, progress), BorderLayout.EAST);
        return row;
    }

    private JPanel buildLogCard() {
        RoundedPanel card = UiComponents.card();
        card.setPreferredSize(new Dimension(720, 250));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiComponents.label("Mission log", UiTheme.H3, UiTheme.INK),
                BorderLayout.WEST);
        header.add(UiComponents.label("Most recent actions",
                UiTheme.TINY, UiTheme.MUTED), BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JPanel list = UiComponents.vertical();
        list.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        list.setAlignmentX(LEFT_ALIGNMENT);

        if (actionLog.isEmpty()) {
            list.add(UiComponents.label("No actions yet - choose a card above.",
                    UiTheme.SMALL, UiTheme.MUTED));
        } else {
            int start = Math.max(0, actionLog.size() - 7);
            for (int i = start; i < actionLog.size(); i++) {
                list.add(logRow(actionLog.get(i), i == actionLog.size() - 1));
                list.add(UiComponents.spacer(0, 5));
            }
        }

        JScrollPane logScroll = UiComponents.scroll(list);
        logScroll.setPreferredSize(new Dimension(660, 180));
        card.add(logScroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel logRow(String text, boolean latest) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.LEAF, 14,
                latest ? UiTheme.EMERALD : UiTheme.MUTED)), BorderLayout.WEST);
        JTextArea line = UiComponents.body(text, UiTheme.SMALL,
                latest ? UiTheme.INK : UiTheme.INK_SOFT);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        row.add(line, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return row;
    }

    private JPanel buildControlCard(Mission mission, MissionProgress progress) {
        RoundedPanel card = UiComponents.card();
        card.setPreferredSize(new Dimension(330, 250));

        JPanel content = UiComponents.vertical();
        content.add(UiComponents.label("Mission controls", UiTheme.H3, UiTheme.INK));
        content.add(UiComponents.spacer(0, 4));
        JTextArea hint = UiComponents.body(
                "Claim the reward when the objective is met, or restart for a cleaner run.",
                UiTheme.TINY, UiTheme.MUTED);
        hint.setMaximumSize(new Dimension(280, 40));
        content.add(hint);
        content.add(UiComponents.spacer(0, 12));

        boolean canClaim = progress.isObjectiveMet();
        EcoButton claim = new EcoButton("Claim Reward", EcoButton.Variant.PRIMARY,
                GlyphIcon.Glyph.TROPHY);
        claim.setAlignmentX(LEFT_ALIGNMENT);
        claim.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        claim.setEnabled(canClaim);
        claim.addActionListener(event -> completeMission());
        content.add(claim);
        content.add(UiComponents.spacer(0, 8));

        EcoButton restart = new EcoButton("Restart Attempt", EcoButton.Variant.SECONDARY,
                GlyphIcon.Glyph.SPARKLE);
        restart.setAlignmentX(LEFT_ALIGNMENT);
        restart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        restart.addActionListener(event -> restartMission());
        content.add(restart);
        content.add(UiComponents.spacer(0, 8));

        EcoButton abandon = new EcoButton("Abandon Mission", EcoButton.Variant.DANGER,
                GlyphIcon.Glyph.X);
        abandon.setAlignmentX(LEFT_ALIGNMENT);
        abandon.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        abandon.addActionListener(event -> abandonMission());
        content.add(abandon);
        content.add(UiComponents.spacer(0, 8));

        EcoButton back = new EcoButton("Back to Adventure Map", EcoButton.Variant.GHOST,
                GlyphIcon.Glyph.ARROW_LEFT);
        back.setAlignmentX(LEFT_ALIGNMENT);
        back.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        back.addActionListener(event -> host.showScreen(ScreenId.LEVEL_SELECT));
        content.add(back);

        content.add(UiComponents.vGlue());
        JTextArea collected = UiComponents.body(
                "Score is banked only when you claim the reward.",
                UiTheme.TINY, UiTheme.MUTED);
        collected.setAlignmentX(LEFT_ALIGNMENT);
        collected.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        content.add(collected);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    private void performAction(String actionId) {
        rememberScroll();
        try {
            ActionOutcome outcome = session.performAction(actionId);
            actionLog.add(outcome.getSummary());
            if (session.isActiveMissionFailed()) {
                actionLog.add("Mission failed: the energy budget is empty and the "
                        + "objective is not complete. Restart to try a different mix.");
            } else if (session.isActiveMissionComplete()) {
                actionLog.add("Objective complete! Claim your reward from the controls.");
            }
        } catch (EcoQuestException ex) {
            showError(ex.getMessage() == null
                    ? "That action could not be performed." : ex.getMessage());
        } catch (RuntimeException ex) {
            showError("Unexpected error: " + ex.getMessage());
        }
        rebuild();
    }

    private void completeMission() {
        rememberScroll();
        try {
            session.completeMission();
            host.showScreen(ScreenId.RESULTS);
        } catch (EcoQuestException ex) {
            showError(ex.getMessage() == null
                    ? "The mission could not be completed." : ex.getMessage());
            rebuild();
        }
    }

    private void restartMission() {
        boolean confirmed = confirm(
                "Restart this mission from the beginning?\n"
                        + "Score and health changes from the current attempt will be rolled back.",
                "Restart attempt?");
        if (!confirmed) {
            return;
        }
        rememberScroll();
        try {
            session.restartMission();
            actionLog.clear();
            logMissionId = null;
            desiredScroll = 0;
        } catch (EcoQuestException ex) {
            showError(ex.getMessage() == null
                    ? "The mission could not be restarted." : ex.getMessage());
        }
        rebuild();
    }

    private void abandonMission() {
        boolean confirmed = confirm(
                "Abandon this mission?\n"
                        + "All score and environmental progress from this attempt will be lost.",
                "Abandon mission?");
        if (!confirmed) {
            return;
        }
        try {
            session.abandonMission();
            host.showScreen(ScreenId.LEVEL_SELECT);
        } catch (EcoQuestException ex) {
            showError(ex.getMessage() == null
                    ? "The mission could not be abandoned." : ex.getMessage());
        }
    }

    private void rememberScroll() {
        if (pageScroll != null) {
            desiredScroll = pageScroll.getVerticalScrollBar().getValue();
        }
    }
}
