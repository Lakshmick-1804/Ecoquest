package ui;

import missions.Difficulty;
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

/**
 * One mission row inside the level-selection detail panel.
 */
public class MissionRow extends RoundedPanel {

    public MissionRow(Mission mission, MissionStatus status, Runnable startAction) {
        super(new BorderLayout(14, 0),
                status == MissionStatus.ACTIVE ? UiTheme.MINT : UiTheme.PAPER,
                status == MissionStatus.ACTIVE ? UiTheme.alpha(UiTheme.EMERALD, 150)
                        : UiTheme.LINE,
                UiTheme.RADIUS_SMALL, false);
        setBorder(BorderFactory.createEmptyBorder(13, 14, 13, 14));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 154));

        GlyphIcon.Glyph glyph;
        Color badgeColor;
        Color glyphColor;
        switch (status) {
            case COMPLETED:
                glyph = GlyphIcon.Glyph.CHECK;
                badgeColor = UiTheme.MINT;
                glyphColor = UiTheme.FOREST_700;
                break;
            case LOCKED:
                glyph = GlyphIcon.Glyph.LOCK;
                badgeColor = new Color(0xEEF1EE);
                glyphColor = UiTheme.MUTED;
                break;
            case ACTIVE:
                glyph = GlyphIcon.Glyph.PLAY;
                badgeColor = UiTheme.FOREST_800;
                glyphColor = UiTheme.WHITE;
                break;
            case FAILED:
                glyph = GlyphIcon.Glyph.X;
                badgeColor = UiTheme.DANGER_SOFT;
                glyphColor = UiTheme.DANGER;
                break;
            default:
                glyph = GlyphIcon.Glyph.FLAG;
                badgeColor = UiTheme.MINT_DEEP;
                glyphColor = UiTheme.FOREST_700;
                break;
        }

        RoundedPanel badge = new RoundedPanel(badgeColor, 12);
        badge.setPreferredSize(new Dimension(44, 44));
        badge.setLayout(new BorderLayout());
        badge.add(new JLabel(new GlyphIcon(glyph, 21, glyphColor)), BorderLayout.CENTER);
        add(badge, BorderLayout.WEST);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel title = UiComponents.label(mission.getTitle(), UiTheme.H3, UiTheme.INK);
        title.setAlignmentX(LEFT_ALIGNMENT);
        center.add(title);
        center.add(UiComponents.spacer(0, 2));

        JTextArea description = UiComponents.body(mission.getDescription(),
                UiTheme.SMALL, UiTheme.INK_SOFT);
        description.setAlignmentX(LEFT_ALIGNMENT);
        description.setMaximumSize(new Dimension(540, 38));
        center.add(description);
        center.add(UiComponents.spacer(0, 7));

        JPanel pills = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        pills.setOpaque(false);
        pills.setAlignmentX(LEFT_ALIGNMENT);
        pills.add(new PillLabel(mission.getDifficulty().getLabel(),
                difficultyBackground(mission.getDifficulty()),
                difficultyForeground(mission.getDifficulty())));
        pills.add(new PillLabel("Target " + mission.getTargetScore(),
                UiTheme.MINT, UiTheme.FOREST_700));
        pills.add(new PillLabel(mission.getEnergyBudget() + " energy",
                new Color(0xFFF3D6), new Color(0x876414)));
        if (status == MissionStatus.COMPLETED) {
            pills.add(new PillLabel("Completed", UiTheme.MINT, UiTheme.FOREST_700));
        }
        center.add(pills);
        add(center, BorderLayout.CENTER);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JLabel reward = UiComponents.label("+" + mission.getBaseReward() + " base reward",
                UiTheme.TINY_BOLD, UiTheme.GOLD);
        reward.setAlignmentX(RIGHT_ALIGNMENT);
        right.add(reward);
        right.add(UiComponents.spacer(0, 9));

        String buttonText;
        EcoButton.Variant variant = EcoButton.Variant.PRIMARY;
        GlyphIcon.Glyph buttonGlyph = GlyphIcon.Glyph.PLAY;
        boolean enabled = true;

        switch (status) {
            case COMPLETED:
                buttonText = "Completed";
                variant = EcoButton.Variant.SECONDARY;
                buttonGlyph = GlyphIcon.Glyph.CHECK;
                enabled = false;
                break;
            case LOCKED:
                buttonText = "Locked";
                variant = EcoButton.Variant.GHOST;
                buttonGlyph = GlyphIcon.Glyph.LOCK;
                enabled = false;
                break;
            case ACTIVE:
                buttonText = "Resume";
                variant = EcoButton.Variant.SUN;
                break;
            case FAILED:
                buttonText = "Retry";
                variant = EcoButton.Variant.SUN;
                break;
            default:
                buttonText = "Start Mission";
                break;
        }

        EcoButton action = new EcoButton(buttonText, variant, buttonGlyph);
        action.setEnabled(enabled);
        action.setAlignmentX(RIGHT_ALIGNMENT);
        if (enabled && startAction != null) {
            action.addActionListener(event -> startAction.run());
        }
        right.add(action);
        add(right, BorderLayout.EAST);
    }

    private static Color difficultyBackground(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return UiTheme.MINT;
            case MEDIUM:
                return new Color(0xFFF3D6);
            default:
                return UiTheme.DANGER_SOFT;
        }
    }

    private static Color difficultyForeground(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return UiTheme.FOREST_700;
            case MEDIUM:
                return new Color(0x876414);
            default:
                return UiTheme.DANGER;
        }
    }
}
