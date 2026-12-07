package ui;

import ui.components.EcoButton;
import ui.components.RoundedPanel;
import utilities.EcoTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

/**
 * Instructions / how-to-play screen.
 *
 * <p>Explains the EcoQuest flow, scoring, energy, and level unlocking rules in
 * player-friendly language. The rules shown here match the real MissionManager
 * behaviour.</p>
 */
@SuppressWarnings({"serial", "this-escape"})
public class InstructionsScreen extends JPanel implements Screen {

    private final EcoQuestAppFrame app;

    public InstructionsScreen(EcoQuestAppFrame app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(EcoTheme.CREAM);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));

        JLabel title = new JLabel("How to Play EcoQuest");
        title.setFont(EcoTheme.HEADING_FONT);
        title.setForeground(EcoTheme.FOREST_DARK);
        JLabel subtitle = new JLabel("Learn the mission rules before you start restoring the planet.");
        subtitle.setFont(EcoTheme.BODY_FONT);
        subtitle.setForeground(EcoTheme.MUTED_TEXT);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        title.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        JPanel cards = new JPanel();
        cards.setOpaque(false);
        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));

        cards.add(infoCard("1. Register and choose a mission",
                "Enter a player name, open the dashboard, then pick an unlocked level. "
                        + "Each level has missions with a target score, an energy budget, and required actions."));
        cards.add(Box.createVerticalStrut(12));
        cards.add(infoCard("2. Perform eco-actions",
                "During a mission you can choose actions like Clean the River, Plant Trees, Recycle Waste, or Save Water. "
                        + "Actions cost energy and give eco-points. The best action depends on the level theme."));
        cards.add(Box.createVerticalStrut(12));
        cards.add(infoCard("3. Watch score, energy and health",
                "Your mission score must reach the target before energy runs out. Some missions also require specific actions. "
                        + "Good choices restore environmental health; repeating the same action too much gives smaller bonuses."));
        cards.add(Box.createVerticalStrut(12));
        cards.add(infoCard("4. Complete missions and unlock levels",
                "When the objective is met, press Complete Mission to claim rewards. "
                        + "Levels unlock when the previous level is complete and you have enough total eco-points. "
                        + "Level 2 unlocks at 800 points, Level 3 at 2000, and Level 4 at 3000."));
        cards.add(Box.createVerticalStrut(12));
        cards.add(infoCard("5. If you fail",
                "If energy reaches zero before the objective is met, the mission fails. "
                        + "You can restart or abandon it. Abandoning/restarting discards that attempt's score and rolls back that attempt's health change."));

        JScrollPane scroll = new JScrollPane(cards);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(EcoTheme.CREAM);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JButton back = EcoButton.secondary("Back");
        back.addActionListener(e -> {
            if (app.hasSession()) {
                app.showScreen(ScreenName.MAIN_MENU);
            } else {
                app.showScreen(ScreenName.WELCOME);
            }
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottom.setOpaque(false);
        bottom.add(back);

        root.add(header, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        add(root, BorderLayout.CENTER);
    }

    private JPanel infoCard(String heading, String body) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(8, 8), EcoTheme.WHITE, new Color(220, 232, 221), 22);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JLabel h = new JLabel(heading);
        h.setFont(EcoTheme.CARD_TITLE_FONT);
        h.setForeground(EcoTheme.FOREST_DARK);
        JLabel b = new JLabel("<html>" + body + "</html>");
        b.setFont(EcoTheme.BODY_FONT);
        b.setForeground(EcoTheme.MUTED_TEXT);
        card.add(h, BorderLayout.NORTH);
        card.add(b, BorderLayout.CENTER);
        card.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 140));
        return card;
    }

    @Override
    public String getScreenName() {
        return ScreenName.INSTRUCTIONS;
    }

    @Override
    public void onShow() {
        // Static content.
    }
}
