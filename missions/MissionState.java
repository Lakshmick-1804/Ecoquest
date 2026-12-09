package missions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Runtime mission state: timer, score, health, objectives.
 */
public class MissionState {
    private final String levelName;
    private final List<MissionObjective> objectives = new ArrayList<MissionObjective>();
    private int score;
    private int health = 100;
    private int timeRemainingSeconds;
    private boolean completed;
    private boolean failed;
    private String message = "";

    public MissionState(String levelName, int timeRemainingSeconds) {
        this.levelName = levelName;
        this.timeRemainingSeconds = Math.max(30, timeRemainingSeconds);
    }

    public String getLevelName() { return levelName; }
    public List<MissionObjective> getObjectives() { return Collections.unmodifiableList(objectives); }
    public void addObjective(MissionObjective objective) { objectives.add(objective); }

    public int getScore() { return score; }
    public void addScore(int points) { score = Math.max(0, score + points); }
    public void penalize(int points) {
        score = Math.max(0, score - Math.max(0, points));
        health = Math.max(0, health - Math.max(0, points / 2));
        if (health <= 0 && !completed) {
            failed = true;
            message = "Environmental health collapsed. Mission failed.";
        }
    }

    public int getHealth() { return health; }
    public void heal(int amount) { health = Math.min(100, health + Math.max(0, amount)); }
    public void damage(int amount) { health = Math.max(0, health - Math.max(0, amount)); }

    public int getTimeRemainingSeconds() { return timeRemainingSeconds; }
    public void tickSecond() {
        if (completed || failed) return;
        timeRemainingSeconds = Math.max(0, timeRemainingSeconds - 1);
        if (timeRemainingSeconds == 0 && !allRequiredComplete()) {
            failed = true;
            message = "Time ran out! The mission objectives were not completed.";
        }
    }

    public boolean isCompleted() { return completed; }
    public boolean isFailed() { return failed; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message == null ? "" : message; }

    public boolean allRequiredComplete() {
        for (MissionObjective o : objectives) {
            if (!o.isBonus() && !o.isComplete()) return false;
        }
        return !objectives.isEmpty();
    }

    public void checkCompletion() {
        if (!completed && !failed && allRequiredComplete()) {
            completed = true;
            int bonus = timeRemainingSeconds * 2;
            score += bonus;
            message = "Mission complete! Time bonus +" + bonus + " eco-points.";
        }
        if (!failed && health <= 0) {
            failed = true;
            message = "Environmental health collapsed. Mission failed.";
        }
    }

    public MissionResult toResult() {
        int earned = completed ? score : Math.max(0, score / 2);
        String summary = (completed ? "Success! " : "Mission ended. ") + message;
        return new MissionResult(levelName, completed, score, earned, health, summary);
    }
}
