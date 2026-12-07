package main;

import ui.EcoQuestAppFrame;

/**
 * TEMPORARY UI TEST LAUNCHER (frontend-only).
 *
 * <p>This class exists only to run and manually test the Swing screens during
 * frontend development. It is not the final application entry point and can be
 * removed or replaced when the team adds the real integrated main class.</p>
 *
 * <p>It does not create teammate-owned classes (Player, ProgressManager, etc.).
 * The UI creates a {@code MissionManager} session after player registration.</p>
 */
public final class UiTestLauncher {

    private UiTestLauncher() {
    }

    public static void main(String[] args) {
        EcoQuestAppFrame.launch();
    }
}
