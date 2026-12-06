package ui;

import levels.EnvironmentLevel;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Card representing one of the four game levels on the level-selection screen.
 */
public class LevelCard extends RoundedPanel {

    public LevelCard(EnvironmentLevel level, boolean unlocked,
                     int completionPercent, int completedMissions,
                     boolean selected, Runnable onClick) {
        super(new BorderLayout(), UiTheme.PAPER,
                selected ? UiTheme.EMERALD : UiTheme.LINE,
                UiTheme.RADIUS, selected);
        setPreferredSize(new Dimension(340, 260));
        setMinimumSize(new Dimension(280, 240));

        EcoArt art = new EcoArt(EcoArt.sceneForLevel(level.getLevelNumber()), 0);
        art.setLayout(new BorderLayout());
        art.setPreferredSize(new Dimension(320, 104));
        art.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel topOverlay = new JPanel(new BorderLayout());
        topOverlay.setOpaque(false);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chips.setOpaque(false);
        chips.add(new PillLabel("LEVEL " + level.getLevelNumber(),
                new Color(255, 255, 255, 225), UiTheme.FOREST_900));

        String status;
        Color statusBackground;
        Color statusForeground;
        if (!unlocked) {
            status = "Locked";
            statusBackground = new Color(0xF7DCDC);
            statusForeground = UiTheme.DANGER;
        } else if (completionPercent >= 100) {
            status = "Restored";
            statusBackground = new Color(0xDFF5E4);
            statusForeground = UiTheme.FOREST_700;
        } else if (completedMissions > 0) {
            status = "In progress";
            statusBackground = new Color(0xFFF0D2);
            statusForeground = new Color(0x8A6415);
        } else {
            status = "Available";
            statusBackground = new Color(0xDFF5E4);
            statusForeground = UiTheme.FOREST_700;
        }
        chips.add(new PillLabel(status, statusBackground, statusForeground));

        if (!unlocked) {
            JPanel lockRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            lockRow.setOpaque(false);
            lockRow.add(new PillLabel("Locked", new Color(20, 50, 35, 190),
                    UiTheme.WHITE));
            topOverlay.add(lockRow, BorderLayout.EAST);
        }
        topOverlay.add(chips, BorderLayout.WEST);
        art.add(topOverlay, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(13, 17, 15, 17));

        JLabel name = UiComponents.label(level.getLevelName(), UiTheme.H3, UiTheme.INK);
        name.setAlignmentX(LEFT_ALIGNMENT);
        content.add(name);
        content.add(UiComponents.spacer(0, 2));

        JLabel theme = UiComponents.label(level.getTheme(), UiTheme.TINY, UiTheme.MUTED);
        theme.setAlignmentX(LEFT_ALIGNMENT);
        content.add(theme);
        content.add(UiComponents.spacer(0, 10));

        JPanel healthRow = new JPanel(new BorderLayout());
        healthRow.setOpaque(false);
        healthRow.setAlignmentX(LEFT_ALIGNMENT);
        healthRow.add(UiComponents.label("Environmental health",
                UiTheme.TINY_BOLD, UiTheme.INK_SOFT), BorderLayout.WEST);
        healthRow.add(UiComponents.label(level.getEnvironmentalHealth() + "%",
                UiTheme.TINY_BOLD, UiTheme.healthColor(level.getEnvironmentalHealth())),
                BorderLayout.EAST);
        content.add(healthRow);
        content.add(UiComponents.spacer(0, 4));

        EcoProgressBar healthBar = new EcoProgressBar(100, level.getEnvironmentalHealth());
        healthBar.setHealthValue(level.getEnvironmentalHealth());
        healthBar.setShowText(false);
        healthBar.setAlignmentX(LEFT_ALIGNMENT);
        healthBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        healthBar.setPreferredSize(new Dimension(280, 14));
        content.add(healthBar);
        content.add(UiComponents.spacer(0, 8));

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setAlignmentX(LEFT_ALIGNMENT);
        footer.add(UiComponents.label(completedMissions + " / "
                        + level.getMissionCount() + " missions complete",
                UiTheme.TINY_BOLD, UiTheme.INK_SOFT), BorderLayout.WEST);

        if (!unlocked) {
            footer.add(UiComponents.label("Needs " + level.getRequiredPointsToUnlock()
                    + " eco-points", UiTheme.TINY_BOLD, UiTheme.DANGER), BorderLayout.EAST);
        } else {
            footer.add(UiComponents.label(completionPercent + "%",
                    UiTheme.TINY_BOLD, UiTheme.FOREST_700), BorderLayout.EAST);
        }
        content.add(footer);

        add(art, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        if (onClick != null) {
            UiComponents.installClickListener(this, new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    onClick.run();
                }
            });
        }
    }
}
