package ui;

import javax.swing.JFrame;

/**
 * Navigation contract implemented by {@link EcoQuestFrame}.
 *
 * <p>Screens never create or dispose windows themselves. They ask the host to
 * show another screen, which keeps navigation, the active mission guard and the
 * shared {@link GameSession} in one place.</p>
 */
public interface ScreenHost {

    /**
     * Shows the requested screen. If the player is not registered yet, screens
     * that need a profile are redirected to registration.
     *
     * @param screen destination screen
     */
    void showScreen(ScreenId screen);

    /**
     * Returns the shared session. Screens must use this object instead of
     * creating their own {@code MissionManager} or {@code Player}.
     *
     * @return the application session
     */
    GameSession getSession();

    /**
     * Returns the application window, used as the parent for dialogs.
     *
     * @return the main frame
     */
    JFrame getWindow();

    /**
     * Rebuilds the currently visible screen so it can reflect new state.
     */
    void refreshCurrentScreen();
}
