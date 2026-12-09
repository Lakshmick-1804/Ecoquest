package ui.screens;

import game.GamePanel;
import levels.EnvironmentLevel;
import missions.MissionResult;
import missions.MissionState;
import ui.EcoQuestFrame;

/**
 * Hosts the live game panel inside the screen stack.
 */
public class GameplayScreen extends BaseScreen implements GamePanel.Listener {
    private final GamePanel gamePanel;

    public GameplayScreen(EcoQuestFrame frame) {
        super(frame);
        gamePanel = new GamePanel(frame.getSession(), this);
        gamePanel.setBounds(0, 0, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        add(gamePanel);
    }

    @Override
    protected void paintDesign(java.awt.Graphics2D g) {
        // GamePanel paints the full viewport.
    }

    public void startLevel(EnvironmentLevel level) {
        gamePanel.start(level);
    }

    public void stopLoop() {
        gamePanel.stopLoop();
    }

    public void clearMission() {
        gamePanel.clearMission();
    }

    public boolean isTimerRunning() {
        return gamePanel.isTimerRunning();
    }

    public int getTimeRemainingSeconds() {
        return gamePanel.getTimeRemainingSeconds();
    }

    public MissionState getMission() {
        return gamePanel.getMission();
    }

    @Override
    public void onMissionEnded(EnvironmentLevel level, MissionResult result) {
        frame.handleMissionEnd(level, result);
    }

    @Override
    public void onRestart() {
        frame.restartGameplayDirect();
    }

    @Override
    public void onQuitToMenu() {
        frame.quitToMenu();
    }
}
