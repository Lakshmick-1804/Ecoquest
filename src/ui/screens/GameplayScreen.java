package ui.screens;

import game.GamePanel;
import levels.EnvironmentLevel;
import missions.MissionResult;
import ui.EcoQuestFrame;

import java.awt.Graphics;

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
    protected void paintComponent(Graphics g) {
        // GamePanel paints the full viewport.
    }

    public void startLevel(EnvironmentLevel level) {
        gamePanel.start(level);
    }

    public void stopLoop() {
        gamePanel.stopLoop();
    }

    @Override
    public void onMissionEnded(EnvironmentLevel level, MissionResult result) {
        frame.handleMissionEnd(level, result);
    }

    @Override
    public void onRestart() {
        frame.restartLevel();
    }

    @Override
    public void onQuitToMenu() {
        frame.quitToMenu();
    }
}
