package game;

import entity.PlayerEntity;
import levels.EnvironmentLevel;
import missions.MissionObjective;
import missions.MissionResult;
import missions.MissionState;
import objects.DepositStation;
import objects.GameObject;
import objects.WasteCategory;
import player.Inventory;
import player.InventoryItem;
import utilities.EcoTheme;
import world.GameMap;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Renders the world and HUD, owns the game loop and receives keyboard input.
 */
public class GamePanel extends JPanel {
    public interface Listener {
        void onMissionEnded(EnvironmentLevel level, MissionResult result);
        void onRestart();
        void onQuitToMenu();
    }

    private final GameEngine engine = new GameEngine();
    private final InputHandler input = new InputHandler();
    private final GameLoop loop;
    private final GameSession session;
    private final Listener listener;

    private EnvironmentLevel currentLevel;
    private boolean resultReported;

    public GamePanel(GameSession session, Listener listener) {
        this.session = session;
        this.listener = listener;
        setBackground(new Color(22, 48, 34));
        setFocusable(true);
        addKeyListener(input);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
            }
        });
        this.loop = new GameLoop(this);
    }

    public void start(EnvironmentLevel level) {
        this.currentLevel = level;
        this.resultReported = false;
        loop.stop();
        engine.startLevel(level, session.getProfile());
        loop.start();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                requestFocusInWindow();
            }
        });
    }

    public void stopLoop() {
        loop.stop();
    }

    public void clearMission() {
        stopLoop();
        engine.clearMission();
        currentLevel = null;
        resultReported = false;
    }

    public boolean isTimerRunning() {
        return loop.isRunning();
    }

    public int getTimeRemainingSeconds() {
        MissionState mission = engine.getMission();
        return mission == null ? -1 : mission.getTimeRemainingSeconds();
    }

    public MissionState getMission() {
        return engine.getMission();
    }

    public void tickFrame() {
        boolean menu = input.consumeMenu();
        boolean restart = input.consumeRestart();

        engine.update(input, getWidth(), getHeight());

        if (engine.isPaused()) {
            if (restart) {
                listener.onRestart();
                return;
            }
            if (menu) {
                listener.onQuitToMenu();
                return;
            }
        }

        if (!resultReported) {
            MissionResult result = engine.getLastResult();
            if (result != null) {
                resultReported = true;
                loop.stop();
                listener.onMissionEnded(currentLevel, result);
                return;
            }
        }
        repaint();
    }

    public void tickSecond() {
        engine.tickSecond();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        GameMap map = engine.getMap();
        if (map == null) {
            g.dispose();
            return;
        }

        int w = getWidth();
        int h = getHeight();
        int camX = engine.getCamera().getX();
        int camY = engine.getCamera().getY();

        map.draw(g, camX, camY, w, h);

        PlayerEntity player = engine.getPlayer();
        if (player != null) {
            player.draw(g, (int) player.getX() - camX, (int) player.getY() - camY);
        }

        drawVignette(g, w, h);
        drawHud(g, map, w, h);
        if (session.isShowMinimap()) drawMinimap(g, map, w);
        if (engine.isInventoryOpen()) drawInventory(g, w, h);
        if (engine.isPaused()) drawPause(g, w, h);

        g.dispose();
    }

    private void drawVignette(Graphics2D g, int w, int h) {
        g.setColor(new Color(0, 0, 0, 30));
        g.drawRect(0, 0, w - 1, h - 1);
        g.drawRect(1, 1, w - 3, h - 3);
    }

    private void drawHud(Graphics2D g, GameMap map, int w, int h) {
        MissionState mission = engine.getMission();
        if (mission == null) return;

        // Top bar
        g.setColor(new Color(18, 48, 32, 225));
        g.fillRect(0, 0, w, 56);
        g.setColor(new Color(120, 190, 130, 90));
        g.drawLine(0, 56, w, 56);

        g.setFont(EcoTheme.H2);
        g.setColor(Color.WHITE);
        g.drawString(mission.getLevelName(), 20, 36);

        // Timer
        int t = mission.getTimeRemainingSeconds();
        String time = String.format("%02d:%02d", t / 60, t % 60);
        g.setFont(new Font("Consolas", Font.BOLD, 26));
        g.setColor(t <= 30 ? new Color(255, 120, 100) : new Color(230, 245, 220));
        FontMetrics tfm = g.getFontMetrics();
        g.drawString(time, w / 2 - tfm.stringWidth(time) / 2, 38);

        g.setFont(EcoTheme.BODY_B);
        g.setColor(new Color(224, 238, 210));
        String eco = "Eco Points: " + session.getProfile().getTotalEcoPoints();
        FontMetrics efm = g.getFontMetrics();
        g.drawString(eco, w - 24 - efm.stringWidth(eco), 34);

        // Health
        int hx = 20;
        int hy = 72;
        String healthLabel = engine.getLevel() == null ? "HEALTH" : engine.getLevel().getHealthLabel();
        g.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g.setColor(new Color(225, 240, 220));
        g.drawString(healthLabel, hx, hy);
        int barX = hx + Math.max(62, g.getFontMetrics().stringWidth(healthLabel) + 10);
        g.setColor(new Color(0, 0, 0, 110));
        g.fillRoundRect(barX, hy - 12, 180, 15, 8, 8);
        int hp = Math.max(0, Math.min(100, mission.getHealth()));
        Color hpColor = hp > 55 ? new Color(104, 196, 108) : (hp > 25 ? new Color(230, 184, 82) : new Color(214, 86, 70));
        g.setColor(hpColor);
        g.fillRoundRect(barX, hy - 12, (int) (180 * (hp / 100.0)), 15, 8, 8);
        g.setColor(new Color(255, 255, 255, 160));
        g.drawRoundRect(barX, hy - 12, 180, 15, 8, 8);

        g.setFont(EcoTheme.SMALL);
        g.setColor(new Color(225, 240, 220));
        g.drawString("Mission Score: " + mission.getScore(), hx, hy + 22);
        g.drawString("Inventory: " + engine.getInventory().getUsedSpace() + "/" + engine.getInventory().getCapacity(), hx, hy + 41);
        if (engine.getLevel() != null) {
            String status = engine.getLevel().getStatusLine(mission, engine.getInventory());
            if (status != null && !status.isEmpty()) {
                g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g.setColor(new Color(186, 226, 178));
                g.drawString(status, hx, hy + 60);
            }
        }

        drawObjectives(g, mission, h);
        drawMessage(g, mission, w, h);
        drawPrompt(g, w, h);

        if (session.isShowHints()) {
            String controls = "WASD Move   |   E Interact   |   I Inventory   |   ESC Pause";
            g.setFont(EcoTheme.SMALL);
            FontMetrics fm = g.getFontMetrics();
            int cw = fm.stringWidth(controls) + 28;
            int cx = w / 2 - cw / 2;
            g.setColor(new Color(18, 44, 30, 190));
            g.fillRoundRect(cx, h - 32, cw, 22, 11, 11);
            g.setColor(new Color(220, 236, 214));
            g.drawString(controls, cx + 14, h - 17);
        }
    }

    private void drawObjectives(Graphics2D g, MissionState mission, int h) {
        List<MissionObjective> objectives = mission.getObjectives();
        int x = 20;
        int w = 330;
        int rowH = 26;
        int panelH = 44 + objectives.size() * rowH + 8;
        int y = h - 98 - panelH;

        g.setColor(new Color(16, 42, 28, 205));
        g.fillRoundRect(x, y, w, panelH, 14, 14);
        g.setColor(new Color(122, 196, 134, 70));
        g.drawRoundRect(x, y, w, panelH, 14, 14);

        g.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g.setColor(new Color(186, 226, 178));
        g.drawString("OBJECTIVES", x + 16, y + 24);

        g.setFont(EcoTheme.BODY);
        int rowY = y + 48;
        for (MissionObjective o : objectives) {
            boolean done = o.isComplete();
            WasteCategory waste = WasteCategory.fromObjectiveId(o.getId());
            Color rowColor = waste != null ? waste.getColor().brighter()
                    : (done ? new Color(124, 214, 138)
                    : (o.isBonus() ? EcoTheme.GOLD : new Color(232, 240, 226)));
            g.setColor(rowColor);
            if (done) {
                g.setStroke(new BasicStroke(2f));
                g.drawPolyline(new int[] {x + 15, x + 19, x + 25},
                        new int[] {rowY - 5, rowY - 1, rowY - 9}, 3);
                g.setStroke(new BasicStroke(1f));
                g.drawString(o.getDescription(), x + 30, rowY);
            } else {
                String mark = o.isBonus() ? "*" : "-";
                g.drawString(mark + " " + o.getDescription(), x + 16, rowY);
            }
            String progress = o.getProgressText();
            FontMetrics fm = g.getFontMetrics();
            g.setColor(done ? new Color(124, 214, 138) : rowColor);
            g.drawString(progress, x + w - 16 - fm.stringWidth(progress), rowY);
            rowY += rowH;
        }
    }

    private void drawMessage(Graphics2D g, MissionState mission, int w, int h) {
        String message = mission.getMessage();
        if (message == null || message.trim().isEmpty()) return;
        g.setFont(EcoTheme.BODY);
        FontMetrics fm = g.getFontMetrics();
        int maxWidth = 560;
        List<String> lines = wrap(message, fm, maxWidth);
        int boxW = maxWidth + 36;
        int boxH = 20 + lines.size() * 20;
        int x = w - boxW - 30;
        int y = h - 176 - boxH;
        if (y < 100) y = 100;
        g.setColor(new Color(250, 248, 236, 232));
        g.fillRoundRect(x, y, boxW, boxH, 16, 16);
        g.setColor(new Color(58, 108, 74));
        g.drawRoundRect(x, y, boxW, boxH, 16, 16);
        g.setColor(EcoTheme.TEXT);
        int ty = y + 24;
        for (String line : lines) {
            g.drawString(line, x + 18, ty);
            ty += 20;
        }
    }

    private void drawPrompt(Graphics2D g, int w, int h) {
        String prompt = engine.getPrompt();
        if (prompt == null || prompt.trim().isEmpty()) return;
        g.setFont(EcoTheme.BODY_B);
        FontMetrics fm = g.getFontMetrics();
        int boxW = fm.stringWidth(prompt) + 44;
        int x = w / 2 - boxW / 2;
        int y = h - 78;
        g.setColor(new Color(20, 48, 32, 230));
        g.fillRoundRect(x, y, boxW, 34, 17, 17);
        g.setColor(new Color(124, 206, 132));
        g.drawRoundRect(x, y, boxW, 34, 17, 17);
        g.setColor(Color.WHITE);
        g.drawString(prompt, x + 22, y + 23);
    }

    private void drawMinimap(Graphics2D g, GameMap map, int w) {
        int mw = 168;
        int mh = 124;
        int x = w - mw - 22;
        int y = 70;

        g.setColor(new Color(14, 36, 24, 220));
        g.fillRoundRect(x - 6, y - 6, mw + 12, mh + 26, 12, 12);
        g.setColor(new Color(124, 196, 134, 90));
        g.drawRoundRect(x - 6, y - 6, mw + 12, mh + 26, 12, 12);

        g.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g.setColor(new Color(190, 224, 186));
        g.drawString("MAP", x, y - 10);

        double scale = Math.min(mw / (double) map.getPixelWidth(), mh / (double) map.getPixelHeight());
        int drawW = (int) (map.getPixelWidth() * scale);
        int drawH = (int) (map.getPixelHeight() * scale);
        int ox = x + (mw - drawW) / 2;
        int oy = y + (mh - drawH) / 2;

        g.setColor(new Color(40, 62, 48));
        g.fillRect(ox, oy, drawW, drawH);
        for (int r = 0; r < map.getRows(); r++) {
            for (int c = 0; c < map.getCols(); c++) {
                Color col = map.getTile(c, r).getColor();
                g.setColor(col);
                int px = ox + (int) (c * GameMap.TILE_SIZE * scale);
                int py = oy + (int) (r * GameMap.TILE_SIZE * scale);
                int pw = Math.max(1, (int) (GameMap.TILE_SIZE * scale) + 1);
                int ph = Math.max(1, (int) (GameMap.TILE_SIZE * scale) + 1);
                g.fillRect(px, py, pw, ph);
            }
        }

        // object markers
        for (GameObject obj : map.getObjects()) {
            if (!obj.isActive()) continue;
            int px = ox + (int) (obj.getX() * scale);
            int py = oy + (int) (obj.getY() * scale);
            if (obj instanceof DepositStation) {
                WasteCategory waste = ((DepositStation) obj).getWasteCategory();
                if (waste != null) {
                    g.setColor(waste.getColor());
                    g.fillRect(px - 1, py - 1, 5, 5);
                    g.setColor(Color.WHITE);
                    g.drawRect(px - 1, py - 1, 5, 5);
                    continue;
                }
            }
            g.setColor(obj.isSolid() ? new Color(80, 160, 220) : new Color(242, 206, 92));
            g.fillRect(px, py, 3, 3);
        }

        PlayerEntity p = engine.getPlayer();
        if (p != null) {
            int px = ox + (int) (p.getX() * scale);
            int py = oy + (int) (p.getY() * scale);
            g.setColor(Color.WHITE);
            g.fillOval(px - 3, py - 3, 7, 7);
            g.setColor(new Color(38, 96, 56));
            g.fillOval(px - 1, py - 1, 3, 3);
        }
    }

    private void drawInventory(Graphics2D g, int w, int h) {
        g.setColor(new Color(6, 16, 10, 190));
        g.fillRect(0, 0, w, h);

        int panelW = 520;
        int panelH = 410;
        int x = w / 2 - panelW / 2;
        int y = h / 2 - panelH / 2;

        g.setColor(new Color(250, 248, 238));
        g.fillRoundRect(x, y, panelW, panelH, 22, 22);
        g.setColor(new Color(90, 150, 96));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x, y, panelW, panelH, 22, 22);
        g.setStroke(new BasicStroke(1f));

        g.setFont(EcoTheme.H1);
        g.setColor(EcoTheme.FOREST_DARK);
        g.drawString("Inventory", x + 28, y + 46);

        Inventory inv = engine.getInventory();
        g.setFont(EcoTheme.BODY);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Capacity used: " + inv.getUsedSpace() + " / " + inv.getCapacity(), x + 28, y + 72);

        g.setColor(new Color(228, 236, 218));
        g.fillRoundRect(x + 24, y + 86, panelW - 48, panelH - 156, 14, 14);

        List<InventoryItem> items = inv.getItems();
        g.setFont(EcoTheme.BODY_B);
        int rowY = y + 120;
        if (items.isEmpty()) {
            g.setColor(EcoTheme.MUTED);
            g.setFont(EcoTheme.BODY);
            g.drawString("Your pack is empty.", x + 44, rowY);
        } else {
            for (InventoryItem item : items) {
                g.setColor(itemColor(item.getId()));
                g.fillRoundRect(x + 40, rowY - 18, 30, 24, 8, 8);
                g.setColor(new Color(32, 44, 34));
                g.drawString(item.getName(), x + 82, rowY);
                String count = "x" + item.getQuantity();
                FontMetrics fm = g.getFontMetrics();
                g.setColor(EcoTheme.MUTED);
                g.drawString(count, x + panelW - 60 - fm.stringWidth(count), rowY);
                rowY += 34;
            }
        }

        g.setFont(EcoTheme.SMALL);
        g.setColor(EcoTheme.MUTED);
        g.drawString("Press I to close. Tip: deposit items at the matching station to score points.", x + 28, y + panelH - 28);
    }

    private void drawPause(Graphics2D g, int w, int h) {
        g.setColor(new Color(6, 16, 10, 200));
        g.fillRect(0, 0, w, h);

        int panelW = 480;
        int panelH = 320;
        int x = w / 2 - panelW / 2;
        int y = h / 2 - panelH / 2;

        g.setColor(new Color(250, 248, 238));
        g.fillRoundRect(x, y, panelW, panelH, 24, 24);
        g.setColor(new Color(90, 150, 96));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(x, y, panelW, panelH, 24, 24);
        g.setStroke(new BasicStroke(1f));

        g.setFont(EcoTheme.TITLE);
        g.setColor(EcoTheme.FOREST_DARK);
        String title = "Paused";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(title, x + panelW / 2 - fm.stringWidth(title) / 2, y + 62);

        g.setFont(EcoTheme.BODY_B);
        g.setColor(EcoTheme.TEXT);
        g.drawString("ESC   Resume mission", x + 80, y + 124);
        g.drawString("R     Restart mission", x + 80, y + 164);
        g.drawString("M     Quit to main menu", x + 80, y + 204);

        g.setFont(EcoTheme.SMALL);
        g.setColor(EcoTheme.MUTED);
        String tip = "Your progress in this mission is reset if you restart.";
        g.drawString(tip, x + 80, y + 260);
    }

    private Color itemColor(String id) {
        WasteCategory waste = WasteCategory.fromItemId(id);
        if (waste != null) return waste.getColor();
        if ("sapling".equals(id) || "seed".equals(id)) return new Color(124, 188, 96);
        if ("pine_seed".equals(id)) return new Color(56, 132, 72);
        if ("oak_seed".equals(id)) return new Color(184, 142, 62);
        if ("fern_seed".equals(id)) return new Color(76, 168, 142);
        if ("branch".equals(id)) return new Color(142, 102, 62);
        if ("water".equals(id) || "water_can".equals(id)) return new Color(84, 158, 216);
        if ("repair_kit".equals(id)) return new Color(222, 154, 74);
        if ("tool".equals(id) || "orchid".equals(id)) return new Color(214, 182, 84);
        return new Color(140, 160, 140);
    }

    private List<String> wrap(String text, FontMetrics fm, int maxWidth) {
        java.util.ArrayList<String> lines = new java.util.ArrayList<String>();
        StringBuilder current = new StringBuilder();
        String[] words = text.split(" ");
        for (int i = 0; i < words.length; i++) {
            String candidate = current.length() == 0 ? words[i] : current + " " + words[i];
            if (fm.stringWidth(candidate) > maxWidth && current.length() > 0) {
                lines.add(current.toString());
                current = new StringBuilder(words[i]);
            } else {
                current = new StringBuilder(candidate);
            }
        }
        if (current.length() > 0) lines.add(current.toString());
        return lines;
    }
}
