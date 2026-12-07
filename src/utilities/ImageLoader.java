package utilities;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Loads images using Java's built-in {@link ImageIO} and provides safe
 * programmatic fallback illustrations.
 *
 * <p>The frontend can call {@link #loadImage(String, int, int)} with a classpath
 * resource path (for example "/images/river.png"). If the resource is not
 * available yet, a themed fallback illustration is generated so the UI still
 * looks complete and never crashes because of a missing image file.</p>
 */
public final class ImageLoader {

    private ImageLoader() {
    }

    /**
     * Loads an image from the classpath.
     *
     * @param resourcePath classpath resource path, e.g. "/images/forest.png"
     * @return the loaded image, or {@code null} when not found/readable
     */
    public static BufferedImage loadImage(String resourcePath) {
        if (resourcePath == null || resourcePath.trim().isEmpty()) {
            return null;
        }
        String path = resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
        try (InputStream in = ImageLoader.class.getResourceAsStream(path)) {
            if (in == null) {
                return null;
            }
            return ImageIO.read(in);
        } catch (IOException | IllegalArgumentException ex) {
            return null;
        }
    }

    /**
     * Loads and scales an image. Falls back to a generated scene when missing.
     */
    public static Image loadImage(String resourcePath, int width, int height, String fallbackScene) {
        BufferedImage image = loadImage(resourcePath);
        if (image != null) {
            return image.getScaledInstance(Math.max(1, width), Math.max(1, height), Image.SCALE_SMOOTH);
        }
        return createSceneIllustration(fallbackScene, Math.max(1, width), Math.max(1, height));
    }

    /**
     * Creates a simple environmental illustration using Java2D. This is used as
     * a dependable fallback when image assets are not packaged yet.
     */
    public static BufferedImage createSceneIllustration(String scene, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        String key = scene == null ? "" : scene.toLowerCase();
        Color skyTop = new Color(183, 228, 247);
        Color skyBottom = new Color(232, 248, 236);
        if (key.contains("forest")) {
            skyTop = new Color(176, 223, 204);
            skyBottom = new Color(235, 247, 228);
        } else if (key.contains("beach") || key.contains("plastic")) {
            skyTop = new Color(170, 225, 245);
            skyBottom = new Color(255, 246, 224);
        } else if (key.contains("water")) {
            skyTop = new Color(160, 216, 242);
            skyBottom = new Color(220, 244, 255);
        } else if (key.contains("welcome") || key.contains("nature")) {
            skyTop = new Color(180, 227, 202);
            skyBottom = new Color(244, 250, 236);
        }

        g.setPaint(new GradientPaint(0, 0, skyTop, 0, height, skyBottom));
        g.fillRect(0, 0, width, height);

        // Ground / water base.
        if (key.contains("river")) {
            drawRiverScene(g, width, height);
        } else if (key.contains("forest")) {
            drawForestScene(g, width, height);
        } else if (key.contains("beach") || key.contains("plastic")) {
            drawBeachScene(g, width, height);
        } else if (key.contains("water")) {
            drawWaterScene(g, width, height);
        } else {
            drawNatureScene(g, width, height);
        }

        // Soft border.
        g.setColor(new Color(255, 255, 255, 120));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(1, 1, width - 3, height - 3, 24, 24);
        g.dispose();
        return image;
    }

    private static void drawRiverScene(Graphics2D g, int w, int h) {
        drawHills(g, w, h, new Color(86, 150, 92));
        g.setColor(new Color(90, 176, 214));
        int[] xs = {0, w / 4, w / 2, (int) (w * 0.75), w, w, 0};
        int[] ys = {(int) (h * 0.72), (int) (h * 0.62), (int) (h * 0.70), (int) (h * 0.58), (int) (h * 0.66), h, h};
        g.fillPolygon(xs, ys, xs.length);
        g.setColor(new Color(210, 242, 255, 170));
        g.setStroke(new BasicStroke(3f));
        g.drawArc(w / 8, (int) (h * 0.68), w / 5, h / 10, 20, 120);
        g.drawArc(w / 2, (int) (h * 0.63), w / 4, h / 10, 20, 120);
        drawTree(g, (int) (w * 0.12), (int) (h * 0.58), (int) (h * 0.22), new Color(53, 120, 70));
        drawTree(g, (int) (w * 0.82), (int) (h * 0.56), (int) (h * 0.24), new Color(44, 110, 64));
        drawFish(g, (int) (w * 0.45), (int) (h * 0.78), w / 10);
        drawSun(g, w - w / 6, h / 6, w / 12);
    }

    private static void drawForestScene(Graphics2D g, int w, int h) {
        g.setColor(new Color(121, 168, 96));
        g.fillRect(0, (int) (h * 0.65), w, h);
        drawHills(g, w, h, new Color(72, 126, 74));
        int baseY = (int) (h * 0.72);
        int[] xs = {w / 10, w / 4, (int) (w * 0.42), (int) (w * 0.60), (int) (w * 0.78), (int) (w * 0.90)};
        int[] sizes = {h / 3, h / 4, (int) (h * 0.35), h / 4, (int) (h * 0.32), h / 5};
        Color[] greens = {new Color(34, 96, 58), new Color(56, 132, 74), new Color(43, 115, 64), new Color(66, 145, 82), new Color(38, 102, 60), new Color(73, 150, 88)};
        for (int i = 0; i < xs.length; i++) {
            drawTree(g, xs[i], baseY, sizes[i], greens[i]);
        }
        drawBird(g, (int) (w * 0.65), (int) (h * 0.22), w / 16);
        drawSun(g, w / 7, h / 6, w / 14);
    }

    private static void drawBeachScene(Graphics2D g, int w, int h) {
        g.setColor(new Color(72, 166, 210));
        g.fillRect(0, (int) (h * 0.45), w, h);
        g.setColor(new Color(239, 225, 181));
        g.fillRoundRect(-20, (int) (h * 0.66), w + 40, h, 60, 60);
        g.setColor(new Color(255, 255, 255, 140));
        g.setStroke(new BasicStroke(3f));
        for (int i = 0; i < 4; i++) {
            int y = (int) (h * 0.58) + i * h / 18;
            g.drawArc(-w / 8, y, w + w / 4, h / 10, 0, 180);
        }
        drawPalm(g, (int) (w * 0.82), (int) (h * 0.74), (int) (h * 0.40));
        drawShell(g, (int) (w * 0.25), (int) (h * 0.82), w / 16);
        drawRecycle(g, (int) (w * 0.45), (int) (h * 0.78), w / 12);
        drawSun(g, w / 6, h / 5, w / 12);
    }

    private static void drawWaterScene(Graphics2D g, int w, int h) {
        g.setColor(new Color(74, 158, 201));
        g.fillRect(0, (int) (h * 0.52), w, h);
        g.setColor(new Color(104, 169, 116));
        g.fillRect(0, (int) (h * 0.72), w, h / 3);
        g.setColor(new Color(255, 255, 255, 120));
        g.setStroke(new BasicStroke(3f));
        for (int i = 0; i < 5; i++) {
            g.drawArc(w / 10 + i * w / 8, (int) (h * 0.58) + (i % 2) * 12, w / 8, h / 14, 10, 160);
        }
        drawDrop(g, (int) (w * 0.72), (int) (h * 0.28), w / 10, (int) (h * 0.22));
        drawHills(g, w, h, new Color(89, 145, 90));
        drawSun(g, w / 7, h / 6, w / 14);
    }

    private static void drawNatureScene(Graphics2D g, int w, int h) {
        drawHills(g, w, h, new Color(95, 162, 96));
        g.setColor(new Color(130, 190, 110));
        g.fillRect(0, (int) (h * 0.72), w, h / 3);
        drawTree(g, (int) (w * 0.18), (int) (h * 0.72), (int) (h * 0.30), new Color(48, 120, 68));
        drawTree(g, (int) (w * 0.76), (int) (h * 0.72), (int) (h * 0.24), new Color(60, 138, 78));
        drawLeaf(g, (int) (w * 0.48), (int) (h * 0.45), w / 6, h / 4);
        drawSun(g, (int) (w * 0.78), h / 5, w / 12);
    }

    private static void drawHills(Graphics2D g, int w, int h, Color color) {
        g.setColor(color);
        g.fillOval(-w / 6, (int) (h * 0.60), w / 2, h / 2);
        g.fillOval(w / 5, (int) (h * 0.55), w / 2, h / 2);
        g.fillOval((int) (w * 0.55), (int) (h * 0.60), w / 2, h / 2);
    }

    private static void drawTree(Graphics2D g, int x, int baseY, int size, Color green) {
        int trunkW = Math.max(8, size / 6);
        int trunkH = Math.max(16, size / 2);
        g.setColor(new Color(110, 72, 45));
        g.fillRoundRect(x - trunkW / 2, baseY - trunkH, trunkW, trunkH, 6, 6);
        g.setColor(green);
        g.fillOval(x - size / 2, baseY - trunkH - size / 2, size, (int) (size * 0.75));
        g.fillOval(x - size / 3, baseY - trunkH - (int) (size * 0.75), (int) (size * 0.7), (int) (size * 0.7));
        g.fillOval(x - size / 6, baseY - trunkH - size / 2, size / 2, (int) (size * 0.75));
    }

    private static void drawSun(Graphics2D g, int x, int y, int r) {
        g.setColor(new Color(255, 221, 120));
        g.fillOval(x - r, y - r, r * 2, r * 2);
        g.setColor(new Color(255, 244, 190));
        g.fillOval(x - r / 2, y - r / 2, r, r);
    }

    private static void drawFish(Graphics2D g, int x, int y, int size) {
        g.setColor(new Color(255, 173, 96));
        g.fillOval(x, y, size, size / 2);
        int[] tx = {x + size, x + size + size / 3, x + size};
        int[] ty = {y + size / 8, y + size / 4, y + (int) (size * 0.4)};
        g.fillPolygon(tx, ty, 3);
        g.setColor(Color.WHITE);
        g.fillOval(x + size / 6, y + size / 8, Math.max(3, size / 8), Math.max(3, size / 8));
    }

    private static void drawBird(Graphics2D g, int x, int y, int size) {
        g.setColor(new Color(70, 90, 80));
        g.setStroke(new BasicStroke(2f));
        g.drawArc(x, y, size, size / 2, 20, 140);
        g.drawArc(x + size / 2, y, size, size / 2, 20, 140);
    }

    private static void drawPalm(Graphics2D g, int x, int baseY, int height) {
        g.setColor(new Color(140, 98, 58));
        g.setStroke(new BasicStroke(Math.max(4, height / 12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x, baseY, x - height / 8, baseY - height);
        g.setStroke(new BasicStroke(3f));
        g.setColor(new Color(63, 148, 78));
        for (int i = -2; i <= 2; i++) {
            g.drawArc(x - height / 8 + i * 12 - height / 5, baseY - height - 10, height / 2, height / 4, 20, 140);
        }
    }

    private static void drawShell(Graphics2D g, int x, int y, int size) {
        g.setColor(new Color(255, 236, 214));
        g.fillArc(x, y, size, size, 0, 180);
        g.setColor(new Color(222, 190, 160));
        g.drawArc(x, y, size, size, 0, 180);
        for (int i = 1; i < 4; i++) {
            g.drawLine(x + size / 2, y + size / 2, x + (i * size / 4), y);
        }
    }

    private static void drawRecycle(Graphics2D g, int x, int y, int size) {
        g.setColor(new Color(67, 148, 96));
        g.setStroke(new BasicStroke(3f));
        g.drawArc(x, y, size, size, 30, 80);
        g.drawArc(x, y, size, size, 150, 80);
        g.drawArc(x, y, size, size, 270, 80);
        g.setFont(new Font("Segoe UI", Font.BOLD, Math.max(10, size / 2)));
        g.drawString("♻", x + size / 4, y + (int) (size * 0.72));
    }

    private static void drawDrop(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(84, 170, 220));
        int[] xs = {x + w / 2, x + w, x + w / 2, x};
        int[] ys = {y, y + h / 2, y + h, y + h / 2};
        g.fillPolygon(xs, ys, 4);
        g.fillOval(x, y + h / 3, w, (int) (w * 0.9));
        g.setColor(new Color(220, 245, 255, 180));
        g.fillOval(x + w / 4, y + h / 2, w / 5, w / 3);
    }

    private static void drawLeaf(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(73, 156, 88));
        g.fillArc(x - w / 2, y - h / 2, w, h, 20, 160);
        g.fillArc(x - w / 2, y - h / 2, w, h, 200, 160);
        g.setColor(new Color(220, 245, 220));
        g.setStroke(new BasicStroke(2f));
        g.drawLine(x - w / 2 + 8, y, x + w / 2 - 8, y);
    }
}
