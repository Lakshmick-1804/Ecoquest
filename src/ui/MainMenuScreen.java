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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Main menu screen.
 *
 * <p>Provides navigation to all major areas. Actions that need an active game
 * session (dashboard/levels/mission) politely redirect to registration.</p>
 */
@SuppressWarnings({"serial", "this-escape"})
public class MainMenuScreen extends JPanel implements Screen {

    private final EcoQuestAppFrame app;
    private final JLabel playerLabel;

    public MainMenuScreen(EcoQuestAppFrame app) {
        this.app = app;
        this.playerLabel = new JLabel("No player selected");
        setLayout(new BorderLayout());
        setBackground(EcoTheme.CREAM);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(24, 24));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Main Menu");
        title.setFont(EcoTheme.HEADING_FONT);
        title.setForeground(EcoTheme.FOREST_DARK);
        JLabel subtitle = new JLabel("Choose where you want to go next.");
        subtitle.setFont(EcoTheme.BODY_FONT);
        subtitle.setForeground(EcoTheme.MUTED_TEXT);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        title.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitle);

        playerLabel.setFont(EcoTheme.BODY_BOLD_FONT);
        playerLabel.setForeground(EcoTheme.FOREST);
        header.add(titleBox, BorderLayout.WEST);
        header.add(playerLabel, BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(2, 3, 18, 18));
        cards.setOpaque(false);
        cards.add(menuCard("Player Registration", "Create or switch the active player.", "🌱", ScreenName.REGISTRATION, false));
        cards.add(menuCard("Game Dashboard", "See eco-points, health and progress.", "📊", ScreenName.DASHBOARD, true));
        cards.add(menuCard("Level Selection", "Choose a level and start a mission.", "🗺", ScreenName.LEVELS, true));
        cards.add(menuCard("Achievements", "View milestones and badges earned.", "🏆", ScreenName.ACHIEVEMENTS, true));
        cards.add(menuCard("Instructions", "Learn how missions and scoring work.", "📘", ScreenName.INSTRUCTIONS, false));
        cards.add(menuCard("Welcome Screen", "Go back to the EcoQuest intro.", "🏡", ScreenName.WELCOME, false));

        IllustrationPanel illustration = new IllustrationPanel("/images/menu-nature.png", "nature");
        illustration.setPreferredSize(new Dimension(260, 180));
        RoundedPanel side = new RoundedPanel(new BorderLayout(10, 10), EcoTheme.WHITE, new Color(220, 232, 221), 24);
        side.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JLabel tipTitle = new JLabel("Eco Tip");
        tipTitle.setFont(EcoTheme.CARD_TITLE_FONT);
        tipTitle.setForeground(EcoTheme.FOREST_DARK);
        JLabel tip = new JLabel("<html>Small actions add up. In EcoQuest, choosing the right action for the right level gives you more eco-points and restores more environmental health.</html>");
        tip.setFont(EcoTheme.BODY_FONT);
        tip.setForeground(EcoTheme.MUTED_TEXT);
        side.add(tipTitle, BorderLayout.NORTH);
        side.add(illustration, BorderLayout.CENTER);
        side.add(tip, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(18, 18));
        center.setOpaque(false);
        center.add(cards, BorderLayout.CENTER);
        center.add(side, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        add(root, BorderLayout.CENTER);
    }

    private JPanel menuCard(String title, String description, String icon, String target, boolean requiresSession) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(10, 10), EcoTheme.WHITE, new Color(220, 232, 221), 24);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 34));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(EcoTheme.CARD_TITLE_FONT);
        titleLabel.setForeground(EcoTheme.FOREST_DARK);
        JLabel descLabel = new JLabel("<html>" + description + "</html>");
        descLabel.setFont(EcoTheme.BODY_FONT);
        descLabel.setForeground(EcoTheme.MUTED_TEXT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        iconLabel.setAlignmentX(LEFT_ALIGNMENT);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        descLabel.setAlignmentX(LEFT_ALIGNMENT);
        text.add(iconLabel);
        text.add(Box.createVerticalStrut(10));
        text.add(titleLabel);
        text.add(Box.createVerticalStrut(8));
        text.add(descLabel);

        JButton open = EcoButton.primary("Open");
        open.addActionListener(e -> {
            if (requiresSession && !app.hasSession()) {
                JOptionPane.showMessageDialog(this,
                        "Please register a player first so the game can track eco-points and progress.",
                        "Player required",
                        JOptionPane.INFORMATION_MESSAGE);
                app.showScreen(ScreenName.REGISTRATION);
                return;
            }
            app.showScreen(target);
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(open, BorderLayout.EAST);

        card.add(text, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public String getScreenName() {
        return ScreenName.MAIN_MENU;
    }

    @Override
    public void onShow() {
        if (app.hasSession()) {
            playerLabel.setText("Player: " + app.getSession().getPlayerName());
        } else {
            playerLabel.setText("No player selected");
        }
    }
}
