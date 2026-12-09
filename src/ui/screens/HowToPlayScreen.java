package ui.screens;

import ui.EcoQuestFrame;
import ui.components.EcoButton;
import utilities.EcoTheme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * How to Play / Game Instructions screen.
 */
public class HowToPlayScreen extends BaseScreen {
    private static final Font SECTION_FONT = new Font("Segoe UI", Font.BOLD, 17);
    private static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Color SECTION_RULE = new Color(198, 216, 192);

    public HowToPlayScreen(final EcoQuestFrame frame) {
        super(frame);

        EcoButton back = new EcoButton("Back", EcoButton.Style.SECONDARY);
        back.setBounds(44, 634, 150, 44);
        back.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showScreen("menu");
            }
        });
        add(back);
    }

    @Override
    protected void paintDesign(Graphics2D g) {
        drawTitle(g, "How to Play", 44, 70, EcoTheme.H1, EcoTheme.FOREST_DARK);
        g.setFont(EcoTheme.BODY);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Choose a world, read its instructions, then press Start Game when you are ready.", 46, 96);

        drawCard(g, 40, 120, 440, 500);
        drawCard(g, 520, 120, 440, 500);

        paintLeftColumn(g, 68, 152, 384);
        paintRightColumn(g, 548, 152, 384);

        g.setFont(EcoTheme.SMALL);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Press Back to return to the Main Menu.", 216, 661);
    }

    private void paintLeftColumn(Graphics2D g, int x, int y, int w) {
        drawSection(g, "GAME OBJECTIVE", x, y, w);
        y += 20;
        y = drawWrapped(g, "EcoQuest teaches environmental problem solving through four mini-games. "
                + "Every world opens an instruction screen first, so you can read the goal, controls, "
                + "rules and win/lose conditions before the mission starts.", x, y, w, SMALL_FONT, 15, EcoTheme.TEXT);
        y += 8;

        drawSection(g, "THE FOUR WORLDS", x, y, w);
        y += 20;
        y = drawWorld(g, "River Rescue", "Timed action: collect trash/plastic and deposit at matching colour bins.", x, y, w);
        y = drawWorld(g, "Forest Guardian", "Untimed strategy: spend RP to plant, restore, add water and build habitats.", x, y, w);
        y = drawWorld(g, "Coastal Guardians", "Untimed planning: match protection measures to six coastal risks on a budget.", x, y, w);
        y = drawWorld(g, "Energy Guardians", "Timed allocation: give limited clean sources to four districts.", x, y, w);
        y += 4;

        drawSection(g, "ACTION CONTROLS", x, y, w);
        y += 18;

        drawKey(g, "W", x + 34, y, 30);
        drawKey(g, "A", x, y + 34, 30);
        drawKey(g, "S", x + 34, y + 34, 30);
        drawKey(g, "D", x + 68, y + 34, 30);

        drawKey(g, "E", x + 150, y, 30);
        drawActionLabel(g, "Interact", x + 188, y + 20);
        drawKey(g, "I", x + 150, y + 34, 30);
        drawActionLabel(g, "Inventory", x + 188, y + 54);
        drawKey(g, "ESC", x + 142, y + 68, 46);
        drawActionLabel(g, "Pause", x + 198, y + 88);

        y += 106;
        y = drawWrapped(g, "River uses WASD/arrows, E and I. Forest, Coastal and Energy use the mouse. While paused: R restarts, M quits to the menu.",
                x, y, w, SMALL_FONT, 14, EcoTheme.MUTED);
    }

    private void paintRightColumn(Graphics2D g, int x, int y, int w) {
        drawSection(g, "HOW TO PLAY", x, y, w);
        y += 20;
        y = drawStep(g, 1, "Open Play Missions and choose an unlocked world.", x, y, w);
        y = drawStep(g, 2, "Read the instruction screen, then press Start Game.", x, y, w);
        y = drawStep(g, 3, "Use the world's controls to complete its goals.", x, y, w);
        y = drawStep(g, 4, "Review results, retry, or continue to the next world.", x, y, w);
        y += 6;

        drawSection(g, "WORLD-SPECIFIC NOTES", x, y, w);
        y += 20;
        y = drawBullet(g, "River Rescue: dark grey trash and orange plastic share the same colour everywhere.", x, y, w);
        y = drawBullet(g, "Forest Guardian: exactly two stages, RP only, no timer and no fail state.", x, y, w);
        y = drawBullet(g, "Coastal Guardians: untimed budget puzzle. Right-click a zone to refund a measure.", x, y, w);
        y = drawBullet(g, "Energy Guardians: 180-second allocation puzzle. ESC pauses; the clock only starts after Start Game.", x, y, w);
        y += 6;

        drawSection(g, "TIMER RULES", x, y, w);
        y += 20;
        y = drawBullet(g, "Timers start only after Start Game on the instruction screen.", x, y, w);
        y = drawBullet(g, "River Rescue and Energy Guardians are timed; pause stops the clock.", x, y, w);
        drawBullet(g, "Forest Guardian and Coastal Guardians are untimed and cannot be failed.", x, y, w);
    }

    private void drawSection(Graphics2D g, String title, int x, int y, int w) {
        g.setFont(SECTION_FONT);
        g.setColor(new Color(36, 84, 52));
        g.drawString(title, x, y);
        g.setColor(SECTION_RULE);
        g.drawLine(x, y + 7, x + w, y + 7);
    }

    private int drawWorld(Graphics2D g, String name, String description, int x, int y, int w) {
        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g.setColor(EcoTheme.FOREST);
        g.drawString(name, x, y);
        y = drawWrapped(g, description, x, y + 15, w, SMALL_FONT, 15, EcoTheme.MUTED);
        return y + 6;
    }

    private int drawStep(Graphics2D g, int number, String text, int x, int y, int w) {
        g.setColor(new Color(64, 132, 86));
        g.fillOval(x, y - 11, 16, 16);
        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g.setColor(Color.WHITE);
        FontMetrics fm = g.getFontMetrics();
        String label = String.valueOf(number);
        g.drawString(label, x + 8 - fm.stringWidth(label) / 2, y + 1);
        y = drawWrapped(g, text, x + 24, y, w - 24, BODY_FONT, 16, EcoTheme.TEXT);
        return y + 5;
    }

    private int drawBullet(Graphics2D g, String text, int x, int y, int w) {
        g.setColor(new Color(104, 172, 112));
        g.fillOval(x + 2, y - 7, 7, 7);
        g.setFont(BODY_FONT);
        y = drawWrapped(g, text, x + 18, y, w - 18, BODY_FONT, 16, EcoTheme.TEXT);
        return y + 5;
    }

    private int drawWrapped(Graphics2D g, String text, int x, int y, int maxWidth,
            Font font, int lineHeight, Color color) {
        g.setFont(font);
        g.setColor(color);
        FontMetrics fm = g.getFontMetrics();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (int i = 0; i < words.length; i++) {
            String candidate = line.length() == 0 ? words[i] : line + " " + words[i];
            if (fm.stringWidth(candidate) > maxWidth && line.length() > 0) {
                g.drawString(line.toString(), x, lineY);
                line = new StringBuilder(words[i]);
                lineY += lineHeight;
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) {
            g.drawString(line.toString(), x, lineY);
            lineY += lineHeight;
        }
        return lineY;
    }

    private void drawKey(Graphics2D g, String label, int x, int y, int w) {
        int h = 30;
        int arc = 8;
        g.setColor(new Color(0, 0, 0, 35));
        g.fillRoundRect(x + 2, y + 3, w, h, arc, arc);
        g.setColor(new Color(252, 250, 242));
        g.fillRoundRect(x, y, w, h, arc, arc);
        g.setColor(new Color(86, 142, 94));
        g.setStroke(new BasicStroke(1.4f));
        g.drawRoundRect(x, y, w, h, arc, arc);
        g.setStroke(new BasicStroke(1f));

        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g.setColor(new Color(36, 84, 52));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(label, x + w / 2 - fm.stringWidth(label) / 2, y + h / 2 + fm.getAscent() / 2 - 1);
    }

    private void drawActionLabel(Graphics2D g, String text, int x, int y) {
        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(EcoTheme.TEXT);
        g.drawString(text, x, y);
    }
}
