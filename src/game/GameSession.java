package game;

import achievements.Achievement;
import achievements.AchievementManager;
import missions.MissionResult;
import player.PlayerProfile;
import utilities.SaveManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Persistent player session: profile, level unlocks, settings and achievements.
 */
public class GameSession {
    public static final int LAST_LEVEL = 4;

    public enum RegisterStatus { NEW, RESTORED, ERROR }

    private PlayerProfile profile = new PlayerProfile("Eco Hero");
    private int unlockedLevel = 1;
    private boolean showMinimap = true;
    private boolean showHints = true;
    private boolean allWorldsCompleted;
    private int totalMissionScore;
    private int bestMissionScore;
    private int journeyCompletions;
    private int bestJourneyScore;
    private int currentWorld = 1;
    private int currentForestStage = 1;
    private int missionsPlayed;
    private int missionsWon;
    private boolean lastLoadError;
    private RegisterStatus registerStatus = RegisterStatus.NEW;
    private final Set<Integer> completedLevels = new LinkedHashSet<Integer>();
    private final AchievementManager achievements = new AchievementManager();

    public PlayerProfile getProfile() { return profile; }

    /**
     * Registers/selects a player. If a saved profile exists for the name, it is
     * restored; otherwise a fresh profile is created. A corrupt save is never
     * silently discarded: it is quarantined and reported through the status.
     */
    public boolean register(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) trimmed = "Eco Hero";
        boolean hadSave = SaveManager.hasSave(trimmed);
        resetToFreshProfile(trimmed);
        lastLoadError = false;
        if (!hadSave) {
            registerStatus = RegisterStatus.NEW;
            return false;
        }
        if (loadFor(trimmed)) {
            registerStatus = RegisterStatus.RESTORED;
            return true;
        }
        registerStatus = RegisterStatus.ERROR;
        lastLoadError = true;
        SaveManager.quarantineSave(trimmed);
        return false;
    }

    private void resetToFreshProfile(String name) {
        profile = new PlayerProfile(name);
        unlockedLevel = 1;
        completedLevels.clear();
        achievements.reset();
        allWorldsCompleted = false;
        totalMissionScore = 0;
        bestMissionScore = 0;
        journeyCompletions = 0;
        bestJourneyScore = 0;
        currentWorld = 1;
        currentForestStage = 1;
        missionsPlayed = 0;
        missionsWon = 0;
        showMinimap = true;
        showHints = true;
    }

    public RegisterStatus getRegisterStatus() { return registerStatus; }
    public boolean hadLoadError() { return lastLoadError; }

    public int getUnlockedLevel() { return unlockedLevel; }
    public boolean isLevelUnlocked(int levelNumber) { return levelNumber <= unlockedLevel; }

    public boolean isShowMinimap() { return showMinimap; }
    public void setShowMinimap(boolean showMinimap) { this.showMinimap = showMinimap; }
    public boolean isShowHints() { return showHints; }
    public void setShowHints(boolean showHints) { this.showHints = showHints; }

    public AchievementManager getAchievements() { return achievements; }

    public int getCompletedLevelCount() { return completedLevels.size(); }

    public boolean isLevelCompleted(int levelNumber) { return completedLevels.contains(levelNumber); }

    public boolean isAllWorldsCompleted() {
        return allWorldsCompleted || completedLevels.size() >= LAST_LEVEL;
    }

    public void markAllWorldsCompleted() {
        allWorldsCompleted = true;
    }

    public int getTotalMissionScore() { return totalMissionScore; }
    public int getBestMissionScore() { return bestMissionScore; }
    public int getJourneyCompletions() { return journeyCompletions; }
    public int getBestJourneyScore() { return bestJourneyScore; }
    public int getCurrentWorld() { return currentWorld; }
    public void setCurrentWorld(int world) {
        this.currentWorld = Math.max(1, Math.min(LAST_LEVEL, world));
    }
    public int getCurrentForestStage() { return currentForestStage; }
    public void setCurrentForestStage(int stage) {
        this.currentForestStage = Math.max(1, Math.min(2, stage));
    }
    public int getMissionsPlayed() { return missionsPlayed; }
    public int getMissionsWon() { return missionsWon; }

    /**
     * Starts a fresh journey for the same player while preserving identity and
     * the historical completion record (completed journeys and best score).
     */
    public void resetJourneyKeepPlayer() {
        String name = profile == null ? "Eco Hero" : profile.getName();
        profile = new PlayerProfile(name);
        unlockedLevel = 1;
        completedLevels.clear();
        achievements.reset();
        allWorldsCompleted = false;
        totalMissionScore = 0;
        currentWorld = 1;
        currentForestStage = 1;
    }

    /**
     * Applies a finished mission to the session. Returns achievements unlocked by it.
     * This is the single place that awards eco points and records scores, so action,
     * forest, coastal and energy missions all behave identically.
     */
    public List<Achievement> applyMissionResult(int levelNumber, MissionResult result) {
        if (result == null) return new ArrayList<Achievement>();
        boolean wasComplete = isAllWorldsCompleted();
        profile.addEcoPoints(result.getEcoPointsEarned());
        missionsPlayed++;
        totalMissionScore += Math.max(0, result.getScore());
        bestMissionScore = Math.max(bestMissionScore, result.getScore());

        if (result.isWon()) {
            missionsWon++;
            completedLevels.add(levelNumber);
            if (levelNumber < LAST_LEVEL) {
                unlockedLevel = Math.max(unlockedLevel, levelNumber + 1);
                currentWorld = levelNumber + 1;
            } else {
                allWorldsCompleted = true;
                currentWorld = LAST_LEVEL;
            }
            if (levelNumber == 2) currentForestStage = 1;
        } else {
            currentWorld = Math.max(1, Math.min(LAST_LEVEL, levelNumber));
        }
        if (completedLevels.size() >= LAST_LEVEL) allWorldsCompleted = true;
        profile.setLevelsCompleted(completedLevels.size());

        if (!wasComplete && isAllWorldsCompleted()) {
            journeyCompletions++;
            bestJourneyScore = Math.max(bestJourneyScore, totalMissionScore);
        }
        return achievements.checkMission(result, levelNumber, completedLevels.size());
    }

    public boolean save() {
        Map<String, String> data = toSaveData();
        try {
            SaveManager.save(profile == null ? null : profile.getName(), data);
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    public boolean load() {
        String name = profile == null ? "Eco Hero" : profile.getName();
        lastLoadError = false;
        boolean ok = loadFor(name);
        if (!ok && SaveManager.hasSave(name)) {
            lastLoadError = true;
            SaveManager.quarantineSave(name);
        }
        return ok;
    }

    private boolean loadFor(String name) {
        // SaveManager.load(name) already uses the legacy single save only when
        // its stored player name matches, so another player's data cannot leak in.
        Map<String, String> data = SaveManager.load(name);
        if (data.isEmpty() || !containsRecognizedKey(data)) return false;
        try {
            applySaveData(data, name);
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private boolean containsRecognizedKey(Map<String, String> data) {
        return data.containsKey("player.name")
                || data.containsKey("progress.completedLevels")
                || data.containsKey("progress.unlockedLevel")
                || data.containsKey("achievements")
                || data.containsKey("player.ecoPoints");
    }

    private Map<String, String> toSaveData() {
        Map<String, String> data = new LinkedHashMap<String, String>();
        data.put("player.name", profile.getName());
        data.put("player.ecoPoints", String.valueOf(profile.getTotalEcoPoints()));
        data.put("player.levelsCompleted", String.valueOf(profile.getLevelsCompleted()));
        data.put("progress.unlockedLevel", String.valueOf(unlockedLevel));
        data.put("progress.completedLevels", joinLevels());
        data.put("progress.allWorldsCompleted", String.valueOf(isAllWorldsCompleted()));
        data.put("progress.currentWorld", String.valueOf(currentWorld));
        data.put("progress.forestStage", String.valueOf(currentForestStage));
        data.put("mission.totalScore", String.valueOf(totalMissionScore));
        data.put("mission.bestScore", String.valueOf(bestMissionScore));
        data.put("stats.missionsPlayed", String.valueOf(missionsPlayed));
        data.put("stats.missionsWon", String.valueOf(missionsWon));
        data.put("journey.completions", String.valueOf(journeyCompletions));
        data.put("journey.bestScore", String.valueOf(bestJourneyScore));
        data.put("settings.showMinimap", String.valueOf(showMinimap));
        data.put("settings.showHints", String.valueOf(showHints));
        data.put("achievements", achievements.toSaveString());
        return data;
    }

    private void applySaveData(Map<String, String> data, String requestedName) {
        String name = data.get("player.name");
        if (name != null && !name.trim().isEmpty()) {
            profile.setName(name.trim());
        } else if (requestedName != null && !requestedName.trim().isEmpty()) {
            profile.setName(requestedName.trim());
        }
        profile.setTotalEcoPoints(parseInt(data.get("player.ecoPoints"), 0));
        int unlocked = parseInt(data.get("progress.unlockedLevel"), 1);
        unlockedLevel = Math.max(1, Math.min(LAST_LEVEL, unlocked));
        completedLevels.clear();
        String completed = data.get("progress.completedLevels");
        if (completed != null && !completed.trim().isEmpty()) {
            String[] parts = completed.split(",");
            for (int i = 0; i < parts.length; i++) {
                int n = parseInt(parts[i], -1);
                if (n >= 1 && n <= LAST_LEVEL) completedLevels.add(n);
            }
        }
        // Keep unlock/completion consistent with older or hand-edited saves.
        for (Integer n : completedLevels) {
            if (n < LAST_LEVEL) unlockedLevel = Math.max(unlockedLevel, n + 1);
            if (n == LAST_LEVEL) unlockedLevel = LAST_LEVEL;
        }
        if (completedLevels.size() >= LAST_LEVEL) unlockedLevel = LAST_LEVEL;
        profile.setLevelsCompleted(completedLevels.size());

        totalMissionScore = Math.max(0, parseInt(data.get("mission.totalScore"), 0));
        bestMissionScore = Math.max(0, parseInt(data.get("mission.bestScore"), 0));
        journeyCompletions = Math.max(0, parseInt(data.get("journey.completions"), 0));
        bestJourneyScore = Math.max(0, parseInt(data.get("journey.bestScore"), 0));
        currentWorld = Math.max(1, Math.min(LAST_LEVEL, parseInt(data.get("progress.currentWorld"), unlockedLevel)));
        currentForestStage = Math.max(1, Math.min(2, parseInt(data.get("progress.forestStage"), 1)));
        missionsPlayed = Math.max(completedLevels.size(), parseInt(data.get("stats.missionsPlayed"), completedLevels.size()));
        missionsWon = Math.max(completedLevels.size(), parseInt(data.get("stats.missionsWon"), completedLevels.size()));

        showMinimap = parseBoolean(data.get("settings.showMinimap"), true);
        showHints = parseBoolean(data.get("settings.showHints"), true);
        achievements.loadFromSaveString(data.get("achievements"));
        allWorldsCompleted = parseBoolean(data.get("progress.allWorldsCompleted"), false)
                || completedLevels.size() >= LAST_LEVEL;
        if (allWorldsCompleted && journeyCompletions == 0) journeyCompletions = 1;
        if (totalMissionScore > bestJourneyScore && allWorldsCompleted) {
            bestJourneyScore = totalMissionScore;
        }
    }

    public boolean hasSave() {
        return SaveManager.hasSave(profile == null ? "Eco Hero" : profile.getName());
    }

    public List<String> getUnlockedAchievementNames() {
        List<String> names = new ArrayList<String>();
        for (Achievement a : achievements.getAll()) {
            if (a.isUnlocked()) names.add(a.getName());
        }
        return names;
    }

    private String joinLevels() {
        StringBuilder sb = new StringBuilder();
        for (Integer level : completedLevels) {
            if (sb.length() > 0) sb.append(",");
            sb.append(level);
        }
        return sb.toString();
    }

    private int parseInt(String value, int fallback) {
        if (value == null) return fallback;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private boolean parseBoolean(String value, boolean fallback) {
        if (value == null) return fallback;
        return Boolean.parseBoolean(value.trim());
    }
}
