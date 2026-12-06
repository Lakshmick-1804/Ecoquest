package ui;

import actions.ActionOutcome;
import exceptions.EcoQuestException;
import exceptions.LevelNotFoundException;
import exceptions.MissionNotFoundException;
import levels.EnvironmentLevel;
import missions.Mission;
import missions.MissionManager;
import missions.MissionResult;
import missions.MissionStatus;
import player.Achievement;
import player.Player;
import player.ProgressManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The single integration adapter between the Swing frontend and the two
 * teammate-owned backend modules.
 *
 * <p>The session owns one {@link Player} and one {@link MissionManager}. All
 * screens share it through {@link ScreenHost#getSession()}. It never invents
 * game rules; it only forwards calls and copies results into the player profile
 * using the public APIs of both modules.</p>
 */
public final class GameSession {

    private static final String[] RIVER_MISSIONS = {"RIVER-1", "RIVER-2", "RIVER-3"};
    private static final String[] FOREST_MISSIONS = {"FOREST-1", "FOREST-2", "FOREST-3"};
    private static final String[] BEACH_MISSIONS = {"BEACH-1", "BEACH-2", "BEACH-3"};

    private Player player;
    private MissionManager missionManager;
    private ProgressManager progressManager;
    private EnvironmentLevel selectedLevel;
    private Mission selectedMission;
    private MissionResult lastResult;
    private List<Achievement> newlyUnlocked = Collections.emptyList();
    private boolean lastSaveSucceeded = true;

    public boolean hasPlayer() {
        return player != null && missionManager != null;
    }

    /**
     * Creates a fresh profile and a fresh game engine session.
     *
     * @param playerName the name entered on the registration screen
     */
    public void startNewGame(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be blank.");
        }

        Player newPlayer = new Player(playerName.trim());
        MissionManager newManager = new MissionManager(
                newPlayer.getName(), newPlayer.getEcoPoints());

        this.player = newPlayer;
        this.missionManager = newManager;
        this.progressManager = new ProgressManager();
        this.selectedMission = null;
        this.lastResult = null;
        this.newlyUnlocked = Collections.emptyList();
        try {
            this.selectedLevel = newManager.getLevel(1);
        } catch (LevelNotFoundException ex) {
            this.selectedLevel = newManager.getLevels().isEmpty()
                    ? null : newManager.getLevels().get(0);
        }
        saveProfile();
    }

    public Player getPlayer() {
        return player;
    }

    public MissionManager getMissionManager() {
        return missionManager;
    }

    public ProgressManager getProgressManager() {
        return progressManager;
    }

    public String getPlayerName() {
        return player == null ? "Guest explorer" : player.getName();
    }

    public int getEcoPoints() {
        return player == null ? 0 : player.getEcoPoints();
    }

    public int getCompletedMissionCount() {
        return missionManager == null ? 0 : missionManager.getCompletedMissionCount();
    }

    public int getTotalMissionCount() {
        return missionManager == null ? 12 : missionManager.getTotalMissionCount();
    }

    public int getCompletionPercentage() {
        return missionManager == null ? 0 : missionManager.getCompletionPercentage();
    }

    public int getOverallHealth() {
        return missionManager == null ? 0 : missionManager.getOverallHealth();
    }

    public String getOverallHealthStatus() {
        return missionManager == null ? "Critical" : missionManager.getOverallHealthStatus();
    }

    public List<EnvironmentLevel> getLevels() {
        return missionManager == null
                ? Collections.<EnvironmentLevel>emptyList()
                : missionManager.getLevels();
    }

    public EnvironmentLevel getSelectedLevel() {
        return selectedLevel;
    }

    public void setSelectedLevel(EnvironmentLevel selectedLevel) {
        this.selectedLevel = selectedLevel;
    }

    public Mission getSelectedMission() {
        return selectedMission;
    }

    public Mission getActiveMission() {
        return missionManager == null ? null : missionManager.getCurrentMission();
    }

    /**
     * Returns the live progress of the active attempt, or {@code null} when no
     * mission is running. The mission screen uses this for score, energy,
     * combo, used actions and the objective check.
     */
    public missions.MissionProgress getActiveProgress() {
        return missionManager == null ? null : missionManager.getCurrentMissionProgress();
    }

    /**
     * Returns the level of the active mission, or {@code null} when idle.
     */
    public EnvironmentLevel getActiveLevel() {
        return missionManager == null ? null : missionManager.getCurrentLevel();
    }

    public boolean hasActiveMission() {
        return missionManager != null && missionManager.hasActiveMission();
    }

    public boolean isActiveMissionFailed() {
        return missionManager != null && missionManager.isMissionFailed();
    }

    public boolean isActiveMissionComplete() {
        return missionManager != null && missionManager.isMissionComplete();
    }

    public boolean isLevelUnlocked(EnvironmentLevel level) {
        return level != null && missionManager != null
                && missionManager.isLevelUnlocked(level.getLevelNumber());
    }

    public int getLevelCompletionPercentage(EnvironmentLevel level) {
        if (level == null || missionManager == null) {
            return 0;
        }
        try {
            return missionManager.getLevelCompletionPercentage(level.getLevelNumber());
        } catch (LevelNotFoundException ex) {
            return 0;
        }
    }

    public int getCompletedMissions(EnvironmentLevel level) {
        if (level == null) {
            return 0;
        }
        int completed = 0;
        for (Mission mission : level.getMissions()) {
            if (isMissionCompleted(mission)) {
                completed++;
            }
        }
        return completed;
    }

    public boolean isMissionCompleted(Mission mission) {
        if (mission == null) {
            return false;
        }
        if (player != null && player.isMissionCompleted(mission.getMissionId())) {
            return true;
        }
        return missionManager != null
                && missionManager.getProgress() != null
                && missionManager.getProgress().isMissionCompleted(mission.getMissionId());
    }

    public MissionStatus getMissionStatus(Mission mission) {
        if (mission == null) {
            return MissionStatus.LOCKED;
        }
        if (isMissionCompleted(mission)) {
            return MissionStatus.COMPLETED;
        }
        if (missionManager == null) {
            return MissionStatus.LOCKED;
        }
        try {
            return missionManager.getMissionStatus(mission.getMissionId());
        } catch (MissionNotFoundException ex) {
            return MissionStatus.LOCKED;
        }
    }

    /**
     * Starts or resumes a mission. If another mission is active, the caller is
     * expected to confirm abandonment first; this adapter performs the
     * rollback through {@code MissionManager} so no rewards are farmed.
     */
    public Mission startMission(Mission mission) throws EcoQuestException {
        requireSession();
        if (mission == null) {
            throw new IllegalArgumentException("Mission cannot be null.");
        }

        if (missionManager.hasActiveMission()) {
            Mission active = missionManager.getCurrentMission();
            if (active != null && active.getMissionId().equals(mission.getMissionId())) {
                selectedMission = active;
                selectedLevel = missionManager.getCurrentLevel();
                return active;
            }
            missionManager.abandonMission();
        }

        Mission started = missionManager.startMission(mission.getMissionId());
        selectedMission = started;
        selectedLevel = missionManager.getCurrentLevel();
        lastResult = null;
        return started;
    }

    public ActionOutcome performAction(String actionId) throws EcoQuestException {
        requireSession();
        ActionOutcome outcome = missionManager.performAction(actionId);
        snapshotLevelHealth();
        return outcome;
    }

    public MissionResult completeMission() throws EcoQuestException {
        requireSession();
        MissionResult result = missionManager.completeMission();

        player.markMissionCompleted(result.getMissionId());
        player.synchronizeEcoPoints(result.getTotalEcoPoints());
        player.setLevelEnvironmentalHealth(result.getLevelNumber(), result.getLevelHealth());

        for (EnvironmentLevel level : missionManager.getLevels()) {
            if (missionManager.isLevelUnlocked(level.getLevelNumber())) {
                player.unlockLevel(level.getLevelNumber());
            }
            player.setLevelEnvironmentalHealth(level.getLevelNumber(),
                    level.getEnvironmentalHealth());
        }
        player.setGameCompleted(missionManager.isGameCompleted());

        newlyUnlocked = Collections.unmodifiableList(
                new ArrayList<>(player.evaluateAchievements()));
        lastResult = result;
        selectedMission = null;
        saveProfile();
        return result;
    }

    public void abandonMission() throws EcoQuestException {
        requireSession();
        missionManager.abandonMission();
        snapshotLevelHealth();
        selectedMission = null;
        saveProfile();
    }

    public Mission restartMission() throws EcoQuestException {
        requireSession();
        Mission restarted = missionManager.restartMission();
        selectedMission = restarted;
        lastResult = null;
        snapshotLevelHealth();
        return restarted;
    }

    public MissionResult getLastResult() {
        return lastResult;
    }

    public List<Achievement> getNewlyUnlocked() {
        return newlyUnlocked;
    }

    public int getAchievementProgress(Achievement achievement) {
        if (achievement == null || player == null) {
            return 0;
        }
        switch (achievement) {
            case FIRST_MISSION_COMPLETED:
                return isMissionCompleted("RIVER-1") || player.getCompletedMissionCount() > 0
                        ? 1 : 0;
            case RIVER_PROTECTOR:
                return countCompleted(RIVER_MISSIONS);
            case FOREST_GUARDIAN:
                return countCompleted(FOREST_MISSIONS);
            case PLASTIC_FREE_CHAMPION:
                return countCompleted(BEACH_MISSIONS);
            case ECO_HERO:
                return player.isGameCompleted() ? 1 : 0;
            default:
                return 0;
        }
    }

    public int getAchievementTotal(Achievement achievement) {
        if (achievement == Achievement.RIVER_PROTECTOR
                || achievement == Achievement.FOREST_GUARDIAN
                || achievement == Achievement.PLASTIC_FREE_CHAMPION) {
            return 3;
        }
        return 1;
    }

    public int getUnlockedAchievementCount() {
        return player == null ? 0 : player.getUnlockedAchievements().size();
    }

    /**
     * Returns the next mission the player can reasonably open, or the active
     * mission when one exists.
     */
    public Mission getNextMission() {
        if (missionManager == null) {
            return null;
        }
        if (missionManager.hasActiveMission()) {
            return missionManager.getCurrentMission();
        }
        for (EnvironmentLevel level : missionManager.getLevels()) {
            if (!missionManager.isLevelUnlocked(level.getLevelNumber())) {
                continue;
            }
            for (Mission mission : level.getMissions()) {
                if (isMissionCompleted(mission)) {
                    continue;
                }
                MissionStatus status = getMissionStatus(mission);
                if (status == MissionStatus.AVAILABLE || status == MissionStatus.ACTIVE
                        || status == MissionStatus.FAILED) {
                    return mission;
                }
            }
        }
        return null;
    }

    public EnvironmentLevel getLevelForMission(Mission mission) {
        if (mission == null || missionManager == null) {
            return null;
        }
        try {
            return missionManager.getMissionLevel(mission.getMissionId());
        } catch (MissionNotFoundException ex) {
            return null;
        }
    }

    public boolean saveProfile() {
        if (player == null || progressManager == null) {
            lastSaveSucceeded = false;
            return false;
        }
        lastSaveSucceeded = progressManager.save(player);
        return lastSaveSucceeded;
    }

    public boolean wasLastSaveSuccessful() {
        return lastSaveSucceeded;
    }

    public String getSavePath() {
        if (progressManager == null) {
            return ProgressManager.DEFAULT_SAVE_FILE;
        }
        return progressManager.getSaveFile().toString();
    }

    private int countCompleted(String... missionIds) {
        if (player == null) {
            return 0;
        }
        Set<String> completed = new LinkedHashSet<>(player.getCompletedMissionIds());
        int count = 0;
        for (String missionId : missionIds) {
            if (completed.contains(missionId)) {
                count++;
            }
        }
        return count;
    }

    private boolean isMissionCompleted(String missionId) {
        if (missionId == null) {
            return false;
        }
        if (player != null && player.isMissionCompleted(missionId)) {
            return true;
        }
        return missionManager != null
                && missionManager.getProgress() != null
                && missionManager.getProgress().isMissionCompleted(missionId);
    }

    private void snapshotLevelHealth() {
        if (player == null || missionManager == null) {
            return;
        }
        EnvironmentLevel current = missionManager.getCurrentLevel();
        if (current != null) {
            player.setLevelEnvironmentalHealth(current.getLevelNumber(),
                    current.getEnvironmentalHealth());
        }
    }

    private void requireSession() {
        if (!hasPlayer()) {
            throw new IllegalStateException("No player session has been started.");
        }
    }
}
