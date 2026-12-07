package ui;

import missions.MissionManager;
import missions.MissionResult;
import utilities.EcoTheme;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.HashMap;
import java.util.Map;

/**
 * Main application window for the EcoQuest Swing frontend.
 *
 * <p>It owns the shared {@link GameSession}, uses a {@link CardLayout} to switch
 * screens, and exposes navigation methods used by the screen classes. This keeps
 * screen-to-screen navigation in one place and avoids tight coupling between
 * screens.</p>
 */
@SuppressWarnings({"serial", "this-escape"})
public class EcoQuestAppFrame extends JFrame {

    private final GameSession session;
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final Map<String, Screen> screens;

    // Screen references used for cross-screen handoff.
    private final MissionScreen missionScreen;
    private final ResultsScoreScreen resultsScreen;

    public EcoQuestAppFrame() {
        super("EcoQuest - An Environmental Adventure Game");
        this.session = new GameSession();
        this.cardLayout = new CardLayout();
        this.contentPanel = new JPanel(cardLayout);
        this.screens = new HashMap<String, Screen>();

        configureLookAndFeel();

        WelcomeScreen welcomeScreen = new WelcomeScreen(this);
        MainMenuScreen mainMenuScreen = new MainMenuScreen(this);
        PlayerRegistrationScreen registrationScreen = new PlayerRegistrationScreen(this);
        GameDashboardScreen dashboardScreen = new GameDashboardScreen(this);
        LevelSelectionScreen levelSelectionScreen = new LevelSelectionScreen(this);
        this.missionScreen = new MissionScreen(this);
        this.resultsScreen = new ResultsScoreScreen(this);
        AchievementsScreen achievementsScreen = new AchievementsScreen(this);
        InstructionsScreen instructionsScreen = new InstructionsScreen(this);

        registerScreen(welcomeScreen);
        registerScreen(mainMenuScreen);
        registerScreen(registrationScreen);
        registerScreen(dashboardScreen);
        registerScreen(levelSelectionScreen);
        registerScreen(missionScreen);
        registerScreen(resultsScreen);
        registerScreen(achievementsScreen);
        registerScreen(instructionsScreen);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setSize(1280, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);
        getContentPane().setBackground(EcoTheme.CREAM);

        showScreen(ScreenName.WELCOME);
    }

    private void configureLookAndFeel() {
        try {
            UIManager.put("Panel.background", EcoTheme.CREAM);
            UIManager.put("OptionPane.background", EcoTheme.CREAM);
            UIManager.put("OptionPane.messageForeground", EcoTheme.TEXT);
        } catch (Exception ignored) {
            // Default look and feel is fine.
        }
    }

    private void registerScreen(JPanel panel) {
        if (!(panel instanceof Screen)) {
            throw new IllegalArgumentException("Screen panels must implement Screen.");
        }
        Screen screen = (Screen) panel;
        screens.put(screen.getScreenName(), screen);
        contentPanel.add(panel, screen.getScreenName());
    }

    public GameSession getSession() {
        return session;
    }

    public MissionManager getMissionManager() {
        return session.getMissionManager();
    }

    public boolean hasSession() {
        return session.hasActiveSession();
    }

    /** Central navigation method used by all screens. */
    public void showScreen(String screenName) {
        Screen screen = screens.get(screenName);
        if (screen == null) {
            return;
        }
        cardLayout.show(contentPanel, screenName);
        screen.onShow();
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showMission(String missionId) {
        missionScreen.setRequestedMissionId(missionId);
        showScreen(ScreenName.MISSION);
    }

    public void showResults(MissionResult result) {
        session.setLastResult(result);
        resultsScreen.setResult(result);
        showScreen(ScreenName.RESULTS);
    }

    /** Used by the temporary test launcher. */
    public static void launch() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                EcoQuestAppFrame frame = new EcoQuestAppFrame();
                frame.setVisible(true);
            }
        });
    }
}
