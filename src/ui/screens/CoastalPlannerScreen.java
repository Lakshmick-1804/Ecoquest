package ui.screens;

import missions.MissionResult;
import ocean.CoastalBoard;
import ocean.CoastalMeasure;
import ocean.CoastalZone;
import ui.EcoQuestFrame;
import ui.components.EcoButton;
import utilities.EcoTheme;

import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.List;

/**
 * Coastal Guardians: a calm, untimed coastal protection planning puzzle.
 *
 * The player picks a protection measure and places it on the coastal zone it
 * solves. A limited budget forces a real choice about which zone to leave for
 * another day. There is no map movement, inventory, timer or failure state.
 */
public class CoastalPlannerScreen extends BaseScreen {
    private static final int MAP_X = 24;
    private static final int MAP_Y = 128;
    private static final int MAP_W = 636;
    private static final int MAP_H = 398;

    private static final int CARD_W = 190;
    private static final int CARD_H = 174;
    private static final int CARD_GAP_X = 14;
    private static final int CARD_GAP_Y = 14;
    private static final int CARD_START_X = MAP_X + 18;
    private static final int CARD_START_Y = MAP_Y + 34;

    private static final int INFO_X = 676;
    private static final int INFO_Y = 128;
    private static final int INFO_W = 300;
    private static final int INFO_H = 398;

    private static final int PALETTE_X = 24;
    private static final int PALETTE_Y = 540;
    private static final int PALETTE_W = 952;
    private static final int PALETTE_H = 76;

    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 10);
    private static final Font SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 10);

    private final CoastalBoard board = new CoastalBoard();
    private CoastalMeasure selectedMeasure = CoastalMeasure.DUNE_FENCE;
    private int hoverZone = -1;
    private int hoverPalette = -1;

    public CoastalPlannerScreen(final EcoQuestFrame frame) {
        super(frame);

        EcoButton reset = new EcoButton("Reset Plan", EcoButton.Style.SECONDARY);
        reset.setBounds(24, 646, 132, 42);
        reset.setFont(new Font("Segoe UI", Font.BOLD, 13));
        reset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                board.reset();
                hoverZone = -1;
                repaint();
            }
        });
        add(reset);

        EcoButton world = new EcoButton("World Map", EcoButton.Style.SECONDARY);
        world.setBounds(166, 646, 132, 42);
        world.setFont(new Font("Segoe UI", Font.BOLD, 13));
        world.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.goToWorldMap();
            }
        });
        add(world);

        EcoButton submit = new EcoButton("Submit Plan");
        submit.setBounds(816, 646, 160, 42);
        submit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                submitPlan();
            }
        });
        add(submit);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleClick(toDesignX(e.getX()), toDesignY(e.getY()), SwingUtilities.isRightMouseButton(e));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverZone = -1;
                hoverPalette = -1;
                repaint();
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateHover(toDesignX(e.getX()), toDesignY(e.getY()));
            }
        });
    }

    public void startGame() {
        board.reset();
        selectedMeasure = CoastalMeasure.DUNE_FENCE;
        hoverZone = -1;
        hoverPalette = -1;
        repaint();
    }

    public void restartDirect() {
        startGame();
    }

    public boolean isTimerRunning() {
        return false;
    }

    public CoastalBoard getBoard() {
        return board;
    }

    @Override
    public void onShow() {
        repaint();
    }

    private void submitPlan() {
        if (board.isGoalMet()) {
            int score = board.getScore();
            String summary = "Protected " + board.getProtectedCount() + " of " + board.getZoneCount()
                    + " coastal zones with " + board.getRemainingBudget()
                    + " budget left. Coastal health reached " + board.getHealth() + "%.";
            frame.handleCoastalMissionEnd(new MissionResult("Coastal Guardians", true, score,
                    board.getEcoPoints(), board.getHealth(), summary));
            return;
        }
        board.submit();
        repaint();
    }

    private void handleClick(int x, int y, boolean rightClick) {
        int palette = paletteIndexAt(x, y);
        if (palette >= 0) {
            selectedMeasure = CoastalMeasure.values()[palette];
            board.setMessage("Selected " + selectedMeasure.getLabel() + " (" + selectedMeasure.getCost()
                    + " budget, +" + selectedMeasure.getHealth() + " health). Choose a matching zone.");
            repaint();
            return;
        }
        int zone = zoneIndexAt(x, y);
        if (zone < 0) return;
        if (rightClick) {
            board.remove(zone);
        } else {
            board.place(selectedMeasure, zone);
        }
        hoverZone = zone;
        repaint();
    }

    private void updateHover(int x, int y) {
        int zone = zoneIndexAt(x, y);
        int palette = paletteIndexAt(x, y);
        if (zone != hoverZone || palette != hoverPalette) {
            hoverZone = zone;
            hoverPalette = palette;
            repaint();
        }
    }

    private int zoneIndexAt(int x, int y) {
        for (int i = 0; i < board.getZoneCount(); i++) {
            if (zoneBounds(i).contains(x, y)) return i;
        }
        return -1;
    }

    private java.awt.Rectangle zoneBounds(int index) {
        int col = index % 3;
        int row = index / 3;
        int x = CARD_START_X + col * (CARD_W + CARD_GAP_X);
        int y = CARD_START_Y + row * (CARD_H + CARD_GAP_Y);
        return new java.awt.Rectangle(x, y, CARD_W, CARD_H);
    }

    private int paletteIndexAt(int x, int y) {
        if (y < PALETTE_Y + 7 || y > PALETTE_Y + PALETTE_H - 7) return -1;
        int gap = 6;
        int pad = 8;
        int chipW = (PALETTE_W - pad * 2 - gap * 6) / 7;
        for (int i = 0; i < 7; i++) {
            int cx = PALETTE_X + pad + i * (chipW + gap);
            if (x >= cx && x <= cx + chipW) return i;
        }
        return -1;
    }

    @Override
    protected void paintDesign(Graphics2D g) {
        drawHeader(g);
        drawMap(g);
        drawInfoPanel(g);
        drawPalette(g);
        drawMessage(g);
    }

    private void drawHeader(Graphics2D g) {
        drawTitle(g, "Coastal Guardians", 40, 58, EcoTheme.H1, EcoTheme.FOREST_DARK);
        g.setFont(EcoTheme.SMALL);
        g.setColor(new Color(42, 74, 54));
        g.drawString("Plan a coastal protection budget - protect the most vulnerable zones.",
                42, 86);

        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String chip = "NO TIME LIMIT";
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(chip) + 26;
        int x = 960 - w;
        g.setColor(new Color(58, 140, 82, 38));
        g.fillRoundRect(x, 42, w, 26, 13, 13);
        g.setColor(new Color(48, 124, 74));
        g.drawRoundRect(x, 42, w, 26, 13, 13);
        g.drawString(chip, x + 13, 60);
    }

    private void drawMap(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 35));
        g.fillRoundRect(MAP_X + 3, MAP_Y + 4, MAP_W, MAP_H, 18, 18);
        g.setPaint(new GradientPaint(0, MAP_Y, new Color(210, 238, 247),
                0, MAP_Y + MAP_H, new Color(234, 246, 238)));
        g.fillRoundRect(MAP_X, MAP_Y, MAP_W, MAP_H, 18, 18);
        g.setColor(new Color(118, 172, 180));
        g.drawRoundRect(MAP_X, MAP_Y, MAP_W, MAP_H, 18, 18);

        // Stylised water and shoreline behind the zone cards.
        g.setColor(new Color(118, 194, 224, 120));
        g.fillRoundRect(MAP_X + 12, MAP_Y + 12, MAP_W - 24, MAP_H - 24, 14, 14);
        g.setColor(new Color(232, 216, 166, 160));
        g.fillOval(MAP_X + MAP_W - 190, MAP_Y + 26, 270, 120);
        g.setColor(new Color(94, 170, 214, 70));
        g.setStroke(new BasicStroke(1.4f));
        for (int i = 0; i < 4; i++) {
            g.drawArc(MAP_X + 34 + i * 140, MAP_Y + 300, 100, 26, 12, 150);
        }
        g.setStroke(new BasicStroke(1f));

        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(new Color(30, 86, 102));
        g.drawString("COASTAL PLANNING MAP", MAP_X + 20, MAP_Y + 23);
        g.setFont(SMALL);
        g.setColor(new Color(60, 104, 112));
        g.drawString("Left-click a zone to place the selected measure. Right-click to remove.",
                MAP_X + 200, MAP_Y + 23);

        List<CoastalZone> zones = board.getZones();
        for (int i = 0; i < zones.size(); i++) {
            drawZoneCard(g, zones.get(i), i, zoneBounds(i));
        }
    }

    private void drawZoneCard(Graphics2D g, CoastalZone zone, int index, java.awt.Rectangle r) {
        boolean hover = index == hoverZone;
        boolean protectedZone = zone.isProtected();
        Color riskColor = riskColor(zone.getRisk());

        g.setColor(new Color(0, 0, 0, 28));
        g.fillRoundRect(r.x + 2, r.y + 3, r.width, r.height, 12, 12);
        g.setColor(protectedZone ? new Color(238, 249, 232) : new Color(255, 253, 246));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        g.setColor(protectedZone ? new Color(86, 160, 92)
                : hover ? new Color(206, 142, 74) : new Color(190, 202, 188));
        g.setStroke(new BasicStroke(protectedZone || hover ? 2.2f : 1.1f));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        g.setStroke(new BasicStroke(1f));

        g.setColor(new Color(riskColor.getRed(), riskColor.getGreen(), riskColor.getBlue(), protectedZone ? 40 : 30));
        g.fillRoundRect(r.x, r.y, r.width, 34, 12, 12);
        g.setColor(riskColor);
        g.fillOval(r.x + 10, r.y + 8, 20, 20);
        g.setColor(Color.WHITE);
        if (protectedZone) {
            g.setStroke(new BasicStroke(2f));
            g.drawPolyline(new int[] {r.x + 15, r.x + 19, r.x + 25},
                    new int[] {r.y + 18, r.y + 22, r.y + 14}, 3);
            g.setStroke(new BasicStroke(1f));
        } else {
            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.drawString("!", r.x + 18, r.y + 23);
        }

        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(new Color(36, 62, 44));
        g.drawString(fit(zone.getName(), g.getFontMetrics(), r.width - 48), r.x + 38, r.y + 21);
        g.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g.setColor(riskColor.darker());
        g.drawString(zone.getRisk().toUpperCase(), r.x + 38, r.y + 32);

        g.setFont(SMALL);
        g.setColor(new Color(72, 88, 76));
        drawWrapped(g, zone.getDescription(), r.x + 12, r.y + 46, r.width - 24, 12, 2);

        g.setColor(new Color(218, 228, 216));
        g.drawLine(r.x + 12, r.y + 78, r.x + r.width - 12, r.y + 78);

        g.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g.setColor(new Color(92, 104, 90));
        g.drawString("WORKS HERE", r.x + 12, r.y + 94);
        g.setFont(SMALL);
        g.setColor(new Color(52, 84, 62));
        drawWrapped(g, zone.getAcceptedLabels(), r.x + 12, r.y + 103, r.width - 24, 11, 2);

        if (protectedZone) {
            CoastalMeasure placed = zone.getPlacedMeasure();
            g.setColor(new Color(64, 136, 78));
            g.fillRoundRect(r.x + 10, r.y + r.height - 32, r.width - 20, 22, 8, 8);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(1.8f));
            g.drawPolyline(new int[] {r.x + 16, r.x + 19, r.x + 24},
                    new int[] {r.y + r.height - 21, r.y + r.height - 18, r.y + r.height - 25}, 3);
            g.setStroke(new BasicStroke(1f));
            g.setFont(new Font("Segoe UI", Font.BOLD, 9));
            g.drawString(fit(placed.getLabel() + "  +" + placed.getHealth() + " health",
                    g.getFontMetrics(), r.width - 42), r.x + 28, r.y + r.height - 17);
        } else {
            g.setFont(SMALL_BOLD);
            g.setColor(hover ? new Color(170, 104, 36) : new Color(124, 138, 124));
            g.drawString(hover ? "Click to place " + selectedMeasure.getShortLabel() : "Needs protection",
                    r.x + 12, r.y + r.height - 15);
        }
    }

    private void drawInfoPanel(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 35));
        g.fillRoundRect(INFO_X + 3, INFO_Y + 4, INFO_W, INFO_H, 18, 18);
        g.setColor(new Color(252, 250, 242, 245));
        g.fillRoundRect(INFO_X, INFO_Y, INFO_W, INFO_H, 18, 18);
        g.setColor(new Color(128, 174, 132));
        g.drawRoundRect(INFO_X, INFO_Y, INFO_W, INFO_H, 18, 18);

        int x = INFO_X + 16;
        int w = INFO_W - 32;
        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(new Color(42, 82, 52));
        g.drawString("PLAN STATUS", x, INFO_Y + 24);

        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g.setColor(new Color(52, 64, 54));
        g.drawString("Budget", x, INFO_Y + 48);
        g.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g.setColor(new Color(164, 112, 34));
        String budget = board.getRemainingBudget() + " / " + board.getBudget();
        g.drawString(budget, x + w - g.getFontMetrics().stringWidth(budget), INFO_Y + 50);

        int barW = w;
        g.setColor(new Color(228, 224, 206));
        g.fillRoundRect(x, INFO_Y + 58, barW, 10, 5, 5);
        int used = (int) Math.round(barW * (board.getSpent() / (double) board.getBudget()));
        if (used > 0) {
            g.setColor(new Color(206, 152, 62));
            g.fillRoundRect(x, INFO_Y + 58, used, 10, 5, 5);
        }

        drawStat(g, x, INFO_Y + 88, 126, "PROTECTED", board.getProtectedCount() + " / "
                + board.getZoneCount(), board.getProtectedCount() >= CoastalBoard.GOAL_ZONES);
        drawStat(g, x + 142, INFO_Y + 88, 126, "HEALTH", board.getHealth() + "%",
                board.getHealth() >= CoastalBoard.GOAL_HEALTH);

        g.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g.setColor(new Color(92, 104, 90));
        g.drawString("GOALS", x, INFO_Y + 140);
        drawGoalLine(g, x, INFO_Y + 158, "Protect at least " + CoastalBoard.GOAL_ZONES + " zones",
                board.getProtectedCount() >= CoastalBoard.GOAL_ZONES);
        drawGoalLine(g, x, INFO_Y + 178, "Reach " + CoastalBoard.GOAL_HEALTH + "% coastal health",
                board.getHealth() >= CoastalBoard.GOAL_HEALTH);

        g.setColor(new Color(220, 228, 216));
        g.drawLine(x, INFO_Y + 196, x + w, INFO_Y + 196);

        CoastalMeasure measure = CoastalMeasure.values()[Math.max(0, Math.min(
                CoastalMeasure.values().length - 1, selectedMeasure.ordinal()))];
        g.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g.setColor(new Color(92, 104, 90));
        g.drawString("SELECTED MEASURE", x, INFO_Y + 216);
        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g.setColor(new Color(42, 82, 52));
        g.drawString(measure.getLabel(), x, INFO_Y + 236);
        g.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g.setColor(new Color(164, 112, 34));
        g.drawString(measure.getCost() + " budget  |  +" + measure.getHealth() + " health",
                x, INFO_Y + 252);
        g.setFont(SMALL);
        g.setColor(new Color(76, 92, 78));
        drawWrapped(g, measure.getDescription(), x, INFO_Y + 264, w, 12, 2);

        g.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g.setColor(new Color(92, 104, 90));
        g.drawString("ZONE INSPECTOR", x, INFO_Y + 300);
        int inspect = hoverZone >= 0 ? hoverZone : board.getLastZoneIndex();
        CoastalZone zone = board.getZone(inspect);
        if (zone != null) {
            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g.setColor(new Color(42, 82, 52));
            g.drawString(fit(zone.getName(), g.getFontMetrics(), w), x, INFO_Y + 320);
            g.setFont(SMALL);
            g.setColor(riskColor(zone.getRisk()).darker());
            g.drawString("Risk: " + zone.getRisk(), x, INFO_Y + 336);
            g.setFont(SMALL);
            g.setColor(new Color(76, 92, 78));
            drawWrapped(g, zone.getDescription(), x, INFO_Y + 348, w, 12, 2);
            g.setFont(SMALL_BOLD);
            g.setColor(new Color(58, 118, 72));
            g.drawString("Place: " + fit(zone.getAcceptedLabels(), g.getFontMetrics(), w),
                    x, INFO_Y + 378);
        } else {
            g.setFont(SMALL);
            g.setColor(new Color(100, 112, 100));
            drawWrapped(g, "Hover or click a coastal zone to inspect its risk and the measures that solve it.",
                    x, INFO_Y + 320, w, 13, 4);
        }
    }

    private void drawStat(Graphics2D g, int x, int y, int w, String label, String value, boolean good) {
        g.setColor(good ? new Color(232, 246, 228) : new Color(243, 246, 238));
        g.fillRoundRect(x, y, w, 46, 10, 10);
        g.setColor(good ? new Color(132, 190, 136) : new Color(210, 220, 204));
        g.drawRoundRect(x, y, w, 46, 10, 10);
        g.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g.setColor(new Color(94, 108, 94));
        g.drawString(label, x + 9, y + 15);
        g.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g.setColor(good ? new Color(48, 132, 70) : new Color(52, 64, 54));
        g.drawString(value, x + 9, y + 36);
    }

    private void drawGoalLine(Graphics2D g, int x, int y, String text, boolean done) {
        g.setFont(SMALL);
        g.setColor(done ? new Color(48, 138, 72) : new Color(70, 84, 72));
        if (done) {
            g.setStroke(new BasicStroke(1.8f));
            g.drawPolyline(new int[] {x + 1, x + 4, x + 9},
                    new int[] {y - 4, y - 1, y - 7}, 3);
            g.setStroke(new BasicStroke(1f));
        } else {
            g.fillOval(x + 2, y - 5, 4, 4);
        }
        g.drawString(text, x + 13, y);
    }

    private void drawPalette(Graphics2D g) {
        g.setColor(new Color(252, 250, 242, 235));
        g.fillRoundRect(PALETTE_X, PALETTE_Y, PALETTE_W, PALETTE_H, 14, 14);
        g.setColor(new Color(174, 196, 168));
        g.drawRoundRect(PALETTE_X, PALETTE_Y, PALETTE_W, PALETTE_H, 14, 14);

        int gap = 6;
        int pad = 8;
        int chipW = (PALETTE_W - pad * 2 - gap * 6) / 7;
        CoastalMeasure[] measures = CoastalMeasure.values();
        for (int i = 0; i < measures.length; i++) {
            CoastalMeasure measure = measures[i];
            int x = PALETTE_X + pad + i * (chipW + gap);
            int y = PALETTE_Y + 8;
            boolean selected = measure == selectedMeasure;
            boolean affordable = board.getRemainingBudget() >= measure.getCost();
            boolean hover = i == hoverPalette;
            g.setColor(selected ? new Color(230, 244, 226)
                    : hover ? new Color(244, 248, 238) : new Color(255, 253, 246));
            g.fillRoundRect(x, y, chipW, PALETTE_H - 16, 10, 10);
            g.setColor(selected ? new Color(56, 140, 78) : new Color(196, 210, 192));
            g.setStroke(new BasicStroke(selected ? 2f : 1f));
            g.drawRoundRect(x, y, chipW, PALETTE_H - 16, 10, 10);
            g.setStroke(new BasicStroke(1f));

            g.setColor(measure.getColor());
            g.fillRoundRect(x + 8, y + 8, 8, PALETTE_H - 32, 4, 4);
            g.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g.setColor(affordable ? new Color(42, 72, 50) : new Color(146, 152, 144));
            g.drawString(measure.getShortLabel(), x + 21, y + 22);
            g.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g.setColor(affordable ? new Color(164, 112, 34) : new Color(160, 158, 146));
            g.drawString(measure.getCost() + " budget", x + 21, y + 37);
            g.setFont(SMALL);
            g.setColor(new Color(96, 110, 96));
            g.drawString("+" + measure.getHealth() + " hp", x + 21, y + 51);
        }
    }

    private void drawMessage(Graphics2D g) {
        int x = 310;
        int y = 646;
        int w = 490;
        int h = 42;
        g.setColor(new Color(252, 250, 242, 238));
        g.fillRoundRect(x, y, w, h, 10, 10);
        g.setColor(new Color(186, 202, 180));
        g.drawRoundRect(x, y, w, h, 10, 10);
        g.setFont(SMALL);
        g.setColor(new Color(48, 70, 52));
        drawWrapped(g, board.getMessage(), x + 12, y + 6, w - 24, 13, 2);
    }

    private Color riskColor(String risk) {
        String lower = risk == null ? "" : risk.toLowerCase();
        if (lower.contains("plastic")) return new Color(198, 118, 62);
        if (lower.contains("runoff") || lower.contains("bleach")) return new Color(160, 96, 172);
        if (lower.contains("storm") || lower.contains("anchor")) return new Color(74, 118, 176);
        return new Color(178, 90, 66);
    }

    private java.util.List<String> wrapText(Graphics2D g, String text, int maxWidth) {
        java.util.ArrayList<String> lines = new java.util.ArrayList<String>();
        if (text == null) return lines;
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        FontMetrics fm = g.getFontMetrics();
        for (int i = 0; i < words.length; i++) {
            String candidate = line.length() == 0 ? words[i] : line + " " + words[i];
            if (fm.stringWidth(candidate) > maxWidth && line.length() > 0) {
                lines.add(line.toString());
                line = new StringBuilder(words[i]);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines;
    }

    private void drawWrapped(Graphics2D g, String text, int x, int y, int maxWidth,
                             int lineHeight, int maxLines) {
        List<String> lines = wrapText(g, text, maxWidth);
        int count = Math.min(maxLines, lines.size());
        for (int i = 0; i < count; i++) {
            String line = lines.get(i);
            if (i == count - 1 && lines.size() > maxLines) {
                line = fit(line + "...", g.getFontMetrics(), maxWidth);
            }
            g.drawString(line, x, y + i * lineHeight + g.getFontMetrics().getAscent());
        }
    }

    private String fit(String text, FontMetrics fm, int maxWidth) {
        if (text == null) return "";
        if (fm.stringWidth(text) <= maxWidth) return text;
        String ellipsis = "...";
        int end = text.length();
        while (end > 0 && fm.stringWidth(text.substring(0, end) + ellipsis) > maxWidth) {
            end--;
        }
        return text.substring(0, end) + ellipsis;
    }
}
