package missions;

import actions.ActionOutcome;
import levels.EnvironmentLevel;

/**
 * Optional observer for the Swing UI.
 *
 * <p>The UI can either poll the manager or implement this interface to refresh
 * labels, progress bars, and dialogs automatically. All methods have empty
 * default implementations, so a listener only overrides what it needs.</p>
 */
public interface GameListener {

    default void onMissionStarted(EnvironmentLevel level, Mission mission) {
    }

    default void onActionPerformed(EnvironmentLevel level,
                                   Mission mission,
                                   ActionOutcome outcome,
                                   MissionProgress progress) {
    }

    default void onMissionCompleted(EnvironmentLevel level, MissionResult result) {
    }

    default void onMissionFailed(EnvironmentLevel level,
                                 Mission mission,
                                 MissionProgress progress) {
    }

    default void onMissionAbandoned(EnvironmentLevel level, Mission mission) {
    }

    default void onLevelUnlocked(EnvironmentLevel level) {
    }

    default void onGameCompleted() {
    }

    default void onProgressChanged(GameProgress progress) {
    }
}
