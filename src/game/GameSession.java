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

    private PlayerProfile profile = new PlayerProfile("Eco Hero");
    private int unlockedLevel = 1;
    private boolean showMinimap = true;
    private boolean showHints = true;
    private final Set<Integer> completedLevels = new LinkedHashSet<Integer>();
    private final AchievementManager achievements = new AchievementManager();

    public PlayerProfile getProfile() { return profile; }

    public void register(String name) {
        profile = new PlayerProfile(name);
        unlockedLevel = 1;
        completedLevels.clear();
        achievements.reset();
    }

    public int getUnlockedLevel() { return unlockedLevel; }
    public boolean isLevelUnlocked(int levelNumber) { return levelNumber <= unlockedLevel; }

    public boolean isShowMinimap() { return showMinimap; }
    public void setShowMinimap(boolean showMinimap) { this.showMinimap = showMinimap; }
    public boolean isShowHints() { return showHints; }
    public void setShowHints(boolean showHints) { this.showHints = showHints; }

    public AchievementManager getAchievements() { return achievements; }

    public int getCompletedLevelCount() { return completedLevels.size(); }

    public boolean isLevelCompleted(int levelNumber) { return completedLevels.contains(levelNumber); }

    /**
     * Applies a finished mission to the session. Returns achievements unlocked by it.
     */
    public List<Achievement> applyMissionResult(int levelNumber, MissionResult result) {
        if (result != null && result.isWon()) {
            completedLevels.add(levelNumber);
            if (levelNumber < LAST_LEVEL) {
                unlockedLevel = Math.max(unlockedLevel, levelNumber + 1);
            }
        }
        return achievements.checkMission(result, levelNumber, completedLevels.size());
    }

    public boolean save() {
        Map<String, String> data = new LinkedHashMap<String, String>();
        data.put("player.name", profile.getName());
        data.put("player.ecoPoints", String.valueOf(profile.getTotalEcoPoints()));
        data.put("player.levelsCompleted", String.valueOf(profile.getLevelsCompleted()));
        data.put("progress.unlockedLevel", String.valueOf(unlockedLevel));
        data.put("progress.completedLevels", joinLevels());
        data.put("settings.showMinimap", String.valueOf(showMinimap));
        data.put("settings.showHints", String.valueOf(showHints));
        data.put("achievements", achievements.toSaveString());
        try {
            SaveManager.save(data);
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    public boolean load() {
        Map<String, String> data = SaveManager.load();
        if (data.isEmpty()) return false;
        try {
            String name = data.get("player.name");
            if (name != null && !name.trim().isEmpty()) profile.setName(name);
            profile.setTotalEcoPoints(parseInt(data.get("player.ecoPoints"), 0));
            profile.setLevelsCompleted(parseInt(data.get("player.levelsCompleted"), 0));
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
            showMinimap = parseBoolean(data.get("settings.showMinimap"), true);
            showHints = parseBoolean(data.get("settings.showHints"), true);
            achievements.loadFromSaveString(data.get("achievements"));
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    public boolean hasSave() {
        return SaveManager.hasSave();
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
