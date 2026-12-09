package ui.screens;

import energy.EnergyBoard;
import energy.EnergyDistrict;
import energy.EnergySource;
import missions.MissionResult;
import ui.EcoQuestFrame;
import ui.components.EcoButton;
import ui.components.OverlayPanel;
import utilities.EcoTheme;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.Timer;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Energy Guardians: a timed Sustainable Energy Planner.
 *
 * The player allocates a small deck of renewable source cards to four districts
 * with different demands and site strengths. Every district must be supplied,
 * the shared budget must be respected and total environmental impact must stay
 * low. Unlike the spatial coastal puzzle, this is a balancing/allocation game.
 */
public class EnergyPlannerScreen extends BaseScreen {
    private static final int PLAN_X = 24;
    private static final int PLAN_Y = 128;
    private static final int PLAN_W = 636;
    private static final int PLAN_H = 464;

    private static final int INFO_X = 676;
    private static final int INFO_Y = 128;
    private static final int INFO_W = 300;
    private static final int INFO_H = 464;

    private static final int ROW_X = 36;
    private static final int ROW_W = 612;
    private static final int ROW_H = 92;
    private static final int ROW_Y = 166;
    private static final int ROW_GAP = 10;

    private static final int CHIP_START_X = ROW_X + 202;
    private static final int CHIP_W = 96;
    private static final int CHIP_GAP = 5;
    private static final int CHIP_Y_OFFSET = 16;
    private static final int CHIP_H = 60;

    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 10);
    private static final Font SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 10);

    private final EnergyBoard board = new EnergyBoard();
    private final Timer timer;
    private final OverlayPanel pauseOverlay;
    private final EcoButton worldButton;
    private final EcoButton resetButton;
    private final EcoButton submitButton;
    private final EcoButton resumeButton;
    private final EcoButton pauseRestartButton;
    private final EcoButton pauseMenuButton;

    private int secondsRemaining = EnergyBoard.TIME_LIMIT_SECONDS;
    private boolean running;
    private boolean paused;
    private int hoverDistrict = -1;
    private int hoverSource = -1;

    public EnergyPlannerScreen(final EcoQuestFrame frame) {
        super(frame);

        timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tick();
            }
        });

        worldButton = new EcoButton("World Map", EcoButton.Style.SECONDARY);
        worldButton.setBounds(24, 604, 132, 42);
        worldButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        worldButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.goToWorldMap();
            }
        });
        add(worldButton);

        resetButton = new EcoButton("Reset Plan", EcoButton.Style.SECONDARY);
        resetButton.setBounds(166, 604, 132, 42);
        resetButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running || paused) return;
                board.reset();
                repaint();
            }
        });
        add(resetButton);

        submitButton = new EcoButton("Submit Plan");
        submitButton.setBounds(816, 604, 160, 42);
        submitButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                submitPlan();
            }
        });
        add(submitButton);

        pauseOverlay = new OverlayPanel();
        pauseOverlay.setBounds(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);
        resumeButton = new EcoButton("Resume");
        resumeButton.setBounds(320, 360, 360, 40);
        resumeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resumeGame();
            }
        });
        pauseRestartButton = new EcoButton("Restart Mission", EcoButton.Style.SECONDARY);
        pauseRestartButton.setBounds(320, 410, 360, 40);
        pauseRestartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.restartGameplayDirect();
            }
        });
        pauseMenuButton = new EcoButton("World Map", EcoButton.Style.SECONDARY);
        pauseMenuButton.setBounds(320, 460, 360, 40);
        pauseMenuButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.goToWorldMap();
            }
        });
        pauseOverlay.add(resumeButton);
        pauseOverlay.add(pauseRestartButton);
        pauseOverlay.add(pauseMenuButton);
        add(pauseOverlay);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"), "energy-pause");
        getActionMap().put("energy-pause", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                togglePause();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!running || paused) return;
                handleClick(toDesignX(e.getX()), toDesignY(e.getY()));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverDistrict = -1;
                hoverSource = -1;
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
        secondsRemaining = EnergyBoard.TIME_LIMIT_SECONDS;
        running = true;
        paused = false;
        hoverDistrict = -1;
        hoverSource = -1;
        pauseOverlay.hideOverlay();
        setFooterVisible(true);
        timer.stop();
        timer.start();
        repaint();
    }

    public void restartDirect() {
        startGame();
    }

    public boolean isTimerRunning() {
        return timer.isRunning() && running && !paused;
    }

    public int getTimeRemainingSeconds() {
        return secondsRemaining;
    }

    public EnergyBoard getBoard() {
        return board;
    }

    public boolean isPaused() {
        return paused;
    }

    public void stopTimer() {
        timer.stop();
        running = false;
        paused = false;
        if (pauseOverlay != null) pauseOverlay.hideOverlay();
        setFooterVisible(true);
    }

    @Override
    public void onShow() {
        repaint();
    }

    private void tick() {
        if (!running || paused) return;
        secondsRemaining--;
        if (secondsRemaining <= 0) {
            secondsRemaining = 0;
            failTimeout();
            return;
        }
        repaint();
    }

    private void submitPlan() {
        if (!running || paused) return;
        if (board.submit()) {
            running = false;
            timer.stop();
            int score = board.getScore();
            String summary = "Balanced all four district demands with " + board.getRemainingBudget()
                    + " budget left and environmental impact " + board.getImpact() + " / "
                    + board.getMaxImpact() + ".";
            frame.handleEnergyMissionEnd(new MissionResult("Energy Guardians", true, score,
                    board.getEcoPoints(), board.getGridHealth(), summary));
            return;
        }
        repaint();
    }

    private void failTimeout() {
        running = false;
        timer.stop();
        int score = board.getScore();
        String summary = "The planning clock ran out with " + board.getMetDemandCount()
                + " of 4 demands met. The grid was not balanced in time.";
        frame.handleEnergyMissionEnd(new MissionResult("Energy Guardians", false, score, 20,
                board.getGridHealth(), summary));
    }

    private void togglePause() {
        if (!running) return;
        if (paused) {
            resumeGame();
        } else {
            paused = true;
            timer.stop();
            List<String> lines = new ArrayList<String>();
            lines.add("The planning clock is paused.");
            lines.add("Resume when you are ready to keep allocating sources.");
            lines.add("The timer does not run while this panel is open.");
            pauseOverlay.showOverlay("Planning Paused", "Energy Guardians", lines,
                    "Press Esc again or use Resume.", new Color(66, 138, 82), 480, 360);
            setFooterVisible(false);
            repaint();
        }
    }

    private void resumeGame() {
        if (!running) return;
        paused = false;
        pauseOverlay.hideOverlay();
        setFooterVisible(true);
        timer.start();
        repaint();
    }

    private void setFooterVisible(boolean visible) {
        worldButton.setVisible(visible);
        resetButton.setVisible(visible);
        submitButton.setVisible(visible);
    }

    private void handleClick(int x, int y) {
        for (int district = 0; district < board.getDistrictCount(); district++) {
            for (int sourceIndex = 0; sourceIndex < EnergySource.values().length; sourceIndex++) {
                if (chipBounds(district, sourceIndex).contains(x, y)) {
                    board.assign(district, EnergySource.values()[sourceIndex]);
                    repaint();
                    return;
                }
            }
        }
    }

    private void updateHover(int x, int y) {
        int district = -1;
        int source = -1;
        for (int d = 0; d < board.getDistrictCount(); d++) {
            for (int s = 0; s < EnergySource.values().length; s++) {
                if (chipBounds(d, s).contains(x, y)) {
                    district = d;
                    source = s;
                    break;
                }
            }
            if (district >= 0) break;
        }
        if (district != hoverDistrict || source != hoverSource) {
            hoverDistrict = district;
            hoverSource = source;
            setCursor(source >= 0 ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR)
                    : java.awt.Cursor.getDefaultCursor());
            repaint();
        }
    }

    private java.awt.Rectangle rowBounds(int district) {
        return new java.awt.Rectangle(ROW_X, ROW_Y + district * (ROW_H + ROW_GAP), ROW_W, ROW_H);
    }

    private java.awt.Rectangle chipBounds(int district, int sourceIndex) {
        java.awt.Rectangle row = rowBounds(district);
        int x = CHIP_START_X + sourceIndex * (CHIP_W + CHIP_GAP);
        return new java.awt.Rectangle(x, row.y + CHIP_Y_OFFSET, CHIP_W, CHIP_H);
    }

    @Override
    protected void paintDesign(Graphics2D g) {
        drawHeader(g);
        drawPlanningPanel(g);
        drawInfoPanel(g);
        drawMessage(g);
    }

    private void drawHeader(Graphics2D g) {
        drawTitle(g, "Energy Guardians", 40, 58, EcoTheme.H1, EcoTheme.FOREST_DARK);
        g.setFont(EcoTheme.SMALL);
        g.setColor(new Color(42, 74, 54));
        g.drawString("Balance clean power for four districts before the planning clock runs out.",
                42, 86);

        String time = formatTime(secondsRemaining);
        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics fm = g.getFontMetrics();
        int w = Math.max(116, fm.stringWidth(time) + 46);
        int x = 960 - w;
        Color timerColor = secondsRemaining <= 30 ? new Color(178, 62, 52) : new Color(48, 112, 78);
        g.setColor(new Color(timerColor.getRed(), timerColor.getGreen(), timerColor.getBlue(), 36));
        g.fillRoundRect(x, 42, w, 28, 14, 14);
        g.setColor(timerColor);
        g.drawRoundRect(x, 42, w, 28, 14, 14);
        g.drawString("TIME " + time, x + 14, 61);

        g.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g.setColor(new Color(70, 90, 74));
        g.drawString("ESC pauses", x - 82, 61);
    }

    private void drawPlanningPanel(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 35));
        g.fillRoundRect(PLAN_X + 3, PLAN_Y + 4, PLAN_W, PLAN_H, 18, 18);
        g.setPaint(new GradientPaint(0, PLAN_Y, new Color(238, 245, 249),
                0, PLAN_Y + PLAN_H, new Color(246, 249, 239)));
        g.fillRoundRect(PLAN_X, PLAN_Y, PLAN_W, PLAN_H, 18, 18);
        g.setColor(new Color(140, 176, 150));
        g.drawRoundRect(PLAN_X, PLAN_Y, PLAN_W, PLAN_H, 18, 18);

        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(new Color(36, 74, 54));
        g.drawString("DISTRICT ALLOCATION TABLE", PLAN_X + 18, PLAN_Y + 23);
        g.setFont(SMALL);
        g.setColor(new Color(82, 100, 86));
        g.drawString("Click a source chip to assign it. Click the selected chip again to remove it.",
                PLAN_X + 210, PLAN_Y + 23);

        for (int i = 0; i < board.getDistrictCount(); i++) {
            drawDistrictRow(g, board.getDistrict(i), i);
        }
    }

    private void drawDistrictRow(Graphics2D g, EnergyDistrict district, int index) {
        java.awt.Rectangle r = rowBounds(index);
        boolean hovered = index == hoverDistrict;
        boolean met = district.isDemandMet();
        g.setColor(met ? new Color(238, 249, 232) : hovered ? new Color(255, 251, 242)
                : new Color(255, 253, 246));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        g.setColor(met ? new Color(120, 184, 126) : hovered ? new Color(214, 164, 90)
                : new Color(198, 210, 196));
        g.setStroke(new BasicStroke(met ? 1.8f : 1.1f));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
        g.setStroke(new BasicStroke(1f));

        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g.setColor(new Color(38, 66, 46));
        g.drawString(district.getName(), r.x + 14, r.y + 21);
        g.setFont(SMALL_BOLD);
        g.setColor(new Color(164, 112, 34));
        g.drawString("Demand " + district.getDemand(), r.x + 14, r.y + 38);
        g.setFont(SMALL);
        g.setColor(new Color(84, 100, 86));
        g.drawString("Site bonus: " + district.getPreferredSource().getLabel() + " +1",
                r.x + 14, r.y + 54);

        int supply = district.getSupply();
        int barW = 168;
        g.setColor(new Color(228, 234, 224));
        g.fillRoundRect(r.x + 14, r.y + 64, barW, 8, 4, 4);
        int filled = Math.min(barW, (int) Math.round(barW * Math.min(1.0, supply / (double) district.getDemand())));
        if (filled > 0) {
            g.setColor(met ? new Color(72, 156, 88) : new Color(210, 142, 62));
            g.fillRoundRect(r.x + 14, r.y + 64, filled, 8, 4, 4);
        }
        g.setFont(SMALL);
        g.setColor(met ? new Color(48, 128, 66) : new Color(112, 92, 58));
        g.drawString("Supply " + supply + " / " + district.getDemand(),
                r.x + 14, r.y + 84);

        EnergySource[] sources = EnergySource.values();
        for (int s = 0; s < sources.length; s++) {
            drawSourceChip(g, district, index, sources[s], s, chipBounds(index, s));
        }
    }

    private void drawSourceChip(Graphics2D g, EnergyDistrict district, int districtIndex,
                                EnergySource source, int sourceIndex, java.awt.Rectangle r) {
        boolean assigned = district.getAssignedSource() == source;
        boolean available = board.getAvailableCount(source) > 0 || assigned;
        boolean hover = districtIndex == hoverDistrict && sourceIndex == hoverSource;
        g.setColor(assigned ? new Color(source.getColor().getRed(), source.getColor().getGreen(),
                        source.getColor().getBlue(), 48)
                : hover && available ? new Color(248, 249, 242) : new Color(250, 251, 246));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 9, 9);
        g.setColor(assigned ? source.getColor() : available ? new Color(190, 204, 190)
                : new Color(214, 218, 210));
        g.setStroke(new BasicStroke(assigned ? 2f : 1f));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 9, 9);
        g.setStroke(new BasicStroke(1f));

        g.setColor(source.getColor());
        g.fillRoundRect(r.x + 6, r.y + 7, 6, 46, 3, 3);
        g.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g.setColor(available ? new Color(40, 60, 46) : new Color(152, 158, 150));
        g.drawString(fit(source.getLabel(), g.getFontMetrics(), r.width - 42), r.x + 17, r.y + 18);
        g.setFont(SMALL);
        g.setColor(new Color(92, 106, 92));
        g.drawString("+" + source.getOutput() + (source == district.getPreferredSource() ? "+1" : ""),
                r.x + 17, r.y + 33);
        g.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g.setColor(available ? new Color(164, 112, 34) : new Color(158, 158, 148));
        g.drawString(source.getCost() + " budget", r.x + 17, r.y + 47);
        g.setFont(new Font("Segoe UI", Font.BOLD, 9));
        g.setColor(available ? new Color(92, 120, 98) : new Color(170, 172, 164));
        g.drawString("x" + board.getAvailableCount(source), r.x + r.width - 19, r.y + 18);
        if (assigned) {
            g.setColor(source.getColor());
            g.fillOval(r.x + r.width - 20, r.y + r.height - 18, 13, 13);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(1.8f));
            g.drawPolyline(new int[] {r.x + r.width - 17, r.x + r.width - 14, r.x + r.width - 10},
                    new int[] {r.y + r.height - 12, r.y + r.height - 9, r.y + r.height - 15}, 3);
            g.setStroke(new BasicStroke(1f));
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
        g.drawString("GRID STATUS", x, INFO_Y + 24);

        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g.setColor(new Color(52, 64, 54));
        g.drawString("Budget", x, INFO_Y + 48);
        g.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g.setColor(new Color(164, 112, 34));
        String budget = board.getRemainingBudget() + " / " + board.getBudget();
        g.drawString(budget, x + w - g.getFontMetrics().stringWidth(budget), INFO_Y + 50);
        g.setColor(new Color(228, 224, 206));
        g.fillRoundRect(x, INFO_Y + 58, w, 10, 5, 5);
        int used = (int) Math.round(w * (board.getSpent() / (double) board.getBudget()));
        if (used > 0) {
            g.setColor(new Color(206, 152, 62));
            g.fillRoundRect(x, INFO_Y + 58, used, 10, 5, 5);
        }

        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g.setColor(new Color(52, 64, 54));
        g.drawString("Supply", x, INFO_Y + 92);
        g.setFont(new Font("Segoe UI", Font.BOLD, 22));
        g.setColor(new Color(48, 126, 74));
        String supply = board.getTotalSupply() + " / " + board.getTotalDemand();
        g.drawString(supply, x + w - g.getFontMetrics().stringWidth(supply), INFO_Y + 94);
        g.setColor(new Color(228, 234, 224));
        g.fillRoundRect(x, INFO_Y + 102, w, 10, 5, 5);
        int supplyW = (int) Math.round(w * Math.min(1.0, board.getTotalSupply()
                / (double) Math.max(1, board.getTotalDemand())));
        if (supplyW > 0) {
            g.setColor(board.getTotalSupply() >= board.getTotalDemand()
                    ? new Color(72, 156, 88) : new Color(210, 142, 62));
            g.fillRoundRect(x, INFO_Y + 102, supplyW, 10, 5, 5);
        }

        g.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g.setColor(board.getImpact() <= board.getMaxImpact()
                ? new Color(66, 128, 78) : new Color(178, 70, 58));
        g.drawString("Environmental impact " + board.getImpact() + " / " + board.getMaxImpact(),
                x, INFO_Y + 134);

        g.setColor(new Color(220, 228, 216));
        g.drawLine(x, INFO_Y + 146, x + w, INFO_Y + 146);

        g.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g.setColor(new Color(92, 104, 90));
        g.drawString("DISTRICT DEMAND", x, INFO_Y + 164);
        for (int i = 0; i < board.getDistrictCount(); i++) {
            EnergyDistrict d = board.getDistrict(i);
            boolean ok = d.isDemandMet();
            g.setFont(SMALL);
            g.setColor(ok ? new Color(48, 128, 68) : new Color(94, 80, 64));
            int gy = INFO_Y + 182 + i * 16;
            if (ok) {
                g.setStroke(new BasicStroke(1.8f));
                g.drawPolyline(new int[] {x + 1, x + 4, x + 9},
                        new int[] {gy - 4, gy - 1, gy - 7}, 3);
                g.setStroke(new BasicStroke(1f));
            } else {
                g.fillOval(x + 2, gy - 5, 4, 4);
            }
            g.drawString(fit(d.getName(), g.getFontMetrics(), 145), x + 13, gy);
            String val = d.getSupply() + " / " + d.getDemand();
            g.drawString(val, x + w - g.getFontMetrics().stringWidth(val), gy);
        }

        g.setColor(new Color(220, 228, 216));
        g.drawLine(x, INFO_Y + 252, x + w, INFO_Y + 252);

        g.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g.setColor(new Color(92, 104, 90));
        g.drawString("SOURCE CARDS LEFT", x, INFO_Y + 264);
        EnergySource[] sources = EnergySource.values();
        for (int i = 0; i < sources.length; i++) {
            EnergySource s = sources[i];
            int rowBaseline = INFO_Y + 281 + i * 18;
            g.setColor(s.getColor());
            g.fillRoundRect(x, rowBaseline - 9, 10, 10, 3, 3);
            g.setFont(SMALL);
            g.setColor(new Color(64, 80, 66));
            g.drawString(s.getLabel() + "  (" + s.getCost() + " budget, impact " + s.getImpact() + ")",
                    x + 16, rowBaseline);
            String count = "x" + board.getAvailableCount(s);
            g.setFont(SMALL_BOLD);
            g.setColor(new Color(64, 80, 66));
            g.drawString(count, x + w - g.getFontMetrics().stringWidth(count), rowBaseline);
        }

        g.setColor(new Color(220, 228, 216));
        g.drawLine(x, INFO_Y + 346, x + w, INFO_Y + 346);
        g.setFont(SMALL_BOLD);
        g.setColor(board.isGoalMet() ? new Color(48, 138, 72) : new Color(94, 80, 48));
        drawWrapped(g, "GOAL: meet all four demands, stay within budget and keep impact at "
                + board.getMaxImpact() + " or below.", x, INFO_Y + 354, w, 12, 3);
    }

    private void drawMessage(Graphics2D g) {
        int x = 310;
        int y = 604;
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

    private String formatTime(int seconds) {
        int safe = Math.max(0, seconds);
        return String.format("%d:%02d", safe / 60, safe % 60);
    }

    private List<String> wrapText(Graphics2D g, String text, int maxWidth) {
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
