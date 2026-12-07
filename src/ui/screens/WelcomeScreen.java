package ui.screens;

import ui.EcoQuestFrame;
import ui.components.EcoButton;
import utilities.EcoTheme;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Splash / welcome screen.
 */
public class WelcomeScreen extends BaseScreen {

    public WelcomeScreen(final EcoQuestFrame frame) {
        super(frame);

        EcoButton start = new EcoButton("Start Adventure");
        start.setBounds(82, 372, 250, 56);
        start.setFont(new Font("Segoe UI", Font.BOLD, 18));
        start.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showScreen("register");
            }
        });
        add(start);

        EcoButton quit = new EcoButton("Quit", EcoButton.Style.SECONDARY);
        quit.setBounds(82, 444, 250, 48);
        quit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        add(quit);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();

        drawTitle(g, "EcoQuest", 78, 190, new Font("Georgia", Font.BOLD, 78), new Color(30, 84, 52));
        g.setFont(new Font("Georgia", Font.ITALIC, 22));
        g.setColor(new Color(46, 92, 58));
        g.drawString("An Environmental Adventure", 84, 228);

        drawSubtitle(g, "Explore four threatened environments, collect resources, complete missions and restore balance to the planet.",
                84, 268, 400);

        drawChip(g, "Explore", 84, 322, new Color(52, 120, 74));
        drawChip(g, "Collect", 184, 322, new Color(52, 120, 74));
        drawChip(g, "Restore", 284, 322, new Color(52, 120, 74));

        g.setFont(EcoTheme.SMALL);
        g.setColor(new Color(44, 76, 52));
        g.drawString("Java 2D adventure  •  WASD to move  •  E to interact", 84, 552);

        // Right showcase card
        int x = 530;
        int y = 130;
        int w = 400;
        int h = 470;
        drawCard(g, x, y, w, h);

        g.setFont(EcoTheme.H1);
        g.setColor(EcoTheme.FOREST_DARK);
        g.drawString("Your Mission", x + 30, y + 50);

        g.setFont(EcoTheme.BODY);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Four unique environments await:", x + 30, y + 82);

        String[] names = {"River Rescue", "Forest Guardian", "Plastic-Free Planet", "Water Warriors"};
        String[] icons = {"≈", "♣", "☀", "◈"};
        Color[] colors = {new Color(70, 142, 196), new Color(68, 150, 92), new Color(210, 168, 74), new Color(64, 170, 184)};
        for (int i = 0; i < names.length; i++) {
            int rowY = y + 120 + i * 62;
            g.setColor(new Color(colors[i].getRed(), colors[i].getGreen(), colors[i].getBlue(), 40));
            g.fillRoundRect(x + 26, rowY, w - 52, 50, 14, 14);
            g.setColor(colors[i]);
            g.fillOval(x + 38, rowY + 11, 28, 28);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 16));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(icons[i], x + 38 + 14 - fm.stringWidth(icons[i]) / 2, rowY + 31);
            g.setColor(new Color(40, 56, 44));
            g.setFont(EcoTheme.BODY_B);
            g.drawString(names[i], x + 80, rowY + 31);
        }

        g.setColor(new Color(224, 236, 216));
        g.fillRoundRect(x + 26, y + 380, w - 52, 62, 14, 14);
        g.setColor(new Color(56, 104, 66));
        g.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g.drawString("Earn eco-points, unlock achievements,", x + 42, y + 406);
        g.drawString("and become an Eco Champion.", x + 42, y + 428);

        g.dispose();
    }
}
