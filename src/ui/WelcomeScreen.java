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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Screen 1 - the cinematic welcome / landing screen.
 */
public class WelcomeScreen extends BaseScreen {

    public WelcomeScreen(ScreenHost host) {
        super(host);
    }

    @Override
    protected void build() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        GridBagConstraints heroConstraints = new GridBagConstraints();
        heroConstraints.gridx = 0;
        heroConstraints.gridy = 0;
        heroConstraints.weightx = 0.62;
        heroConstraints.weighty = 1.0;
        heroConstraints.fill = GridBagConstraints.BOTH;
        heroConstraints.insets = new Insets(0, 0, 0, 18);
        page.add(buildHero(), heroConstraints);

        GridBagConstraints sideConstraints = new GridBagConstraints();
        sideConstraints.gridx = 1;
        sideConstraints.gridy = 0;
        sideConstraints.weightx = 0.38;
        sideConstraints.weighty = 1.0;
        sideConstraints.fill = GridBagConstraints.BOTH;
        page.add(buildSidePanel(), sideConstraints);

        add(page, BorderLayout.CENTER);
    }

    private JPanel buildHero() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder());

        EcoArt art = new EcoArt(EcoArt.Scene.WELCOME, 28);
        art.setLayout(new BorderLayout());
        art.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.add(new PillLabel("A JAVA SWING ADVENTURE",
                new Color(255, 255, 255, 220), UiTheme.FOREST_900));
        top.add(new PillLabel("4 ECO-SYSTEMS",
                new Color(12, 52, 33, 175), UiTheme.WHITE));
        art.add(top, BorderLayout.NORTH);

        RoundedPanel overlay = new RoundedPanel(new Color(9, 43, 27, 206),
                UiTheme.RADIUS_LARGE, false);
        overlay.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));
        overlay.setLayout(new BoxLayout(overlay, BoxLayout.Y_AXIS));
        overlay.setMaximumSize(new Dimension(660, 290));

        JLabel kicker = UiComponents.label("PLAY  •  RESTORE  •  PROTECT",
                UiTheme.TINY_BOLD, UiTheme.LIME);
        kicker.setAlignmentX(LEFT_ALIGNMENT);
        overlay.add(kicker);
        overlay.add(UiComponents.spacer(0, 7));

        JLabel title = UiComponents.label("EcoQuest", UiTheme.DISPLAY, UiTheme.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);
        overlay.add(title);
        overlay.add(UiComponents.spacer(0, 6));

        JTextArea tagline = UiComponents.body(
                "Four fragile environments. Twelve missions. One planet worth fighting for.",
                UiTheme.BODY, new Color(0xE2F4E6));
        tagline.setAlignmentX(LEFT_ALIGNMENT);
        tagline.setMaximumSize(new Dimension(560, 48));
        overlay.add(tagline);
        overlay.add(UiComponents.spacer(0, 18));

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(LEFT_ALIGNMENT);
        chips.add(new PillLabel("River Rescue", new Color(255, 255, 255, 32), UiTheme.WHITE));
        chips.add(new PillLabel("Forest Guardian", new Color(255, 255, 255, 32), UiTheme.WHITE));
        chips.add(new PillLabel("Plastic-Free Planet", new Color(255, 255, 255, 32), UiTheme.WHITE));
        chips.add(new PillLabel("Water Warriors", new Color(255, 255, 255, 32), UiTheme.WHITE));
        overlay.add(chips);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        south.setOpaque(false);
        south.add(overlay);
        art.add(south, BorderLayout.SOUTH);

        wrapper.add(art, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildSidePanel() {
        RoundedPanel side = new RoundedPanel(UiTheme.PAPER, UiTheme.LINE,
                UiTheme.RADIUS_LARGE, true);
        side.setBorder(BorderFactory.createEmptyBorder(34, 36, 30, 36));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        RoundedPanel logo = new RoundedPanel(UiTheme.FOREST_900, 12);
        logo.setPreferredSize(new Dimension(40, 40));
        logo.setLayout(new BorderLayout());
        logo.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.LEAF, 22, UiTheme.LIME)),
                BorderLayout.CENTER);
        brand.add(logo);
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.add(UiComponents.label("EcoQuest", UiTheme.H3, UiTheme.INK));
        brandText.add(UiComponents.label("ENVIRONMENTAL ADVENTURE",
                UiTheme.TINY_BOLD, UiTheme.MUTED));
        brand.add(brandText);
        content.add(brand);
        content.add(UiComponents.spacer(0, 28));

        JLabel headline = UiComponents.label("The planet needs a hero.",
                UiTheme.HERO.deriveFont(java.awt.Font.BOLD, 34f), UiTheme.INK);
        headline.setAlignmentX(LEFT_ALIGNMENT);
        content.add(headline);
        content.add(UiComponents.spacer(0, 8));

        JTextArea intro = UiComponents.body(
                "Step into the boots of an Eco Ranger. Clean rivers, rebuild forests, "
                        + "clear plastic from beaches and protect every precious drop of water.",
                UiTheme.BODY, UiTheme.INK_SOFT);
        intro.setAlignmentX(LEFT_ALIGNMENT);
        intro.setMaximumSize(new Dimension(430, 78));
        content.add(intro);
        content.add(UiComponents.spacer(0, 20));

        content.add(UiComponents.infoRow(GlyphIcon.Glyph.MAP,
                "Choose your mission",
                "Explore four illustrated levels, each with three story-driven missions."));
        content.add(UiComponents.spacer(0, 13));
        content.add(UiComponents.infoRow(GlyphIcon.Glyph.BOLT,
                "Balance your energy",
                "Every action costs energy. Mix actions and protect your environmental health."));
        content.add(UiComponents.spacer(0, 13));
        content.add(UiComponents.infoRow(GlyphIcon.Glyph.TROPHY,
                "Earn eco-points",
                "Complete objectives, unlock new regions and collect five achievements."));
        content.add(UiComponents.spacer(0, 24));

        EcoButton start = new EcoButton("Begin Your Journey",
                EcoButton.Variant.PRIMARY, GlyphIcon.Glyph.PLAY);
        start.setAlignmentX(LEFT_ALIGNMENT);
        start.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        start.setPreferredSize(new Dimension(360, 50));
        start.addActionListener(event -> host.showScreen(
                session.hasPlayer() ? ScreenId.MAIN_MENU : ScreenId.REGISTRATION));
        content.add(start);
        content.add(UiComponents.spacer(0, 10));

        EcoButton instructions = new EcoButton("How to Play",
                EcoButton.Variant.SECONDARY, GlyphIcon.Glyph.BOOK);
        instructions.setAlignmentX(LEFT_ALIGNMENT);
        instructions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        instructions.addActionListener(event -> host.showScreen(ScreenId.INSTRUCTIONS));
        content.add(instructions);

        content.add(UiComponents.vGlue());
        content.add(UiComponents.spacer(0, 14));
        JLabel footer = UiComponents.label(
                "Built with Java Swing, AWT and Java2D  •  No web technologies",
                UiTheme.TINY, UiTheme.MUTED);
        footer.setAlignmentX(LEFT_ALIGNMENT);
        content.add(footer);

        side.add(content, BorderLayout.CENTER);
        return side;
    }
}
