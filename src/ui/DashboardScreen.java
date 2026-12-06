package ui;

import levels.EnvironmentLevel;
import missions.Mission;
import missions.MissionStatus;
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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.Set;

/**
 * Screen 4 - the player dashboard with live totals, world health and next steps.
 */
public class DashboardScreen extends BaseScreen {

    private static final String[] ECO_TIPS = {
            "A single dripping tap can waste more than 5,000 litres of water a year. "
                    + "Fixing leaks is the cheapest form of water conservation.",
            "Trees cool city streets by up to 5°C and absorb storm-water runoff. "
                    + "Urban forests are real infrastructure.",
            "Recycling one aluminium can saves enough energy to power a television "
                    + "for about three hours.",
            "Sea turtles often mistake plastic bags for jellyfish. Clearing a beach "
                    + "protects hatchlings before they reach the water.",
            "Healthy rivers support more than wildlife: they supply drinking water, "
                    + "irrigation and local livelihoods."
    };

    public DashboardScreen(ScreenHost host) {
        super(host);
    }

    @Override
    protected void build() {
        if (!session.hasPlayer()) {
            host.showScreen(ScreenId.REGISTRATION);
            return;
        }

        add(header(ScreenId.DASHBOARD), BorderLayout.NORTH);
        JPanel body = body();
        JPanel content = UiComponents.vertical();
        content.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        content.add(buildHero());
        content.add(UiComponents.spacer(0, 16));
        content.add(buildStats());
        content.add(UiComponents.spacer(0, 16));

        JPanel columns = new JPanel(new GridBagLayout());
        columns.setOpaque(false);
        columns.setAlignmentX(LEFT_ALIGNMENT);

        JPanel left = UiComponents.vertical();
        left.add(buildWorldCard());
        left.add(UiComponents.spacer(0, 16));
        left.add(buildAchievementsCard());

        JPanel right = UiComponents.vertical();
        right.add(buildNextMissionCard());
        right.add(UiComponents.spacer(0, 16));
        right.add(buildTipCard());

        GridBagConstraints leftConstraints = new GridBagConstraints();
        leftConstraints.gridx = 0;
        leftConstraints.gridy = 0;
        leftConstraints.weightx = 0.63;
        leftConstraints.weighty = 1;
        leftConstraints.fill = GridBagConstraints.BOTH;
        leftConstraints.anchor = GridBagConstraints.NORTH;
        leftConstraints.insets = new Insets(0, 0, 0, 16);
        columns.add(left, leftConstraints);

        GridBagConstraints rightConstraints = new GridBagConstraints();
        rightConstraints.gridx = 1;
        rightConstraints.gridy = 0;
        rightConstraints.weightx = 0.37;
        rightConstraints.weighty = 1;
        rightConstraints.fill = GridBagConstraints.BOTH;
        rightConstraints.anchor = GridBagConstraints.NORTH;
        columns.add(right, rightConstraints);

        content.add(columns);
        body.add(UiComponents.scroll(content), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildHero() {
        RoundedPanel hero = new RoundedPanel(UiTheme.FOREST_900, UiTheme.RADIUS_LARGE, true);
        hero.setLayout(new BorderLayout());
        hero.setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 22));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        hero.setAlignmentX(LEFT_ALIGNMENT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel eyebrow = UiComponents.label("YOUR ECO RANGER JOURNEY", UiTheme.TINY_BOLD,
                UiTheme.LIME);
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);
        text.add(eyebrow);
        text.add(UiComponents.spacer(0, 7));

        JLabel title = UiComponents.label("Good to see you, " + session.getPlayerName() + ".",
                UiTheme.HERO, UiTheme.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);
        text.add(title);
        text.add(UiComponents.spacer(0, 5));

        Mission active = session.getActiveMission();
        String line;
        if (active != null) {
            line = "Mission in progress: " + active.getTitle()
                    + ". Your actions are waiting for you.";
        } else {
            Mission next = session.getNextMission();
            line = next == null
                    ? "Every mission is complete. The planet is breathing easier because of you."
                    : "Next up: " + next.getTitle() + ". Keep the restoration going.";
        }
        JTextArea subtitle = UiComponents.body(line, UiTheme.BODY,
                new Color(0xD9EEDF));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setMaximumSize(new Dimension(620, 46));
        text.add(subtitle);
        text.add(UiComponents.spacer(0, 16));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(LEFT_ALIGNMENT);

        EcoButton continueButton = new EcoButton(
                active == null ? "Continue Adventure" : "Resume Mission",
                EcoButton.Variant.SUN, GlyphIcon.Glyph.PLAY);
        continueButton.addActionListener(event -> {
            if (session.hasActiveMission()) {
                host.showScreen(ScreenId.MISSION);
            } else {
                host.showScreen(ScreenId.LEVEL_SELECT);
            }
        });
        actions.add(continueButton);

        EcoButton levelMap = new EcoButton("Level Map", EcoButton.Variant.SECONDARY,
                GlyphIcon.Glyph.MAP);
        levelMap.addActionListener(event -> host.showScreen(ScreenId.LEVEL_SELECT));
        actions.add(levelMap);

        EcoButton achievements = new EcoButton("Achievements", EcoButton.Variant.GHOST,
                GlyphIcon.Glyph.TROPHY);
        achievements.addActionListener(event -> host.showScreen(ScreenId.ACHIEVEMENTS));
        actions.add(achievements);

        text.add(actions);

        EcoArt art = new EcoArt(EcoArt.Scene.WELCOME, 20);
        art.setPreferredSize(new Dimension(280, 175));
        art.setMinimumSize(new Dimension(200, 130));

        hero.add(text, BorderLayout.CENTER);
        hero.add(art, BorderLayout.EAST);
        return hero;
    }

    private JPanel buildStats() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 122));

        stats.add(new StatCard(GlyphIcon.Glyph.LEAF, "Eco-points",
                String.valueOf(session.getEcoPoints()),
                "Lifetime total", UiTheme.EMERALD));
        stats.add(new StatCard(GlyphIcon.Glyph.FLAG, "Missions",
                session.getCompletedMissionCount() + " / " + session.getTotalMissionCount(),
                session.getCompletionPercentage() + "% complete", UiTheme.WATER));
        stats.add(new StatCard(GlyphIcon.Glyph.GLOBE, "World health",
                session.getOverallHealth() + "%",
                session.getOverallHealthStatus(), UiTheme.healthColor(session.getOverallHealth())));
        stats.add(new StatCard(GlyphIcon.Glyph.TROPHY, "Achievements",
                session.getUnlockedAchievementCount() + " / 5",
                session.getUnlockedAchievementCount() + " unlocked", UiTheme.GOLD));
        return stats;
    }

    private JPanel buildWorldCard() {
        RoundedPanel card = UiComponents.card();
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 390));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleBlock = UiComponents.vertical();
        titleBlock.add(UiComponents.label("World Restoration", UiTheme.H2, UiTheme.INK));
        titleBlock.add(UiComponents.label("Environmental health across all four regions",
                UiTheme.SMALL, UiTheme.MUTED));
        header.add(titleBlock, BorderLayout.WEST);
        header.add(new PillLabel(session.getOverallHealthStatus(),
                UiTheme.MINT, UiTheme.FOREST_700), BorderLayout.EAST);

        JPanel overall = new JPanel();
        overall.setOpaque(false);
        overall.setLayout(new BoxLayout(overall, BoxLayout.Y_AXIS));
        overall.setBorder(BorderFactory.createEmptyBorder(14, 0, 8, 0));
        EcoProgressBar overallBar = new EcoProgressBar(100, session.getOverallHealth());
        overallBar.setHealthValue(session.getOverallHealth());
        overallBar.setCaption("Planet health");
        overallBar.setAlignmentX(LEFT_ALIGNMENT);
        overallBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        overall.add(overallBar);

        JPanel levels = new JPanel();
        levels.setOpaque(false);
        levels.setLayout(new BoxLayout(levels, BoxLayout.Y_AXIS));
        for (EnvironmentLevel level : session.getLevels()) {
            levels.add(buildLevelRow(level));
            levels.add(UiComponents.spacer(0, 5));
        }

        card.add(header, BorderLayout.NORTH);
        JPanel center = UiComponents.vertical();
        center.add(overall);
        center.add(levels);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildLevelRow(EnvironmentLevel level) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        row.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        RoundedPanel badge = new RoundedPanel(
                UiTheme.alpha(UiTheme.FOREST_700, 22), 10);
        badge.setPreferredSize(new Dimension(38, 38));
        badge.setLayout(new BorderLayout());
        badge.add(new JLabel(new GlyphIcon(
                GlyphIcon.forLevel(level.getLevelNumber()), 19, UiTheme.FOREST_700)),
                BorderLayout.CENTER);
        row.add(badge, BorderLayout.WEST);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        JPanel nameRow = new JPanel(new BorderLayout());
        nameRow.setOpaque(false);
        nameRow.add(UiComponents.label(level.getLevelName(), UiTheme.BODY_BOLD,
                UiTheme.INK), BorderLayout.WEST);
        boolean unlocked = session.isLevelUnlocked(level);
        nameRow.add(UiComponents.label(
                unlocked ? session.getCompletedMissions(level) + "/"
                        + level.getMissionCount() + " missions"
                        : "Locked",
                UiTheme.TINY_BOLD, unlocked ? UiTheme.INK_SOFT : UiTheme.MUTED),
                BorderLayout.EAST);
        center.add(nameRow);
        center.add(UiComponents.spacer(0, 4));
        EcoProgressBar bar = new EcoProgressBar(100, level.getEnvironmentalHealth());
        bar.setHealthValue(level.getEnvironmentalHealth());
        bar.setShowText(false);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        bar.setPreferredSize(new Dimension(240, 11));
        center.add(bar);
        row.add(center, BorderLayout.CENTER);

        row.add(UiComponents.label(level.getEnvironmentalHealth() + "%",
                UiTheme.SMALL_BOLD, UiTheme.healthColor(level.getEnvironmentalHealth())),
                BorderLayout.EAST);
        return row;
    }

    private JPanel buildNextMissionCard() {
        RoundedPanel card = new RoundedPanel(UiTheme.FOREST_900,
                UiTheme.RADIUS_LARGE, true);
        card.setBorder(BorderFactory.createEmptyBorder(21, 23, 21, 23));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        JPanel content = UiComponents.vertical();
        JLabel kicker = UiComponents.label("NEXT OBJECTIVE", UiTheme.TINY_BOLD, UiTheme.LIME);
        kicker.setAlignmentX(LEFT_ALIGNMENT);
        content.add(kicker);
        content.add(UiComponents.spacer(0, 9));

        Mission active = session.getActiveMission();
        Mission next = active != null ? active : session.getNextMission();

        if (next == null) {
            content.add(UiComponents.label("Eco Hero!", UiTheme.H2, UiTheme.WHITE));
            content.add(UiComponents.spacer(0, 6));
            JTextArea done = UiComponents.body(
                    "All 12 missions are complete. Revisit any level or admire your achievements.",
                    UiTheme.SMALL, new Color(0xD9EEDF));
            done.setMaximumSize(new Dimension(330, 56));
            content.add(done);
            content.add(UiComponents.spacer(0, 14));
            EcoButton view = new EcoButton("View Achievements", EcoButton.Variant.SUN,
                    GlyphIcon.Glyph.TROPHY);
            view.setAlignmentX(LEFT_ALIGNMENT);
            view.addActionListener(event -> host.showScreen(ScreenId.ACHIEVEMENTS));
            content.add(view);
        } else {
            content.add(UiComponents.label(next.getTitle(), UiTheme.H2, UiTheme.WHITE));
            content.add(UiComponents.spacer(0, 5));
            EnvironmentLevel level = session.getLevelForMission(next);
            String levelName = level == null ? "EcoQuest" : level.getLevelName();
            JTextArea detail = UiComponents.body(
                    levelName + "  •  " + next.getDifficulty().getLabel()
                            + "  •  target " + next.getTargetScore()
                            + " points  •  " + next.getEnergyBudget() + " energy",
                    UiTheme.SMALL, new Color(0xD9EEDF));
            detail.setMaximumSize(new Dimension(330, 42));
            content.add(detail);
            content.add(UiComponents.spacer(0, 12));
            JPanel pills = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            pills.setOpaque(false);
            pills.add(new PillLabel(active != null ? "In progress" : "Available",
                    new Color(255, 255, 255, 32), UiTheme.WHITE));
            if (!next.getPreferredActionIds().isEmpty()) {
                pills.add(new PillLabel("Preferred actions",
                        new Color(255, 255, 255, 32), UiTheme.LIME));
            }
            content.add(pills);
            content.add(UiComponents.spacer(0, 14));

            EcoButton open = new EcoButton(active != null ? "Resume Mission" : "Open Mission",
                    EcoButton.Variant.SUN, GlyphIcon.Glyph.PLAY);
            open.setAlignmentX(LEFT_ALIGNMENT);
            open.addActionListener(event -> {
                if (active != null) {
                    host.showScreen(ScreenId.MISSION);
                } else {
                    session.setSelectedLevel(level);
                    host.showScreen(ScreenId.LEVEL_SELECT);
                }
            });
            content.add(open);
        }

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTipCard() {
        RoundedPanel card = new RoundedPanel(UiTheme.MINT,
                UiTheme.alpha(UiTheme.EMERALD, 80), UiTheme.RADIUS, false);
        card.setBorder(BorderFactory.createEmptyBorder(19, 21, 19, 21));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

        JPanel content = UiComponents.vertical();
        JPanel kicker = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        kicker.setOpaque(false);
        kicker.setAlignmentX(LEFT_ALIGNMENT);
        kicker.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.LEAF, 17, UiTheme.FOREST_700)));
        kicker.add(UiComponents.spacer(7, 0));
        kicker.add(UiComponents.label("ECO TIP OF THE DAY", UiTheme.TINY_BOLD,
                UiTheme.FOREST_700));
        content.add(kicker);
        content.add(UiComponents.spacer(0, 9));

        String tip = ECO_TIPS[Math.floorMod(LocalDate.now().getDayOfYear(),
                ECO_TIPS.length)];
        JTextArea tipText = UiComponents.body(tip, UiTheme.SMALL, UiTheme.INK_SOFT);
        tipText.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        content.add(tipText);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildAchievementsCard() {
        RoundedPanel card = UiComponents.card();
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiComponents.label("Achievement Gallery", UiTheme.H3, UiTheme.INK),
                BorderLayout.WEST);
        header.add(new PillLabel(session.getUnlockedAchievementCount() + " / 5",
                UiTheme.MINT, UiTheme.FOREST_700), BorderLayout.EAST);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        Set<Achievement> unlocked = session.getPlayer().getUnlockedAchievements();
        for (Achievement achievement : Achievement.values()) {
            boolean has = unlocked.contains(achievement);
            JPanel row = new JPanel(new BorderLayout(9, 0));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            row.add(new JLabel(new GlyphIcon(
                    has ? GlyphIcon.Glyph.CHECK : GlyphIcon.Glyph.LOCK,
                    16, has ? UiTheme.EMERALD : UiTheme.MUTED)), BorderLayout.WEST);
            row.add(UiComponents.label(achievement.getTitle(), UiTheme.SMALL_BOLD,
                    has ? UiTheme.INK : UiTheme.MUTED), BorderLayout.CENTER);
            row.add(UiComponents.label(has ? "Unlocked" : "Locked", UiTheme.TINY_BOLD,
                    has ? UiTheme.EMERALD : UiTheme.MUTED), BorderLayout.EAST);
            list.add(row);
            list.add(UiComponents.spacer(0, 5));
        }

        EcoButton view = new EcoButton("View All Achievements", EcoButton.Variant.SECONDARY,
                GlyphIcon.Glyph.TROPHY);
        view.setAlignmentX(LEFT_ALIGNMENT);
        view.addActionListener(event -> host.showScreen(ScreenId.ACHIEVEMENTS));

        JPanel center = UiComponents.vertical();
        center.add(list);
        center.add(UiComponents.spacer(0, 10));
        center.add(view);
        card.add(header, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }
}
