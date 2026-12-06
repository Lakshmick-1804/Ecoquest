package ui;

/**
 * Stable identifiers for every screen in the frontend.
 *
 * <p>{@link EcoQuestFrame} maps each value to one {@link BaseScreen} inside a
 * {@link java.awt.CardLayout}. Keeping the identifiers in an enum avoids
 * stringly-typed navigation and makes every route visible in one place.</p>
 */
public enum ScreenId {

    WELCOME("welcome"),
    MAIN_MENU("main-menu"),
    REGISTRATION("registration"),
    DASHBOARD("dashboard"),
    LEVEL_SELECT("level-select"),
    MISSION("mission"),
    RESULTS("results"),
    ACHIEVEMENTS("achievements"),
    INSTRUCTIONS("instructions");

    private final String cardName;

    ScreenId(String cardName) {
        this.cardName = cardName;
    }

    public String getCardName() {
        return cardName;
    }
}
