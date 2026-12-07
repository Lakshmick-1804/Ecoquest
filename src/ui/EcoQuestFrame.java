package ui;

import achievements.Achievement;
import game.GameSession;
import levels.EnvironmentLevel;
import levels.LevelCatalog;
import missions.MissionResult;
import ui.screens.AchievementsScreen;
import ui.screens.BaseScreen;
import ui.screens.GameplayScreen;
import ui.screens.MainMenuScreen;
import ui.screens.MissionResultsScreen;
import ui.screens.RegistrationScreen;
import ui.screens.SettingsScreen;
import ui.screens.WelcomeScreen;
import ui.screens.WorldSelectionScreen;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Main window and screen coordinator for EcoQuest.
 */
public class EcoQuestFrame extends JFrame {
    public static final int WIDTH = 1000;
    public static final int HEIGHT = 700;

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final Map<String, BaseScreen> screens = new LinkedHashMap<String, BaseScreen>();
    private final GameSession session = new GameSession();

    private final WelcomeScreen welcomeScreen;
    private final RegistrationScreen registrationScreen;
    private final MainMenuScreen mainMenuScreen;
    private final WorldSelectionScreen worldSelectionScreen;
    private final GameplayScreen gameplayScreen;
    private final AchievementsScreen achievementsScreen;
    private final MissionResultsScreen resultsScreen;
    private final SettingsScreen settingsScreen;

    private int lastLevelNumber = 1;
    private MissionResult lastResult;
    private List<String> lastUnlocked = Collections.emptyList();

    public EcoQuestFrame() {
        super("EcoQuest - Environmental Adventure");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        root.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        root.setBackground(new Color(32, 66, 44));

        welcomeScreen = new WelcomeScreen(this);
        registrationScreen = new RegistrationScreen(this);
        mainMenuScreen = new MainMenuScreen(this);
        worldSelectionScreen = new WorldSelectionScreen(this);
        gameplayScreen = new GameplayScreen(this);
        achievementsScreen = new AchievementsScreen(this);
        resultsScreen = new MissionResultsScreen(this);
        settingsScreen = new SettingsScreen(this);

        addScreen("welcome", welcomeScreen);
        addScreen("register", registrationScreen);
        addScreen("menu", mainMenuScreen);
        addScreen("world", worldSelectionScreen);
        addScreen("game", gameplayScreen);
        addScreen("achievements", achievementsScreen);
        addScreen("results", resultsScreen);
        addScreen("settings", settingsScreen);

        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        showScreen("welcome");
    }

    private void addScreen(String name, BaseScreen screen) {
        screens.put(name, screen);
        root.add(screen, name);
    }

    public void showScreen(String name) {
        cards.show(root, name);
        BaseScreen screen = screens.get(name);
        if (screen != null) screen.onShow();
    }

    public GameSession getSession() {
        return session;
    }

    public void startLevel(int levelNumber) {
        int n = Math.max(1, Math.min(LevelCatalog.COUNT, levelNumber));
        if (n > session.getUnlockedLevel()) {
            showScreen("world");
            return;
        }
        EnvironmentLevel level = LevelCatalog.create(n);
        if (level == null) return;
        lastLevelNumber = n;
        gameplayScreen.startLevel(level);
        showScreen("game");
    }

    public void handleMissionEnd(EnvironmentLevel level, MissionResult result) {
        lastLevelNumber = level.getLevelNumber();
        lastResult = result;
        lastUnlocked = new ArrayList<String>();
        for (Achievement a : session.applyMissionResult(level.getLevelNumber(), result)) {
            lastUnlocked.add(a.getName());
        }
        // Persist progress on a background thread so the EDT never blocks on file I/O.
        Thread saver = new Thread(new Runnable() {
            @Override
            public void run() {
                session.save();
            }
        }, "ecoquest-autosave");
        saver.setDaemon(true);
        saver.start();
        resultsScreen.showResult(result, lastLevelNumber, lastUnlocked);
        showScreen("results");
    }

    public void restartLevel() {
        startLevel(lastLevelNumber);
    }

    public void goToNextLevel() {
        int next = lastLevelNumber + 1;
        if (next <= LevelCatalog.COUNT && next <= session.getUnlockedLevel()) {
            startLevel(next);
        } else {
            showScreen("world");
        }
    }

    public void quitToMenu() {
        gameplayScreen.stopLoop();
        showScreen("menu");
    }

    public void goToWorldMap() {
        gameplayScreen.stopLoop();
        worldSelectionScreen.onShow();
        showScreen("world");
    }

    public void saveProgress() {
        session.save();
    }

    public boolean loadProgress() {
        return session.load();
    }

    public int getLastLevelNumber() {
        return lastLevelNumber;
    }

    public MissionResult getLastResult() {
        return lastResult;
    }
}
