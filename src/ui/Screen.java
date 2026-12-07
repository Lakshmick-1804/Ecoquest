package ui;

/**
 * Common contract for all top-level screens shown inside {@link EcoQuestAppFrame}.
 *
 * <p>The frame uses a {@code CardLayout}; screens implement this interface so the
 * frame can refresh their data when they become visible.</p>
 */
public interface Screen {

    /** @return the unique CardLayout name for this screen. */
    String getScreenName();

    /**
     * Called by the frame whenever this screen is shown. Implementations should
     * reload any data from the shared {@link GameSession}.
     */
    void onShow();
}
