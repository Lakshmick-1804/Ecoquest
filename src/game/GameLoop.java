package game;

import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Swing Timer based game loop. Keeps updates/painting on the EDT and uses a
 * second timer for once-per-second mission countdowns.
 */
public class GameLoop {
    private final GamePanel panel;
    private final Timer frameTimer;
    private final Timer secondTimer;

    public GameLoop(GamePanel panel) {
        this.panel = panel;
        this.frameTimer = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                GameLoop.this.panel.tickFrame();
            }
        });
        this.secondTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                GameLoop.this.panel.tickSecond();
            }
        });
    }

    public void start() {
        frameTimer.start();
        secondTimer.start();
    }

    public void stop() {
        frameTimer.stop();
        secondTimer.stop();
    }

    public boolean isRunning() {
        return frameTimer.isRunning() && secondTimer.isRunning();
    }
}
