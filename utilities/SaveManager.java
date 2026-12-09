package utilities;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Simple Java file handling for saving/loading progress (key=value format).
 *
 * <p>Saves are stored per player outside the installation folder/JAR under the
 * user's persistent EcoQuest directory (on Windows: AppData\Roaming\EcoQuest\profiles\)
 * using a normalized player key. Legacy local saves under saves/ are still read
 * as fallbacks so older player progress is never lost.</p>
 */
public final class SaveManager {
    private static final String LEGACY_LOCAL_DIR = "saves";
    private static final String LEGACY_LOCAL_PROFILE_DIR = LEGACY_LOCAL_DIR + File.separator + "profiles";
    private static final String LEGACY_SAVE_FILENAME = "ecoquest_save.txt";

    private SaveManager() { }

    public static File getBaseSaveDir() {
        String override = System.getProperty("ecoquest.saveDir");
        if (override != null && !override.trim().isEmpty()) {
            return new File(override.trim());
        }
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            if (appData != null && !appData.trim().isEmpty()) {
                return new File(appData.trim(), "EcoQuest");
            }
            return new File(System.getProperty("user.home"),
                    "AppData" + File.separator + "Roaming" + File.separator + "EcoQuest");
        }
        return new File(System.getProperty("user.home"), ".ecoquest");
    }

    private static File getProfileDir() {
        return new File(getBaseSaveDir(), "profiles");
    }

    private static File getAppDataLegacySaveFile() {
        return new File(getBaseSaveDir(), LEGACY_SAVE_FILENAME);
    }

    private static File getLocalLegacyProfileFile(String playerName) {
        return new File(LEGACY_LOCAL_PROFILE_DIR, normalizePlayerKey(playerName) + ".txt");
    }

    private static File getLocalLegacySaveFile() {
        return new File(LEGACY_LOCAL_DIR, LEGACY_SAVE_FILENAME);
    }

    public static String normalizePlayerKey(String name) {
        String base = name == null ? "" : name.trim().toLowerCase();
        StringBuilder out = new StringBuilder();
        boolean lastUnderscore = false;
        for (int i = 0; i < base.length(); i++) {
            char c = base.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9');
            if (ok) {
                out.append(c);
                lastUnderscore = false;
            } else if (!lastUnderscore) {
                out.append('_');
                lastUnderscore = true;
            }
        }
        String key = out.toString();
        while (key.startsWith("_")) key = key.substring(1);
        while (key.endsWith("_")) key = key.substring(0, key.length() - 1);
        if (key.isEmpty()) key = "player";
        if (key.length() > 48) key = key.substring(0, 48);
        return key;
    }

    public static synchronized File getSaveFileForPlayer(String playerName) {
        return new File(getProfileDir(), normalizePlayerKey(playerName) + ".txt");
    }

    public static synchronized void save(String playerName, Map<String, String> data) throws IOException {
        saveToFile(getSaveFileForPlayer(playerName), data);
    }

    public static synchronized void save(Map<String, String> data) throws IOException {
        String playerName = data == null ? null : data.get("player.name");
        if (playerName == null || playerName.trim().isEmpty()) {
            saveToFile(getAppDataLegacySaveFile(), data);
        } else {
            save(playerName, data);
        }
    }

    private static void saveToFile(File file, Map<String, String> data) throws IOException {
        File dir = file.getParentFile();
        if (dir != null && !dir.exists()) dir.mkdirs();
        File temp = new File(file.getPath() + ".tmp");
        BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(temp), StandardCharsets.UTF_8));
        try {
            for (Map.Entry<String, String> e : data.entrySet()) {
                bw.write(escape(e.getKey()) + "=" + escape(e.getValue()));
                bw.newLine();
            }
        } finally {
            bw.close();
        }
        if (file.exists() && !file.delete()) {
            saveDirect(file, data);
            if (temp.exists()) temp.delete();
            return;
        }
        if (!temp.renameTo(file)) {
            saveDirect(file, data);
            if (temp.exists()) temp.delete();
        }
    }

    private static void saveDirect(File file, Map<String, String> data) throws IOException {
        File dir = file.getParentFile();
        if (dir != null && !dir.exists()) dir.mkdirs();
        BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8));
        try {
            for (Map.Entry<String, String> e : data.entrySet()) {
                bw.write(escape(e.getKey()) + "=" + escape(e.getValue()));
                bw.newLine();
            }
        } finally {
            bw.close();
        }
    }

    public static synchronized Map<String, String> load(String playerName) {
        Map<String, String> data = loadFromFile(getSaveFileForPlayer(playerName));
        if (!data.isEmpty()) return data;

        Map<String, String> localProfile = loadFromFile(getLocalLegacyProfileFile(playerName));
        if (!localProfile.isEmpty()) return localProfile;

        Map<String, String> appLegacy = loadMatchingLegacy(getAppDataLegacySaveFile(), playerName);
        if (!appLegacy.isEmpty()) return appLegacy;

        return loadMatchingLegacy(getLocalLegacySaveFile(), playerName);
    }

    private static Map<String, String> loadMatchingLegacy(File file, String playerName) {
        Map<String, String> legacy = loadFromFile(file);
        if (legacy.isEmpty()) return legacy;
        String legacyName = legacy.get("player.name");
        if (legacyName != null && normalizePlayerKey(legacyName).equals(normalizePlayerKey(playerName))) {
            return legacy;
        }
        return new HashMap<String, String>();
    }

    public static synchronized Map<String, String> load() {
        Map<String, String> data = loadFromFile(getAppDataLegacySaveFile());
        if (!data.isEmpty()) return data;
        return loadFromFile(getLocalLegacySaveFile());
    }

    private static Map<String, String> loadFromFile(File file) {
        Map<String, String> map = new HashMap<String, String>();
        if (file == null || !file.exists()) return map;
        BufferedReader br = null;
        try {
            br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            String line;
            while ((line = br.readLine()) != null) {
                int idx = line.indexOf('=');
                if (idx > 0) {
                    map.put(unescape(line.substring(0, idx)), unescape(line.substring(idx + 1)));
                }
            }
        } catch (IOException ex) {
            // return what we have
        } finally {
            try { if (br != null) br.close(); } catch (IOException ignored) { }
        }
        return map;
    }

    public static synchronized boolean hasSave(String playerName) {
        if (getSaveFileForPlayer(playerName).exists()) return true;
        if (getLocalLegacyProfileFile(playerName).exists()) return true;
        if (!loadMatchingLegacy(getAppDataLegacySaveFile(), playerName).isEmpty()) return true;
        return !loadMatchingLegacy(getLocalLegacySaveFile(), playerName).isEmpty();
    }

    public static boolean hasSave() {
        return getAppDataLegacySaveFile().exists() || getLocalLegacySaveFile().exists();
    }

    /**
     * Moves an unreadable profile file aside instead of overwriting it. The
     * caller reports the error to the player and a fresh save can safely be
     * created without destroying the original bytes.
     */
    public static synchronized boolean quarantineSave(String playerName) {
        File profile = getSaveFileForPlayer(playerName);
        if (profile.exists()) return quarantineFile(profile);

        File localProfile = getLocalLegacyProfileFile(playerName);
        if (localProfile.exists()) return quarantineFile(localProfile);

        if (quarantineMatchingLegacy(getAppDataLegacySaveFile(), playerName)) return true;
        return quarantineMatchingLegacy(getLocalLegacySaveFile(), playerName);
    }

    private static boolean quarantineMatchingLegacy(File legacy, String playerName) {
        if (!legacy.exists()) return false;
        Map<String, String> data = loadFromFile(legacy);
        String legacyName = data.get("player.name");
        if (legacyName == null
                || !normalizePlayerKey(legacyName).equals(normalizePlayerKey(playerName))) {
            return false;
        }
        return quarantineFile(legacy);
    }

    private static boolean quarantineFile(File file) {
        File quarantined = new File(file.getParentFile(),
                file.getName() + ".corrupt-" + System.currentTimeMillis());
        try {
            return file.renameTo(quarantined);
        } catch (SecurityException ex) {
            return false;
        }
    }

    public static String getSaveLocationDescription() {
        return getBaseSaveDir().getPath();
    }

    public static String getProfileSaveLocation(String playerName) {
        return getSaveFileForPlayer(playerName).getPath();
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("=", "\\=").replace("\n", "\\n");
    }

    private static String unescape(String s) {
        StringBuilder out = new StringBuilder();
        boolean esc = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (esc) {
                if (c == 'n') out.append('\n');
                else if (c == '=') out.append('=');
                else if (c == '\\') out.append('\\');
                else out.append(c);
                esc = false;
            } else if (c == '\\') {
                esc = true;
            } else {
                out.append(c);
            }
        }
        if (esc) out.append('\\');
        return out.toString();
    }
}
