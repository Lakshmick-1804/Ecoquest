package ui.screens;

import ui.EcoQuestFrame;
import ui.components.EcoButton;
import utilities.EcoTheme;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.SwingWorker;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Settings screen.
 */
public class SettingsScreen extends BaseScreen {
    private final JCheckBox minimapBox;
    private final JCheckBox hintsBox;
    private final JLabel status;

    public SettingsScreen(final EcoQuestFrame frame) {
        super(frame);

        minimapBox = new JCheckBox("Show minimap during missions");
        minimapBox.setBounds(270, 268, 440, 30);
        minimapBox.setFont(EcoTheme.BODY);
        minimapBox.setForeground(EcoTheme.TEXT);
        minimapBox.setOpaque(false);
        minimapBox.setFocusPainted(false);
        add(minimapBox);

        hintsBox = new JCheckBox("Show control hints on the HUD");
        hintsBox.setBounds(270, 312, 440, 30);
        hintsBox.setFont(EcoTheme.BODY);
        hintsBox.setForeground(EcoTheme.TEXT);
        hintsBox.setOpaque(false);
        hintsBox.setFocusPainted(false);
        add(hintsBox);

        status = new JLabel(" ");
        status.setBounds(270, 458, 460, 24);
        status.setFont(EcoTheme.SMALL);
        status.setForeground(new Color(40, 112, 60));
        add(status);

        EcoButton save = new EcoButton("Save Settings");
        save.setBounds(270, 396, 190, 46);
        save.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.getSession().setShowMinimap(minimapBox.isSelected());
                frame.getSession().setShowHints(hintsBox.isSelected());
                status.setForeground(EcoTheme.MUTED);
                status.setText("Saving...");
                new SwingWorker<Boolean, Void>() {
                    @Override
                    protected Boolean doInBackground() {
                        return frame.getSession().save();
                    }

                    @Override
                    protected void done() {
                        boolean ok;
                        try {
                            ok = get();
                        } catch (Exception ex) {
                            ok = false;
                        }
                        status.setForeground(ok ? new Color(40, 112, 60) : EcoTheme.DANGER);
                        status.setText(ok ? "Settings saved." : "Could not save settings.");
                    }
                }.execute();
            }
        });
        add(save);

        EcoButton back = new EcoButton("Back", EcoButton.Style.SECONDARY);
        back.setBounds(480, 396, 190, 46);
        back.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.showScreen("menu");
            }
        });
        add(back);
    }

    @Override
    public void onShow() {
        minimapBox.setSelected(frame.getSession().isShowMinimap());
        hintsBox.setSelected(frame.getSession().isShowHints());
        status.setText(" ");
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();

        drawCard(g, 230, 140, 540, 400);

        drawTitle(g, "Settings", 270, 196, EcoTheme.H1, EcoTheme.FOREST_DARK);
        g.setFont(EcoTheme.BODY);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Player: " + frame.getSession().getProfile().getName(), 270, 226);

        g.setColor(new Color(224, 232, 214));
        g.fillRoundRect(260, 246, 480, 112, 14, 14);

        g.setColor(new Color(70, 120, 78));
        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g.drawString("DISPLAY OPTIONS", 278, 264);

        g.setColor(new Color(220, 230, 210));
        g.drawRect(260, 354, 480, 1);

        g.setFont(EcoTheme.SMALL);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Settings are stored with your save file.", 270, 486);

        g.dispose();
    }
}
