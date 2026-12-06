package player;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Saves and loads one {@link Player} profile using Java serialization.
 *
 * <p>Only the durable player profile is written to disk. Live game objects
 * such as {@code MissionManager}, {@code GameProgress}, missions, levels, and
 * actions are never serialized.</p>
 *
 * <p>Saving is done through a temporary file in the same directory as the
 * final save file. The temporary file is moved into place only after writing
 * succeeds, which reduces the chance of leaving a half-written save file.</p>
 */
public final class ProgressManager {

    public static final String DEFAULT_SAVE_FILE = "ecoquest-save.dat";

    /**
     * Allows the Player profile, the Achievement enum, and the Java collection
     * and value classes used by those objects. Everything else is rejected
     * before it can be deserialized.
     */
    private static final ObjectInputFilter SAVE_FILE_FILTER =
            ObjectInputFilter.Config.createFilter(
                    "player.Player;player.Achievement;"
                    + "java.util.*;java.lang.*;!*");

    private final Path saveFile;

    /**
     * Creates a manager that uses {@link #DEFAULT_SAVE_FILE} in the current
     * working directory.
     */
    public ProgressManager() {
        this(Paths.get(DEFAULT_SAVE_FILE));
    }

    /**
     * Creates a manager that uses the supplied save-file path.
     *
     * @param saveFile the file used for saving and loading
     */
    public ProgressManager(Path saveFile) {
        if (saveFile == null) {
            throw new IllegalArgumentException("Save file path cannot be null.");
        }
        this.saveFile = saveFile;
    }

    /**
     * Saves the player profile.
     *
     * @param player the player to save
     * @return {@code true} only when the save file was written successfully
     */
    public synchronized boolean save(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null.");
        }

        Path target = saveFile.toAbsolutePath().normalize();
        Path parent = target.getParent();
        if (parent == null) {
            parent = Paths.get(".").toAbsolutePath().normalize();
        }

        String fileName = target.getFileName() == null
                ? DEFAULT_SAVE_FILE
                : target.getFileName().toString();
        Path temporaryFile = null;

        try {
            Files.createDirectories(parent);
            temporaryFile = Files.createTempFile(
                    parent, fileName + ".tmp-", ".tmp");

            try (ObjectOutputStream output = new ObjectOutputStream(
                    new BufferedOutputStream(
                            Files.newOutputStream(temporaryFile)))) {
                output.writeObject(player);
                output.flush();
            }

            moveIntoPlace(temporaryFile, target);
            return true;
        } catch (IOException | RuntimeException ex) {
            return false;
        } finally {
            deleteTemporaryFile(temporaryFile);
        }
    }

    /**
     * Loads the saved player profile.
     *
     * @return the saved player, or an empty Optional when the file is missing,
     *         corrupt, incompatible, or otherwise cannot be loaded
     */
    public synchronized Optional<Player> load() {
        if (!Files.isRegularFile(saveFile)) {
            return Optional.empty();
        }

        try (ObjectInputStream input = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(saveFile)))) {
            input.setObjectInputFilter(SAVE_FILE_FILTER);

            Object loadedObject = input.readObject();
            if (!(loadedObject instanceof Player)) {
                return Optional.empty();
            }

            Player player = (Player) loadedObject;
            if (!isValidPlayer(player)) {
                return Optional.empty();
            }
            return Optional.of(player);
        } catch (IOException | ClassNotFoundException | RuntimeException ex) {
            return Optional.empty();
        }
    }

    /**
     * Loads the saved player, or creates a new player when loading is not
     * possible.
     *
     * <p>The new player is not automatically saved. The caller decides when a
     * new profile should be written to disk.</p>
     *
     * @param defaultPlayerName name used for a newly created player
     * @return the loaded player, or a newly created player
     */
    public synchronized Player loadOrCreate(String defaultPlayerName) {
        Optional<Player> loaded = load();
        if (loaded.isPresent()) {
            return loaded.get();
        }
        return new Player(defaultPlayerName);
    }

    /**
     * Returns whether the configured save-file path currently exists.
     *
     * @return {@code true} when the path exists
     */
    public boolean exists() {
        return Files.exists(saveFile);
    }

    public Path getSaveFile() {
        return saveFile;
    }

    private static void moveIntoPlace(Path temporaryFile, Path target)
            throws IOException {
        try {
            Files.move(
                    temporaryFile,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            // Some file systems do not support atomic moves. In that case the
            // replace is still performed as a normal safe move.
            Files.move(
                    temporaryFile,
                    target,
                    StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void deleteTemporaryFile(Path temporaryFile) {
        if (temporaryFile == null) {
            return;
        }
        try {
            Files.deleteIfExists(temporaryFile);
        } catch (IOException ex) {
            // The original save failure is more important than cleanup
            // failure, so cleanup errors are intentionally ignored here.
        }
    }

    private static boolean isValidPlayer(Player player) {
        if (player == null) {
            return false;
        }
        if (player.getName() == null || player.getName().trim().isEmpty()) {
            return false;
        }
        if (player.getEcoPoints() < 0) {
            return false;
        }
        if (!player.isLevelUnlocked(1)) {
            return false;
        }

        Set<String> completedMissions = player.getCompletedMissionIds();
        if (completedMissions == null) {
            return false;
        }
        for (String missionId : completedMissions) {
            if (missionId == null || missionId.trim().isEmpty()) {
                return false;
            }
        }

        Set<Integer> unlockedLevels = player.getUnlockedLevels();
        if (unlockedLevels == null) {
            return false;
        }
        for (Integer levelNumber : unlockedLevels) {
            if (levelNumber == null || levelNumber < 1) {
                return false;
            }
        }

        Map<Integer, Integer> levelHealth = player.getLevelEnvironmentalHealth();
        if (levelHealth == null) {
            return false;
        }
        for (Map.Entry<Integer, Integer> entry : levelHealth.entrySet()) {
            Integer levelNumber = entry.getKey();
            Integer health = entry.getValue();
            if (levelNumber == null || levelNumber < 1) {
                return false;
            }
            if (health == null || health < 0 || health > 100) {
                return false;
            }
        }

        return player.getUnlockedAchievements() != null;
    }
}
