package player;

/**
 * The achievements a player can unlock in EcoQuest.
 *
 * <p>Each achievement checks only the durable progress stored in
 * {@link Player}. It does not call {@code MissionManager}, recalculate mission
 * scores, or repeat the level-unlocking rules.</p>
 */
public enum Achievement {

    FIRST_MISSION_COMPLETED(
            "First Mission Completed",
            "Complete your first EcoQuest mission."),

    RIVER_PROTECTOR(
            "River Protector",
            "Complete all three missions in the River Rescue level."),

    FOREST_GUARDIAN(
            "Forest Guardian",
            "Complete all three missions in the Forest Guardian level."),

    PLASTIC_FREE_CHAMPION(
            "Plastic-Free Champion",
            "Complete all three missions in the Plastic-Free Planet level."),

    ECO_HERO(
            "Eco Hero",
            "Complete every mission and finish EcoQuest.");

    private final String title;
    private final String description;

    Achievement(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Returns whether the supplied player progress satisfies this achievement.
     *
     * @param player the player profile to inspect
     * @return {@code true} when the achievement condition is met
     */
    public boolean isSatisfiedBy(Player player) {
        if (player == null) {
            return false;
        }

        switch (this) {
            case FIRST_MISSION_COMPLETED:
                return player.getCompletedMissionCount() >= 1;

            case RIVER_PROTECTOR:
                return player.hasCompletedAllMissions(
                        "RIVER-1", "RIVER-2", "RIVER-3");

            case FOREST_GUARDIAN:
                return player.hasCompletedAllMissions(
                        "FOREST-1", "FOREST-2", "FOREST-3");

            case PLASTIC_FREE_CHAMPION:
                return player.hasCompletedAllMissions(
                        "BEACH-1", "BEACH-2", "BEACH-3");

            case ECO_HERO:
                return player.isGameCompleted();

            default:
                return false;
        }
    }

    @Override
    public String toString() {
        return title;
    }
}
