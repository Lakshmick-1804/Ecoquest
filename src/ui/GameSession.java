package ui;

import missions.GameProgress;
import missions.MissionManager;
import missions.MissionResult;

/**
 * UI-side session state used by all screens.
 *
 * <p>This class is the frontend integration point. It holds the current player's
 * display name and the {@link MissionManager} created for that player. It does
 * <strong>not</strong> create or own the teammate's {@code player.Player} class;
 * when the player module is integrated, the UI can pass the selected player's name
 * and starting points into {@link #startNewSession(String, int)} and can copy
 * results back from {@link MissionResult} / {@link GameProgress}.</p>
 */
public class GameSession {

    private String playerName;
    private MissionManager missionManager;
    private MissionResult lastResult;

    public GameSession() {
        this.playerName = "";
        this.missionManager = null;
        this.lastResult = null;
    }

    /**
     * Starts a new game-logic session for a player.
     *
     * @param name          player display name
     * @param startingPoints existing eco-points from the player module (0 for new players)
     */
    public void startNewSession(String name, int startingPoints) {
        String safeName = name == null ? "" : name.trim();
        if (safeName.isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be empty.");
        }
        this.playerName = safeName;
        this.missionManager = new MissionManager(safeName, Math.max(0, startingPoints));
        this.lastResult = null;
    }

    public boolean hasActiveSession() {
        return missionManager != null;
    }

    public String getPlayerName() {
        return playerName;
    }

    public MissionManager getMissionManager() {
        return missionManager;
    }

    /**
     * Convenience getter used by dashboard/achievements screens.
     */
    public GameProgress getProgress() {
        return missionManager == null ? null : missionManager.getProgress();
    }

    public MissionResult getLastResult() {
        return lastResult;
    }

    public void setLastResult(MissionResult lastResult) {
        this.lastResult = lastResult;
    }

    public void clearLastResult() {
        this.lastResult = null;
    }

    /**
     * Resets the current session reference (used by "Change player" / logout).
     * This does not touch teammate-owned player persistence.
     */
    public void clearSession() {
        playerName = "";
        missionManager = null;
        lastResult = null;
    }
}
