package ui.components;

import utilities.ImageLoader;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;

/**
 * Displays an environmental illustration.
 *
 * <p>It tries to load an image through {@link ImageLoader} (Java ImageIO). If the
 * image resource is not present, the loader returns a generated Java2D scene so
 * the screen still has a meaningful visual.</p>
 */
@SuppressWarnings({"serial", "this-escape"})
public class IllustrationPanel extends JPanel {

    private String resourcePath;
    private String sceneKey;
    private Image image;

    public IllustrationPanel(String resourcePath, String sceneKey) {
        this.resourcePath = resourcePath;
        this.sceneKey = sceneKey;
        setOpaque(false);
        setPreferredSize(new Dimension(320, 220));
    }

    public void setIllustration(String resourcePath, String sceneKey) {
        this.resourcePath = resourcePath;
        this.sceneKey = sceneKey;
        this.image = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            g2.dispose();
            return;
        }
        if (image == null || image.getWidth(null) != w || image.getHeight(null) != h) {
            image = ImageLoader.loadImage(resourcePath, w, h, sceneKey);
        }
        if (image != null) {
            g2.drawImage(image, 0, 0, w, h, this);
        } else {
            g2.setColor(new Color(220, 235, 220));
            g2.fillRoundRect(0, 0, w, h, 24, 24);
        }
        g2.setColor(new Color(255, 255, 255, 90));
        g2.drawRoundRect(0, 0, w - 1, h - 1, 24, 24);
        g2.dispose();
    }
}
