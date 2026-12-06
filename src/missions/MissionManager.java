package missions;

import actions.ActionContext;
import actions.ActionOutcome;
import actions.EcoAction;
import exceptions.ActionException;
import exceptions.ActionNotApplicableException;
import exceptions.InsufficientEnergyException;
import exceptions.InvalidActionException;
import exceptions.InvalidGameStateException;
import exceptions.LevelLockedException;
import exceptions.LevelNotFoundException;
import exceptions.MissionAlreadyCompletedException;
import exceptions.MissionNotActiveException;
import exceptions.MissionNotCompleteException;
import exceptions.MissionNotFoundException;
import levels.BeachLevel;
import levels.EnvironmentLevel;
import levels.ForestLevel;
import levels.RiverLevel;
import levels.WaterLevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Central game-logic controller for EcoQuest.
 *
 * <p>The Swing UI only needs this class. It can:</p>
 * <ul>
 *   <li>list levels and missions,</li>
 *   <li>start a mission,</li>
 *   <li>perform actions,</li>
 *   <li>read the live mission score, energy, combo, and health,</li>
 *   <li>complete a mission and receive a {@link MissionResult},</li>
 *   <li>observe changes through {@link GameListener}.</li>
 * </ul>
 *
 * <p>The manager deliberately does not import the teammate-owned
 * {@code player.Player} class. It keeps its own {@link GameProgress} for the
 * session, and the UI can copy the totals into Player/ProgressManager when an
 * event arrives. This keeps the two modules independently compilable.</p>
 */
public class MissionManager {

    private final List<EnvironmentLevel> levels;
    private final Map<Integer, EnvironmentLevel> levelsByNumber;
    private final Map<String, Mission> missionsById;
    private final Map<String, EnvironmentLevel> missionLevels;
    private final Map<String, EcoAction> actionCatalog;
    private final GameProgress progress;
    private final List<GameListener> listeners;

    private EnvironmentLevel currentLevel;
    private Mission currentMission;
    private MissionProgress currentMissionProgress;

    public MissionManager() {
        this("EcoQuest Player", 0);
    }

    public MissionManager(String playerId) {
        this(playerId, 0);
    }

    /**
     * @param playerId          the player's name or id from the player module
     * @param startingEcoPoints eco-points the player already owns, if any
     */
    public MissionManager(String playerId, int startingEcoPoints) {
        this.levels = new ArrayList<>();
        this.levelsByNumber = new LinkedHashMap<>();
        this.missionsById = new LinkedHashMap<>();
        this.missionLevels = new LinkedHashMap<>();
        this.actionCatalog = new LinkedHashMap<>();
        this.listeners = new CopyOnWriteArrayList<>();
        this.progress = new GameProgress(playerId, startingEcoPoints);

        registerLevel(new RiverLevel());
        registerLevel(new ForestLevel());
        registerLevel(new BeachLevel());
        registerLevel(new WaterLevel());

        this.levels.sort(new Comparator<EnvironmentLevel>() {
            @Override
            public int compare(EnvironmentLevel first, EnvironmentLevel second) {
                return Integer.compare(first.getLevelNumber(), second.getLevelNumber());
            }
        });

        if (levels.isEmpty()) {
            throw new IllegalStateException("EcoQuest must have at least one level.");
        }

        this.currentLevel = levels.get(0);
        progress.unlockLevel(currentLevel.getLevelNumber());
    }

    private void registerLevel(EnvironmentLevel level) {
        if (level == null) {
            throw new IllegalArgumentException("Level cannot be null.");
        }
        if (levelsByNumber.containsKey(level.getLevelNumber())) {
            throw new IllegalStateException("Duplicate level number: " + level.getLevelNumber());
        }

        levels.add(level);
        levelsByNumber.put(level.getLevelNumber(), level);

        for (EcoAction action : level.getAvailableActions()) {
            if (!actionCatalog.containsKey(action.getActionId())) {
                actionCatalog.put(action.getActionId(), action);
            }
        }

        for (Mission mission : level.getMissions()) {
            if (missionsById.containsKey(mission.getMissionId())) {
                throw new IllegalStateException("Duplicate mission id: " + mission.getMissionId());
            }
            missionsById.put(mission.getMissionId(), mission);
            missionLevels.put(mission.getMissionId(), level);
        }
    }

    // ------------------------------------------------------------------
    // Level and mission lookup
    // ------------------------------------------------------------------

    public List<EnvironmentLevel> getLevels() {
        return Collections.unmodifiableList(levels);
    }

    public EnvironmentLevel getLevel(int levelNumber) throws LevelNotFoundException {
        EnvironmentLevel level = levelsByNumber.get(levelNumber);
        if (level == null) {
            throw new LevelNotFoundException(levelNumber);
        }
        return level;
    }

    public Mission getMission(String missionId) throws MissionNotFoundException {
        Mission mission = missionsById.get(missionId);
        if (mission == null) {
            throw new MissionNotFoundException(missionId);
        }
        return mission;
    }

    public EnvironmentLevel getMissionLevel(String missionId) throws MissionNotFoundException {
        EnvironmentLevel level = missionLevels.get(missionId);
        if (level == null) {
            throw new MissionNotFoundException(missionId);
        }
        return level;
    }

    public List<EcoAction> getActionCatalog() {
        return Collections.unmodifiableList(new ArrayList<>(actionCatalog.values()));
    }

    public EcoAction findAction(String actionId) {
        return actionCatalog.get(actionId);
    }

    public MissionStatus getMissionStatus(String missionId) throws MissionNotFoundException {
        getMission(missionId); // validates existence

        if (progress.isMissionCompleted(missionId)) {
            return MissionStatus.COMPLETED;
        }
        if (currentMission != null && currentMission.getMissionId().equals(missionId)) {
            return currentMissionProgress.getStatus();
        }

        EnvironmentLevel level = missionLevels.get(missionId);
        if (!progress.isLevelUnlocked(level.getLevelNumber())) {
            return MissionStatus.LOCKED;
        }
        return MissionStatus.AVAILABLE;
    }

    public List<Mission> getMissionsForLevel(int levelNumber) throws LevelNotFoundException {
        return getLevel(levelNumber).getMissions();
    }

    /**
     * Returns the missions in a level that are not completed yet.
     */
    public List<Mission> getAvailableMissions(int levelNumber)
            throws LevelNotFoundException, LevelLockedException {
        EnvironmentLevel level = getLevel(levelNumber);
        if (!progress.isLevelUnlocked(level.getLevelNumber())) {
            throw new LevelLockedException(level.getLevelNumber(), level.getLevelName(),
                    level.getRequiredPointsToUnlock(), progress.getTotalEcoPoints());
        }

        List<Mission> available = new ArrayList<>();
        for (Mission mission : level.getMissions()) {
            if (!progress.isMissionCompleted(mission.getMissionId())) {
                available.add(mission);
            }
        }
        return Collections.unmodifiableList(available);
    }

    // ------------------------------------------------------------------
    // Level unlocking and progression
    // ------------------------------------------------------------------

    public boolean isLevelUnlocked(int levelNumber) {
        return progress.isLevelUnlocked(levelNumber);
    }

    public List<EnvironmentLevel> getUnlockedLevels() {
        List<EnvironmentLevel> unlocked = new ArrayList<>();
        for (EnvironmentLevel level : levels) {
            if (progress.isLevelUnlocked(level.getLevelNumber())) {
                unlocked.add(level);
            }
        }
        return Collections.unmodifiableList(unlocked);
    }

    public EnvironmentLevel getNextLockedLevel() {
        for (EnvironmentLevel level : levels) {
            if (!progress.isLevelUnlocked(level.getLevelNumber())) {
                return level;
            }
        }
        return null;
    }

    public boolean isLevelComplete(int levelNumber) throws LevelNotFoundException {
        return isLevelComplete(getLevel(levelNumber));
    }

    private boolean isLevelComplete(EnvironmentLevel level) {
        for (Mission mission : level.getMissions()) {
            if (!progress.isMissionCompleted(mission.getMissionId())) {
                return false;
            }
        }
        return true;
    }

    public int getLevelCompletionPercentage(int levelNumber) throws LevelNotFoundException {
        EnvironmentLevel level = getLevel(levelNumber);
        int total = level.getMissionCount();
        if (total == 0) {
            return 100;
        }
        int completed = 0;
        for (Mission mission : level.getMissions()) {
            if (progress.isMissionCompleted(mission.getMissionId())) {
                completed++;
            }
        }
        return (completed * 100) / total;
    }

    /**
     * Re-checks every level gate. A level opens when the previous level is
     * complete and the player has enough total eco-points.
     *
     * @return levels that were unlocked by this call
     */
    private List<EnvironmentLevel> updateLevelUnlocks() {
        List<EnvironmentLevel> newlyUnlocked = new ArrayList<>();
        boolean changed = true;

        while (changed) {
            changed = false;
            for (int i = 0; i < levels.size() - 1; i++) {
                EnvironmentLevel previous = levels.get(i);
                EnvironmentLevel next = levels.get(i + 1);

                if (progress.isLevelUnlocked(next.getLevelNumber())) {
                    continue;
                }
                if (isLevelComplete(previous)
                        && progress.getTotalEcoPoints() >= next.getRequiredPointsToUnlock()) {
                    progress.unlockLevel(next.getLevelNumber());
                    newlyUnlocked.add(next);
                    changed = true;
                }
            }
        }
        return newlyUnlocked;
    }

    public boolean isGameCompleted() {
        if (levels.isEmpty()) {
            return false;
        }
        for (EnvironmentLevel level : levels) {
            for (Mission mission : level.getMissions()) {
                if (!progress.isMissionCompleted(mission.getMissionId())) {
                    return false;
                }
            }
        }
        return true;
    }

    public int getCompletedMissionCount() {
        return progress.getMissionsCompleted();
    }

    public int getTotalMissionCount() {
        int total = 0;
        for (EnvironmentLevel level : levels) {
            total += level.getMissionCount();
        }
        return total;
    }

    public int getCompletionPercentage() {
        int total = getTotalMissionCount();
        if (total == 0) {
            return 100;
        }
        return (getCompletedMissionCount() * 100) / total;
    }

    public int getTotalEcoPoints() {
        return progress.getTotalEcoPoints();
    }

    public int getOverallHealth() {
        if (levels.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (EnvironmentLevel level : levels) {
            total += level.getEnvironmentalHealth();
        }
        return (int) Math.round((double) total / levels.size());
    }

    public String getOverallHealthStatus() {
        int health = getOverallHealth();
        if (health >= 90) {
            return "Thriving";
        }
        if (health >= 75) {
            return "Healthy";
        }
        if (health >= 60) {
            return "Recovering";
        }
        if (health >= 40) {
            return "Fragile";
        }
        return "Critical";
    }

    public String getWorldHealthBar() {
        int health = getOverallHealth();
        int filled = (int) Math.round(health / 5.0);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < 20; i++) {
            bar.append(i < filled ? '#' : '.');
        }
        bar.append("] ").append(health).append('%');
        return bar.toString();
    }

    public GameProgress getProgress() {
        return progress;
    }

    public String getPlayerId() {
        return progress.getPlayerId();
    }

    // ------------------------------------------------------------------
    // Mission lifecycle
    // ------------------------------------------------------------------

    public Mission startMission(String missionId)
            throws MissionNotFoundException, LevelLockedException,
            MissionAlreadyCompletedException, InvalidGameStateException {
        Mission mission = getMission(missionId);
        EnvironmentLevel level = missionLevels.get(missionId);

        if (!progress.isLevelUnlocked(level.getLevelNumber())) {
            throw new LevelLockedException(level.getLevelNumber(), level.getLevelName(),
                    level.getRequiredPointsToUnlock(), progress.getTotalEcoPoints());
        }
        if (progress.isMissionCompleted(missionId)) {
            throw new MissionAlreadyCompletedException(missionId, mission.getTitle());
        }
        if (currentMission != null) {
            if (currentMission.getMissionId().equals(missionId)) {
                throw new InvalidGameStateException(
                        "This mission is already active. Use restartMission() to start over.");
            }
            throw new InvalidGameStateException(
                    "Finish or abandon the active mission before starting another one.");
        }

        currentLevel = level;
        currentMission = mission;
        currentMissionProgress = new MissionProgress(mission, level.getEnvironmentalHealth());

        fireOnMissionStarted(level, mission);
        fireOnProgressChanged();
        return mission;
    }

    /**
     * Performs one action in the active mission.
     *
     * <p>The returned outcome contains the final score and the actual health
     * change after clamping. Mission score is not added to the player's total
     * until the mission is completed, so abandoning a mission cannot be used
     * to farm points.</p>
     */
    public ActionOutcome performAction(String actionId)
            throws MissionNotActiveException, ActionException, InvalidGameStateException {
        requireActiveMission();

        // Keep local references because a listener is allowed to end the
        // mission from inside an event callback.
        Mission activeMission = currentMission;
        EnvironmentLevel activeLevel = currentLevel;
        MissionProgress activeProgress = currentMissionProgress;

        if (activeProgress.getStatus() == MissionStatus.FAILED) {
            throw new InvalidGameStateException(
                    "The mission has failed. Restart or abandon it before taking another action.");
        }
        if (activeProgress.getStatus() == MissionStatus.COMPLETED) {
            throw new InvalidGameStateException(
                    "The mission is already complete. Claim the reward first.");
        }

        EcoAction action = activeMission.findAction(actionId);
        if (action == null) {
            throw new InvalidActionException(actionId, activeMission.getMissionId());
        }
        if (!action.isApplicableTo(activeLevel)) {
            throw new ActionNotApplicableException(action.getActionId(), action.getName(),
                    activeLevel.getLevelName());
        }
        if (activeProgress.getEnergyRemaining() < action.getEnergyCost()) {
            throw new InsufficientEnergyException(action.getName(), action.getEnergyCost(),
                    activeProgress.getEnergyRemaining());
        }

        ActionContext context = new ActionContext(
                activeLevel,
                activeMission.getMissionId(),
                activeMission.getTargetScore(),
                activeProgress.getScore(),
                activeMission.getDifficulty().getMultiplier(),
                activeLevel.getScoringMultiplier(action),
                activeProgress.getActionUseCount(action.getActionId()),
                activeProgress.getComboStreak(),
                activeProgress.getPreviousActionId(),
                activeMission.isPreferredAction(action.getActionId()));

        ActionOutcome outcome = action.execute(context);

        int actualHealthImpact = activeLevel.applyHealthImpact(outcome.getHealthImpact());
        if (actualHealthImpact != outcome.getHealthImpact()) {
            outcome = outcome.withHealthImpact(actualHealthImpact);
        }

        activeProgress.recordAction(outcome, actualHealthImpact);
        progress.recordAction();

        fireOnActionPerformed(activeLevel, activeMission, outcome, activeProgress);
        if (activeProgress.getStatus() == MissionStatus.FAILED) {
            fireOnMissionFailed(activeLevel, activeMission, activeProgress);
        }
        fireOnProgressChanged();

        return outcome;
    }

    /**
     * Claims the reward for the active mission. The objective must already be
     * met (score target and all required actions).
     */
    public MissionResult completeMission()
            throws MissionNotActiveException, MissionNotCompleteException {
        requireActiveMission();

        if (!currentMissionProgress.isObjectiveMet()) {
            throw new MissionNotCompleteException(
                    currentMission.getMissionId(),
                    currentMissionProgress.getScore(),
                    currentMission.getTargetScore(),
                    currentMissionProgress.getMissingRequiredActions());
        }

        int completionHealth = currentLevel.applyHealthImpact(5);
        currentMissionProgress.addBonusHealth(completionHealth);

        int score = currentMissionProgress.getScore();
        int completionReward = Math.max(0,
                currentLevel.calculateMissionReward(currentMission, currentMissionProgress));
        int totalAwarded = score + completionReward;

        progress.addEcoPoints(totalAwarded);
        progress.recordMissionCompletion(currentMission.getMissionId(), score);
        currentMissionProgress.markCompleted();

        List<EnvironmentLevel> newlyUnlocked = updateLevelUnlocks();

        Mission completedMission = currentMission;
        EnvironmentLevel completedLevel = currentLevel;
        MissionProgress completedProgress = currentMissionProgress;

        MissionResult result = new MissionResult(
                completedMission,
                completedLevel,
                score,
                completionReward,
                progress.getTotalEcoPoints(),
                completedProgress.getEnergyRemaining(),
                completedProgress.getHealthGained(),
                completedLevel.getEnvironmentalHealth(),
                PerformanceGrade.forScore(score, completedMission.getTargetScore()),
                levelNames(newlyUnlocked),
                buildCompletionMessage(completedMission, score, completionReward, newlyUnlocked));

        // Clear the active mission before notifying listeners so a listener can
        // immediately start the next mission without hitting an invalid state.
        currentMission = null;
        currentMissionProgress = null;

        fireOnMissionCompleted(completedLevel, result);
        for (EnvironmentLevel unlocked : newlyUnlocked) {
            fireOnLevelUnlocked(unlocked);
        }
        fireOnProgressChanged();

        if (isGameCompleted()) {
            fireOnGameCompleted();
        }
        return result;
    }

    /**
     * Gives up the active mission. Mission score is discarded and level health
     * changes made during the attempt are rolled back.
     */
    public void abandonMission() throws MissionNotActiveException {
        requireActiveMission();

        Mission abandonedMission = currentMission;
        EnvironmentLevel level = currentLevel;
        int restoreDelta = currentMissionProgress.getInitialLevelHealth()
                - level.getEnvironmentalHealth();
        if (restoreDelta != 0) {
            level.applyHealthImpact(restoreDelta);
        }

        currentMissionProgress.markAbandoned();
        currentMission = null;
        currentMissionProgress = null;

        fireOnMissionAbandoned(level, abandonedMission);
        fireOnProgressChanged();
    }

    /**
     * Abandons the current attempt and starts the same mission again.
     */
    public Mission restartMission()
            throws MissionNotActiveException, MissionNotFoundException,
            LevelLockedException, MissionAlreadyCompletedException, InvalidGameStateException {
        requireActiveMission();
        String missionId = currentMission.getMissionId();
        abandonMission();
        return startMission(missionId);
    }

    // ------------------------------------------------------------------
    // Live mission state
    // ------------------------------------------------------------------

    public EnvironmentLevel getCurrentLevel() {
        return currentLevel;
    }

    public Mission getCurrentMission() {
        return currentMission;
    }

    public MissionProgress getCurrentMissionProgress() {
        return currentMissionProgress;
    }

    public boolean hasActiveMission() {
        return currentMission != null;
    }

    public int getCurrentMissionScore() {
        return currentMissionProgress == null ? 0 : currentMissionProgress.getScore();
    }

    public int getCurrentEnergyRemaining() {
        return currentMissionProgress == null ? 0 : currentMissionProgress.getEnergyRemaining();
    }

    public int getCurrentComboStreak() {
        return currentMissionProgress == null ? 0 : currentMissionProgress.getComboStreak();
    }

    public boolean isMissionComplete() {
        return currentMission != null && currentMissionProgress.isObjectiveMet();
    }

    public boolean isMissionFailed() {
        return currentMission != null
                && currentMissionProgress.getStatus() == MissionStatus.FAILED;
    }

    public MissionStatus getCurrentMissionStatus() {
        return currentMissionProgress == null ? null : currentMissionProgress.getStatus();
    }

    public PerformanceGrade getCurrentMissionGrade() {
        if (currentMission == null) {
            return null;
        }
        return PerformanceGrade.forScore(currentMissionProgress.getScore(),
                currentMission.getTargetScore());
    }

    public int getCurrentMissionProgressPercent() {
        return currentMissionProgress == null ? 0 : currentMissionProgress.getProgressPercent();
    }

    public List<EcoAction> getAvailableActions() throws MissionNotActiveException {
        requireActiveMission();
        return currentMission.getAvailableActions();
    }

    public List<String> getAvailableActionIds() throws MissionNotActiveException {
        requireActiveMission();
        Set<String> ids = new LinkedHashSet<>();
        for (EcoAction action : currentMission.getAvailableActions()) {
            ids.add(action.getActionId());
        }
        return Collections.unmodifiableList(new ArrayList<>(ids));
    }

    private void requireActiveMission() throws MissionNotActiveException {
        if (currentMission == null || currentMissionProgress == null) {
            throw new MissionNotActiveException(
                    "No mission is active. Start a mission before using this operation.");
        }
    }

    private static List<String> levelNames(List<EnvironmentLevel> unlocked) {
        List<String> names = new ArrayList<>();
        for (EnvironmentLevel level : unlocked) {
            names.add(level.getLevelName());
        }
        return names;
    }

    private static String buildCompletionMessage(Mission mission,
                                                 int score,
                                                 int reward,
                                                 List<EnvironmentLevel> newlyUnlocked) {
        StringBuilder message = new StringBuilder();
        message.append("Mission complete: ").append(mission.getTitle()).append("! ")
                .append("Mission score ").append(score)
                .append(", completion reward ").append(reward).append('.');
        if (!newlyUnlocked.isEmpty()) {
            message.append(" New level unlocked: ")
                    .append(String.join(", ", levelNames(newlyUnlocked))).append('.');
        }
        return message.toString();
    }

    // ------------------------------------------------------------------
    // Listeners
    // ------------------------------------------------------------------

    public void addGameListener(GameListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null.");
        }
        listeners.add(listener);
    }

    public void removeGameListener(GameListener listener) {
        listeners.remove(listener);
    }

    private void fireOnMissionStarted(EnvironmentLevel level, Mission mission) {
        for (GameListener listener : listeners) {
            try {
                listener.onMissionStarted(level, mission);
            } catch (RuntimeException ex) {
                reportListenerError(ex);
            }
        }
    }

    private void fireOnActionPerformed(EnvironmentLevel level,
                                       Mission mission,
                                       ActionOutcome outcome,
                                       MissionProgress progress) {
        for (GameListener listener : listeners) {
            try {
                listener.onActionPerformed(level, mission, outcome, progress);
            } catch (RuntimeException ex) {
                reportListenerError(ex);
            }
        }
    }

    private void fireOnMissionCompleted(EnvironmentLevel level, MissionResult result) {
        for (GameListener listener : listeners) {
            try {
                listener.onMissionCompleted(level, result);
            } catch (RuntimeException ex) {
                reportListenerError(ex);
            }
        }
    }

    private void fireOnMissionFailed(EnvironmentLevel level,
                                     Mission mission,
                                     MissionProgress progress) {
        for (GameListener listener : listeners) {
            try {
                listener.onMissionFailed(level, mission, progress);
            } catch (RuntimeException ex) {
                reportListenerError(ex);
            }
        }
    }

    private void fireOnMissionAbandoned(EnvironmentLevel level, Mission mission) {
        for (GameListener listener : listeners) {
            try {
                listener.onMissionAbandoned(level, mission);
            } catch (RuntimeException ex) {
                reportListenerError(ex);
            }
        }
    }

    private void fireOnLevelUnlocked(EnvironmentLevel level) {
        for (GameListener listener : listeners) {
            try {
                listener.onLevelUnlocked(level);
            } catch (RuntimeException ex) {
                reportListenerError(ex);
            }
        }
    }

    private void fireOnGameCompleted() {
        for (GameListener listener : listeners) {
            try {
                listener.onGameCompleted();
            } catch (RuntimeException ex) {
                reportListenerError(ex);
            }
        }
    }

    private void fireOnProgressChanged() {
        for (GameListener listener : listeners) {
            try {
                listener.onProgressChanged(progress);
            } catch (RuntimeException ex) {
                reportListenerError(ex);
            }
        }
    }

    private void reportListenerError(RuntimeException ex) {
        System.err.println("A GameListener failed and was skipped: " + ex.getMessage());
    }

    @Override
    public String toString() {
        return "MissionManager[player=" + getPlayerId()
                + ", ecoPoints=" + getTotalEcoPoints()
                + ", mission=" + (currentMission == null ? "none" : currentMission.getTitle())
                + ", progress=" + getCompletionPercentage() + "%]";
    }
}
