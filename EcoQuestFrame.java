package ui;

import achievements.Achievement;
import game.GameSession;
import levels.EnvironmentLevel;
import levels.LevelCatalog;
import missions.MissionResult;
import ui.screens.AchievementsScreen;
import ui.screens.BaseScreen;
import ui.screens.CoastalPlannerScreen;
import ui.screens.CongratulationsScreen;
import ui.screens.EnergyPlannerScreen;
import ui.screens.ForestGuardianScreen;
import ui.screens.GameplayScreen;
import ui.screens.HowToPlayScreen;
import ui.screens.InstructionScreen;
import ui.screens.MainMenuScreen;
import ui.screens.MissionResultsScreen;
import ui.screens.RegistrationScreen;
import ui.screens.SettingsScreen;
import ui.screens.WelcomeScreen;
import ui.screens.WorldSelectionScreen;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Main window and screen coordinator for EcoQuest.
 *
 * <p>The window keeps the normal operating-system title bar and is freely
 * resizable/maximisable. Each screen paints and lays itself out on a fixed
 * 1000x700 design canvas that is scaled to the available client area.</p>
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
    private final HowToPlayScreen howToPlayScreen;
    private final WorldSelectionScreen worldSelectionScreen;
    private final InstructionScreen instructionScreen;
    private final GameplayScreen gameplayScreen;
    private final ForestGuardianScreen forestGuardianScreen;
    private final CoastalPlannerScreen coastalPlannerScreen;
    private final EnergyPlannerScreen energyPlannerScreen;
    private final AchievementsScreen achievementsScreen;
    private final MissionResultsScreen resultsScreen;
    private final SettingsScreen settingsScreen;
    private final CongratulationsScreen congratulationsScreen;

    private int lastLevelNumber = 1;
    private int pendingLevelNumber = -1;
    private String currentScreenName = "welcome";
    private MissionResult lastResult;
    private List<String> lastUnlocked = Collections.emptyList();

    public EcoQuestFrame() {
        super("EcoQuest - Environmental Adventure");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(880, 616));
        root.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        root.setBackground(new Color(32, 66, 44));

        welcomeScreen = new WelcomeScreen(this);
        registrationScreen = new RegistrationScreen(this);
        mainMenuScreen = new MainMenuScreen(this);
        howToPlayScreen = new HowToPlayScreen(this);
        worldSelectionScreen = new WorldSelectionScreen(this);
        instructionScreen = new InstructionScreen(this);
        gameplayScreen = new GameplayScreen(this);
        forestGuardianScreen = new ForestGuardianScreen(this);
        coastalPlannerScreen = new CoastalPlannerScreen(this);
        energyPlannerScreen = new EnergyPlannerScreen(this);
        achievementsScreen = new AchievementsScreen(this);
        resultsScreen = new MissionResultsScreen(this);
        settingsScreen = new SettingsScreen(this);
        congratulationsScreen = new CongratulationsScreen(this);

        addScreen("welcome", welcomeScreen);
        addScreen("register", registrationScreen);
        addScreen("menu", mainMenuScreen);
        addScreen("howto", howToPlayScreen);
        addScreen("world", worldSelectionScreen);
        addScreen("instructions", instructionScreen);
        addScreen("game", gameplayScreen);
        addScreen("forest", forestGuardianScreen);
        addScreen("coastal", coastalPlannerScreen);
        addScreen("energy", energyPlannerScreen);
        addScreen("achievements", achievementsScreen);
        addScreen("results", resultsScreen);
        addScreen("settings", settingsScreen);
        addScreen("congratulations", congratulationsScreen);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitGame();
            }
        });

        setContentPane(root);
        pack();
        setResizable(true);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        showScreen("welcome");
    }

    private void addScreen(String name, BaseScreen screen) {
        screens.put(name, screen);
        root.add(screen, name);
    }

    public void showScreen(String name) {
        if (!"game".equals(name) && !"forest".equals(name)
                && !"coastal".equals(name) && !"energy".equals(name)) {
            stopAllTimers();
        }
        currentScreenName = name;
        cards.show(root, name);
        BaseScreen screen = screens.get(name);
        if (screen != null) screen.onShow();
    }

    public GameSession getSession() {
        return session;
    }

    /**
     * Routes a world selection into the reusable instructions screen. No game
     * mission is created and no timer starts until Start Game is pressed.
     */
    public void startLevel(int levelNumber) {
        int n = Math.max(1, Math.min(LevelCatalog.COUNT, levelNumber));
        if (n > session.getUnlockedLevel()) {
            showScreen("world");
            return;
        }
        stopAllTimers();
        clearGameplayMission();
        pendingLevelNumber = n;
        lastLevelNumber = n;
        instructionScreen.showInstructions(LevelCatalog.instructions(n));
        showScreen("instructions");
    }

    /**
     * Starts the level that was waiting behind the instructions screen.
     */
    public void startPendingLevel() {
        if (pendingLevelNumber < 1) {
            showScreen("world");
            return;
        }
        int n = pendingLevelNumber;
        pendingLevelNumber = -1;
        if (n > session.getUnlockedLevel()) {
            showScreen("world");
            return;
        }

        stopAllTimers();
        lastLevelNumber = n;
        if (n == 2) {
            forestGuardianScreen.startCampaign();
            showScreen("forest");
            return;
        }
        if (n == 3) {
            coastalPlannerScreen.startGame();
            showScreen("coastal");
            return;
        }
        if (n == 4) {
            energyPlannerScreen.startGame();
            showScreen("energy");
            return;
        }

        EnvironmentLevel level = LevelCatalog.create(n);
        if (level == null) {
            showScreen("world");
            return;
        }
        gameplayScreen.startLevel(level);
        showScreen("game");
    }

    public void cancelInstructions() {
        pendingLevelNumber = -1;
        showScreen("world");
    }

    public void handleMissionEnd(EnvironmentLevel level, MissionResult result) {
        finishMission(level.getLevelNumber(), result);
    }

    public void handleForestMissionEnd(MissionResult result) {
        finishMission(2, result);
    }

    public void handleCoastalMissionEnd(MissionResult result) {
        finishMission(3, result);
    }

    public void handleEnergyMissionEnd(MissionResult result) {
        finishMission(4, result);
    }

    private void finishMission(int levelNumber, MissionResult result) {
        boolean wasComplete = session.isAllWorldsCompleted();
        stopAllTimers();
        lastLevelNumber = levelNumber;
        lastResult = result;
        lastUnlocked = new ArrayList<String>();
        for (Achievement a : session.applyMissionResult(levelNumber, result)) {
            lastUnlocked.add(a.getName());
        }
        session.save();

        // Celebrate whenever a player completes a full four-world journey.
        // Replaying an individual world keeps allWorldsCompleted=true, so
        // individual replays still show normal mission results without losing
        // the completion record.
        boolean journeyJustCompleted = result != null && result.isWon()
                && !wasComplete
                && session.isAllWorldsCompleted();
        if (journeyJustCompleted) {
            showScreen("congratulations");
            return;
        }
        resultsScreen.showResult(result, lastLevelNumber, lastUnlocked);
        showScreen("results");
    }

    /**
     * Results-screen retry and next-mission navigation both go back through the
     * instructions screen. Use {@link #restartGameplayDirect()} for the in-game
     * pause-menu restart, which intentionally skips instructions.
     */
    public void restartLevel() {
        startLevel(lastLevelNumber);
    }

    /**
     * Direct in-game restart used by paused gameplay. It never shows instructions.
     */
    public void restartGameplayDirect() {
        stopAllTimers();
        if (lastLevelNumber == 2) {
            forestGuardianScreen.startCampaign();
            showScreen("forest");
            return;
        }
        if (lastLevelNumber == 3) {
            coastalPlannerScreen.restartDirect();
            showScreen("coastal");
            return;
        }
        if (lastLevelNumber == 4) {
            energyPlannerScreen.restartDirect();
            showScreen("energy");
            return;
        }
        EnvironmentLevel level = LevelCatalog.create(lastLevelNumber);
        if (level == null) {
            showScreen("world");
            return;
        }
        gameplayScreen.startLevel(level);
        showScreen("game");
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
        stopAllTimers();
        session.save();
        showScreen("menu");
    }

    public void goToWorldMap() {
        stopAllTimers();
        session.save();
        worldSelectionScreen.onShow();
        showScreen("world");
    }

    /**
     * Called by the completion screen. The confirmation is required before a
     * fresh four-world journey is started.
     */
    public void confirmPlayAllWorldsAgain() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Start all four worlds again?\n\n"
                        + "This clears the current journey's unlocked worlds and mission scores. "
                        + "Your player name, completed-journey count and best journey score are kept.",
                "Play All Worlds Again",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;

        stopAllTimers();
        session.resetJourneyKeepPlayer();
        session.save();
        lastResult = null;
        lastUnlocked = Collections.emptyList();
        pendingLevelNumber = -1;
        lastLevelNumber = 1;
        worldSelectionScreen.onShow();
        showScreen("world");
    }

    /**
     * Saves and closes the application, including the window close button.
     */
    public void exitGame() {
        stopAllTimers();
        session.save();
        dispose();
        System.exit(0);
    }

    private void stopAllTimers() {
        gameplayScreen.stopLoop();
        energyPlannerScreen.stopTimer();
    }

    private void clearGameplayMission() {
        gameplayScreen.clearMission();
    }

    public void saveProgress() {
        session.save();
    }

    public boolean loadProgress() {
        boolean ok = session.load();
        if (ok) {
            lastLevelNumber = session.getCurrentWorld();
        }
        return ok;
    }

    public int getLastLevelNumber() {
        return lastLevelNumber;
    }

    public MissionResult getLastResult() {
        return lastResult;
    }

    public int getPendingLevelNumber() {
        return pendingLevelNumber;
    }

    public boolean isShowingInstructions() {
        return "instructions".equals(currentScreenName);
    }

    public String getCurrentScreenName() {
        return currentScreenName;
    }

    public void showWorldScreenForTest() {
        showScreen("world");
    }

    public void showCongratulationsForTest() {
        showScreen("congratulations");
    }

    public void showEnergyForTest() {
        showScreen("energy");
    }

    public CoastalPlannerScreen getCoastalPlannerScreen() {
        return coastalPlannerScreen;
    }

    public EnergyPlannerScreen getEnergyPlannerScreen() {
        return energyPlannerScreen;
    }

    public ForestGuardianScreen getForestGuardianScreen() {
        return forestGuardianScreen;
    }

    public InstructionScreen getInstructionScreen() {
        return instructionScreen;
    }

    public GameplayScreen getGameplayScreen() {
        return gameplayScreen;
    }

    public MissionResultsScreen getResultsScreen() {
        return resultsScreen;
    }

    /**
     * Test and diagnostics hook for the timer gating requirement.
     */
    public boolean isTimerRunningForLevel(int levelNumber) {
        if (levelNumber == 1) return gameplayScreen.isTimerRunning();
        if (levelNumber == 2) return forestGuardianScreen.isTimerRunning();
        if (levelNumber == 3) return false;
        if (levelNumber == 4) return energyPlannerScreen.isTimerRunning();
        return false;
    }

    public int getGameplayTimeRemainingSeconds() {
        return gameplayScreen.getTimeRemainingSeconds();
    }

    public int getEnergyTimeRemainingSeconds() {
        return energyPlannerScreen.getTimeRemainingSeconds();
    }

    public boolean hasGameplayMission() {
        return gameplayScreen.getMission() != null;
    }
}
