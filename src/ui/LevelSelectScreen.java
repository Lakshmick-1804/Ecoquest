package ui;

import exceptions.EcoQuestException;
import levels.EnvironmentLevel;
import missions.Mission;
import missions.MissionStatus;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * Screen 5 - level map and mission picker.
 *
 * <p>The top half shows the four illustrated regions; the lower half shows the
 * selected region's briefing, scoring rule and three mission rows. Starting a
 * mission asks for confirmation when another attempt is still active so the
 * player never loses progress by accident.</p>
 */
public class LevelSelectScreen extends BaseScreen {

    public LevelSelectScreen(ScreenHost host) {
        super(host);
    }

    @Override
    protected void build() {
        if (!session.hasPlayer()) {
            host.showScreen(ScreenId.REGISTRATION);
            return;
        }

        add(header(ScreenId.LEVEL_SELECT), BorderLayout.NORTH);
        JPanel body = body();

        JPanel content = UiComponents.vertical();
        content.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        content.add(buildTitleRow());
        content.add(UiComponents.spacer(0, 16));
        content.add(buildLevelGrid());
        content.add(UiComponents.spacer(0, 18));

        EnvironmentLevel selected = resolveSelectedLevel();
        if (selected == null) {
            content.add(UiComponents.banner("No levels are available.",
                    UiTheme.DANGER_SOFT, UiTheme.DANGER, GlyphIcon.Glyph.X));
        } else {
            content.add(buildLevelDetail(selected));
        }

        body.add(UiComponents.scroll(content), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildTitleRow() {
        JPanel row = new JPanel(new BorderLayout(16, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JPanel text = UiComponents.vertical();
        JLabel eyebrow = UiComponents.label("ADVENTURE MAP", UiTheme.TINY_BOLD, UiTheme.EMERALD);
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);
        text.add(eyebrow);
        text.add(UiComponents.spacer(0, 4));
        JLabel title = UiComponents.label("Choose where to make a difference",
                UiTheme.H1, UiTheme.INK);
        title.setAlignmentX(LEFT_ALIGNMENT);
        text.add(title);
        text.add(UiComponents.spacer(0, 4));
        JTextArea subtitle = UiComponents.body(
                "Complete a region's three missions to restore its environmental health "
                        + "and unlock the next landscape.",
                UiTheme.SMALL, UiTheme.MUTED);
        subtitle.setMaximumSize(new Dimension(700, 36));
        text.add(subtitle);
        row.add(text, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 4));
        right.setOpaque(false);
        right.add(new PillLabel(session.getEcoPoints() + " eco-points",
                UiTheme.MINT, UiTheme.FOREST_700));
        right.add(new PillLabel(session.getOverallHealthStatus(),
                UiTheme.alpha(UiTheme.healthColor(session.getOverallHealth()), 42),
                UiTheme.FOREST_800));
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private JPanel buildLevelGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 560));

        EnvironmentLevel selected = resolveSelectedLevel();
        for (EnvironmentLevel level : session.getLevels()) {
            boolean unlocked = session.isLevelUnlocked(level);
            boolean isSelected = selected != null
                    && selected.getLevelNumber() == level.getLevelNumber();
            int percent = session.getLevelCompletionPercentage(level);
            int completed = session.getCompletedMissions(level);
            grid.add(new LevelCard(level, unlocked, percent, completed, isSelected, () -> {
                session.setSelectedLevel(level);
                rebuild();
            }));
        }
        return grid;
    }

    private JPanel buildLevelDetail(EnvironmentLevel level) {
        boolean unlocked = session.isLevelUnlocked(level);

        RoundedPanel detail = new RoundedPanel(UiTheme.PAPER, UiTheme.LINE,
                UiTheme.RADIUS_LARGE, true);
        detail.setLayout(new BorderLayout());
        detail.setAlignmentX(LEFT_ALIGNMENT);

        EcoArt art = new EcoArt(EcoArt.sceneForLevel(level.getLevelNumber()), 0);
        art.setLayout(new BorderLayout());
        art.setPreferredSize(new Dimension(900, 150));
        art.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel overlay = new JPanel(new BorderLayout());
        overlay.setOpaque(false);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chips.setOpaque(false);
        chips.add(new PillLabel("LEVEL " + level.getLevelNumber(),
                new Color(255, 255, 255, 225), UiTheme.FOREST_900));
        chips.add(new PillLabel(level.getHealthStatus(),
                new Color(12, 52, 33, 185), UiTheme.WHITE));
        chips.add(new PillLabel(level.getEnvironmentalHealth() + "% health",
                new Color(12, 52, 33, 185), UiTheme.LIME));
        overlay.add(chips, BorderLayout.WEST);

        JPanel detailTitle = new JPanel();
        detailTitle.setOpaque(false);
        detailTitle.setLayout(new BoxLayout(detailTitle, BoxLayout.Y_AXIS));
        JLabel name = UiComponents.label(level.getLevelName(), UiTheme.H1, UiTheme.WHITE);
        name.setAlignmentX(LEFT_ALIGNMENT);
        detailTitle.add(name);
        JLabel theme = UiComponents.label(level.getTheme().toUpperCase(),
                UiTheme.TINY_BOLD, new Color(0xD9EEDF));
        theme.setAlignmentX(LEFT_ALIGNMENT);
        detailTitle.add(theme);
        overlay.add(detailTitle, BorderLayout.SOUTH);
        art.add(overlay, BorderLayout.CENTER);
        detail.add(art, BorderLayout.NORTH);

        JPanel content = UiComponents.vertical();
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 20, 22));

        JTextArea description = UiComponents.body(level.getDescription(),
                UiTheme.BODY, UiTheme.INK_SOFT);
        description.setAlignmentX(LEFT_ALIGNMENT);
        description.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        content.add(description);
        content.add(UiComponents.spacer(0, 10));

        RoundedPanel challenge = new RoundedPanel(UiTheme.MINT,
                UiTheme.RADIUS_SMALL);
        challenge.setLayout(new BorderLayout(10, 0));
        challenge.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        challenge.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        challenge.setAlignmentX(LEFT_ALIGNMENT);
        challenge.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.FLAG, 18,
                UiTheme.FOREST_700)), BorderLayout.WEST);
        JTextArea challengeText = UiComponents.body(
                "Challenge: " + level.getChallenge(), UiTheme.SMALL, UiTheme.INK_SOFT);
        challengeText.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        challenge.add(challengeText, BorderLayout.CENTER);
        content.add(challenge);
        content.add(UiComponents.spacer(0, 8));

        RoundedPanel scoring = new RoundedPanel(new Color(0xFFF7E3),
                UiTheme.RADIUS_SMALL);
        scoring.setLayout(new BorderLayout(10, 0));
        scoring.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        scoring.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        scoring.setAlignmentX(LEFT_ALIGNMENT);
        scoring.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.SPARKLE, 18,
                UiTheme.GOLD)), BorderLayout.WEST);
        JTextArea scoringText = UiComponents.body(
                "Scoring rule: " + level.getScoringRuleDescription(),
                UiTheme.SMALL, new Color(0x7A5B18));
        scoringText.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        scoring.add(scoringText, BorderLayout.CENTER);
        content.add(scoring);
        content.add(UiComponents.spacer(0, 16));

        JPanel missionHeader = new JPanel(new BorderLayout());
        missionHeader.setOpaque(false);
        missionHeader.setAlignmentX(LEFT_ALIGNMENT);
        missionHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        missionHeader.add(UiComponents.label("Missions in this region",
                UiTheme.H3, UiTheme.INK), BorderLayout.WEST);
        missionHeader.add(new PillLabel(session.getCompletedMissions(level)
                        + " / " + level.getMissionCount() + " complete",
                UiTheme.MINT, UiTheme.FOREST_700), BorderLayout.EAST);
        content.add(missionHeader);
        content.add(UiComponents.spacer(0, 10));

        if (!unlocked) {
            content.add(UiComponents.banner(
                    "Locked - complete the previous region and reach "
                            + level.getRequiredPointsToUnlock()
                            + " eco-points to open this level.",
                    UiTheme.DANGER_SOFT, UiTheme.DANGER, GlyphIcon.Glyph.LOCK));
            content.add(UiComponents.spacer(0, 12));
        }

        for (Mission mission : level.getMissions()) {
            MissionStatus status = session.getMissionStatus(mission);
            content.add(new MissionRow(mission, status,
                    () -> openMission(mission)));
            content.add(UiComponents.spacer(0, 10));
        }

        detail.add(content, BorderLayout.CENTER);
        return detail;
    }

    private EnvironmentLevel resolveSelectedLevel() {
        EnvironmentLevel selected = session.getSelectedLevel();
        if (selected != null) {
            return selected;
        }
        for (EnvironmentLevel level : session.getLevels()) {
            if (session.isLevelUnlocked(level)) {
                session.setSelectedLevel(level);
                return level;
            }
        }
        if (!session.getLevels().isEmpty()) {
            EnvironmentLevel first = session.getLevels().get(0);
            session.setSelectedLevel(first);
            return first;
        }
        return null;
    }

    /**
     * Starts, resumes or retries a mission after confirmation when needed.
     */
    private void openMission(Mission mission) {
        try {
            Mission active = session.getActiveMission();
            boolean sameMission = active != null
                    && active.getMissionId().equals(mission.getMissionId());

            if (active != null && !sameMission) {
                boolean switchMission = confirm(
                        "You still have \"" + active.getTitle() + "\" in progress.\n"
                                + "Abandon it and start \"" + mission.getTitle() + "\"?\n\n"
                                + "Score and health changes from the current attempt "
                                + "will be rolled back.",
                        "Switch mission?");
                if (!switchMission) {
                    return;
                }
            }

            if (sameMission && session.isActiveMissionFailed()) {
                session.restartMission();
            } else {
                session.startMission(mission);
            }
            host.showScreen(ScreenId.MISSION);
        } catch (EcoQuestException ex) {
            showError(friendlyMessage(ex));
        } catch (RuntimeException ex) {
            showError("The mission could not be started.\n" + ex.getMessage());
        }
    }

    private String friendlyMessage(EcoQuestException exception) {
        String message = exception.getMessage();
        return message == null || message.trim().isEmpty()
                ? "The game could not start this mission." : message;
    }
}
