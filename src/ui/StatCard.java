package ui;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

/**
 * Compact statistic card used on the dashboard.
 */
public class StatCard extends RoundedPanel {

    private final JLabel valueLabel;
    private final JLabel hintLabel;

    public StatCard(GlyphIcon.Glyph glyph, String title, String value,
                    String hint, Color accent) {
        super(new BorderLayout(), UiTheme.PAPER, UiTheme.LINE, UiTheme.RADIUS, true);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        RoundedPanel badge = new RoundedPanel(UiTheme.alpha(accent, 30), 12);
        badge.setPreferredSize(new Dimension(42, 42));
        badge.setLayout(new BorderLayout());
        badge.add(new JLabel(new GlyphIcon(glyph, 22, accent)), BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        top.add(badge, BorderLayout.WEST);
        top.add(UiComponents.label(title.toUpperCase(), UiTheme.TINY_BOLD,
                UiTheme.MUTED), BorderLayout.CENTER);

        valueLabel = UiComponents.label(value, new java.awt.Font(
                UiTheme.FAMILY, java.awt.Font.BOLD, 27), UiTheme.INK);
        hintLabel = UiComponents.label(hint, UiTheme.TINY, UiTheme.MUTED);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(valueLabel);
        bottom.add(UiComponents.spacer(0, 2));
        bottom.add(hintLabel);

        add(top, BorderLayout.NORTH);
        add(bottom, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setHint(String hint) {
        hintLabel.setText(hint);
    }
}
