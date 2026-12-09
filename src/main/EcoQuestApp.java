package main;

import ui.EcoQuestFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * EcoQuest entry point.
 *
 * Run from the project root:
 *   javac -d build src/**&#47;*.java   (or compile the listed package folders)
 *   java -cp build main.EcoQuestApp
 */
public final class EcoQuestApp {

    private EcoQuestApp() { }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to the default Swing look and feel.
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                EcoQuestFrame frame = new EcoQuestFrame();
                frame.setVisible(true);
            }
        });
    }
}
