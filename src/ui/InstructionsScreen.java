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
 * Screen 9 - instructions and rules reference.
 *
 * <p>This screen is available from the welcome screen too, so it must work
 * before a player profile exists.</p>
 */
public class InstructionsScreen extends BaseScreen {

    public InstructionsScreen(ScreenHost host) {
        super(host);
    }

    @Override
    protected void build() {
        add(header(ScreenId.INSTRUCTIONS), BorderLayout.NORTH);
        JPanel body = body();

        JPanel content = UiComponents.vertical();
        content.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        content.add(buildHero());
        content.add(UiComponents.spacer(0, 18));
        content.add(buildMissionLoop());
        content.add(UiComponents.spacer(0, 18));
        content.add(buildRulesAndActions());
        content.add(UiComponents.spacer(0, 18));
        content.add(buildAchievementsAndSaving());
        content.add(UiComponents.spacer(0, 18));
        content.add(buildActionsRow());

        body.add(UiComponents.scroll(content), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildHero() {
        RoundedPanel hero = new RoundedPanel(UiTheme.FOREST_900,
                UiTheme.RADIUS_LARGE, true);
        hero.setLayout(new BorderLayout(20, 0));
        hero.setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 22));
        hero.setAlignmentX(LEFT_ALIGNMENT);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));

        JPanel text = UiComponents.vertical();
        JLabel kicker = UiComponents.label("FIELD GUIDE", UiTheme.TINY_BOLD, UiTheme.LIME);
        kicker.setAlignmentX(LEFT_ALIGNMENT);
        text.add(kicker);
        text.add(UiComponents.spacer(0, 8));

        JLabel title = UiComponents.label("How to play EcoQuest", UiTheme.HERO,
                UiTheme.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);
        text.add(title);
        text.add(UiComponents.spacer(0, 6));

        JTextArea intro = UiComponents.body(
                "You are an Eco Ranger restoring four damaged environments. "
                        + "Each mission gives you a score target, a required action list "
                        + "and a limited energy budget. Spend energy wisely, build combos "
                        + "and claim the reward before the budget runs out.",
                UiTheme.BODY, new Color(0xD9EEDF));
        intro.setAlignmentX(LEFT_ALIGNMENT);
        intro.setMaximumSize(new Dimension(760, 70));
        text.add(intro);
        text.add(UiComponents.spacer(0, 15));

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(LEFT_ALIGNMENT);
        chips.add(new PillLabel("4 regions", new Color(255, 255, 255, 32), UiTheme.WHITE));
        chips.add(new PillLabel("12 missions", new Color(255, 255, 255, 32), UiTheme.WHITE));
        chips.add(new PillLabel("5 achievements", new Color(255, 255, 255, 32), UiTheme.WHITE));
        chips.add(new PillLabel("Java Swing", new Color(255, 255, 255, 32), UiTheme.LIME));
        text.add(chips);

        EcoArt art = new EcoArt(EcoArt.Scene.FOREST, 18);
        art.setPreferredSize(new Dimension(250, 160));
        art.setMinimumSize(new Dimension(180, 120));

        hero.add(text, BorderLayout.CENTER);
        hero.add(art, BorderLayout.EAST);
        return hero;
    }

    private JPanel buildMissionLoop() {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setOpaque(false);
        section.setAlignmentX(LEFT_ALIGNMENT);

        JPanel header = UiComponents.vertical();
        header.add(UiComponents.label("The mission loop", UiTheme.H2, UiTheme.INK));
        header.add(UiComponents.spacer(0, 4));
        JTextArea subtitle = UiComponents.body(
                "Every mission follows the same four steps. Master the loop and the "
                        + "harder regions become a matter of planning, not luck.",
                UiTheme.SMALL, UiTheme.MUTED);
        subtitle.setMaximumSize(new Dimension(820, 34));
        header.add(subtitle);
        section.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 0));
        grid.setOpaque(false);

        grid.add(stepCard("1", GlyphIcon.Glyph.MAP, "Pick a region",
                "Open the adventure map and choose an unlocked level. Locked regions "
                        + "need the previous region completed and enough eco-points.",
                UiTheme.EMERALD));
        grid.add(stepCard("2", GlyphIcon.Glyph.TARGET, "Read the objective",
                "Each mission names a target score and, usually, one required action. "
                        + "You must satisfy both before claiming the reward.",
                UiTheme.WATER));
        grid.add(stepCard("3", GlyphIcon.Glyph.BOLT, "Spend energy",
                "Action cards consume energy. Preferred actions score extra, while "
                        + "repeating the same action breaks your combo streak.",
                UiTheme.SUN));
        grid.add(stepCard("4", GlyphIcon.Glyph.TROPHY, "Claim the reward",
                "When the objective is met, press Claim Reward. Score, completion "
                        + "reward and health gains are banked into your profile.",
                UiTheme.CORAL));
        section.add(grid, BorderLayout.CENTER);
        return section;
    }

    private JPanel stepCard(String number, GlyphIcon.Glyph glyph,
                            String title, String text, Color accent) {
        RoundedPanel card = new RoundedPanel(UiTheme.PAPER, UiTheme.LINE,
                UiTheme.RADIUS, true);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(17, 18, 17, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        RoundedPanel badge = new RoundedPanel(UiTheme.alpha(accent, 30), 11);
        badge.setPreferredSize(new Dimension(40, 40));
        badge.setLayout(new BorderLayout());
        badge.add(new JLabel(new GlyphIcon(glyph, 21, accent)), BorderLayout.CENTER);
        top.add(badge, BorderLayout.WEST);
        top.add(UiComponents.label("STEP " + number, UiTheme.TINY_BOLD, accent),
                BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 4));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        JLabel stepTitle = UiComponents.label(title, UiTheme.H3, UiTheme.INK);
        body.add(stepTitle, BorderLayout.NORTH);
        JTextArea description = UiComponents.body(text, UiTheme.SMALL, UiTheme.INK_SOFT);
        body.add(description, BorderLayout.CENTER);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRulesAndActions() {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 370));

        RoundedPanel rules = UiComponents.card();
        rules.setLayout(new BorderLayout());
        rules.add(UiComponents.label("Scoring and energy", UiTheme.H2, UiTheme.INK),
                BorderLayout.NORTH);

        JPanel ruleList = UiComponents.vertical();
        ruleList.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        ruleList.add(ruleRow(GlyphIcon.Glyph.TARGET, "Target score",
                "If your score reaches the target, the objective is met - but you must "
                        + "still claim the reward before leaving."));
        ruleList.add(ruleRow(GlyphIcon.Glyph.BOLT, "Energy budget",
                "Each action costs energy. If energy reaches zero before the objective "
                        + "is complete, the attempt fails and health changes roll back."));
        ruleList.add(ruleRow(GlyphIcon.Glyph.SPARKLE, "Preferred actions",
                "Actions highlighted as preferred earn bonus points in that level."));
        ruleList.add(ruleRow(GlyphIcon.Glyph.FLAME, "Combo streak",
                "Using a different action than the previous one builds a combo. "
                        + "Repeating the same action resets the streak."));
        ruleList.add(ruleRow(GlyphIcon.Glyph.HEART, "Environmental health",
                "Actions also heal the region. Health is clamped to 0-100, and every "
                        + "level applies its own effectiveness rules."));
        rules.add(ruleList, BorderLayout.CENTER);

        RoundedPanel actions = UiComponents.card();
        actions.setLayout(new BorderLayout());
        actions.add(UiComponents.label("Environmental actions", UiTheme.H2, UiTheme.INK),
                BorderLayout.NORTH);

        JPanel actionList = UiComponents.vertical();
        actionList.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        actionList.add(ruleRow(GlyphIcon.Glyph.WAVE, "Clean the water",
                "Remove pollution from rivers and coastlines so wildlife can return."));
        actionList.add(ruleRow(GlyphIcon.Glyph.TREE, "Plant and protect trees",
                "Rebuild forest cover, stabilise soil and restore habitats."));
        actionList.add(ruleRow(GlyphIcon.Glyph.RECYCLE, "Recycle waste",
                "Sort and recover materials before they reach the environment."));
        actionList.add(ruleRow(GlyphIcon.Glyph.DROP, "Save water",
                "Repair leaks and reduce waste in homes, farms and reservoirs."));
        actionList.add(ruleRow(GlyphIcon.Glyph.SHIELD, "Read the mission",
                "The best action mix changes per mission. Check the preferred and "
                        + "required action tags on every card."));
        actions.add(actionList, BorderLayout.CENTER);

        row.add(rules);
        row.add(actions);
        return row;
    }

    private JPanel ruleRow(GlyphIcon.Glyph glyph, String title, String text) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        RoundedPanel badge = new RoundedPanel(UiTheme.MINT, 10);
        badge.setPreferredSize(new Dimension(36, 36));
        badge.setLayout(new BorderLayout());
        badge.add(new JLabel(new GlyphIcon(glyph, 18, UiTheme.FOREST_700)),
                BorderLayout.CENTER);
        row.add(badge, BorderLayout.WEST);

        JPanel textBlock = UiComponents.vertical();
        textBlock.add(UiComponents.label(title, UiTheme.SMALL_BOLD, UiTheme.INK));
        JTextArea description = UiComponents.body(text, UiTheme.TINY, UiTheme.INK_SOFT);
        description.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        textBlock.add(description);
        row.add(textBlock, BorderLayout.CENTER);
        return row;
    }

    private JPanel buildAchievementsAndSaving() {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        RoundedPanel achievements = new RoundedPanel(UiTheme.MINT,
                UiTheme.alpha(UiTheme.EMERALD, 70), UiTheme.RADIUS, false);
        achievements.setLayout(new BorderLayout());
        achievements.setBorder(BorderFactory.createEmptyBorder(19, 21, 19, 21));
        JPanel achievementText = UiComponents.vertical();
        achievementText.add(UiComponents.label("Five achievements to collect",
                UiTheme.H3, UiTheme.INK));
        achievementText.add(UiComponents.spacer(0, 6));
        JTextArea achievementBody = UiComponents.body(
                "First Mission Completed, River Protector, Forest Guardian, "
                        + "Plastic-Free Champion and Eco Hero. Each badge is checked "
                        + "automatically after a mission and stored in your profile.",
                UiTheme.SMALL, UiTheme.INK_SOFT);
        achievementBody.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        achievementText.add(achievementBody);
        achievements.add(achievementText, BorderLayout.CENTER);
        row.add(achievements);

        RoundedPanel saving = new RoundedPanel(new Color(0xFFF7E3),
                new Color(0xF0E2BC), UiTheme.RADIUS, false);
        saving.setLayout(new BorderLayout());
        saving.setBorder(BorderFactory.createEmptyBorder(19, 21, 19, 21));
        JPanel savingText = UiComponents.vertical();
        savingText.add(UiComponents.label("Saving and profile data",
                UiTheme.H3, UiTheme.INK));
        savingText.add(UiComponents.spacer(0, 6));
        JTextArea savingBody = UiComponents.body(
                "Your name, eco-points, completed missions, unlocked levels, "
                        + "environmental health and achievements are saved to "
                        + "ecoquest-save.dat after every mission. In-progress mission "
                        + "attempts are not restored after closing the application.",
                UiTheme.SMALL, new Color(0x7A5B18));
        savingBody.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));
        savingText.add(savingBody);
        saving.add(savingText, BorderLayout.CENTER);
        row.add(saving);
        return row;
    }

    private JPanel buildActionsRow() {
        RoundedPanel card = new RoundedPanel(UiTheme.PAPER, UiTheme.LINE,
                UiTheme.RADIUS, true);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(BorderFactory.createEmptyBorder(16, 19, 16, 19));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));

        card.add(UiComponents.label(
                        session.hasPlayer()
                                ? "Your profile is ready - continue your adventure."
                                : "Create a profile to start your first mission.",
                UiTheme.BODY_BOLD, UiTheme.INK), BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        EcoButton back = new EcoButton("Back", EcoButton.Variant.GHOST,
                GlyphIcon.Glyph.ARROW_LEFT);
        back.addActionListener(event -> host.showScreen(session.hasPlayer()
                ? ScreenId.DASHBOARD : ScreenId.WELCOME));
        buttons.add(back);

        EcoButton start = new EcoButton(session.hasPlayer()
                        ? "Open Dashboard" : "Create Profile",
                EcoButton.Variant.PRIMARY, GlyphIcon.Glyph.ARROW_RIGHT);
        start.addActionListener(event -> host.showScreen(session.hasPlayer()
                ? ScreenId.DASHBOARD : ScreenId.REGISTRATION));
        buttons.add(start);

        card.add(buttons, BorderLayout.EAST);
        return card;
    }
}
