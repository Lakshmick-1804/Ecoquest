package ui.screens;

import achievements.Achievement;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Achievements gallery.
 */
public class AchievementsScreen extends BaseScreen {

    public AchievementsScreen(final EcoQuestFrame frame) {
        super(frame);

        EcoButton back = new EcoButton("Back", EcoButton.Style.SECONDARY);
        back.setBounds(60, 638, 140, 42);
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
        drawTitle(g, "Achievements", 60, 84, EcoTheme.H1, EcoTheme.FOREST_DARK);
        g.setFont(EcoTheme.BODY);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Milestones you have reached on your eco journey.", 62, 114);

        List<Achievement> list = new ArrayList<Achievement>(frame.getSession().getAchievements().getAll());
        int unlocked = 0;
        for (Achievement a : list) if (a.isUnlocked()) unlocked++;

        drawChip(g, unlocked + " / " + list.size() + " unlocked", 62, 128, new Color(176, 134, 46));

        int[] xs = {60, 520};
        for (int i = 0; i < list.size(); i++) {
            Achievement a = list.get(i);
            int x = xs[i % 2];
            int y = 180 + (i / 2) * 116;
            drawAchievement(g, a, x, y, 420, 104);
        }
    }

    private void drawAchievement(Graphics2D g, Achievement a, int x, int y, int w, int h) {
        boolean unlocked = a.isUnlocked();

        g.setColor(new Color(0, 0, 0, 30));
        g.fillRoundRect(x + 3, y + 4, w, h, 18, 18);
        g.setColor(unlocked ? new Color(252, 250, 240, 248) : new Color(236, 238, 230, 235));
        g.fillRoundRect(x, y, w, h, 18, 18);
        g.setColor(unlocked ? new Color(198, 158, 62) : new Color(176, 182, 172));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x, y, w, h, 18, 18);
        g.setStroke(new BasicStroke(1f));

        g.setColor(unlocked ? new Color(224, 184, 82) : new Color(172, 178, 168));
        g.fillOval(x + 18, y + 22, 54, 54);
        g.setColor(unlocked ? new Color(252, 244, 210) : new Color(224, 226, 220));
        if (unlocked) {
            drawStar(g, x + 45, y + 49, 13, 6);
        } else {
            g.setFont(new Font("Segoe UI", Font.BOLD, 24));
            FontMetrics fm = g.getFontMetrics();
            g.drawString("?", x + 18 + 27 - fm.stringWidth("?") / 2, y + 22 + 36);
        }

        g.setColor(unlocked ? EcoTheme.FOREST_DARK : new Color(110, 118, 108));
        g.setFont(EcoTheme.H2);
        g.drawString(a.getName(), x + 88, y + 40);

        g.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.setColor(unlocked ? new Color(74, 88, 76) : new Color(138, 144, 134));
        g.drawString(a.getDescription(), x + 88, y + 64);

        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String status = unlocked ? "UNLOCKED" : "LOCKED";
        FontMetrics sfm = g.getFontMetrics();
        int badgeW = sfm.stringWidth(status) + 20;
        g.setColor(unlocked ? new Color(222, 238, 214) : new Color(226, 228, 222));
        g.fillRoundRect(x + w - badgeW - 16, y + 20, badgeW, 22, 11, 11);
        g.setColor(unlocked ? new Color(52, 118, 68) : new Color(132, 138, 128));
        g.drawString(status, x + w - badgeW - 16 + 10, y + 35);
    }

    private void drawStar(Graphics2D g, int cx, int cy, int outerR, int innerR) {
        int[] xs = new int[10];
        int[] ys = new int[10];
        for (int i = 0; i < 10; i++) {
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            int r = (i % 2 == 0) ? outerR : innerR;
            xs[i] = cx + (int) Math.round(Math.cos(angle) * r);
            ys[i] = cy + (int) Math.round(Math.sin(angle) * r);
        }
        g.fillPolygon(xs, ys, 10);
    }
}
