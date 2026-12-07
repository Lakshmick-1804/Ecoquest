package achievements;

import missions.MissionResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tracks achievements and decides when they unlock.
 */
public class AchievementManager {
    public static final String FIRST_STEPS = "first_steps";
    public static final String RIVER_GUARDIAN = "river_guardian";
    public static final String FOREST_FRIEND = "forest_friend";
    public static final String PLASTIC_FREE = "plastic_free";
    public static final String WATER_WARRIOR = "water_warrior";
    public static final String ECO_CHAMPION = "eco_champion";
    public static final String HIGH_SCORER = "high_scorer";
    public static final String PRISTINE = "pristine";

    private final Map<String, Achievement> achievements = new LinkedHashMap<String, Achievement>();

    public AchievementManager() {
        add(new Achievement(FIRST_STEPS, "First Steps", "Complete your first mission."));
        add(new Achievement(RIVER_GUARDIAN, "River Guardian", "Complete River Rescue."));
        add(new Achievement(FOREST_FRIEND, "Forest Friend", "Complete Forest Guardian."));
        add(new Achievement(PLASTIC_FREE, "Plastic-Free Hero", "Complete Plastic-Free Planet."));
        add(new Achievement(WATER_WARRIOR, "Water Warrior", "Complete Water Warriors."));
        add(new Achievement(ECO_CHAMPION, "Eco Champion", "Complete all four environments."));
        add(new Achievement(HIGH_SCORER, "Eco Legend", "Earn 300 or more points in a single mission."));
        add(new Achievement(PRISTINE, "Pristine Performance", "Finish a mission at full health."));
    }

    private void add(Achievement achievement) {
        achievements.put(achievement.getId(), achievement);
    }

    /**
     * Checks mission results and returns only the achievements unlocked by this event.
     */
    public List<Achievement> checkMission(MissionResult result, int levelNumber, int levelsCompleted) {
        List<Achievement> newlyUnlocked = new ArrayList<Achievement>();
        if (result == null) return newlyUnlocked;

        if (result.isWon()) {
            unlock(FIRST_STEPS, newlyUnlocked);
            if (levelNumber == 1) unlock(RIVER_GUARDIAN, newlyUnlocked);
            if (levelNumber == 2) unlock(FOREST_FRIEND, newlyUnlocked);
            if (levelNumber == 3) unlock(PLASTIC_FREE, newlyUnlocked);
            if (levelNumber == 4) unlock(WATER_WARRIOR, newlyUnlocked);
            if (levelsCompleted >= 4) unlock(ECO_CHAMPION, newlyUnlocked);
        }
        if (result.getScore() >= 300) unlock(HIGH_SCORER, newlyUnlocked);
        if (result.isWon() && result.getHealth() >= 100) unlock(PRISTINE, newlyUnlocked);
        return newlyUnlocked;
    }

    private void unlock(String id, List<Achievement> newlyUnlocked) {
        Achievement a = achievements.get(id);
        if (a != null && !a.isUnlocked()) {
            a.unlock();
            newlyUnlocked.add(a);
        }
    }

    public void forceUnlock(String id) {
        Achievement a = achievements.get(id);
        if (a != null) a.unlock();
    }

    public void reset() {
        for (Achievement a : achievements.values()) a.setUnlocked(false);
    }

    public Collection<Achievement> getAll() {
        return achievements.values();
    }

    public int getUnlockedCount() {
        int count = 0;
        for (Achievement a : achievements.values()) if (a.isUnlocked()) count++;
        return count;
    }

    public String toSaveString() {
        StringBuilder sb = new StringBuilder();
        for (Achievement a : achievements.values()) {
            if (a.isUnlocked()) {
                if (sb.length() > 0) sb.append(",");
                sb.append(a.getId());
            }
        }
        return sb.toString();
    }

    public void loadFromSaveString(String value) {
        for (Achievement a : achievements.values()) a.setUnlocked(false);
        if (value == null || value.trim().isEmpty()) return;
        String[] parts = value.split(",");
        for (int i = 0; i < parts.length; i++) {
            Achievement a = achievements.get(parts[i].trim());
            if (a != null) a.unlock();
        }
    }
}
