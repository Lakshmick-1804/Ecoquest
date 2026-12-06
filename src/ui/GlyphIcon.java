package ui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Small, resolution-independent vector icons drawn with Java2D.
 *
 * <p>Using painted glyphs instead of image files keeps the frontend portable
 * and sharp at every scaling level. The same glyphs are used in buttons,
 * statistic cards, level cards and achievement badges.</p>
 */
public final class GlyphIcon implements Icon {

    public enum Glyph {
        LEAF, DROP, STAR, TROPHY, TARGET, BOLT, HEART, LOCK, CHECK,
        PLAY, ARROW_RIGHT, ARROW_LEFT, HOME, BOOK, MAP, USER, MEDAL,
        GLOBE, WAVE, TREE, FISH, RECYCLE, SUN, CLOCK, SPARKLE, X,
        SHIELD, FLAG, FLAME
    }

    private final Glyph glyph;
    private final int size;
    private final Color color;

    public GlyphIcon(Glyph glyph, int size, Color color) {
        this.glyph = glyph;
        this.size = size;
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        paint(g2, glyph, x, y, size, color);
        g2.dispose();
    }

    public static Glyph forAction(String actionId) {
        if (actionId == null) {
            return Glyph.LEAF;
        }
        switch (actionId) {
            case "clean_river":
                return Glyph.WAVE;
            case "plant_trees":
                return Glyph.TREE;
            case "recycle_waste":
                return Glyph.RECYCLE;
            case "save_water":
                return Glyph.DROP;
            default:
                return Glyph.LEAF;
        }
    }

    public static Glyph forLevel(int levelNumber) {
        switch (levelNumber) {
            case 1:
                return Glyph.WAVE;
            case 2:
                return Glyph.TREE;
            case 3:
                return Glyph.FISH;
            case 4:
                return Glyph.DROP;
            default:
                return Glyph.GLOBE;
        }
    }

    /**
     * Paints a glyph in a 24x24 virtual coordinate space.
     *
     * @param graphics target graphics
     * @param glyph    glyph to paint
     * @param x        left edge
     * @param y        top edge
     * @param size     painted size in pixels
     * @param color    icon colour
     */
    public static void paint(Graphics2D graphics, Glyph glyph,
                             double x, double y, double size, Color color) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.scale(size / 24.0, size / 24.0);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (glyph) {
            case LEAF:
                paintLeaf(g2);
                break;
            case DROP:
                paintDrop(g2);
                break;
            case STAR:
                g2.fill(star(12, 12, 10, 4.6, 5));
                break;
            case TROPHY:
                paintTrophy(g2);
                break;
            case TARGET:
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                g2.draw(new Ellipse2D.Double(7.5, 7.5, 9, 9));
                g2.fill(new Ellipse2D.Double(10.5, 10.5, 3, 3));
                break;
            case BOLT:
                Path2D bolt = new Path2D.Double();
                bolt.moveTo(13.5, 2.5);
                bolt.lineTo(5.5, 13.5);
                bolt.lineTo(11.2, 13.5);
                bolt.lineTo(9.8, 21.5);
                bolt.lineTo(18.6, 10.2);
                bolt.lineTo(12.7, 10.2);
                bolt.closePath();
                g2.fill(bolt);
                break;
            case HEART:
                Path2D heart = new Path2D.Double();
                heart.moveTo(12, 20.5);
                heart.curveTo(5.5, 16.2, 3.2, 12.4, 4.5, 8.5);
                heart.curveTo(5.6, 5.1, 9.8, 4.2, 12, 7.2);
                heart.curveTo(14.2, 4.2, 18.4, 5.1, 19.5, 8.5);
                heart.curveTo(20.8, 12.4, 18.5, 16.2, 12, 20.5);
                heart.closePath();
                g2.fill(heart);
                break;
            case LOCK:
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(new Arc2D.Double(7, 3, 10, 12, 0, 180, Arc2D.OPEN));
                g2.fill(new RoundRectangle2D.Double(4.5, 9.5, 15, 11, 3.2, 3.2));
                g2.setColor(UiTheme.PAPER);
                g2.fill(new Ellipse2D.Double(10.6, 12.7, 2.8, 2.8));
                g2.fill(new RoundRectangle2D.Double(11.35, 14.2, 1.3, 3, 0.8, 0.8));
                break;
            case CHECK:
                g2.setStroke(new BasicStroke(2.5f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(4, 12.5, 9.5, 18));
                g2.draw(new Line2D.Double(9.5, 18, 20, 6.5));
                break;
            case PLAY:
                Path2D play = new Path2D.Double();
                play.moveTo(7.5, 4.5);
                play.lineTo(19.5, 12);
                play.lineTo(7.5, 19.5);
                play.closePath();
                g2.fill(play);
                break;
            case ARROW_RIGHT:
                g2.setStroke(new BasicStroke(2.1f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(4, 12, 19.5, 12));
                g2.draw(new Line2D.Double(13, 5.5, 19.5, 12));
                g2.draw(new Line2D.Double(13, 18.5, 19.5, 12));
                break;
            case ARROW_LEFT:
                g2.setStroke(new BasicStroke(2.1f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(20, 12, 4.5, 12));
                g2.draw(new Line2D.Double(11, 5.5, 4.5, 12));
                g2.draw(new Line2D.Double(11, 18.5, 4.5, 12));
                break;
            case HOME:
                g2.setStroke(new BasicStroke(1.9f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(3.5, 11, 12, 3.8));
                g2.draw(new Line2D.Double(12, 3.8, 20.5, 11));
                g2.draw(new Line2D.Double(5.5, 9.2, 5.5, 20.5));
                g2.draw(new Line2D.Double(18.5, 9.2, 18.5, 20.5));
                g2.draw(new Line2D.Double(5.5, 20.5, 18.5, 20.5));
                g2.draw(new RoundRectangle2D.Double(9.5, 14, 5, 6.5, 1.4, 1.4));
                break;
            case BOOK:
                g2.setStroke(new BasicStroke(1.8f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Path2D.Double() {{
                    moveTo(3.5, 5.5);
                    curveTo(6.5, 4.2, 9.8, 4.8, 12, 6.8);
                    lineTo(12, 20);
                    curveTo(9.8, 18, 6.5, 17.5, 3.5, 18.8);
                    closePath();
                }});
                g2.draw(new Path2D.Double() {{
                    moveTo(20.5, 5.5);
                    curveTo(17.5, 4.2, 14.2, 4.8, 12, 6.8);
                    lineTo(12, 20);
                    curveTo(14.2, 18, 17.5, 17.5, 20.5, 18.8);
                    closePath();
                }});
                break;
            case MAP:
                g2.setStroke(new BasicStroke(1.7f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Path2D.Double() {{
                    moveTo(3, 6);
                    lineTo(8.5, 4);
                    lineTo(15.5, 6.2);
                    lineTo(21, 4);
                    lineTo(21, 18);
                    lineTo(15.5, 20.2);
                    lineTo(8.5, 18);
                    lineTo(3, 20);
                    closePath();
                }});
                g2.draw(new Line2D.Double(8.5, 4, 8.5, 18));
                g2.draw(new Line2D.Double(15.5, 6.2, 15.5, 20.2));
                break;
            case USER:
                g2.setStroke(new BasicStroke(1.9f));
                g2.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                g2.draw(new Arc2D.Double(3.5, 12.5, 17, 14, 0, 180, Arc2D.OPEN));
                break;
            case MEDAL:
                g2.setStroke(new BasicStroke(1.7f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(8, 3, 10.5, 8.5));
                g2.draw(new Line2D.Double(16, 3, 13.5, 8.5));
                g2.draw(new Ellipse2D.Double(7, 8, 10, 10));
                g2.fill(star(12, 13, 3.6, 1.7, 5));
                break;
            case GLOBE:
                g2.setStroke(new BasicStroke(1.7f));
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                g2.draw(new Ellipse2D.Double(8, 3.5, 8, 17));
                g2.draw(new Line2D.Double(3.5, 12, 20.5, 12));
                g2.draw(new Arc2D.Double(3.5, 6.5, 17, 11, 0, 180, Arc2D.OPEN));
                break;
            case WAVE:
                paintWave(g2, 4, 9);
                paintWave(g2, 4, 15);
                break;
            case TREE:
                g2.fill(new RoundRectangle2D.Double(10.8, 14, 2.4, 7, 1, 1));
                g2.fill(new Path2D.Double() {{
                    moveTo(12, 2.5);
                    lineTo(5.5, 11);
                    lineTo(18.5, 11);
                    closePath();
                }});
                g2.fill(new Path2D.Double() {{
                    moveTo(12, 7);
                    lineTo(4.5, 16);
                    lineTo(19.5, 16);
                    closePath();
                }});
                break;
            case FISH:
                g2.setStroke(new BasicStroke(1.8f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Double(3.5, 7, 14, 10));
                g2.draw(new Path2D.Double() {{
                    moveTo(17.5, 12);
                    lineTo(22.5, 7.5);
                    lineTo(22.5, 16.5);
                    closePath();
                }});
                g2.fill(new Ellipse2D.Double(7.5, 10, 1.8, 1.8));
                break;
            case RECYCLE:
                paintRecycle(g2);
                break;
            case SUN:
                g2.fill(new Ellipse2D.Double(8.5, 8.5, 7, 7));
                g2.setStroke(new BasicStroke(1.6f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 8; i++) {
                    double angle = Math.PI * 2 * i / 8.0;
                    double x1 = 12 + Math.cos(angle) * 7.5;
                    double y1 = 12 + Math.sin(angle) * 7.5;
                    double x2 = 12 + Math.cos(angle) * 10.5;
                    double y2 = 12 + Math.sin(angle) * 10.5;
                    g2.draw(new Line2D.Double(x1, y1, x2, y2));
                }
                break;
            case CLOCK:
                g2.setStroke(new BasicStroke(1.8f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                g2.draw(new Line2D.Double(12, 7, 12, 12.5));
                g2.draw(new Line2D.Double(12, 12.5, 16, 14.5));
                break;
            case SPARKLE:
                g2.fill(star(12, 12, 10, 2.2, 4));
                break;
            case X:
                g2.setStroke(new BasicStroke(2.2f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(6, 6, 18, 18));
                g2.draw(new Line2D.Double(18, 6, 6, 18));
                break;
            case SHIELD:
                g2.setStroke(new BasicStroke(1.8f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Path2D.Double() {{
                    moveTo(12, 2.5);
                    lineTo(20, 5.5);
                    lineTo(19, 14);
                    curveTo(18, 18, 15, 20.2, 12, 21.5);
                    curveTo(9, 20.2, 6, 18, 5, 14);
                    lineTo(4, 5.5);
                    closePath();
                }});
                g2.draw(new Line2D.Double(8.5, 12, 11, 14.5));
                g2.draw(new Line2D.Double(11, 14.5, 16, 8.5));
                break;
            case FLAG:
                g2.setStroke(new BasicStroke(1.9f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(6, 3, 6, 21));
                g2.fill(new Path2D.Double() {{
                    moveTo(6, 3.5);
                    lineTo(19.5, 7.2);
                    lineTo(6, 12);
                    closePath();
                }});
                break;
            case FLAME:
                Path2D flame = new Path2D.Double();
                flame.moveTo(12, 2.5);
                flame.curveTo(13.8, 6.2, 17.4, 8.4, 17.4, 13.4);
                flame.curveTo(17.4, 18.1, 15, 21.5, 12, 21.5);
                flame.curveTo(9, 21.5, 6.6, 18.1, 6.6, 13.4);
                flame.curveTo(6.6, 10.2, 8.5, 8.1, 9.6, 6.2);
                flame.curveTo(10.4, 8.6, 11.4, 9.8, 12, 10.6);
                flame.curveTo(12.5, 8.4, 12.3, 5.2, 12, 2.5);
                flame.closePath();
                g2.fill(flame);
                g2.setColor(UiTheme.PAPER);
                g2.fill(new Ellipse2D.Double(10.1, 14.2, 3.8, 5.2));
                break;
            default:
                g2.fill(new Ellipse2D.Double(8, 8, 8, 8));
                break;
        }
        g2.dispose();
    }

    private static void paintLeaf(Graphics2D g2) {
        Path2D leaf = new Path2D.Double();
        leaf.moveTo(4.2, 19.4);
        leaf.curveTo(5.4, 9.8, 11.2, 3.3, 20.3, 4.1);
        leaf.curveTo(20.6, 13.4, 14.3, 19.8, 4.2, 19.4);
        leaf.closePath();
        g2.fill(leaf);
        g2.setStroke(new BasicStroke(1.7f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(5.5, 18.2, 18.6, 5.4));
        g2.draw(new Line2D.Double(5.5, 18.2, 2.5, 21.2));
    }

    private static void paintDrop(Graphics2D g2) {
        Path2D drop = new Path2D.Double();
        drop.moveTo(12, 2.5);
        drop.curveTo(10.2, 6.8, 5.2, 10.9, 5.2, 15.1);
        drop.curveTo(5.2, 19.2, 8.3, 21.5, 12, 21.5);
        drop.curveTo(15.7, 21.5, 18.8, 19.2, 18.8, 15.1);
        drop.curveTo(18.8, 10.9, 13.8, 6.8, 12, 2.5);
        drop.closePath();
        g2.fill(drop);
        g2.setColor(UiTheme.PAPER);
        g2.setStroke(new BasicStroke(1.4f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(8.4, 12.5, 4.2, 5.2, 210, 110, Arc2D.OPEN));
    }

    private static void paintTrophy(Graphics2D g2) {
        g2.setStroke(new BasicStroke(1.8f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D cup = new Path2D.Double();
        cup.moveTo(7, 3.5);
        cup.lineTo(17, 3.5);
        cup.lineTo(16.2, 10.2);
        cup.curveTo(15.8, 14.1, 13.9, 15.8, 12, 15.8);
        cup.curveTo(10.1, 15.8, 8.2, 14.1, 7.8, 10.2);
        cup.closePath();
        g2.draw(cup);
        g2.draw(new Arc2D.Double(3.3, 5, 5.2, 6.2, 90, 180, Arc2D.OPEN));
        g2.draw(new Arc2D.Double(15.5, 5, 5.2, 6.2, 270, 180, Arc2D.OPEN));
        g2.draw(new Line2D.Double(12, 15.8, 12, 18.5));
        g2.draw(new Line2D.Double(8, 21, 16, 21));
        g2.draw(new Line2D.Double(9.5, 18.5, 14.5, 18.5));
    }

    private static void paintWave(Graphics2D g2, double startX, double y) {
        Path2D wave = new Path2D.Double();
        wave.moveTo(startX, y);
        wave.curveTo(startX + 3.5, y - 4, startX + 6.5, y + 4, startX + 10, y);
        wave.curveTo(startX + 13.5, y - 4, startX + 16.5, y + 4, startX + 20, y);
        g2.setStroke(new BasicStroke(1.9f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(wave);
    }

    private static void paintRecycle(Graphics2D g2) {
        g2.setStroke(new BasicStroke(1.7f,
                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(8.8, 14.8, 12, 3.6));
        g2.draw(new Line2D.Double(12, 3.6, 15.5, 9.6));
        g2.draw(new Line2D.Double(15.5, 9.6, 18.9, 14.8));
        g2.draw(new Line2D.Double(18.9, 14.8, 21.2, 10.8));
        g2.draw(new Line2D.Double(18.9, 14.8, 12.6, 14.8));
        g2.draw(new Line2D.Double(3.1, 14.8, 8.8, 14.8));
        g2.draw(new Line2D.Double(3.1, 14.8, 5.4, 18.9));
        g2.draw(new Line2D.Double(3.1, 14.8, 5.6, 10.7));
        g2.draw(new Line2D.Double(5.6, 10.7, 8.8, 14.8));
        g2.draw(new Line2D.Double(8.2, 20.3, 18.5, 20.3));
        g2.draw(new Line2D.Double(18.5, 20.3, 16.2, 16.2));
        g2.draw(new Line2D.Double(18.5, 20.3, 20.7, 16.2));
    }

    private static Path2D star(double cx, double cy,
                               double outer, double inner, int points) {
        Path2D path = new Path2D.Double();
        for (int i = 0; i < points * 2; i++) {
            double radius = (i % 2 == 0) ? outer : inner;
            double angle = -Math.PI / 2 + Math.PI * i / points;
            double x = cx + Math.cos(angle) * radius;
            double y = cy + Math.sin(angle) * radius;
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.closePath();
        return path;
    }
}
