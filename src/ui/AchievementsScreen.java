package ui;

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
import java.util.Set;

/**
 * Screen 8 - achievement gallery.
 *
 * <p>All five achievements stay visible whether unlocked or not. Progress for
 * each badge is read through {@link GameSession} so the screen never repeats
 * the achievement rules from the player module.</p>
 */
public class AchievementsScreen extends BaseScreen {

    public AchievementsScreen(ScreenHost host) {
        super(host);
    }

    @Override
    protected void build() {
        if (!session.hasPlayer()) {
            host.showScreen(ScreenId.REGISTRATION);
            return;
        }

        add(header(ScreenId.ACHIEVEMENTS), BorderLayout.NORTH);
        JPanel body = body();

        JPanel content = UiComponents.vertical();
        content.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        content.add(buildHero());
        content.add(UiComponents.spacer(0, 18));
        content.add(buildGallery());
        content.add(UiComponents.spacer(0, 18));
        content.add(buildFooter());

        body.add(UiComponents.scroll(content), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildHero() {
        RoundedPanel hero = new RoundedPanel(UiTheme.FOREST_900,
                UiTheme.RADIUS_LARGE, true);
        hero.setLayout(new BorderLayout(22, 0));
        hero.setBorder(BorderFactory.createEmptyBorder(27, 30, 27, 26));
        hero.setAlignmentX(LEFT_ALIGNMENT);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));

        JPanel text = UiComponents.vertical();
        JLabel kicker = UiComponents.label("ECO RANGER HONOURS", UiTheme.TINY_BOLD,
                UiTheme.LIME);
        kicker.setAlignmentX(LEFT_ALIGNMENT);
        text.add(kicker);
        text.add(UiComponents.spacer(0, 8));

        JLabel title = UiComponents.label("Achievement Gallery", UiTheme.HERO,
                UiTheme.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);
        text.add(title);
        text.add(UiComponents.spacer(0, 6));

        JTextArea subtitle = UiComponents.body(
                "Five badges mark the milestones of your restoration journey. "
                        + "Complete regions and finish the adventure to collect them all.",
                UiTheme.BODY, new Color(0xD9EEDF));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setMaximumSize(new Dimension(640, 48));
        text.add(subtitle);
        text.add(UiComponents.spacer(0, 16));

        int unlocked = session.getUnlockedAchievementCount();
        JPanel progressRow = new JPanel(new BorderLayout());
        progressRow.setOpaque(false);
        progressRow.setAlignmentX(LEFT_ALIGNMENT);
        progressRow.setMaximumSize(new Dimension(560, 44));
        progressRow.add(UiComponents.label(unlocked + " of 5 badges unlocked",
                UiTheme.SMALL_BOLD, UiTheme.WHITE), BorderLayout.WEST);
        progressRow.add(UiComponents.label(
                        unlocked == 5 ? "Complete collection!" : "Keep exploring",
                UiTheme.TINY_BOLD, unlocked == 5 ? UiTheme.SUN : new Color(0xCBE8D3)),
                BorderLayout.EAST);
        text.add(progressRow);
        text.add(UiComponents.spacer(0, 6));

        EcoProgressBar bar = new EcoProgressBar(5, unlocked);
        bar.setColors(UiTheme.GOLD, UiTheme.SUN);
        bar.setTrackColor(new Color(255, 255, 255, 34));
        bar.setShowText(false);
        bar.setAlignmentX(LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(560, 14));
        bar.setPreferredSize(new Dimension(520, 14));
        text.add(bar);

        hero.add(text, BorderLayout.CENTER);
        hero.add(buildBadgeStrip(), BorderLayout.EAST);
        return hero;
    }

    private JPanel buildBadgeStrip() {
        JPanel strip = new JPanel(new GridLayout(1, 5, 7, 0));
        strip.setOpaque(false);
        strip.setPreferredSize(new Dimension(300, 90));

        Set<Achievement> unlocked = session.getPlayer().getUnlockedAchievements();
        for (Achievement achievement : Achievement.values()) {
            boolean has = unlocked.contains(achievement);
            RoundedPanel badge = new RoundedPanel(
                    has ? new Color(255, 244, 216, 240) : new Color(255, 255, 255, 26),
                    14, false);
            badge.setLayout(new BorderLayout());
            JLabel icon = new JLabel(new GlyphIcon(glyphFor(achievement), 24,
                    has ? UiTheme.GOLD : new Color(0xA9C7B2)));
            icon.setHorizontalAlignment(JLabel.CENTER);
            badge.add(icon, BorderLayout.CENTER);
            strip.add(badge);
        }
        return strip;
    }

    private JPanel buildGallery() {
        JPanel section = UiComponents.vertical();
        section.setAlignmentX(LEFT_ALIGNMENT);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        header.add(UiComponents.label("All badges", UiTheme.H2, UiTheme.INK),
                BorderLayout.WEST);
        header.add(new PillLabel("Saved automatically",
                UiTheme.MINT, UiTheme.FOREST_700), BorderLayout.EAST);
        section.add(header);
        section.add(UiComponents.spacer(0, 12));

        Set<Achievement> unlocked = session.getPlayer().getUnlockedAchievements();
        JPanel grid = new JPanel(new GridLayout(0, 3, 14, 14));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 470));

        for (Achievement achievement : Achievement.values()) {
            boolean has = unlocked.contains(achievement);
            int total = session.getAchievementTotal(achievement);
            int progress = has ? total : session.getAchievementProgress(achievement);
            grid.add(new AchievementCard(achievement, has, progress, total));
        }
        section.add(grid);
        return section;
    }

    private JPanel buildFooter() {
        RoundedPanel footer = new RoundedPanel(UiTheme.MINT,
                UiTheme.alpha(UiTheme.EMERALD, 80), UiTheme.RADIUS, false);
        footer.setLayout(new BorderLayout(12, 0));
        footer.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));
        footer.setAlignmentX(LEFT_ALIGNMENT);
        footer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        footer.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.SHIELD, 26,
                UiTheme.FOREST_700)), BorderLayout.WEST);

        JPanel text = UiComponents.vertical();
        text.add(UiComponents.label("How achievements are stored",
                UiTheme.BODY_BOLD, UiTheme.INK));
        JTextArea body = UiComponents.body(
                "Achievements are evaluated by Player.evaluateAchievements() and saved "
                        + "to ecoquest-save.dat with the rest of your profile. "
                        + "They survive application restarts.",
                UiTheme.SMALL, UiTheme.INK_SOFT);
        body.setMaximumSize(new Dimension(850, 40));
        text.add(body);
        footer.add(text, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        buttons.setOpaque(false);
        EcoButton map = new EcoButton("Level Map", EcoButton.Variant.SECONDARY,
                GlyphIcon.Glyph.MAP);
        map.addActionListener(event -> host.showScreen(ScreenId.LEVEL_SELECT));
        buttons.add(map);
        EcoButton dashboard = new EcoButton("Dashboard", EcoButton.Variant.PRIMARY,
                GlyphIcon.Glyph.HOME);
        dashboard.addActionListener(event -> host.showScreen(ScreenId.DASHBOARD));
        buttons.add(dashboard);
        footer.add(buttons, BorderLayout.EAST);
        return footer;
    }

    private static GlyphIcon.Glyph glyphFor(Achievement achievement) {
        switch (achievement) {
            case RIVER_PROTECTOR:
                return GlyphIcon.Glyph.WAVE;
            case FOREST_GUARDIAN:
                return GlyphIcon.Glyph.TREE;
            case PLASTIC_FREE_CHAMPION:
                return GlyphIcon.Glyph.FISH;
            case ECO_HERO:
                return GlyphIcon.Glyph.TROPHY;
            case FIRST_MISSION_COMPLETED:
            default:
                return GlyphIcon.Glyph.STAR;
        }
    }
}
