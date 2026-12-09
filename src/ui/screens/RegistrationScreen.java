package ui.screens;

import ui.EcoQuestFrame;
import ui.components.EcoButton;
import utilities.EcoTheme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Player registration / profile selection screen.
 */
public class RegistrationScreen extends BaseScreen {
    private final JTextField nameField;
    private final JLabel status;

    public RegistrationScreen(final EcoQuestFrame frame) {
        super(frame);

        EcoButton back = new EcoButton("Back", EcoButton.Style.SECONDARY);
        back.setBounds(60, 40, 120, 42);
        back.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showScreen("welcome");
            }
        });
        add(back);

        nameField = new JTextField();
        nameField.setBounds(270, 292, 460, 46);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        nameField.setForeground(EcoTheme.TEXT);
        nameField.setBackground(Color.WHITE);
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 168, 124), 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        add(nameField);

        status = new JLabel(" ");
        status.setBounds(270, 346, 460, 24);
        status.setFont(EcoTheme.SMALL);
        status.setForeground(EcoTheme.DANGER);
        add(status);

        final ActionListener submit = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText() == null ? "" : nameField.getText().trim();
                if (name.length() < 2 || name.length() > 18) {
                    status.setForeground(EcoTheme.DANGER);
                    status.setText("Please enter a name between 2 and 18 characters.");
                    return;
                }
                boolean loaded = frame.getSession().register(name);
                game.GameSession.RegisterStatus registerStatus = frame.getSession().getRegisterStatus();
                if (registerStatus == game.GameSession.RegisterStatus.ERROR) {
                    status.setForeground(EcoTheme.DANGER);
                    status.setText("Saved progress could not be read. A backup was kept; press Enter again to start fresh.");
                    return;
                }
                status.setForeground(loaded ? new Color(44, 112, 66) : EcoTheme.MUTED);
                status.setText(loaded ? "Welcome back! Your saved progress was restored."
                        : "New profile created. Your progress will be saved automatically.");
                if (!loaded) {
                    frame.getSession().save();
                }
                frame.showScreen("menu");
            }
        };

        nameField.addActionListener(submit);

        EcoButton start = new EcoButton("Enter EcoQuest");
        start.setBounds(270, 392, 220, 52);
        start.addActionListener(submit);
        add(start);

        EcoButton guest = new EcoButton("Play as Guest", EcoButton.Style.SECONDARY);
        guest.setBounds(510, 392, 220, 52);
        guest.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.getSession().register("Eco Hero");
                frame.showScreen("menu");
            }
        });
        add(guest);
    }

    @Override
    public void onShow() {
        status.setForeground(EcoTheme.MUTED);
        status.setText("Enter the same name later to restore that player's progress.");
        nameField.requestFocusInWindow();
        repaint();
    }

    @Override
    protected void paintDesign(Graphics2D g) {
        drawCard(g, 230, 150, 540, 350);

        drawTitle(g, "Create Your Eco Hero", 270, 190, EcoTheme.H1, EcoTheme.FOREST_DARK);
        g.setFont(EcoTheme.BODY);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Choose a name for your environmental adventurer.", 270, 224);

        g.setFont(EcoTheme.BODY_B);
        g.setColor(EcoTheme.TEXT);
        g.drawString("Adventurer name", 270, 278);

        g.setFont(EcoTheme.SMALL);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Progress is saved per player in your EcoQuest AppData folder.", 270, 468);
    }
}
