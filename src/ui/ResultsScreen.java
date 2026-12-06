package ui;

import levels.EnvironmentLevel;
import missions.Mission;
import missions.MissionResult;
import missions.PerformanceGrade;
import player.Achievement;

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
import java.util.List;

/**
 * Screen 7 - mission results and rewards.
 *
 * <p>Everything shown here comes from the backend {@link MissionResult}, so the
 * score, completion reward, grade, health gained and newly unlocked levels are
 * authoritative rather than recomputed by the UI.</p>
 */
public class ResultsScreen extends BaseScreen {

    public ResultsScreen(ScreenHost host) {
        super(host);
    }

    @Override
    protected void build() {
        if (!session.hasPlayer()) {
            host.showScreen(ScreenId.REGISTRATION);
            return;
        }
        MissionResult result = session.getLastResult();
        if (result == null) {
            host.showScreen(ScreenId.DASHBOARD);
            return;
        }

        add(header(ScreenId.RESULTS), BorderLayout.NORTH);
        JPanel body = body();

        JPanel content = UiComponents.vertical();
        content.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        content.add(buildHero(result));
        content.add(UiComponents.spacer(0, 16));
        content.add(buildStats(result));
        content.add(UiComponents.spacer(0, 16));

        if (!result.getUnlockedLevelNames().isEmpty()) {
            content.add(buildUnlockBanner(result));
            content.add(UiComponents.spacer(0, 16));
        }

        List<Achievement> newlyUnlocked = session.getNewlyUnlocked();
        if (!newlyUnlocked.isEmpty()) {
            content.add(buildAchievementSection(newlyUnlocked));
            content.add(UiComponents.spacer(0, 16));
        }

        content.add(buildProgressCard(result));
        content.add(UiComponents.spacer(0, 18));
        content.add(buildActions(result));

        body.add(UiComponents.scroll(content), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildHero(MissionResult result) {
        RoundedPanel hero = new RoundedPanel(UiTheme.FOREST_900,
                UiTheme.RADIUS_LARGE, true);
        hero.setLayout(new BorderLayout(22, 0));
        hero.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 24));
        hero.setAlignmentX(LEFT_ALIGNMENT);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        JPanel text = UiComponents.vertical();
        JLabel kicker = UiComponents.label("MISSION COMPLETE", UiTheme.TINY_BOLD, UiTheme.LIME);
        kicker.setAlignmentX(LEFT_ALIGNMENT);
        text.add(kicker);
        text.add(UiComponents.spacer(0, 8));

        JLabel title = UiComponents.label(result.getMissionTitle(), UiTheme.HERO,
                UiTheme.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);
        text.add(title);
        text.add(UiComponents.spacer(0, 5));

        JTextArea message = UiComponents.body(result.getMessage(), UiTheme.BODY,
                new Color(0xD9EEDF));
        message.setAlignmentX(LEFT_ALIGNMENT);
        message.setMaximumSize(new Dimension(720, 62));
        text.add(message);
        text.add(UiComponents.spacer(0, 14));

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(LEFT_ALIGNMENT);
        chips.add(new PillLabel(result.getLevelName(),
                new Color(255, 255, 255, 32), UiTheme.WHITE));
        chips.add(new PillLabel("+" + result.getTotalAwarded() + " eco-points",
                new Color(255, 255, 255, 32), UiTheme.LIME));
        chips.add(new PillLabel(result.getGrade().getLabel(),
                new Color(255, 255, 255, 32), UiTheme.SUN));
        text.add(chips);

        hero.add(text, BorderLayout.CENTER);
        hero.add(buildGradeBadge(result.getGrade()), BorderLayout.EAST);
        return hero;
    }

    private JPanel buildGradeBadge(PerformanceGrade grade) {
        RoundedPanel wrapper = new RoundedPanel(new Color(255, 255, 255, 28), 22, false);
        wrapper.setPreferredSize(new Dimension(176, 176));
        wrapper.setLayout(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel letter = UiComponents.label(grade.name(), new java.awt.Font(
                UiTheme.FAMILY, java.awt.Font.BOLD, 72), gradeColor(grade));
        letter.setAlignmentX(CENTER_ALIGNMENT);
        center.add(letter);
        center.add(UiComponents.spacer(0, 1));

        JLabel label = UiComponents.label(grade.getLabel().substring(
                        grade.getLabel().indexOf('-') + 1).trim(),
                UiTheme.TINY_BOLD, UiTheme.WHITE);
        label.setAlignmentX(CENTER_ALIGNMENT);
        center.add(label);
        center.add(UiComponents.spacer(0, 3));
        JLabel gradeWord = UiComponents.label("PERFORMANCE GRADE",
                UiTheme.TINY, new Color(0xCBE8D3));
        gradeWord.setAlignmentX(CENTER_ALIGNMENT);
        center.add(gradeWord);

        wrapper.add(center, BorderLayout.CENTER);
        return wrapper;
    }

    private Color gradeColor(PerformanceGrade grade) {
        switch (grade) {
            case S:
                return UiTheme.GOLD;
            case A:
                return UiTheme.LIME;
            case B:
                return new Color(0x8FD6DD);
            case C:
                return UiTheme.SUN;
            default:
                return UiTheme.WHITE;
        }
    }

    private JPanel buildStats(MissionResult result) {
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 122));

        stats.add(new StatCard(GlyphIcon.Glyph.TARGET, "Mission score",
                String.valueOf(result.getScore()), "Target " + result.getTargetScore(),
                UiTheme.WATER));
        stats.add(new StatCard(GlyphIcon.Glyph.SPARKLE, "Completion reward",
                "+" + result.getCompletionReward(), "Level reward formula",
                UiTheme.GOLD));
        stats.add(new StatCard(GlyphIcon.Glyph.LEAF, "Eco-points now",
                String.valueOf(result.getTotalEcoPoints()), "Lifetime total",
                UiTheme.EMERALD));
        stats.add(new StatCard(GlyphIcon.Glyph.HEART, "Health gained",
                "+" + result.getHealthGained(), "This mission",
                UiTheme.CORAL));
        return stats;
    }

    private JPanel buildUnlockBanner(MissionResult result) {
        RoundedPanel banner = new RoundedPanel(new Color(0xDFF5E4),
                UiTheme.alpha(UiTheme.EMERALD, 120), UiTheme.RADIUS, false);
        banner.setLayout(new BorderLayout(12, 0));
        banner.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));
        banner.setAlignmentX(LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        banner.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.LOCK, 24,
                UiTheme.FOREST_700)), BorderLayout.WEST);

        JPanel text = UiComponents.vertical();
        text.add(UiComponents.label("New level unlocked!", UiTheme.BODY_BOLD,
                UiTheme.FOREST_800));
        text.add(UiComponents.label(String.join("  •  ", result.getUnlockedLevelNames()),
                UiTheme.SMALL, UiTheme.FOREST_700));
        banner.add(text, BorderLayout.CENTER);
        return banner;
    }

    private JPanel buildAchievementSection(List<Achievement> achievements) {
        JPanel section = UiComponents.vertical();
        section.setAlignmentX(LEFT_ALIGNMENT);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        JPanel text = UiComponents.vertical();
        text.add(UiComponents.label("New achievements unlocked", UiTheme.H2, UiTheme.INK));
        text.add(UiComponents.label("Your profile now stores these permanently.",
                UiTheme.SMALL, UiTheme.MUTED));
        header.add(text, BorderLayout.WEST);
        header.add(new PillLabel("+" + achievements.size() + " unlocked",
                new Color(0xFFF4D8), new Color(0x8A6415)), BorderLayout.EAST);
        section.add(header);
        section.add(UiComponents.spacer(0, 10));

        JPanel grid = new JPanel(new GridLayout(0,
                achievements.size() == 1 ? 1 : 2, 14, 14));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        for (Achievement achievement : achievements) {
            grid.add(new AchievementCard(achievement, true,
                    session.getAchievementTotal(achievement),
                    session.getAchievementTotal(achievement)));
        }
        section.add(grid);
        return section;
    }

    private JPanel buildProgressCard(MissionResult result) {
        RoundedPanel card = UiComponents.card();
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiComponents.label("Region and world impact", UiTheme.H3, UiTheme.INK),
                BorderLayout.WEST);
        header.add(new PillLabel(result.getLevelName(),
                UiTheme.MINT, UiTheme.FOREST_700), BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JPanel center = UiComponents.vertical();
        center.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JPanel levelRow = new JPanel(new BorderLayout());
        levelRow.setOpaque(false);
        levelRow.setAlignmentX(LEFT_ALIGNMENT);
        levelRow.add(UiComponents.label(result.getLevelName() + " health",
                UiTheme.SMALL_BOLD, UiTheme.INK_SOFT), BorderLayout.WEST);
        levelRow.add(UiComponents.label(result.getLevelHealth() + "%",
                UiTheme.SMALL_BOLD, UiTheme.healthColor(result.getLevelHealth())),
                BorderLayout.EAST);
        center.add(levelRow);
        center.add(UiComponents.spacer(0, 5));

        EcoProgressBar levelBar = new EcoProgressBar(100, result.getLevelHealth());
        levelBar.setHealthValue(result.getLevelHealth());
        levelBar.setShowText(false);
        levelBar.setAlignmentX(LEFT_ALIGNMENT);
        levelBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 15));
        center.add(levelBar);
        center.add(UiComponents.spacer(0, 12));

        JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        meta.setOpaque(false);
        meta.setAlignmentX(LEFT_ALIGNMENT);
        meta.add(new PillLabel(result.getRemainingEnergy() + " energy left",
                new Color(0xFFF3D6), new Color(0x876414)));
        meta.add(new PillLabel(session.getCompletionPercentage() + "% of EcoQuest complete",
                UiTheme.MINT, UiTheme.FOREST_700));
        meta.add(new PillLabel(session.getUnlockedAchievementCount()
                        + " / 5 achievements",
                new Color(0xFFF4D8), new Color(0x8A6415)));
        center.add(meta);

        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildActions(MissionResult result) {
        RoundedPanel card = new RoundedPanel(UiTheme.MINT,
                UiTheme.alpha(UiTheme.EMERALD, 70), UiTheme.RADIUS, false);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));

        Mission next = session.getNextMission();
        JPanel text = UiComponents.vertical();
        text.add(UiComponents.label(next == null
                        ? "Every mission is complete. You are an Eco Hero."
                        : "Ready for the next mission?",
                UiTheme.H3, UiTheme.INK));
        EnvironmentLevel nextLevel = session.getLevelForMission(next);
        text.add(UiComponents.label(next == null
                        ? "Revisit any region or open your achievement gallery."
                        : (nextLevel == null ? "Adventure map" : nextLevel.getLevelName())
                                + "  •  " + next.getTitle(),
                UiTheme.SMALL, UiTheme.INK_SOFT));
        card.add(text, BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        EcoButton achievements = new EcoButton("Achievements", EcoButton.Variant.SECONDARY,
                GlyphIcon.Glyph.TROPHY);
        achievements.addActionListener(event -> host.showScreen(ScreenId.ACHIEVEMENTS));
        buttons.add(achievements);

        EcoButton dashboard = new EcoButton("Dashboard", EcoButton.Variant.SECONDARY,
                GlyphIcon.Glyph.HOME);
        dashboard.addActionListener(event -> host.showScreen(ScreenId.DASHBOARD));
        buttons.add(dashboard);

        EcoButton nextButton = new EcoButton(next == null ? "Adventure Map" : "Next Mission",
                EcoButton.Variant.PRIMARY, GlyphIcon.Glyph.ARROW_RIGHT);
        nextButton.addActionListener(event -> {
            if (next != null) {
                session.setSelectedLevel(session.getLevelForMission(next));
            }
            host.showScreen(ScreenId.LEVEL_SELECT);
        });
        buttons.add(nextButton);
        card.add(buttons, BorderLayout.EAST);
        return card;
    }
}
