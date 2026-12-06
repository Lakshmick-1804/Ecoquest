package ui;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * The environmental illustration component.
 *
 * <p>It first tries to load an optional PNG through {@link UiAssets}. If no
 * image file is present it paints a detailed Java2D scene instead, so the UI
 * always has artwork on every machine and in every build.</p>
 */
public class EcoArt extends JComponent {

    public enum Scene {
        WELCOME("welcome.png"),
        RIVER("river.png"),
        FOREST("forest.png"),
        BEACH("beach.png"),
        WATER("water.png");

        private final String asset;

        Scene(String asset) {
            this.asset = asset;
        }
    }

    private Scene scene;
    private int arc;

    public EcoArt(Scene scene) {
        this(scene, 0);
    }

    public EcoArt(Scene scene, int arc) {
        this.scene = scene;
        this.arc = arc;
        setOpaque(false);
    }

    public static Scene sceneForLevel(int levelNumber) {
        switch (levelNumber) {
            case 1:
                return Scene.RIVER;
            case 2:
                return Scene.FOREST;
            case 3:
                return Scene.BEACH;
            case 4:
                return Scene.WATER;
            default:
                return Scene.WELCOME;
        }
    }

    public void setScene(Scene scene) {
        this.scene = scene;
        repaint();
    }

    public void setArc(int arc) {
        this.arc = arc;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);

        Shape clip = g2.getClip();
        if (arc > 0) {
            g2.clip(new RoundRectangle2D.Double(0, 0, width, height, arc, arc));
        }

        Image image = UiAssets.load(scene.asset);
        if (image != null) {
            UiAssets.drawCover(g2, image, width, height, arc);
        } else {
            g2.scale(width / 1000.0, height / 600.0);
            paintScene(g2, scene);
        }

        if (arc > 0) {
            g2.setClip(clip);
        }
        g2.dispose();
    }

    /**
     * Paints one scene in a 1000 x 600 virtual canvas.
     */
    public static void paintScene(Graphics2D g2, Scene scene) {
        switch (scene) {
            case RIVER:
                paintRiver(g2);
                break;
            case FOREST:
                paintForest(g2);
                break;
            case BEACH:
                paintBeach(g2);
                break;
            case WATER:
                paintWater(g2);
                break;
            case WELCOME:
            default:
                paintWelcome(g2);
                break;
        }
    }

    // ------------------------------------------------------------------
    // Scenes
    // ------------------------------------------------------------------

    private static void paintWelcome(Graphics2D g2) {
        sky(g2, new Color(0xEAF7ED), new Color(0xD9F0E3));
        sun(g2, 785, 120, 58, new Color(0xF6C24E));
        cloud(g2, 120, 100, 1.0, 165);
        cloud(g2, 620, 82, 0.72, 120);
        cloud(g2, 410, 160, 0.5, 90);

        farHills(g2, 330, new Color(0xA9D39D), 66, 0);
        farHills(g2, 365, new Color(0x7FBE83), 78, 140);
        farHills(g2, 405, new Color(0x5EA56D), 52, 290);

        // Winding river.
        Path2D river = new Path2D.Double();
        river.moveTo(610, 337);
        river.curveTo(530, 390, 470, 445, 430, 505);
        river.curveTo(392, 558, 330, 590, 300, 620);
        river.lineTo(720, 620);
        river.curveTo(690, 555, 665, 500, 630, 450);
        river.curveTo(600, 397, 580, 362, 610, 337);
        river.closePath();
        g2.setPaint(new GradientPaint(500, 340, new Color(0x74C9D1),
                500, 600, new Color(0x2D8FA6)));
        g2.fill(river);

        // River highlights.
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 6; i++) {
            g2.setColor(new Color(255, 255, 255, 86));
            int y = 395 + i * 36;
            int x = 570 - i * 25;
            g2.drawArc(x, y, 80 + i * 18, 22, 190, 120);
        }

        // Banks and foreground.
        g2.setColor(new Color(0x4F9A5E));
        g2.fill(new Path2D.Double() {{
            moveTo(0, 440);
            curveTo(150, 405, 300, 430, 390, 505);
            curveTo(300, 575, 140, 600, 0, 600);
            closePath();
        }});
        g2.setColor(new Color(0x3B8251));
        g2.fill(new Path2D.Double() {{
            moveTo(1000, 390);
            curveTo(870, 410, 750, 450, 675, 505);
            curveTo(770, 560, 900, 600, 1000, 600);
            closePath();
        }});

        tree(g2, 125, 492, 1.18, new Color(0x2E7D4C), new Color(0x6A4630));
        tree(g2, 235, 520, 0.82, new Color(0x3E9158), new Color(0x6A4630));
        tree(g2, 835, 492, 1.28, new Color(0x2C794A), new Color(0x66432D));
        tree(g2, 925, 532, 0.9, new Color(0x3B8A55), new Color(0x66432D));
        pine(g2, 690, 470, 0.72, new Color(0x256C44));
        pine(g2, 745, 500, 0.52, new Color(0x2D7B4C));

        bridge(g2, 505, 383, 0.72);
        birds(g2, 330, 240, 0.9);
        birds(g2, 730, 210, 0.55);
        reeds(g2, 335, 575, 0.9);
        reeds(g2, 690, 565, 0.8);

        // Soft foreground leaves.
        leafSprig(g2, 35, 570, 1.1, new Color(0x2B7047));
        leafSprig(g2, 960, 585, 0.9, new Color(0x2B7047));
    }

    private static void paintRiver(Graphics2D g2) {
        sky(g2, new Color(0xE8F7F2), new Color(0xDDF2EF));
        sun(g2, 820, 100, 46, new Color(0xF5C458));
        cloud(g2, 145, 92, 0.85, 145);
        cloud(g2, 565, 135, 0.55, 95);

        farHills(g2, 265, new Color(0xA8D7B6), 54, 0);
        farHills(g2, 300, new Color(0x72B887), 64, 180);

        // Water body.
        g2.setPaint(new GradientPaint(500, 300, new Color(0x69C4CE),
                500, 600, new Color(0x267E99)));
        g2.fillRect(0, 300, 1000, 300);
        g2.setColor(new Color(255, 255, 255, 70));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 8; i++) {
            g2.drawArc(50 + i * 110, 340 + (i % 3) * 34, 110, 24, 190, 120);
        }

        // Banks.
        g2.setColor(new Color(0x4B965D));
        g2.fill(new Path2D.Double() {{
            moveTo(0, 300);
            curveTo(100, 320, 190, 350, 225, 600);
            lineTo(0, 600);
            closePath();
        }});
        g2.setColor(new Color(0x3F8552));
        g2.fill(new Path2D.Double() {{
            moveTo(1000, 300);
            curveTo(900, 325, 830, 350, 785, 600);
            lineTo(1000, 600);
            closePath();
        }});

        tree(g2, 75, 365, 0.95, new Color(0x2E7D4C), new Color(0x68462F));
        tree(g2, 925, 375, 1.05, new Color(0x2D7A49), new Color(0x68462F));
        reeds(g2, 230, 540, 1.1);
        reeds(g2, 760, 545, 1.0);

        // Clean-water bubbles.
        g2.setColor(new Color(255, 255, 255, 120));
        g2.fill(new Ellipse2D.Double(525, 390, 20, 20));
        g2.fill(new Ellipse2D.Double(562, 425, 13, 13));
        g2.fill(new Ellipse2D.Double(498, 445, 10, 10));
        g2.fill(new Ellipse2D.Double(598, 375, 8, 8));

        fish(g2, 430, 500, 1.1, new Color(0xF0B44E), new Color(0xD68B2E));
        fish(g2, 620, 535, 0.8, new Color(0xE98A5F), new Color(0xC96943));
        fish(g2, 340, 430, 0.55, new Color(0xF5D37A), new Color(0xD8A43D));

        // A cleaned outflow pipe.
        g2.setColor(new Color(0x77918A));
        g2.fill(new RoundRectangle2D.Double(70, 335, 150, 44, 10, 10));
        g2.setColor(new Color(0x9CB5AA));
        g2.fill(new RoundRectangle2D.Double(215, 343, 18, 28, 5, 5));
        g2.setColor(new Color(0x66BFC7));
        g2.fill(new RoundRectangle2D.Double(232, 370, 8, 42, 4, 4));

        g2.setColor(new Color(0xD9F4E0));
        g2.setFont(UiTheme.TINY_BOLD.deriveFont(15f));
        g2.drawString("CLEAN WATER", 78, 322);
    }

    private static void paintForest(Graphics2D g2) {
        sky(g2, new Color(0xEFF8E9), new Color(0xDCEFD7));
        sun(g2, 800, 98, 48, new Color(0xF7C95E));
        cloud(g2, 150, 110, 0.7, 120);

        farHills(g2, 300, new Color(0x9FC687), 50, 0);
        farHills(g2, 335, new Color(0x6FA768), 70, 120);

        // Sun rays.
        g2.setColor(new Color(255, 239, 170, 55));
        g2.fill(new Path2D.Double() {{
            moveTo(790, 110);
            lineTo(510, 600);
            lineTo(690, 600);
            closePath();
        }});
        g2.fill(new Path2D.Double() {{
            moveTo(820, 120);
            lineTo(790, 600);
            lineTo(940, 600);
            closePath();
        }});

        g2.setColor(new Color(0x447B3C));
        g2.fill(new Path2D.Double() {{
            moveTo(0, 390);
            curveTo(170, 355, 270, 380, 400, 600);
            lineTo(0, 600);
            closePath();
        }});
        g2.setColor(new Color(0x356A34));
        g2.fillRect(0, 520, 1000, 80);
        g2.setColor(new Color(0x2E6131));
        g2.fill(new Path2D.Double() {{
            moveTo(1000, 380);
            curveTo(850, 390, 745, 450, 650, 600);
            lineTo(1000, 600);
            closePath();
        }});

        // Dense woodland, back to front.
        pine(g2, 80, 500, 1.0, new Color(0x27673F));
        pine(g2, 155, 520, 0.7, new Color(0x2F7647));
        pine(g2, 255, 505, 0.9, new Color(0x2A6E43));
        pine(g2, 690, 510, 0.9, new Color(0x286C42));
        pine(g2, 800, 490, 1.18, new Color(0x235F3C));
        pine(g2, 900, 530, 0.77, new Color(0x2D7245));
        tree(g2, 360, 485, 0.6, new Color(0x3D8B4C), new Color(0x70503A));
        tree(g2, 615, 500, 0.66, new Color(0x3A8649), new Color(0x70503A));

        // Sapling with a support stake.
        g2.setColor(new Color(0x8C6444));
        g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(520, 555, 520, 480);
        g2.setColor(new Color(0x4B9C58));
        g2.fill(new Ellipse2D.Double(490, 468, 28, 16));
        g2.fill(new Ellipse2D.Double(520, 455, 30, 17));
        g2.fill(new Ellipse2D.Double(500, 440, 24, 15));
        g2.setColor(new Color(0xB48A62));
        g2.fill(new RoundRectangle2D.Double(505, 540, 30, 8, 3, 3));

        birds(g2, 460, 200, 0.8);
        birds(g2, 610, 160, 0.55);
        leafSprig(g2, 60, 570, 0.95, new Color(0x2D6E40));
        leafSprig(g2, 900, 585, 1.0, new Color(0x2D6E40));
    }

    private static void paintBeach(Graphics2D g2) {
        sky(g2, new Color(0xEAF8FA), new Color(0xD9F1F2));
        sun(g2, 820, 105, 54, new Color(0xF8C34F));
        cloud(g2, 155, 95, 0.8, 150);
        cloud(g2, 575, 135, 0.55, 95);

        // Ocean.
        g2.setPaint(new GradientPaint(500, 270, new Color(0x66C9D1),
                500, 430, new Color(0x268AA9)));
        g2.fillRect(0, 270, 1000, 180);

        // Waves.
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 5; i++) {
            g2.setColor(new Color(255, 255, 255, 105));
            g2.drawArc(40 + i * 190, 285 + (i % 2) * 20, 170, 32, 190, 120);
        }

        // Sand.
        g2.setPaint(new GradientPaint(500, 400, new Color(0xF2DDA9),
                500, 600, new Color(0xE6C781)));
        g2.fill(new Path2D.Double() {{
            moveTo(0, 405);
            curveTo(210, 380, 380, 425, 540, 410);
            curveTo(720, 395, 860, 420, 1000, 395);
            lineTo(1000, 600);
            lineTo(0, 600);
            closePath();
        }});

        // Dune grass.
        g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 12; i++) {
            g2.setColor(new Color(0x4E8D52));
            int x = 720 + i * 19;
            int base = 500 + (i % 4) * 10;
            g2.drawLine(x, base, x - 8, base - 45 - (i % 3) * 12);
            g2.drawLine(x, base, x + 7, base - 38 - (i % 4) * 8);
        }

        // Turtle hatchling.
        turtle(g2, 360, 520, 1.0);

        // Recycling station.
        g2.setColor(new Color(0x2F9463));
        g2.fill(new RoundRectangle2D.Double(175, 430, 66, 86, 10, 10));
        g2.setColor(new Color(0xD9F4E0));
        g2.fill(new RoundRectangle2D.Double(187, 445, 42, 24, 6, 6));
        g2.setColor(new Color(0x2F9463));
        g2.setFont(UiTheme.TINY_BOLD.deriveFont(17f));
        g2.drawString("♻", 196, 465);

        // A few cleaned-up bottles.
        g2.setColor(new Color(0xBFE6ED));
        g2.fill(new RoundRectangle2D.Double(82, 535, 16, 38, 4, 4));
        g2.fill(new RoundRectangle2D.Double(108, 548, 14, 32, 4, 4));
        g2.setColor(new Color(0x87C7D0));
        g2.fill(new RoundRectangle2D.Double(84, 528, 12, 8, 3, 3));

        tree(g2, 910, 470, 1.15, new Color(0x3A8F55), new Color(0x7A5236));
        reeds(g2, 665, 540, 0.8);
        birds(g2, 470, 195, 0.9);
        birds(g2, 675, 170, 0.55);
    }

    private static void paintWater(Graphics2D g2) {
        sky(g2, new Color(0xECF7F5), new Color(0xD9EEF0));
        sun(g2, 795, 105, 50, new Color(0xF6C659));
        cloud(g2, 145, 100, 0.8, 145);
        cloud(g2, 580, 135, 0.55, 95);

        farHills(g2, 285, new Color(0xA0CEAC), 55, 0);
        farHills(g2, 320, new Color(0x6BAE82), 72, 180);

        // Reservoir.
        g2.setPaint(new GradientPaint(500, 310, new Color(0x6CC6D3),
                500, 600, new Color(0x226E92)));
        g2.fillRect(0, 310, 1000, 290);
        g2.setColor(new Color(255, 255, 255, 65));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 7; i++) {
            g2.drawArc(20 + i * 150, 350 + (i % 3) * 35, 140, 28, 190, 120);
        }

        // Green watershed banks.
        g2.setColor(new Color(0x4A925A));
        g2.fill(new Path2D.Double() {{
            moveTo(0, 315);
            curveTo(120, 335, 215, 390, 245, 600);
            lineTo(0, 600);
            closePath();
        }});
        g2.setColor(new Color(0x3F8351));
        g2.fill(new Path2D.Double() {{
            moveTo(1000, 315);
            curveTo(880, 335, 790, 390, 755, 600);
            lineTo(1000, 600);
            closePath();
        }});

        // Dam / pipe infrastructure.
        g2.setColor(new Color(0x7E958D));
        g2.fill(new RoundRectangle2D.Double(430, 320, 170, 38, 8, 8));
        g2.setColor(new Color(0x9DB2A9));
        g2.fill(new RoundRectangle2D.Double(585, 326, 14, 26, 4, 4));
        g2.setColor(new Color(0x6FC8D4));
        g2.fill(new RoundRectangle2D.Double(599, 352, 8, 55, 4, 4));

        // Water droplet emblem.
        droplet(g2, 500, 405, 1.0, new Color(255, 255, 255, 78));

        tree(g2, 90, 400, 0.9, new Color(0x2F7D4B), new Color(0x68462F));
        tree(g2, 915, 405, 0.95, new Color(0x2F7D4B), new Color(0x68462F));
        pine(g2, 205, 445, 0.75, new Color(0x286C44));
        pine(g2, 790, 440, 0.8, new Color(0x286C44));

        // Community garden on the bank.
        for (int i = 0; i < 5; i++) {
            g2.setColor(new Color(0x3E8B4F));
            int x = 640 + i * 38;
            int base = 530 + (i % 2) * 12;
            g2.fill(new Ellipse2D.Double(x, base - 25, 24, 16));
            g2.fill(new Ellipse2D.Double(x + 12, base - 38, 20, 14));
            g2.setColor(new Color(0xB0885E));
            g2.fill(new RoundRectangle2D.Double(x + 7, base - 15, 5, 17, 2, 2));
        }

        birds(g2, 430, 210, 0.8);
        birds(g2, 630, 175, 0.55);
        reeds(g2, 255, 555, 1.0);
        reeds(g2, 740, 555, 0.9);
    }

    // ------------------------------------------------------------------
    // Painting helpers
    // ------------------------------------------------------------------

    private static void sky(Graphics2D g2, Color top, Color bottom) {
        g2.setPaint(new GradientPaint(500, 0, top, 500, 600, bottom));
        g2.fillRect(0, 0, 1000, 600);
    }

    private static void sun(Graphics2D g2, int x, int y, int radius, Color color) {
        g2.setColor(UiTheme.alpha(color, 24));
        g2.fill(new Ellipse2D.Double(x - radius * 2.0, y - radius * 2.0,
                radius * 4.0, radius * 4.0));
        g2.setColor(UiTheme.alpha(color, 40));
        g2.fill(new Ellipse2D.Double(x - radius * 1.4, y - radius * 1.4,
                radius * 2.8, radius * 2.8));
        g2.setColor(color);
        g2.fill(new Ellipse2D.Double(x - radius, y - radius, radius * 2.0, radius * 2.0));
    }

    private static void cloud(Graphics2D g2, int x, int y, double scale, int alpha) {
        g2.setColor(new Color(255, 255, 255, alpha));
        g2.fill(new Ellipse2D.Double(x, y, 96 * scale, 34 * scale));
        g2.fill(new Ellipse2D.Double(x + 20 * scale, y - 15 * scale,
                62 * scale, 42 * scale));
        g2.fill(new Ellipse2D.Double(x + 52 * scale, y + 2 * scale,
                54 * scale, 32 * scale));
    }

    private static void farHills(Graphics2D g2, int baseY, Color color,
                                 int amplitude, int phase) {
        Path2D hill = new Path2D.Double();
        hill.moveTo(0, baseY);
        hill.curveTo(140 + phase, baseY - amplitude,
                260 + phase, baseY - amplitude * 1.2,
                410, baseY - amplitude * 0.3);
        hill.curveTo(560, baseY + amplitude * 0.2,
                650 + phase, baseY - amplitude,
                800, baseY - amplitude * 0.5);
        hill.curveTo(900, baseY - amplitude * 0.2, 950, baseY, 1000, baseY - 10);
        hill.lineTo(1000, 600);
        hill.lineTo(0, 600);
        hill.closePath();
        g2.setColor(color);
        g2.fill(hill);
    }

    private static void tree(Graphics2D g2, int x, int groundY,
                             double scale, Color canopy, Color trunk) {
        g2.setColor(trunk);
        g2.fill(new RoundRectangle2D.Double(x - 6 * scale, groundY - 54 * scale,
                12 * scale, 58 * scale, 4 * scale, 4 * scale));
        g2.setColor(canopy);
        g2.fill(new Ellipse2D.Double(x - 58 * scale, groundY - 145 * scale,
                116 * scale, 96 * scale));
        g2.fill(new Ellipse2D.Double(x - 43 * scale, groundY - 186 * scale,
                86 * scale, 82 * scale));
        g2.fill(new Ellipse2D.Double(x - 75 * scale, groundY - 112 * scale,
                70 * scale, 62 * scale));
        g2.fill(new Ellipse2D.Double(x + 6 * scale, groundY - 118 * scale,
                70 * scale, 62 * scale));
        g2.setColor(UiTheme.alpha(UiTheme.WHITE, 35));
        g2.fill(new Ellipse2D.Double(x - 29 * scale, groundY - 174 * scale,
                30 * scale, 22 * scale));
    }

    private static void pine(Graphics2D g2, int x, int groundY,
                             double scale, Color color) {
        g2.setColor(new Color(0x6A4B32));
        g2.fill(new RoundRectangle2D.Double(x - 4 * scale, groundY - 28 * scale,
                8 * scale, 30 * scale, 3 * scale, 3 * scale));
        g2.setColor(color);
        g2.fill(new Path2D.Double() {{
            moveTo(x, groundY - 138 * scale);
            lineTo(x - 43 * scale, groundY - 54 * scale);
            lineTo(x + 43 * scale, groundY - 54 * scale);
            closePath();
        }});
        g2.fill(new Path2D.Double() {{
            moveTo(x, groundY - 102 * scale);
            lineTo(x - 54 * scale, groundY - 20 * scale);
            lineTo(x + 54 * scale, groundY - 20 * scale);
            closePath();
        }});
    }

    private static void bridge(Graphics2D g2, int x, int y, double scale) {
        g2.setColor(new Color(0x9C744E));
        g2.fill(new RoundRectangle2D.Double(x - 70 * scale, y - 8 * scale,
                140 * scale, 10 * scale, 4, 4));
        g2.setStroke(new BasicStroke((float) (3 * scale),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0x815C3D));
        g2.drawLine(x - 50, y + 2, x - 50, y + 22);
        g2.drawLine(x, y + 2, x, y + 24);
        g2.drawLine(x + 50, y + 2, x + 50, y + 22);
        g2.drawArc(x - 52, y + 5, 104, 22, 200, 140);
    }

    private static void birds(Graphics2D g2, int x, int y, double scale) {
        g2.setStroke(new BasicStroke((float) (2.2 * scale),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0x355D45));
        for (int i = 0; i < 3; i++) {
            int bx = (int) (x + i * 36 * scale);
            int by = (int) (y + (i % 2) * 12 * scale);
            g2.drawArc(bx, by, (int) (22 * scale), (int) (12 * scale), 20, 140);
            g2.drawArc(bx + (int) (16 * scale), by,
                    (int) (22 * scale), (int) (12 * scale), 20, 140);
        }
    }

    private static void reeds(Graphics2D g2, int x, int baseY, double scale) {
        g2.setStroke(new BasicStroke((float) (2.4 * scale),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0x2F7046));
        for (int i = 0; i < 6; i++) {
            int rx = (int) (x + i * 11 * scale);
            int top = (int) (baseY - (48 + (i % 3) * 22) * scale);
            g2.drawLine(rx, baseY, rx + (i % 2 == 0 ? -8 : 8), top);
        }
        g2.setColor(new Color(0x8B6C47));
        g2.fill(new Ellipse2D.Double(x + 20 * scale, baseY - 86 * scale,
                9 * scale, 22 * scale));
    }

    private static void fish(Graphics2D g2, int x, int y, double scale,
                             Color body, Color fin) {
        g2.setColor(body);
        g2.fill(new Ellipse2D.Double(x, y, 66 * scale, 28 * scale));
        g2.setColor(fin);
        g2.fill(new Path2D.Double() {{
            moveTo(x + 62 * scale, y + 14 * scale);
            lineTo(x + 92 * scale, y - 2 * scale);
            lineTo(x + 92 * scale, y + 30 * scale);
            closePath();
        }});
        g2.setColor(UiTheme.PAPER);
        g2.fill(new Ellipse2D.Double(x + 13 * scale, y + 8 * scale,
                4 * scale, 4 * scale));
        g2.setColor(UiTheme.alpha(fin, 180));
        g2.setStroke(new BasicStroke((float) (1.8 * scale)));
        g2.drawArc(x + 20, y + 4, 20, 16, 200, 120);
    }

    private static void turtle(Graphics2D g2, int x, int y, double scale) {
        g2.setColor(new Color(0x3E7B56));
        g2.fill(new Ellipse2D.Double(x, y, 66 * scale, 40 * scale));
        g2.setColor(new Color(0x8FC27D));
        g2.fill(new Ellipse2D.Double(x + 8 * scale, y + 7 * scale,
                50 * scale, 26 * scale));
        g2.setColor(new Color(0x3E7B56));
        g2.fill(new Ellipse2D.Double(x + 52 * scale, y + 5 * scale,
                18 * scale, 16 * scale));
        g2.fill(new Ellipse2D.Double(x - 5 * scale, y + 16 * scale,
                15 * scale, 10 * scale));
        g2.fill(new Ellipse2D.Double(x + 44 * scale, y + 28 * scale,
                16 * scale, 10 * scale));
        g2.fill(new Ellipse2D.Double(x + 19 * scale, y + 28 * scale,
                13 * scale, 9 * scale));
        g2.setColor(UiTheme.INK);
        g2.fill(new Ellipse2D.Double(x + 61 * scale, y + 10 * scale,
                2.6 * scale, 2.6 * scale));
    }

    private static void leafSprig(Graphics2D g2, int x, int y, double scale, Color color) {
        g2.setColor(color);
        g2.fill(new Ellipse2D.Double(x, y - 58 * scale, 50 * scale, 24 * scale));
        g2.fill(new Ellipse2D.Double(x + 30 * scale, y - 30 * scale,
                42 * scale, 20 * scale));
        g2.fill(new Ellipse2D.Double(x - 8 * scale, y - 20 * scale,
                34 * scale, 18 * scale));
        g2.setStroke(new BasicStroke((float) (2.4 * scale),
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(UiTheme.alpha(color, 220));
        g2.drawLine(x + 40, y - 8, x + 8, y - 58);
    }

    private static void droplet(Graphics2D g2, int x, int y, double scale, Color color) {
        g2.setColor(color);
        Path2D drop = new Path2D.Double();
        drop.moveTo(x, y - 70 * scale);
        drop.curveTo(x - 18 * scale, y - 20 * scale,
                x - 62 * scale, y + 18 * scale,
                x - 62 * scale, y + 48 * scale);
        drop.curveTo(x - 62 * scale, y + 84 * scale,
                x + 62 * scale, y + 84 * scale,
                x + 62 * scale, y + 48 * scale);
        drop.curveTo(x + 62 * scale, y + 18 * scale,
                x + 18 * scale, y - 20 * scale,
                x, y - 70 * scale);
        drop.closePath();
        g2.fill(drop);
    }
}
