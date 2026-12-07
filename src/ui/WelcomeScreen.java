package ui;

import ui.components.EcoButton;
import ui.components.IllustrationPanel;
import ui.components.RoundedPanel;
import utilities.EcoTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Welcome / landing screen.
 *
 * <p>Introduces EcoQuest and gives the player a clear entry point into the app.
 * Navigation is delegated to {@link EcoQuestAppFrame}.</p>
 */
@SuppressWarnings({"serial", "this-escape"})
public class WelcomeScreen extends JPanel implements Screen {

    private final EcoQuestAppFrame app;

    public WelcomeScreen(EcoQuestAppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(EcoTheme.CREAM);
        buildUi();
    }

    private void buildUi() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        RoundedPanel hero = new RoundedPanel(new BorderLayout(24, 24), EcoTheme.WHITE, new java.awt.Color(220, 232, 221), 30);
        hero.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel eyebrow = new JLabel("AN ENVIRONMENTAL ADVENTURE GAME");
        eyebrow.setFont(EcoTheme.SMALL_FONT);
        eyebrow.setForeground(EcoTheme.FOREST);
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel("EcoQuest");
        title.setFont(EcoTheme.TITLE_FONT);
        title.setForeground(EcoTheme.FOREST_DARK);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("<html>Explore nature, complete eco-missions, and restore the planet.<br/>"
                + "Every smart action earns eco-points and brings the world back to life.</html>");
        subtitle.setFont(EcoTheme.SUBTITLE_FONT);
        subtitle.setForeground(EcoTheme.MUTED_TEXT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        stats.setOpaque(false);
        stats.setAlignmentX(LEFT_ALIGNMENT);
        stats.add(makePill("4 Levels"));
        stats.add(makePill("12 Missions"));
        stats.add(makePill("Real Eco Choices"));

        JButton startButton = EcoButton.primary("Start Adventure");
        startButton.addActionListener(e -> app.showScreen(ScreenName.REGISTRATION));

        JButton howButton = EcoButton.secondary("How to Play");
        howButton.addActionListener(e -> app.showScreen(ScreenName.INSTRUCTIONS));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(LEFT_ALIGNMENT);
        actions.add(startButton);
        actions.add(howButton);

        left.add(eyebrow);
        left.add(Box.createVerticalStrut(10));
        left.add(title);
        left.add(Box.createVerticalStrut(14));
        left.add(subtitle);
        left.add(Box.createVerticalStrut(24));
        left.add(stats);
        left.add(Box.createVerticalStrut(28));
        left.add(actions);
        left.add(Box.createVerticalGlue());

        IllustrationPanel illustration = new IllustrationPanel("/images/welcome-nature.png", "welcome nature");
        illustration.setPreferredSize(new Dimension(420, 360));

        hero.add(left, BorderLayout.CENTER);
        hero.add(illustration, BorderLayout.EAST);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1;
        gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH;
        gc.insets = new Insets(10, 10, 10, 10);
        content.add(hero, gc);

        add(content, BorderLayout.CENTER);
    }

    private JPanel makePill(String text) {
        RoundedPanel pill = new RoundedPanel(new FlowLayout(FlowLayout.CENTER, 12, 8),
                EcoTheme.MOSS, new java.awt.Color(196, 220, 192), 20);
        JLabel label = new JLabel(text);
        label.setFont(EcoTheme.SMALL_FONT);
        label.setForeground(EcoTheme.FOREST_DARK);
        pill.add(label);
        return pill;
    }

    @Override
    public String getScreenName() {
        return ScreenName.WELCOME;
    }

    @Override
    public void onShow() {
        // No dynamic data.
    }
}
