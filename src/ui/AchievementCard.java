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

/**
 * Achievement badge card. Locked achievements remain visible so the player
 * knows what to work towards.
 */
public class AchievementCard extends RoundedPanel {

    public AchievementCard(Achievement achievement, boolean unlocked,
                           int progress, int total) {
        super(new BorderLayout(),
                unlocked ? UiTheme.PAPER : new Color(0xFAFBF8),
                unlocked ? UiTheme.alpha(UiTheme.GOLD, 170) : UiTheme.LINE,
                UiTheme.RADIUS, unlocked);
        setBorder(BorderFactory.createEmptyBorder(18, 19, 18, 19));
        setPreferredSize(new Dimension(380, 218));

        Color accent = unlocked ? UiTheme.GOLD : UiTheme.MUTED;
        RoundedPanel badge = new RoundedPanel(
                unlocked ? new Color(0xFFF4D8) : new Color(0xEFF3EF), 16);
        badge.setPreferredSize(new Dimension(56, 56));
        badge.setLayout(new BorderLayout());
        badge.add(new JLabel(new GlyphIcon(glyphFor(achievement), 29, accent)),
                BorderLayout.CENTER);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel title = UiComponents.label(achievement.getTitle(), UiTheme.H3, UiTheme.INK);
        title.setAlignmentX(LEFT_ALIGNMENT);
        titleBlock.add(title);
        titleBlock.add(UiComponents.spacer(0, 3));
        JLabel kicker = UiComponents.label(unlocked ? "ACHIEVEMENT UNLOCKED" : "ACHIEVEMENT",
                UiTheme.TINY_BOLD, unlocked ? UiTheme.GOLD : UiTheme.MUTED);
        kicker.setAlignmentX(LEFT_ALIGNMENT);
        titleBlock.add(kicker);

        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);
        header.add(badge, BorderLayout.WEST);
        header.add(titleBlock, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(13, 0, 0, 0));

        JTextArea description = UiComponents.body(achievement.getDescription(),
                UiTheme.SMALL, UiTheme.INK_SOFT);
        // BorderLayout.CENTER gives the description all vertical space left
        // above the metrics. NORTH/SOUTH only honor preferred height, which is
        // a single line before the card has been measured at its final width.
        body.add(description, BorderLayout.CENTER);

        JPanel metrics = UiComponents.vertical();
        metrics.add(UiComponents.spacer(0, 12));

        int safeTotal = Math.max(1, total);
        int safeProgress = Math.max(0, Math.min(progress, safeTotal));
        EcoProgressBar bar = new EcoProgressBar(safeTotal, unlocked ? safeTotal : safeProgress);
        bar.setColors(unlocked ? UiTheme.GOLD : UiTheme.MUTED,
                unlocked ? UiTheme.SUN : UiTheme.mix(UiTheme.MUTED, UiTheme.WHITE, 0.3f));
        bar.setShowText(false);
        bar.setAlignmentX(LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        metrics.add(bar);
        metrics.add(UiComponents.spacer(0, 7));

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setAlignmentX(LEFT_ALIGNMENT);
        footer.add(UiComponents.label(unlocked ? "Completed"
                        : safeProgress + " / " + safeTotal + " progress",
                UiTheme.TINY_BOLD, unlocked ? UiTheme.GOLD : UiTheme.MUTED),
                BorderLayout.WEST);

        JPanel status = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        status.setOpaque(false);
        status.add(new PillLabel(unlocked ? "Unlocked" : "Locked",
                unlocked ? new Color(0xFFF4D8) : new Color(0xEFF3EF),
                unlocked ? new Color(0x8A6415) : UiTheme.MUTED));
        footer.add(status, BorderLayout.EAST);
        metrics.add(footer);
        body.add(metrics, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);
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
