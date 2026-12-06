package ui;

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
 * Shared top navigation bar shown by all screens except the welcome screen.
 */
public class AppHeader extends JPanel {

    public AppHeader(ScreenHost host, ScreenId active) {
        setOpaque(false);
        setLayout(new BorderLayout(16, 0));
        setBorder(BorderFactory.createEmptyBorder(20, 26, 10, 26));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        RoundedPanel logo = new RoundedPanel(UiTheme.FOREST_900, 14);
        logo.setPreferredSize(new Dimension(44, 44));
        logo.setLayout(new BorderLayout());
        logo.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.LEAF, 24, UiTheme.LIME)),
                BorderLayout.CENTER);
        brand.add(logo);

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.add(UiComponents.label("EcoQuest", UiTheme.H2, UiTheme.INK));
        brandText.add(UiComponents.label("RESTORE  •  PROTECT  •  THRIVE",
                UiTheme.TINY_BOLD, UiTheme.MUTED));
        brand.add(brandText);
        add(brand, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 3));
        right.setOpaque(false);

        right.add(navButton(host, ScreenId.MAIN_MENU, "Main Menu", active,
                active == ScreenId.MAIN_MENU));
        right.add(navButton(host, ScreenId.DASHBOARD, "Dashboard", active,
                active == ScreenId.DASHBOARD || active == ScreenId.RESULTS));
        right.add(navButton(host, ScreenId.LEVEL_SELECT, "Levels", active,
                active == ScreenId.LEVEL_SELECT || active == ScreenId.MISSION));
        right.add(navButton(host, ScreenId.ACHIEVEMENTS, "Achievements", active,
                active == ScreenId.ACHIEVEMENTS));
        right.add(navButton(host, ScreenId.INSTRUCTIONS, "How to Play", active,
                active == ScreenId.INSTRUCTIONS));
        right.add(UiComponents.spacer(7, 0));
        right.add(playerChip(host, active));

        add(right, BorderLayout.EAST);

        UiComponents.installClickListener(brand, new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                host.showScreen(host.getSession().hasPlayer()
                        ? ScreenId.MAIN_MENU : ScreenId.WELCOME);
            }
        });
    }

    private EcoButton navButton(ScreenHost host, ScreenId destination,
                                String text, ScreenId active, boolean isActive) {
        EcoButton button = new EcoButton(text, EcoButton.Variant.GHOST);
        button.setActive(isActive);
        button.addActionListener(event -> host.showScreen(destination));
        return button;
    }

    private JPanel playerChip(ScreenHost host, ScreenId active) {
        GameSession session = host.getSession();
        RoundedPanel chip = new RoundedPanel(UiTheme.MINT,
                UiTheme.RADIUS_SMALL, false);
        chip.setBorder(BorderFactory.createEmptyBorder(6, 11, 6, 11));
        chip.setLayout(new BorderLayout(8, 0));

        RoundedPanel avatar = new RoundedPanel(UiTheme.FOREST_800, 10);
        avatar.setPreferredSize(new Dimension(32, 32));
        avatar.setLayout(new BorderLayout());
        avatar.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.USER, 18, UiTheme.WHITE)),
                BorderLayout.CENTER);
        chip.add(avatar, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        if (session.hasPlayer()) {
            text.add(UiComponents.label(session.getPlayerName(), UiTheme.SMALL_BOLD,
                    UiTheme.INK));
            text.add(UiComponents.label(session.getEcoPoints() + " eco-points",
                    UiTheme.TINY, UiTheme.FOREST_700));
        } else {
            text.add(UiComponents.label("Guest explorer", UiTheme.SMALL_BOLD,
                    UiTheme.INK));
            text.add(UiComponents.label("No profile yet", UiTheme.TINY, UiTheme.MUTED));
        }
        chip.add(text, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        wrapper.setOpaque(false);
        wrapper.add(chip);

        if (!session.hasPlayer()) {
            chip.setCursor(java.awt.Cursor.getPredefinedCursor(
                    java.awt.Cursor.HAND_CURSOR));
            UiComponents.installClickListener(chip, new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent event) {
                    host.showScreen(ScreenId.REGISTRATION);
                }
            });
        }
        return wrapper;
    }
}
