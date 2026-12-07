import ui.EcoQuestFrame;

import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Constructs every screen and paints it offscreen, then starts a mission once.
 */
public class UiSmokeTest {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                EcoQuestFrame frame = new EcoQuestFrame();
                frame.setSize(EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
                frame.doLayout();

                String[] screens = {"welcome", "register", "menu", "world", "achievements", "settings", "results"};
                for (int i = 0; i < screens.length; i++) {
                    frame.showScreen(screens[i]);
                    frame.validate();
                    paint(frame);
                }

                frame.startLevel(1);
                frame.validate();
                paint(frame);
                frame.quitToMenu();
                frame.dispose();

                System.out.println("UI SMOKE TEST PASSED: " + (screens.length + 1) + " screens rendered");
            }
        });
    }

    private static void paint(EcoQuestFrame frame) {
        BufferedImage image = new BufferedImage(EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            frame.paint(g);
        } finally {
            g.dispose();
        }
    }
}
