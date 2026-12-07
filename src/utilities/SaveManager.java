package utilities;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Simple Java file handling for saving/loading progress (key=value format).
 */
public final class SaveManager {
    private static final String SAVE_DIR = "saves";
    private static final String SAVE_FILE = SAVE_DIR + File.separator + "ecoquest_save.txt";

    private SaveManager() { }

    public static synchronized void save(Map<String, String> data) throws IOException {
        File dir = new File(SAVE_DIR);
        if (!dir.exists()) dir.mkdirs();
        BufferedWriter bw = new BufferedWriter(new FileWriter(SAVE_FILE));
        try {
            for (Map.Entry<String, String> e : data.entrySet()) {
                bw.write(escape(e.getKey()) + "=" + escape(e.getValue()));
                bw.newLine();
            }
        } finally {
            bw.close();
        }
    }

    public static synchronized Map<String, String> load() {
        Map<String, String> map = new HashMap<String, String>();
        File file = new File(SAVE_FILE);
        if (!file.exists()) return map;
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(file));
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

    public static boolean hasSave() {
        return new File(SAVE_FILE).exists();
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
