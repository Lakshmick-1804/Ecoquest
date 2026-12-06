package ui;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Optional image loader for environmental artwork.
 *
 * <p>The frontend is complete without any image files because
 * {@link EcoArt} paints its own vector scenes. If the team drops PNG files in
 * {@code assets/images}, this loader automatically uses them instead:</p>
 *
 * <pre>
 * assets/images/welcome.png
 * assets/images/river.png
 * assets/images/forest.png
 * assets/images/beach.png
 * assets/images/water.png
 * </pre>
 *
 * <p>Images are loaded with {@link ImageIO}, a standard Java API, from the
 * classpath first and then from the project folder. This makes the same code
 * work both from an IDE and from a packaged JAR.</p>
 */
public final class UiAssets {

    private static final Map<String, Image> CACHE = new HashMap<>();
    private static final String[] ROOTS = {
            "assets/images/",
            "src/assets/images/",
            "images/"
    };

    private UiAssets() {
    }

    /**
     * Loads an optional image, returning {@code null} when it is absent.
     *
     * @param fileName file name such as {@code river.png}
     * @return the image, or {@code null} when no image can be found
     */
    public static Image load(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return null;
        }
        String normalized = fileName.trim();
        if (!normalized.contains(".")) {
            normalized = normalized + ".png";
        }
        if (CACHE.containsKey(normalized)) {
            return CACHE.get(normalized);
        }

        Image image = loadFromClasspath("/" + normalized);
        if (image == null) {
            image = loadFromClasspath("/assets/images/" + normalized);
        }
        if (image == null) {
            for (String root : ROOTS) {
                File file = new File(root + normalized);
                if (file.isFile()) {
                    image = read(file);
                    if (image != null) {
                        break;
                    }
                }
            }
        }

        CACHE.put(normalized, image);
        return image;
    }

    private static Image loadFromClasspath(String path) {
        try {
            java.net.URL resource = UiAssets.class.getResource(path);
            if (resource == null) {
                return null;
            }
            BufferedImage image = ImageIO.read(resource);
            return image;
        } catch (IOException ex) {
            return null;
        }
    }

    private static Image read(File file) {
        try {
            return ImageIO.read(file);
        } catch (IOException ex) {
            return null;
        }
    }

    /**
     * Draws an image scaled to cover the whole rectangle, cropping the excess.
     * This keeps artwork from stretching when the window is resized.
     *
     * @param g2     target graphics
     * @param image  source image
     * @param width  target width
     * @param height target height
     * @param arc    corner radius, or 0 for square corners
     */
    public static void drawCover(Graphics2D g2, Image image,
                                 int width, int height, int arc) {
        if (image == null || width <= 0 || height <= 0) {
            return;
        }
        Graphics2D copy = (Graphics2D) g2.create();
        copy.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        copy.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);

        Shape oldClip = copy.getClip();
        if (arc > 0) {
            copy.clip(new RoundRectangle2D.Double(0, 0, width, height, arc, arc));
        }

        double scale = Math.max((double) width / image.getWidth(null),
                (double) height / image.getHeight(null));
        int drawWidth = (int) Math.ceil(image.getWidth(null) * scale);
        int drawHeight = (int) Math.ceil(image.getHeight(null) * scale);
        int x = (width - drawWidth) / 2;
        int y = (height - drawHeight) / 2;
        copy.drawImage(image, x, y, drawWidth, drawHeight, null);

        if (arc > 0) {
            copy.setClip(oldClip);
        }
        copy.dispose();
    }
}
