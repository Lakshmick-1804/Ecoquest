package ui.screens;

import ui.EcoQuestFrame;
import ui.components.EcoButton;
import utilities.EcoTheme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Player registration screen.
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
                    status.setText("Please enter a name between 2 and 18 characters.");
                    return;
                }
                frame.getSession().register(name);
                status.setText(" ");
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
        nameField.requestFocusInWindow();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();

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
        g.drawString("Your name and progress are stored in saves/ecoquest_save.txt when you save.", 270, 468);

        g.dispose();
    }
}
