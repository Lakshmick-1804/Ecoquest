package ui;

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

/**
 * Screen 2 - the main menu / hub after registration.
 */
public class MainMenuScreen extends BaseScreen {

    public MainMenuScreen(ScreenHost host) {
        super(host);
    }

    @Override
    protected void build() {
        if (!session.hasPlayer()) {
            host.showScreen(ScreenId.REGISTRATION);
            return;
        }

        add(header(ScreenId.MAIN_MENU), BorderLayout.NORTH);
        JPanel body = body();

        JPanel content = UiComponents.vertical();
        content.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        content.add(buildGreeting());
        content.add(UiComponents.spacer(0, 18));

        JPanel grid = new JPanel(new GridLayout(2, 2, 18, 18));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 470));

        grid.add(new MenuTile(GlyphIcon.Glyph.PLAY, "Play Adventure",
                "Pick an unlocked level and launch one of its three missions.",
                EcoArt.Scene.RIVER, () -> host.showScreen(ScreenId.LEVEL_SELECT)));
        grid.add(new MenuTile(GlyphIcon.Glyph.TARGET, "Dashboard",
                "See your eco-points, world health and overall restoration progress.",
                EcoArt.Scene.WELCOME, () -> host.showScreen(ScreenId.DASHBOARD)));
        grid.add(new MenuTile(GlyphIcon.Glyph.TROPHY, "Achievements",
                session.getUnlockedAchievementCount() + " of 5 achievements unlocked. "
                        + "See what to chase next.",
                EcoArt.Scene.FOREST, () -> host.showScreen(ScreenId.ACHIEVEMENTS)));
        grid.add(new MenuTile(GlyphIcon.Glyph.BOOK, "How to Play",
                "Learn the mission loop, scoring rules, actions and energy system.",
                EcoArt.Scene.WATER, () -> host.showScreen(ScreenId.INSTRUCTIONS)));
        content.add(grid);
        content.add(UiComponents.spacer(0, 18));

        content.add(buildQuote());
        content.add(UiComponents.spacer(0, 16));

        EcoButton back = new EcoButton("Back to Welcome", EcoButton.Variant.GHOST,
                GlyphIcon.Glyph.ARROW_LEFT);
        back.setAlignmentX(LEFT_ALIGNMENT);
        back.addActionListener(event -> host.showScreen(ScreenId.WELCOME));
        content.add(back);

        body.add(UiComponents.scroll(content), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildGreeting() {
        RoundedPanel banner = new RoundedPanel(UiTheme.FOREST_900, UiTheme.RADIUS_LARGE, true);
        banner.setLayout(new BorderLayout());
        banner.setBorder(BorderFactory.createEmptyBorder(27, 30, 27, 24));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 225));
        banner.setAlignmentX(LEFT_ALIGNMENT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel kicker = UiComponents.label("ECO RANGER HQ", UiTheme.TINY_BOLD, UiTheme.LIME);
        kicker.setAlignmentX(LEFT_ALIGNMENT);
        text.add(kicker);
        text.add(UiComponents.spacer(0, 8));

        JLabel title = UiComponents.label("Welcome back, " + session.getPlayerName() + ".",
                UiTheme.HERO, UiTheme.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);
        text.add(title);
        text.add(UiComponents.spacer(0, 6));

        JTextArea line = UiComponents.body(
                "Your next mission is waiting. Restore a little more of the planet today.",
                UiTheme.BODY, new Color(0xD8EEDD));
        line.setAlignmentX(LEFT_ALIGNMENT);
        line.setMaximumSize(new Dimension(600, 44));
        text.add(line);
        text.add(UiComponents.spacer(0, 16));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(LEFT_ALIGNMENT);
        EcoButton play = new EcoButton("Continue Adventure", EcoButton.Variant.SUN,
                GlyphIcon.Glyph.PLAY);
        play.addActionListener(event -> host.showScreen(ScreenId.LEVEL_SELECT));
        actions.add(play);
        EcoButton dashboard = new EcoButton("View Dashboard", EcoButton.Variant.SECONDARY);
        dashboard.addActionListener(event -> host.showScreen(ScreenId.DASHBOARD));
        actions.add(dashboard);
        text.add(actions);

        EcoArt art = new EcoArt(EcoArt.Scene.WELCOME, 20);
        art.setPreferredSize(new Dimension(310, 170));
        art.setMinimumSize(new Dimension(220, 140));

        banner.add(text, BorderLayout.CENTER);
        banner.add(art, BorderLayout.EAST);
        return banner;
    }

    private JPanel buildQuote() {
        RoundedPanel quote = new RoundedPanel(UiTheme.MINT, UiTheme.alpha(UiTheme.EMERALD, 80),
                UiTheme.RADIUS, false);
        quote.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        quote.setLayout(new BorderLayout(14, 0));
        quote.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        quote.setAlignmentX(LEFT_ALIGNMENT);

        quote.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.LEAF, 30, UiTheme.FOREST_700)),
                BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(UiComponents.label("“The greatest threat to our planet is the belief "
                        + "that someone else will save it.”",
                UiTheme.BODY_BOLD, UiTheme.FOREST_800));
        text.add(UiComponents.spacer(0, 2));
        text.add(UiComponents.label("— Robert Swan", UiTheme.TINY, UiTheme.INK_SOFT));
        quote.add(text, BorderLayout.CENTER);
        return quote;
    }
}
