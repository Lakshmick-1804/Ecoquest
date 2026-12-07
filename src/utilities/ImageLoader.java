package utilities;

import javax.imageio.ImageIO;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads images via Java ImageIO. Returns null when missing so callers can use
 * procedural Graphics2D fallback drawing. This avoids assuming assets exist.
 */
public final class ImageLoader {
    private static final Map<String, BufferedImage> CACHE = new HashMap<String, BufferedImage>();

    private ImageLoader() { }

    public static BufferedImage load(String path) {
        if (path == null || path.trim().isEmpty()) return null;
        if (CACHE.containsKey(path)) return CACHE.get(path);
        BufferedImage img = null;
        try {
            File file = new File(path);
            if (file.exists()) {
                img = ImageIO.read(file);
            } else {
                String cp = path.startsWith("/") ? path : "/" + path;
                InputStream in = ImageLoader.class.getResourceAsStream(cp);
                if (in != null) {
                    try { img = ImageIO.read(in); } finally { in.close(); }
                }
            }
        } catch (IOException | IllegalArgumentException ex) {
            img = null;
        }
        CACHE.put(path, img);
        return img;
    }

    public static Image loadScaled(String path, int w, int h) {
        BufferedImage img = load(path);
        if (img == null) return null;
        return img.getScaledInstance(Math.max(1, w), Math.max(1, h), Image.SCALE_SMOOTH);
    }
}
