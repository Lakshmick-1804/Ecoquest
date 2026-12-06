package ui;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Large clickable navigation card for the main menu.
 */
public class MenuTile extends RoundedPanel {

    private final Color baseColor = UiTheme.PAPER;

    public MenuTile(GlyphIcon.Glyph glyph, String title, String description,
                    EcoArt.Scene scene, Runnable onClick) {
        super(new BorderLayout(), UiTheme.PAPER, UiTheme.LINE, UiTheme.RADIUS, true);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        RoundedPanel badge = new RoundedPanel(UiTheme.MINT, 12);
        badge.setPreferredSize(new Dimension(44, 44));
        badge.setMaximumSize(new Dimension(44, 44));
        badge.setLayout(new BorderLayout());
        badge.add(new JLabel(new GlyphIcon(glyph, 23, UiTheme.FOREST_700)),
                BorderLayout.CENTER);
        badge.setAlignmentX(LEFT_ALIGNMENT);
        text.add(badge);
        text.add(UiComponents.spacer(0, 13));

        JLabel titleLabel = UiComponents.label(title, UiTheme.H2, UiTheme.INK);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        text.add(titleLabel);
        text.add(UiComponents.spacer(0, 4));

        JTextArea body = UiComponents.body(description, UiTheme.SMALL, UiTheme.INK_SOFT);
        body.setAlignmentX(LEFT_ALIGNMENT);
        body.setMaximumSize(new Dimension(360, 54));
        text.add(body);
        text.add(UiComponents.vGlue());

        JPanel openRow = UiComponents.horizontal();
        openRow.setAlignmentX(LEFT_ALIGNMENT);
        openRow.add(UiComponents.label("Open", UiTheme.SMALL_BOLD, UiTheme.FOREST_700));
        openRow.add(UiComponents.spacer(5, 0));
        openRow.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.ARROW_RIGHT, 14,
                UiTheme.FOREST_700)));
        text.add(openRow);

        EcoArt art = new EcoArt(scene, 16);
        art.setPreferredSize(new Dimension(185, 130));
        art.setMinimumSize(new Dimension(120, 100));

        add(text, BorderLayout.CENTER);
        add(art, BorderLayout.EAST);

        MouseAdapter listener = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                setPanelColor(UiTheme.MINT);
                setBorderColor(UiTheme.alpha(UiTheme.EMERALD, 140));
            }

            @Override
            public void mouseExited(MouseEvent event) {
                setPanelColor(baseColor);
                setBorderColor(UiTheme.LINE);
            }

            @Override
            public void mouseClicked(MouseEvent event) {
                onClick.run();
            }
        };
        UiComponents.installClickListener(this, listener);
    }
}
