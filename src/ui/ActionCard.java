package ui;

import actions.EcoAction;
import missions.Mission;
import missions.MissionProgress;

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
 * Card for one environmental action inside the mission screen.
 */
public class ActionCard extends RoundedPanel {

    public ActionCard(EcoAction action, Mission mission, MissionProgress progress,
                      boolean missionActive, Runnable actionCallback) {
        super(new BorderLayout(),
                mission.isPreferredAction(action.getActionId()) ? new Color(0xF3FAF5)
                        : UiTheme.PAPER,
                mission.isPreferredAction(action.getActionId())
                        ? UiTheme.alpha(UiTheme.EMERALD, 145) : UiTheme.LINE,
                UiTheme.RADIUS, true);
        setBorder(BorderFactory.createEmptyBorder(15, 16, 15, 16));
        setPreferredSize(new Dimension(235, 252));

        boolean afford = progress.getEnergyRemaining() >= action.getEnergyCost();
        boolean enabled = missionActive && afford;

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);

        RoundedPanel badge = new RoundedPanel(UiTheme.MINT, 12);
        badge.setPreferredSize(new Dimension(42, 42));
        badge.setLayout(new BorderLayout());
        badge.add(new JLabel(new GlyphIcon(
                GlyphIcon.forAction(action.getActionId()), 22, UiTheme.FOREST_700)),
                BorderLayout.CENTER);
        top.add(badge, BorderLayout.WEST);

        JPanel tags = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        tags.setOpaque(false);
        if (mission.isRequiredAction(action.getActionId())) {
            tags.add(new PillLabel("Required", UiTheme.DANGER_SOFT, UiTheme.DANGER));
        }
        if (mission.isPreferredAction(action.getActionId())) {
            tags.add(new PillLabel("Preferred", UiTheme.MINT, UiTheme.FOREST_700));
        }
        top.add(tags, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(11, 0, 10, 0));

        JLabel name = UiComponents.label(action.getName(), UiTheme.H3, UiTheme.INK);
        name.setAlignmentX(LEFT_ALIGNMENT);
        body.add(name);
        body.add(UiComponents.spacer(0, 4));

        JTextArea description = UiComponents.body(action.getDescription(),
                UiTheme.SMALL, UiTheme.INK_SOFT);
        description.setAlignmentX(LEFT_ALIGNMENT);
        description.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        body.add(description);
        body.add(UiComponents.spacer(0, 9));

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(LEFT_ALIGNMENT);
        stats.add(new PillLabel(action.getEnergyCost() + " energy",
                new Color(0xFFF3D6), new Color(0x876414)));
        stats.add(new PillLabel("+" + action.getBasePoints() + " base",
                UiTheme.MINT, UiTheme.FOREST_700));
        stats.add(new PillLabel("+" + action.getBaseHealthImpact() + " health",
                new Color(0xE8F4FA), UiTheme.WATER));
        body.add(stats);

        int used = progress.getActionUseCount(action.getActionId());
        if (used > 0) {
            body.add(UiComponents.spacer(0, 6));
            JLabel usedLabel = UiComponents.label("Used " + used + " time"
                            + (used == 1 ? "" : "s") + " this mission",
                    UiTheme.TINY, UiTheme.MUTED);
            usedLabel.setAlignmentX(LEFT_ALIGNMENT);
            body.add(usedLabel);
        }

        add(body, BorderLayout.CENTER);

        String buttonText;
        if (!missionActive) {
            buttonText = "Mission not active";
        } else if (!afford) {
            buttonText = "Not enough energy";
        } else {
            buttonText = "Take Action";
        }

        EcoButton takeAction = new EcoButton(buttonText,
                mission.isPreferredAction(action.getActionId())
                        ? EcoButton.Variant.PRIMARY : EcoButton.Variant.SECONDARY,
                GlyphIcon.Glyph.PLAY);
        takeAction.setEnabled(enabled);
        if (enabled && actionCallback != null) {
            takeAction.addActionListener(event -> actionCallback.run());
        }
        add(takeAction, BorderLayout.SOUTH);
    }
}
