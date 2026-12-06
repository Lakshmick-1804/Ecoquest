package ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * TEMPORARY UI PREVIEW LAUNCHER.
 *
 * <p><strong>This is not the production {@code main} class.</strong> The final
 * application entry point belongs to the {@code main} package and is being
 * assembled by the team. This launcher exists only so the frontend can be
 * compiled and smoke-tested independently while the other modules are being
 * integrated.</p>
 *
 * <p>Run with:</p>
 *
 * <pre>
 * javac -d out $(find src -name "*.java")      # macOS / Linux
 * java -cp out ui.UiPreviewLauncher
 *
 * javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName   # PowerShell
 * java -cp out ui.UiPreviewLauncher
 * </pre>
 */
public final class UiPreviewLauncher {

    private UiPreviewLauncher() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // The custom components paint themselves, so the fallback LAF is fine.
        }

        SwingUtilities.invokeLater(() -> {
            UiTheme.applyGlobalDefaults();
            new EcoQuestFrame().setVisible(true);
        });
    }
}
