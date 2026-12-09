package ui.screens;

import forest.ForestGoal;
import forest.ForestSpecies;
import forest.ForestStage;
import forest.ForestTerrain;
import forest.ForestTile;
import forest.ForestTool;
import missions.MissionResult;
import ui.EcoQuestFrame;
import ui.components.EcoButton;
import ui.components.OverlayPanel;
import utilities.EcoTheme;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Forest Guardian: a two-stage, tile-based ecosystem restoration strategy screen.
 *
 * This screen is intentionally independent from the character-action game panel.
 */
public class ForestGuardianScreen extends BaseScreen {
    private static final int BOARD_X = 24;
    private static final int BOARD_Y = 232;
    private static final int TILE = ForestStage.TILE_SIZE;
    private static final int BOARD_W = ForestStage.COLS * TILE;
    private static final int BOARD_H = ForestStage.ROWS * TILE;

    private static final Font SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);
    private static final Font TINY = new Font("Segoe UI", Font.PLAIN, 10);
    private static final Font TINY_BOLD = new Font("Segoe UI", Font.BOLD, 9);

    private final Map<ForestTool, EcoButton> toolButtons = new LinkedHashMap<ForestTool, EcoButton>();
    private final EcoButton worldButton;
    private final EcoButton restartButton;
    private final EcoButton rulesButton;
    private final EcoButton nextStageButton;
    private final EcoButton resultsButton;
    private final EcoButton closeRulesButton;
    private final OverlayPanel rulesOverlay;
    private final OverlayPanel completionOverlay;

    private ForestStage stage;
    private ForestTool selectedTool = ForestTool.PINE;
    private int hoverCol = -1;
    private int hoverRow = -1;
    private int selectedCol = -1;
    private int selectedRow = -1;
    private boolean rulesVisible;
    private boolean resultReported;
    private int carriedScore;

    public ForestGuardianScreen(final EcoQuestFrame frame) {
        super(frame);

        for (final ForestTool tool : ForestTool.values()) {
            EcoButton button = new EcoButton(tool.getButtonLabel(), EcoButton.Style.SECONDARY);
            button.setFont(new Font("Segoe UI", Font.BOLD, 9));
            button.setToolTipText(tool.getDescription());
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    selectTool(tool);
                }
            });
            toolButtons.put(tool, button);
            add(button);
        }
        layoutToolButtons();

        worldButton = new EcoButton("World Map", EcoButton.Style.SECONDARY);
        worldButton.setBounds(24, 650, 132, 38);
        worldButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        worldButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.goToWorldMap();
            }
        });
        add(worldButton);

        restartButton = new EcoButton("Restart Stage", EcoButton.Style.SECONDARY);
        restartButton.setBounds(166, 650, 150, 38);
        restartButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                restartStage();
            }
        });
        add(restartButton);

        rulesButton = new EcoButton("Rules (?)", EcoButton.Style.SECONDARY);
        rulesButton.setBounds(326, 650, 132, 38);
        rulesButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rulesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (rulesVisible) {
                    hideRules();
                } else {
                    showRules();
                }
            }
        });
        add(rulesButton);

        rulesOverlay = new OverlayPanel();
        rulesOverlay.setBounds(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);
        closeRulesButton = new EcoButton("Close Rules", EcoButton.Style.SECONDARY);
        closeRulesButton.setBounds(390, 520, 220, 42);
        closeRulesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hideRules();
            }
        });
        rulesOverlay.add(closeRulesButton);
        add(rulesOverlay);

        completionOverlay = new OverlayPanel();
        completionOverlay.setBounds(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);

        nextStageButton = new EcoButton("Next Stage", EcoButton.Style.PRIMARY);
        nextStageButton.setBounds(380, 452, 240, 46);
        nextStageButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (stage == null || stage.getNumber() >= ForestStage.COUNT) return;
                carriedScore += stage.getScore();
                frame.getSession().setCurrentForestStage(stage.getNumber() + 1);
                frame.saveProgress();
                startStage(stage.getNumber() + 1);
            }
        });
        completionOverlay.add(nextStageButton);

        resultsButton = new EcoButton("See Results", EcoButton.Style.PRIMARY);
        resultsButton.setBounds(380, 452, 240, 46);
        resultsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                finishCampaign();
            }
        });
        completionOverlay.add(resultsButton);
        add(completionOverlay);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"), "forest-close-rules");
        getActionMap().put("forest-close-rules", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (rulesVisible) {
                    hideRules();
                }
            }
        });

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleBoardClick(e);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverCol = -1;
                hoverRow = -1;
                setCursor(Cursor.getDefaultCursor());
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                updateHover(toDesignX(e.getX()), toDesignY(e.getY()));
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                updateHover(toDesignX(e.getX()), toDesignY(e.getY()));
            }
        });
    }

    private void layoutToolButtons() {
        ForestTool[] tools = ForestTool.values();
        int gap = 2;
        int width = (BOARD_W - gap * (tools.length - 1)) / tools.length;
        int x = BOARD_X;
        for (int i = 0; i < tools.length; i++) {
            EcoButton button = toolButtons.get(tools[i]);
            button.setBounds(x, 182, width, 42);
            x += width + gap;
        }
    }

    public void startCampaign() {
        carriedScore = 0;
        resultReported = false;
        rulesVisible = false;
        rulesButton.setText("Rules (?)");
        selectedTool = ForestTool.PINE;
        startStage(1);
    }

    public void startStage(int stageNumber) {
        stage = ForestStage.create(stageNumber);
        rulesVisible = false;
        rulesButton.setText("Rules (?)");
        if (stage == null) {
            stage = ForestStage.create(1);
        }
        selectedTool = ForestTool.PINE;
        hoverCol = -1;
        hoverRow = -1;
        selectedCol = -1;
        selectedRow = -1;
        frame.getSession().setCurrentForestStage(stage.getNumber());
        refreshToolButtons();
        updateOverlayButtons();
        repaint();
    }

    public void restartStage() {
        if (stage == null) {
            startStage(1);
            return;
        }
        startStage(stage.getNumber());
    }

    public boolean isTimerRunning() {
        return false;
    }

    public ForestStage getStage() {
        return stage;
    }

    @Override
    public void onShow() {
        if (stage == null) {
            startCampaign();
        }
        refreshToolButtons();
        updateOverlayButtons();
        repaint();
    }

    private void selectTool(ForestTool tool) {
        if (rulesVisible || stage == null || stage.isComplete()) return;
        selectedTool = tool;
        stage.setMessage(tool.getDescription());
        refreshToolButtons();
        updateHover(hoverCol < 0 ? -1 : BOARD_X + hoverCol * TILE + TILE / 2,
                hoverRow < 0 ? -1 : BOARD_Y + hoverRow * TILE + TILE / 2);
        repaint();
    }

    private void refreshToolButtons() {
        for (Map.Entry<ForestTool, EcoButton> entry : toolButtons.entrySet()) {
            ForestTool tool = entry.getKey();
            EcoButton button = entry.getValue();
            String prefix = tool == selectedTool ? "\u00bb " : "";
            button.setText(prefix + tool.getButtonLabel());
            button.setEnabled(stage != null && !stage.isComplete()
                    && (tool == ForestTool.REMOVE || stage.canAfford(tool)));
        }
    }

    private void updateOverlayButtons() {
        boolean complete = stage != null && stage.isComplete();
        setUnderlyingVisible(!rulesVisible && !complete);
        if (rulesVisible) {
            rulesOverlay.setVisible(true);
            if (rulesOverlay.getParent() != null) {
                rulesOverlay.getParent().setComponentZOrder(rulesOverlay, 0);
            }
            completionOverlay.setVisible(false);
            nextStageButton.setVisible(false);
            resultsButton.setVisible(false);
            return;
        }
        rulesOverlay.setVisible(false);
        if (!complete) {
            completionOverlay.setVisible(false);
            nextStageButton.setVisible(false);
            resultsButton.setVisible(false);
            return;
        }
        boolean first = stage.getNumber() < ForestStage.COUNT;
        nextStageButton.setVisible(first);
        resultsButton.setVisible(!first);
        showCompletionOverlay(first);
    }

    private void setUnderlyingVisible(boolean visible) {
        worldButton.setVisible(visible);
        restartButton.setVisible(visible);
        rulesButton.setVisible(visible);
        for (EcoButton button : toolButtons.values()) button.setVisible(visible);
    }

    private void showRules() {
        if (stage == null) return;
        rulesVisible = true;
        rulesButton.setText("Close Rules");
        List<String> lines = new ArrayList<String>();
        lines.add("Terrain: Pine = Dry Soil. Oak = Rich Soil. Willow = Wetland + water within 2.");
        lines.add("Spacing: trees need a one-tile orthogonal gap from every other tree.");
        lines.add("Costs: Pine 3 RP, Oak 4, Willow 4, Habitat 4, Create Water 3, Restore 3.");
        lines.add("Habitat: healthy land, 2 trees within 2 tiles and water within 3 tiles.");
        lines.add("Restore: only Damaged Land. The tile becomes Rich Soil.");
        lines.add("Remove: right-click any placed feature. Refund is half the RP cost, minimum 1.");
        lines.add("Blocked: rock, existing water and occupied tiles cannot receive most tools.");
        lines.add("RP: never below zero. Actions costing more than your balance are blocked.");
        lines.add("Scoring: health x3 + biodiversity x2 + trees x10 + habitats x15 + restored x8 + water x5.");
        lines.add("Stage 1: 30 RP, basic restoration. Stage 2: 55 RP, ecosystem planning.");
        rulesOverlay.showOverlay("Forest Guardian Rules", "Two-stage restoration reference", lines,
                "Press Esc or Close Rules to return to the board.",
                new Color(66, 128, 82), 680, 500);
        updateOverlayButtons();
        repaint();
    }

    private void hideRules() {
        rulesVisible = false;
        rulesButton.setText("Rules (?)");
        rulesOverlay.setVisible(false);
        updateOverlayButtons();
        repaint();
    }

    private void showCompletionOverlay(boolean first) {
        List<String> lines = new ArrayList<String>();
        lines.add("Biodiversity " + stage.getBiodiversity() + "%   Ecosystem " + stage.getHealth()
                + "%   Score " + (carriedScore + stage.getScore()));
        if (first) {
            lines.add("New Stage 2 goals: all three species, created water, 2 habitats,");
            lines.add("biodiversity 55, health 65 and a simple connectivity target.");
            lines.add("Stage 2 gives you 55 RP. Habitats need 2 trees within 2 tiles and water within 3.");
            lines.add("Right-click removes for a refund. The next stage starts only when you press Next Stage.");
            completionOverlay.showOverlay("Stage 1 Complete",
                    "Your first restoration plan is balanced", lines,
                    "Use Next Stage to begin the richer ecosystem challenge.",
                    new Color(66, 138, 82), 520, 400);
        } else {
            lines.add("Both restoration stages are balanced. Your final score includes");
            lines.add("the Stage 1 plan plus the richer Stage 2 ecosystem.");
            lines.add("Trees " + stage.getPlacedTreeCount() + "   Habitats " + stage.getHabitatCount()
                    + "   Water " + stage.getWaterSourceCount()
                    + "   RP left " + stage.getRestorationPoints());
            lines.add("See Results saves progress and unlocks the next world.");
            completionOverlay.showOverlay("Forest Restored",
                    "Two-stage campaign complete", lines,
                    "", new Color(66, 138, 82), 520, 400);
        }
        if (completionOverlay.getParent() != null) {
            completionOverlay.getParent().setComponentZOrder(completionOverlay, 0);
        }
    }

    private void handleBoardClick(MouseEvent e) {
        if (stage == null || rulesVisible || stage.isComplete()) return;
        int x = toDesignX(e.getX());
        int y = toDesignY(e.getY());
        int col = (x - BOARD_X) / TILE;
        int row = (y - BOARD_Y) / TILE;
        if (col < 0 || col >= ForestStage.COLS || row < 0 || row >= ForestStage.ROWS) return;

        selectedCol = col;
        selectedRow = row;
        boolean applied;
        if (javax.swing.SwingUtilities.isRightMouseButton(e)) {
            applied = stage.apply(ForestTool.REMOVE, col, row);
        } else {
            applied = stage.apply(selectedTool, col, row);
        }
        if (applied) {
            hoverCol = col;
            hoverRow = row;
        }
        refreshToolButtons();
        updateOverlayButtons();
        repaint();
    }

    private void updateHover(int x, int y) {
        if (stage == null || rulesVisible || stage.isComplete() || x < BOARD_X || y < BOARD_Y
                || x >= BOARD_X + BOARD_W || y >= BOARD_Y + BOARD_H) {
            if (hoverCol != -1 || hoverRow != -1) {
                hoverCol = -1;
                hoverRow = -1;
                setCursor(Cursor.getDefaultCursor());
                repaint();
            }
            return;
        }
        int col = (x - BOARD_X) / TILE;
        int row = (y - BOARD_Y) / TILE;
        if (col != hoverCol || row != hoverRow) {
            hoverCol = col;
            hoverRow = row;
            String problem = stage.validate(selectedTool, col, row);
            setCursor(problem == null ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                    : Cursor.getDefaultCursor());
            repaint();
        }
    }

    private void finishCampaign() {
        if (resultReported || stage == null || !stage.isComplete()) return;
        resultReported = true;
        int score = carriedScore + stage.getScore();
        int eco = Math.max(60, score / 3);
        String summary = "Restored the forest across both stages with "
                + stage.getBiodiversity() + "% biodiversity and "
                + stage.getHealth() + "% ecosystem health. "
                + stage.getPlacedTreeCount() + " new trees, "
                + stage.getHabitatCount() + " habitats and "
                + stage.getRestorationPoints() + " RP remaining.";
        frame.handleForestMissionEnd(new MissionResult("Forest Guardian", true, score, eco,
                stage.getHealth(), summary));
    }

    @Override
    protected void paintDesign(Graphics2D g) {
        if (stage == null) {
            return;
        }

        drawHeader(g);
        drawStats(g);
        drawStageBanner(g);
        drawBoard(g);
        drawMessageBar(g);
        drawRightPanel(g);
    }

    private void drawHeader(Graphics2D g) {
        drawTitle(g, "Forest Guardian", 26, 50, EcoTheme.H1, EcoTheme.FOREST_DARK);
        g.setFont(EcoTheme.SMALL);
        g.setColor(new Color(50, 82, 58));
        g.drawString("Two-stage restoration planning - no timer, only Restoration Points.", 28, 72);

        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        String chip = "UNTIMED";
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(chip) + 24;
        int x = 976 - w;
        g.setColor(new Color(230, 244, 228));
        g.fillRoundRect(x, 34, w, 26, 13, 13);
        g.setColor(new Color(58, 140, 82));
        g.drawRoundRect(x, 34, w, 26, 13, 13);
        g.drawString(chip, x + 12, 51);
    }

    private void drawStats(Graphics2D g) {
        int y = 88;
        drawStatCard(g, 24, y, 230, "RESTORATION POINTS",
                stage.getRestorationPoints() + " / " + stage.getStartingRestorationPoints(),
                ratio(stage.getRestorationPoints(), stage.getStartingRestorationPoints()),
                new Color(198, 142, 44));
        drawStatCard(g, 262, y, 220, "BIODIVERSITY", stage.getBiodiversity() + "%",
                stage.getBiodiversity() / 100.0, new Color(62, 142, 92));
        drawStatCard(g, 490, y, 220, "ECOSYSTEM HEALTH", stage.getHealth() + "%",
                stage.getHealth() / 100.0, new Color(74, 162, 102));
        drawStatCard(g, 718, y, 258, "RESTORATION SCORE", String.valueOf(stage.getScore()),
                -1, new Color(68, 116, 166));
    }

    private void drawStatCard(Graphics2D g, int x, int y, int w, String label, String value,
                              double fraction, Color accent) {
        g.setColor(new Color(252, 250, 242, 238));
        g.fillRoundRect(x, y, w, 48, 12, 12);
        g.setColor(accents(accent, true));
        g.drawRoundRect(x, y, w, 48, 12, 12);
        g.setFont(TINY_BOLD);
        g.setColor(new Color(92, 104, 92));
        g.drawString(label, x + 12, y + 16);
        g.setFont(new Font("Segoe UI", Font.BOLD, 17));
        g.setColor(new Color(42, 66, 48));
        g.drawString(value, x + 12, y + 37);
        if (fraction >= 0) {
            int bx = x + 120;
            int bw = w - 134;
            g.setColor(new Color(224, 230, 218));
            g.fillRoundRect(bx, y + 25, bw, 9, 5, 5);
            g.setColor(accent);
            g.fillRoundRect(bx, y + 25, Math.max(0, (int) (bw * fraction)), 9, 5, 5);
        }
    }

    private Color accents(Color color, boolean border) {
        return border ? new Color(color.getRed(), color.getGreen(), color.getBlue(), 120) : color;
    }

    private double ratio(int value, int total) {
        if (total <= 0) return 0;
        return Math.max(0, Math.min(1.0, value / (double) total));
    }

    private void drawStageBanner(Graphics2D g) {
        g.setColor(new Color(42, 94, 58, 220));
        g.fillRoundRect(24, 146, BOARD_W, 30, 10, 10);
        g.setColor(new Color(118, 178, 122));
        g.drawRoundRect(24, 146, BOARD_W, 30, 10, 10);
        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(Color.WHITE);
        g.drawString("STAGE " + stage.getNumber() + " OF " + ForestStage.COUNT
                + "  -  " + stage.getTitle(), 38, 166);
        String budget = stage.getStartingRestorationPoints() + " RP budget";
        FontMetrics fm = g.getFontMetrics();
        g.setColor(new Color(224, 244, 218));
        g.drawString(budget, 24 + BOARD_W - 16 - fm.stringWidth(budget), 166);
    }

    private void drawBoard(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 45));
        g.fillRoundRect(BOARD_X + 3, BOARD_Y + 4, BOARD_W, BOARD_H, 12, 12);

        for (int r = 0; r < ForestStage.ROWS; r++) {
            for (int c = 0; c < ForestStage.COLS; c++) {
                ForestTile tile = stage.getTile(c, r);
                int x = BOARD_X + c * TILE;
                int y = BOARD_Y + r * TILE;
                drawTile(g, tile, c, r, x, y);
            }
        }

        g.setColor(new Color(60, 86, 64, 170));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(BOARD_X, BOARD_Y, BOARD_W, BOARD_H, 10, 10);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawTile(Graphics2D g, ForestTile tile, int col, int row, int x, int y) {
        ForestTerrain terrain = tile.getTerrain();
        g.setColor(terrain.getColor());
        g.fillRect(x, y, TILE, TILE);
        drawTerrainTexture(g, terrain, x, y, col, row);

        if (tile.isRestored()) {
            g.setColor(new Color(124, 196, 112));
            g.fillOval(x + TILE - 17, y + 5, 11, 11);
            g.setColor(new Color(238, 255, 224));
            g.drawLine(x + TILE - 12, y + 8, x + TILE - 12, y + 13);
        }
        if (tile.hasWaterSource()) {
            g.setColor(new Color(32, 130, 196));
            g.fillOval(x + TILE / 2 - 12, y + TILE / 2 - 12, 24, 24);
            g.setColor(new Color(208, 240, 255));
            g.setStroke(new BasicStroke(2f));
            g.drawOval(x + TILE / 2 - 9, y + TILE / 2 - 9, 18, 18);
            g.setStroke(new BasicStroke(1f));
        }
        if (tile.hasHabitat()) {
            drawHabitat(g, x, y);
        }
        if (tile.hasTree()) {
            drawTree(g, tile, x, y);
        }

        // Permanent short terrain label on every tile.
        g.setFont(TINY_BOLD);
        FontMetrics fm = g.getFontMetrics();
        String shortLabel = terrain.getShortLabel();
        int labelW = fm.stringWidth(shortLabel) + 8;
        g.setColor(new Color(18, 28, 22, 150));
        g.fillRoundRect(x + 4, y + TILE - 15, labelW, 11, 4, 4);
        g.setColor(Color.WHITE);
        g.drawString(shortLabel, x + 8, y + TILE - 6);

        g.setColor(new Color(255, 255, 255, 38));
        g.drawRect(x, y, TILE - 1, TILE - 1);

        if (col == hoverCol && row == hoverRow) {
            String problem = stage.validate(selectedTool, col, row);
            Color border = problem == null ? new Color(96, 230, 138) : new Color(242, 120, 92);
            g.setColor(border);
            g.setStroke(new BasicStroke(3f));
            g.drawRect(x + 1, y + 1, TILE - 3, TILE - 3);
            g.setStroke(new BasicStroke(1f));
        }
        if (row == stage.getLastRow() && col == stage.getLastCol()) {
            g.setColor(new Color(255, 214, 92));
            g.setStroke(new BasicStroke(2f));
            g.drawRect(x + 3, y + 3, TILE - 7, TILE - 7);
            g.setStroke(new BasicStroke(1f));
        }
    }

    private void drawTerrainTexture(Graphics2D g, ForestTerrain terrain, int x, int y, int col, int row) {
        int seed = col * 37 + row * 71;
        switch (terrain) {
            case DRY:
                g.setColor(new Color(168, 142, 92, 140));
                for (int i = 0; i < 5; i++) {
                    int px = x + 10 + (seed + i * 13) % 43;
                    int py = y + 12 + (seed + i * 19) % 38;
                    g.fillOval(px, py, 2, 2);
                }
                g.setColor(new Color(148, 124, 80, 120));
                g.drawLine(x + 8, y + 42, x + 20, y + 48);
                break;
            case RICH:
                g.setColor(new Color(86, 58, 34, 150));
                for (int i = 0; i < 7; i++) {
                    int px = x + 8 + (seed + i * 11) % 46;
                    int py = y + 8 + (seed + i * 17) % 44;
                    g.fillOval(px, py, 3, 3);
                }
                break;
            case WET:
                g.setColor(new Color(176, 226, 204, 150));
                for (int i = 0; i < 3; i++) {
                    int py = y + 13 + i * 15;
                    g.drawArc(x + 8, py, 22, 8, 10, 150);
                    g.drawArc(x + 32, py + 4, 18, 7, 10, 150);
                }
                break;
            case DAMAGED:
                g.setColor(new Color(58, 50, 42, 180));
                g.drawLine(x + 10, y + 10, x + 28, y + 28);
                g.drawLine(x + 28, y + 28, x + 20, y + 50);
                g.drawLine(x + 28, y + 28, x + 47, y + 38);
                g.drawLine(x + 15, y + 46, x + 38, y + 14);
                break;
            case WATER:
                g.setColor(new Color(214, 242, 255, 155));
                g.drawArc(x + 7, y + 12, 28, 12, 10, 150);
                g.drawArc(x + 24, y + 31, 28, 12, 10, 150);
                break;
            case ROCK:
                g.setColor(new Color(88, 92, 88, 180));
                g.fillPolygon(new int[] {x + 13, x + 31, x + 22}, new int[] {y + 45, y + 16, y + 9}, 3);
                g.setColor(new Color(170, 174, 166, 150));
                g.drawLine(x + 17, y + 39, x + 30, y + 19);
                break;
            default:
                break;
        }
    }

    private void drawTree(Graphics2D g, ForestTile tile, int x, int y) {
        ForestSpecies species = tile.getTree();
        int cx = x + TILE / 2;
        int base = y + TILE - 15;
        g.setColor(new Color(94, 68, 42));
        g.fillRoundRect(cx - 4, base - 19, 8, 19, 3, 3);
        g.setColor(species.getColor().darker());
        g.fillOval(cx - 21, base - 47, 42, 34);
        g.setColor(species.getColor());
        g.fillOval(cx - 18, base - 51, 36, 32);
        g.setColor(species.getColor().brighter());
        g.fillOval(cx - 12, base - 48, 18, 16);
        if (tile.isLockedTree()) {
            g.setColor(new Color(255, 244, 196, 210));
            g.setStroke(new BasicStroke(2f));
            g.drawOval(cx - 23, base - 53, 46, 38);
            g.setStroke(new BasicStroke(1f));
        }
        g.setColor(new Color(255, 255, 255, 225));
        g.setFont(new Font("Segoe UI", Font.BOLD, 8));
        String letter = species == ForestSpecies.PINE ? "P" : species == ForestSpecies.OAK ? "O" : "W";
        g.drawString(letter, cx - 3, base - 28);
    }

    private void drawHabitat(Graphics2D g, int x, int y) {
        int cx = x + TILE / 2;
        int cy = y + TILE / 2 + 4;
        g.setColor(new Color(124, 86, 52));
        g.fillRoundRect(cx - 15, cy - 8, 30, 22, 6, 6);
        g.setColor(new Color(72, 144, 78));
        g.fillPolygon(new int[] {cx - 20, cx, cx + 20}, new int[] {cy - 7, cy - 24, cy - 7}, 3);
        g.setColor(new Color(232, 244, 208));
        g.fillOval(cx - 5, cy - 2, 10, 11);
        g.setColor(new Color(50, 82, 54));
        g.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g.drawString("HAB", cx - 10, cy + 22);
    }

    private void drawMessageBar(Graphics2D g) {
        g.setColor(new Color(252, 250, 242, 235));
        g.fillRoundRect(24, 610, BOARD_W, 32, 10, 10);
        g.setColor(new Color(174, 196, 168));
        g.drawRoundRect(24, 610, BOARD_W, 32, 10, 10);
        g.setFont(TINY);
        g.setColor(new Color(42, 66, 48));
        g.drawString(fit(stage.getMessage(), g.getFontMetrics(), BOARD_W - 26), 38, 630);
    }

    private void drawRightPanel(Graphics2D g) {
        g.setColor(new Color(252, 250, 242, 238));
        g.fillRoundRect(596, 146, 380, 496, 18, 18);
        g.setColor(new Color(128, 174, 132));
        g.drawRoundRect(596, 146, 380, 496, 18, 18);

        drawGoals(g, 612, 166, 348);
        drawHoverInfo(g, 612, 344, 348);
        drawLegend(g, 612, 472, 348);
    }

    private void drawGoals(Graphics2D g, int x, int y, int width) {
        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(new Color(42, 82, 52));
        g.drawString("STAGE GOALS", x, y);
        g.setColor(new Color(224, 232, 218));
        g.drawLine(x, y + 7, x + width, y + 7);

        List<ForestGoal> goals = stage.getGoals();
        int rowY = y + 26;
        for (int i = 0; i < goals.size(); i++) {
            ForestGoal goal = goals.get(i);
            boolean complete = goal.isComplete(stage);
            g.setFont(complete ? new Font("Segoe UI", Font.BOLD, 11)
                    : new Font("Segoe UI", Font.PLAIN, 11));
            g.setColor(complete ? new Color(48, 138, 72) : new Color(52, 64, 54));
            if (complete) {
                g.setStroke(new BasicStroke(1.8f));
                g.drawPolyline(new int[] {x + 1, x + 4, x + 9},
                        new int[] {rowY - 4, rowY - 1, rowY - 8}, 3);
                g.setStroke(new BasicStroke(1f));
            } else {
                g.fillOval(x + 2, rowY - 6, 5, 5);
            }
            g.drawString(fit(goal.getDescription(), g.getFontMetrics(), width - 72), x + 14, rowY);
            g.setFont(TINY_BOLD);
            g.setColor(complete ? new Color(48, 138, 72) : new Color(128, 110, 62));
            String progress = goal.getProgressText(stage);
            g.drawString(progress, x + width - g.getFontMetrics().stringWidth(progress), rowY);
            rowY += 16;
        }
    }

    private void drawHoverInfo(Graphics2D g, int x, int y, int width) {
        int height = 116;
        g.setColor(new Color(238, 245, 232));
        g.fillRoundRect(x, y, width, height, 12, 12);
        g.setColor(new Color(200, 218, 194));
        g.drawRoundRect(x, y, width, height, 12, 12);
        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(new Color(42, 82, 52));
        g.drawString("TILE INFO", x + 10, y + 18);

        int infoCol = hoverCol >= 0 ? hoverCol : selectedCol;
        int infoRow = hoverRow >= 0 ? hoverRow : selectedRow;
        if (infoCol >= 0 && infoRow >= 0) {
            ForestTile tile = stage.getTile(infoCol, infoRow);
            g.setFont(SMALL_BOLD);
            g.setColor(new Color(52, 64, 54));
            g.drawString("Tile " + (infoCol + 1) + ", " + (infoRow + 1) + "  -  "
                    + tile.getTerrain().getLabel(), x + 10, y + 38);
            g.setFont(TINY);
            g.setColor(new Color(82, 96, 82));
            String content = contentText(tile);
            g.drawString(content, x + 10, y + 55);

            String problem = rulesVisible ? "Close the rules to interact."
                    : stage.validate(selectedTool, infoCol, infoRow);
            Color color = problem == null ? new Color(42, 128, 68) : new Color(174, 70, 58);
            g.setFont(TINY_BOLD);
            g.setColor(color);
            String prefix = problem == null ? "Valid: " : "Blocked: ";
            String detail = problem == null
                    ? selectedTool.getLabel() + " for " + selectedTool.getRestorationCost() + " RP"
                    : problem;
            drawWrappedTall(g, prefix + detail, x + 10, y + 75, width - 20, 15);
        } else {
            g.setFont(TINY);
            g.setColor(new Color(92, 104, 92));
            g.drawString("Hover or click a tile to check terrain and rules.", x + 10, y + 40);
            g.drawString("Selected: " + selectedTool.getLabel() + " (" + selectedTool.getRestorationCost()
                    + " RP) - right-click removes.", x + 10, y + 59);
            g.drawString("Use the Rules (?) button for the complete rule table.", x + 10, y + 78);
        }
    }

    private String contentText(ForestTile tile) {
        if (tile.hasTree()) {
            return tile.getTree().getLabel() + (tile.isLockedTree() ? " (existing tree)" : " (planted)");
        }
        if (tile.hasHabitat()) return "Wildlife habitat";
        if (tile.hasWaterSource()) return "Created water source";
        if (tile.isRestored()) return "Restored soil";
        return "Empty tile";
    }

    private void drawLegend(Graphics2D g, int x, int y, int width) {
        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(new Color(42, 82, 52));
        g.drawString("LEGEND", x, y);
        g.setColor(new Color(224, 232, 218));
        g.drawLine(x, y + 7, x + width, y + 7);

        ForestTerrain[] terrains = ForestTerrain.values();
        int colW = width / 2;
        for (int i = 0; i < terrains.length; i++) {
            int cx = x + (i % 2) * colW;
            int cy = y + 18 + (i / 2) * 25;
            g.setColor(terrains[i].getColor());
            g.fillRoundRect(cx, cy, 24, 18, 5, 5);
            drawLegendTexture(g, terrains[i], cx, cy);
            g.setFont(TINY_BOLD);
            g.setColor(new Color(52, 64, 54));
            g.drawString(terrains[i].getShortLabel(), cx + 31, cy + 13);
        }

        g.setFont(TINY);
        g.setColor(new Color(92, 104, 92));
        g.drawString("Pine 3 RP: Dry   Oak 4 RP: Rich", x, y + 101);
        g.drawString("Willow 4 RP: Wet + water within 2", x, y + 117);
        g.drawString("Habitat 4 RP: 2 trees within 2, water within 3", x, y + 133);
        g.drawString("Restore 3 RP on DAMAGE. Create Water 3 RP.", x, y + 149);
    }

    private void drawLegendTexture(Graphics2D g, ForestTerrain terrain, int x, int y) {
        g.setColor(new Color(255, 255, 255, 90));
        if (terrain == ForestTerrain.DAMAGED) {
            g.drawLine(x + 5, y + 3, x + 12, y + 14);
        } else if (terrain == ForestTerrain.WATER) {
            g.drawArc(x + 3, y + 5, 16, 8, 10, 150);
        } else if (terrain == ForestTerrain.ROCK) {
            g.fillPolygon(new int[] {x + 7, x + 16, x + 12}, new int[] {y + 15, y + 4, y + 3}, 3);
        }
    }

    private void drawWrappedTall(Graphics2D g, String text, int x, int y, int maxWidth, int lineHeight) {
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        FontMetrics fm = g.getFontMetrics();
        int lineY = y;
        for (int i = 0; i < words.length; i++) {
            String candidate = line.length() == 0 ? words[i] : line + " " + words[i];
            if (fm.stringWidth(candidate) > maxWidth && line.length() > 0) {
                g.drawString(line.toString(), x, lineY);
                line = new StringBuilder(words[i]);
                lineY += lineHeight;
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) g.drawString(line.toString(), x, lineY);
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
