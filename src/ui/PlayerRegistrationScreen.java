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
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Player registration / player-selection screen.
 *
 * <p>This screen collects the player name and starts a game session by creating
 * a {@link missions.MissionManager}. It intentionally does <strong>not</strong>
 * create the teammate-owned {@code player.Player} class. When the Player module
 * is integrated, this screen can be adapted to select an existing Player and pass
 * the player's name/eco-points into {@link GameSession#startNewSession(String, int)}.</p>
 */
@SuppressWarnings({"serial", "this-escape"})
public class PlayerRegistrationScreen extends JPanel implements Screen {

    private final EcoQuestAppFrame app;
    private final JTextField nameField;
    private final JLabel statusLabel;

    public PlayerRegistrationScreen(EcoQuestAppFrame app) {
        this.app = app;
        this.nameField = new JTextField(20);
        this.statusLabel = new JLabel("Enter your name to begin.");
        setLayout(new BorderLayout());
        setBackground(EcoTheme.CREAM);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        RoundedPanel card = new RoundedPanel(new BorderLayout(24, 24), EcoTheme.WHITE, new Color(220, 232, 221), 28);
        card.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        IllustrationPanel illustration = new IllustrationPanel("/images/register-nature.png", "forest");
        illustration.setPreferredSize(new Dimension(360, 420));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Player Registration");
        title.setFont(EcoTheme.HEADING_FONT);
        title.setForeground(EcoTheme.FOREST_DARK);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("<html>Pick a player name for this EcoQuest adventure. "
                + "Your missions, eco-points and level progress will be tracked in this session.</html>");
        subtitle.setFont(EcoTheme.BODY_FONT);
        subtitle.setForeground(EcoTheme.MUTED_TEXT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel("Player name");
        nameLabel.setFont(EcoTheme.BODY_BOLD_FONT);
        nameLabel.setForeground(EcoTheme.TEXT);
        nameLabel.setAlignmentX(LEFT_ALIGNMENT);

        nameField.setFont(EcoTheme.BODY_FONT);
        nameField.setMaximumSize(new Dimension(420, 40));
        nameField.setPreferredSize(new Dimension(320, 40));
        nameField.setAlignmentX(LEFT_ALIGNMENT);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 210, 190), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        nameField.setToolTipText("Enter the name to show on the dashboard and results");

        statusLabel.setFont(EcoTheme.SMALL_FONT);
        statusLabel.setForeground(EcoTheme.MUTED_TEXT);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);

        JButton start = EcoButton.primary("Start Game");
        start.addActionListener(e -> registerAndStart());

        JButton back = EcoButton.secondary("Back to Menu");
        back.addActionListener(e -> app.showScreen(ScreenName.MAIN_MENU));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(LEFT_ALIGNMENT);
        actions.add(start);
        actions.add(back);

        RoundedPanel note = new RoundedPanel(new BorderLayout(), new Color(244, 249, 242), new Color(214, 230, 210), 18);
        note.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        note.setAlignmentX(LEFT_ALIGNMENT);
        note.setMaximumSize(new Dimension(520, 90));
        JLabel noteLabel = new JLabel("<html><b>Integration note:</b> this UI creates a game session using <code>MissionManager</code>. "
                + "The teammate's Player/ProgressManager can be connected here later without changing screen flow.</html>");
        noteLabel.setFont(EcoTheme.SMALL_FONT);
        noteLabel.setForeground(EcoTheme.MUTED_TEXT);
        note.add(noteLabel, BorderLayout.CENTER);

        form.add(title);
        form.add(Box.createVerticalStrut(10));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(28));
        form.add(nameLabel);
        form.add(Box.createVerticalStrut(8));
        form.add(nameField);
        form.add(Box.createVerticalStrut(10));
        form.add(statusLabel);
        form.add(Box.createVerticalStrut(24));
        form.add(actions);
        form.add(Box.createVerticalStrut(24));
        form.add(note);
        form.add(Box.createVerticalGlue());

        card.add(form, BorderLayout.CENTER);
        card.add(illustration, BorderLayout.EAST);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 1;
        gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH;
        root.add(card, gc);
        add(root, BorderLayout.CENTER);
    }

    private void registerAndStart() {
        String name = nameField.getText();
        if (name == null || name.trim().isEmpty()) {
            statusLabel.setForeground(EcoTheme.DANGER);
            statusLabel.setText("Please enter a player name.");
            JOptionPane.showMessageDialog(this,
                    "Player name is required.",
                    "Missing name",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            // Integration point: when Player module exists, pass player.getName() and player.getEcoPoints().
            app.getSession().startNewSession(name.trim(), 0);
            statusLabel.setForeground(EcoTheme.FOREST);
            statusLabel.setText("Welcome, " + app.getSession().getPlayerName() + "! Your adventure is ready.");
            app.showScreen(ScreenName.DASHBOARD);
        } catch (IllegalArgumentException ex) {
            statusLabel.setForeground(EcoTheme.DANGER);
            statusLabel.setText(ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public String getScreenName() {
        return ScreenName.REGISTRATION;
    }

    @Override
    public void onShow() {
        if (app.hasSession()) {
            nameField.setText(app.getSession().getPlayerName());
            statusLabel.setForeground(EcoTheme.FOREST);
            statusLabel.setText("Current player: " + app.getSession().getPlayerName() + ". You can change the name to start a new session.");
        } else {
            statusLabel.setForeground(EcoTheme.MUTED_TEXT);
            statusLabel.setText("Enter your name to begin.");
        }
    }
}
