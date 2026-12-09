package ui.screens;

import forest.ForestTerrain;
import forest.ForestTool;
import instructions.GameInstructions;
import objects.WasteCategory;
import ui.EcoQuestFrame;
import ui.components.EcoButton;
import utilities.EcoTheme;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * One reusable instruction screen driven by {@link GameInstructions}.
 */
public class InstructionScreen extends BaseScreen {
    private static final int CONTENT_WIDTH = 888;
    private static final int CONTENT_PAD = 24;

    private final JScrollPane scrollPane;
    private final EcoButton startButton;
    private final EcoButton backButton;
    private GameInstructions instructions;

    public InstructionScreen(final EcoQuestFrame frame) {
        super(frame);

        scrollPane = new JScrollPane();
        scrollPane.setBounds(40, 116, 920, 506);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.addMouseWheelListener(new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                scrollPane.getVerticalScrollBar().setValue(
                        scrollPane.getVerticalScrollBar().getValue() + e.getWheelRotation() * 34);
            }
        });
        scrollPane.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                java.awt.Component view = scrollPane.getViewport().getView();
                if (view instanceof InstructionDocument) {
                    ((InstructionDocument) view).updateWidth(scrollPane.getViewport().getWidth());
                }
            }
        });
        add(scrollPane);

        backButton = new EcoButton("Back", EcoButton.Style.SECONDARY);
        backButton.setBounds(40, 638, 170, 46);
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.cancelInstructions();
            }
        });
        add(backButton);

        startButton = new EcoButton("Start Game");
        startButton.setBounds(790, 638, 170, 46);
        startButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.startPendingLevel();
            }
        });
        add(startButton);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"), "instructions-back");
        getActionMap().put("instructions-back", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.cancelInstructions();
            }
        });
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ENTER"), "instructions-start");
        getActionMap().put("instructions-start", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.startPendingLevel();
            }
        });
    }

    public void showInstructions(GameInstructions content) {
        this.instructions = content;
        if (content == null) {
            scrollPane.setViewportView(new JPanel());
        } else {
            final InstructionDocument document = new InstructionDocument(content);
            scrollPane.setViewportView(document);
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    document.updateWidth(scrollPane.getViewport().getWidth());
                }
            });
        }
        scrollPane.getVerticalScrollBar().setValue(0);
        repaint();
    }

    public GameInstructions getInstructions() {
        return instructions;
    }

    @Override
    public void doLayout() {
        super.doLayout();
        if (scrollPane != null && scrollPane.getViewport() != null) {
            java.awt.Component view = scrollPane.getViewport().getView();
            int vw = scrollPane.getViewport().getWidth();
            if (view instanceof InstructionDocument && vw > 0) {
                ((InstructionDocument) view).updateWidth(vw);
            }
        }
    }

    @Override
    public void onShow() {
        scrollPane.getVerticalScrollBar().setValue(0);
        scrollPane.revalidate();
        scrollPane.repaint();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                startButton.requestFocusInWindow();
            }
        });
        repaint();
    }

    @Override
    protected void paintDesign(Graphics2D g) {
        String title = instructions == null ? "Game Instructions" : instructions.getTitle();
        drawTitle(g, title, 40, 66, EcoTheme.H1, EcoTheme.FOREST_DARK);
        g.setFont(EcoTheme.BODY);
        g.setColor(new Color(42, 70, 50));
        g.drawString(instructions == null ? "" : instructions.getSubtitle(), 42, 92);

        if (instructions != null) {
            String chip = instructions.isTimed() ? "TIMED MISSION" : "NO TIME LIMIT";
            Color chipColor = instructions.isTimed() ? new Color(196, 128, 48) : new Color(58, 140, 82);
            g.setFont(new Font("Segoe UI", Font.BOLD, 11));
            FontMetrics fm = g.getFontMetrics();
            int w = fm.stringWidth(chip) + 24;
            int x = 960 - w;
            g.setColor(new Color(chipColor.getRed(), chipColor.getGreen(), chipColor.getBlue(), 38));
            g.fillRoundRect(x, 52, w, 26, 13, 13);
            g.setColor(chipColor);
            g.drawRoundRect(x, 52, w, 26, 13, 13);
            g.drawString(chip, x + 12, 69);
        }

        g.setFont(EcoTheme.SMALL);
        g.setColor(EcoTheme.MUTED);
        String hint = "Scroll to read every section. Enter starts, Esc goes back.";
        FontMetrics hfm = g.getFontMetrics();
        g.drawString(hint, 500 - hfm.stringWidth(hint) / 2, 666);
    }

    private final class InstructionDocument extends JPanel implements Scrollable {
        private final GameInstructions content;
        private int documentWidth = CONTENT_WIDTH;

        InstructionDocument(GameInstructions content) {
            this.content = content;
            setOpaque(false);
            setLayout(null);
            setPreferredSize(new Dimension(documentWidth, measureHeight(documentWidth)));
        }

        void updateWidth(int width) {
            int safe = Math.max(320, width > 0 ? width : CONTENT_WIDTH);
            if (Math.abs(safe - documentWidth) > 1) {
                documentWidth = safe;
                revalidate();
                repaint();
            }
        }

        private int measureHeight(int totalWidth) {
            int safeWidth = Math.max(320, totalWidth);
            BufferedImage image = new BufferedImage(safeWidth, 40, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int height = drawContent(g, safeWidth, false);
            g.dispose();
            return height + 24;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(documentWidth, measureHeight(documentWidth));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return Math.max(80, visibleRect.height - 40);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(new Color(252, 250, 242, 246));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            drawContent(g, getWidth(), true);
            g.dispose();
        }

        private int drawContent(Graphics2D g, int totalWidth, boolean paint) {
            int x = CONTENT_PAD;
            int width = Math.max(280, totalWidth - CONTENT_PAD * 2);
            int y = 18;

            y = drawGoal(g, x, y, width, paint);
            y = drawVisual(g, x, y, width, paint);
            y = drawControls(g, x, y, width, paint);
            y = drawNumbered(g, "How to Play", 3, content.getHowToPlay(), x, y, width, paint);
            y = drawBullets(g, "Rules", 4, content.getRules(), x, y, width, paint, new Color(178, 76, 62));
            y = drawBullets(g, "Resources", 5, content.getResources(), x, y, width, paint, new Color(56, 126, 174));
            y = drawBullets(g, "Scoring", 6, content.getScoring(), x, y, width, paint, new Color(184, 138, 44));
            y = drawBullets(g, "Special Mechanics", 7, content.getSpecialMechanics(), x, y, width, paint,
                    new Color(104, 92, 166));
            y = drawWinLose(g, x, y, width, paint);
            if (content.getNote() != null && !content.getNote().isEmpty()) {
                y = drawNote(g, x, y, width, paint);
            }
            return y + 12;
        }

        private int drawGoal(Graphics2D g, int x, int y, int width, boolean paint) {
            int pad = 16;
            g.setFont(EcoTheme.BODY);
            FontMetrics fm = g.getFontMetrics();
            int textW = width - pad * 2 - 48;
            int textH = wrappedHeight(g, content.getGoal(), fm, textW, 20);
            // Keep a full line of breathing room between the wrapped goal and
            // the timer note, even on the narrowest supported scroll viewport.
            int h = Math.max(112, textH + 80);
            if (paint) {
                g.setColor(new Color(230, 242, 226));
                g.fillRoundRect(x, y, width, h, 16, 16);
                g.setColor(new Color(98, 158, 104));
                g.drawRoundRect(x, y, width, h, 16, 16);
                g.setColor(new Color(64, 132, 86));
                g.fillOval(x + 14, y + 16, 28, 28);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(1.8f));
                g.drawOval(x + 20, y + 22, 16, 16);
                g.setStroke(new BasicStroke(1f));
                g.fillOval(x + 26, y + 28, 4, 4);
                g.setFont(new Font("Segoe UI", Font.BOLD, 14));
                g.setColor(new Color(38, 84, 52));
                g.drawString("GOAL", x + 54, y + 27);
                g.setFont(EcoTheme.BODY);
                g.setColor(EcoTheme.TEXT);
                drawWrapped(g, content.getGoal(), x + 54, y + 49, textW, fm, 20, true);
                g.setFont(EcoTheme.SMALL);
                g.setColor(new Color(88, 110, 88));
                g.drawString(content.isTimed()
                        ? "The countdown starts only after you press Start Game."
                        : "There is no time limit - take your time to plan.",
                        x + 54, y + h - 12);
            }
            return y + h + 16;
        }

        private int drawVisual(Graphics2D g, int x, int y, int width, boolean paint) {
            switch (content.getVisual()) {
                case RIVER_COLORS:
                    return drawRiverColours(g, x, y, width, paint);
                case FOREST_LEGEND:
                    return drawForestLegend(g, x, y, width, paint);
                case COASTAL_PLAN:
                    return drawCoastalPlan(g, x, y, width, paint);
                case ENERGY_GRID:
                    return drawEnergyGrid(g, x, y, width, paint);
                case NONE:
                default:
                    return y;
            }
        }

        private int drawRiverColours(Graphics2D g, int x, int y, int width, boolean paint) {
            int h = 96;
            if (paint) {
                panel(g, x, y, width, h, new Color(234, 244, 248));
                g.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g.setColor(new Color(42, 86, 112));
                g.drawString("SAME WASTE, SAME COLOUR - ITEM, BIN, MINIMAP AND HUD", x + 16, y + 23);
                int cx = x + 24;
                WasteCategory[] categories = {WasteCategory.TRASH, WasteCategory.PLASTIC};
                for (int i = 0; i < categories.length; i++) {
                    WasteCategory category = categories[i];
                    drawWasteItem(g, category, cx, y + 39);
                    g.setColor(new Color(70, 88, 80));
                    g.setFont(EcoTheme.SMALL);
                    g.drawString(category.getDisplayName(), cx + 38, y + 55);
                    g.setColor(category.getColor().darker());
                    g.drawString("T = trash   P = plastic", cx + 38, y + 74);
                    drawArrowRight(g, cx + 178, y + 54);
                    drawMiniBin(g, category, cx + 224, y + 38);
                    cx += 390;
                }
            }
            return y + h + 16;
        }

        private int drawForestLegend(Graphics2D g, int x, int y, int width, boolean paint) {
            int h = 216;
            if (paint) {
                panel(g, x, y, width, h, new Color(239, 245, 232));
                g.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g.setColor(new Color(42, 82, 50));
                g.drawString("TERRAIN LEGEND", x + 16, y + 22);
                ForestTerrain[] terrains = ForestTerrain.values();
                int colW = (width - 32) / terrains.length;
                for (int i = 0; i < terrains.length; i++) {
                    ForestTerrain terrain = terrains[i];
                    int tx = x + 16 + i * colW;
                    g.setColor(terrain.getColor());
                    g.fillRoundRect(tx, y + 32, 30, 24, 6, 6);
                    drawTerrainPattern(g, terrain, tx, y + 32, 30, 24);
                    g.setColor(new Color(42, 62, 46));
                    g.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    g.drawString(terrain.getShortLabel(), tx + 36, y + 47);
                    g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                    g.setColor(new Color(86, 102, 86));
                    String tip = terrain == ForestTerrain.DRY ? "Pine 3 RP"
                            : terrain == ForestTerrain.RICH ? "Oak / restored"
                            : terrain == ForestTerrain.WET ? "Willow 4 RP"
                            : terrain == ForestTerrain.WATER ? "Willow within 2"
                            : terrain == ForestTerrain.DAMAGED ? "Restore 3 RP"
                            : "Blocked";
                    g.drawString(tip, tx + 36, y + 61);
                }

                g.setColor(new Color(200, 216, 198));
                g.drawLine(x + 16, y + 78, x + width - 16, y + 78);
                g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g.setColor(new Color(42, 82, 50));
                g.drawString("RESTORATION COSTS (RP)", x + 16, y + 99);

                ForestTool[] tools = ForestTool.values();
                int cellW = (width - 32) / tools.length;
                for (int i = 0; i < tools.length; i++) {
                    ForestTool tool = tools[i];
                    int tx = x + 16 + i * cellW;
                    g.setColor(new Color(255, 255, 255, 180));
                    g.fillRoundRect(tx, y + 110, cellW - 8, 46, 10, 10);
                    g.setColor(new Color(182, 204, 180));
                    g.drawRoundRect(tx, y + 110, cellW - 8, 46, 10, 10);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    g.setColor(new Color(42, 82, 50));
                    g.drawString(tool.getLabel(), tx + 7, y + 128);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    g.setColor(tool == ForestTool.REMOVE ? new Color(128, 104, 62) : new Color(164, 112, 34));
                    g.drawString(tool == ForestTool.REMOVE ? "refund" : tool.getRestorationCost() + " RP", tx + 7, y + 147);
                }

                g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g.setColor(new Color(92, 108, 92));
                g.drawString("Pine raises health +5, Oak +7, Willow +6. A habitat needs 2 trees within 2 tiles and water within 3.",
                        x + 16, y + 181);
                g.drawString("Trees need a one-tile orthogonal gap. Restored damaged land becomes Rich Soil.",
                        x + 16, y + 198);
            }
            return y + h + 16;
        }

        private int drawCoastalPlan(Graphics2D g, int x, int y, int width, boolean paint) {
            int h = 146;
            if (paint) {
                panel(g, x, y, width, h, new Color(232, 245, 248));
                g.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g.setColor(new Color(28, 92, 112));
                g.drawString("SIX ZONES  ->  MATCH THE RIGHT MEASURE  ->  BUDGET 18", x + 16, y + 23);

                String[] zones = {"North Beach", "Coral Shallows", "River Mouth", "Fishing Harbour", "Mangrove Bay", "Sea Grass Meadow"};
                String[] risks = {"Coastal erosion", "Coral bleaching", "Farm runoff", "Plastic litter", "Storm surge", "Anchor damage"};
                Color[] colors = {new Color(178, 90, 66), new Color(160, 96, 172),
                        new Color(160, 96, 172), new Color(198, 118, 62),
                        new Color(74, 118, 176), new Color(74, 118, 176)};
                int gap = 8;
                int colW = (width - 32 - gap * 2) / 3;
                for (int i = 0; i < zones.length; i++) {
                    int col = i % 3;
                    int row = i / 3;
                    int tx = x + 16 + col * (colW + gap);
                    int ty = y + 34 + row * 46;
                    g.setColor(new Color(255, 255, 255, 185));
                    g.fillRoundRect(tx, ty, colW, 38, 8, 8);
                    g.setColor(colors[i]);
                    g.fillRoundRect(tx, ty, 7, 38, 4, 4);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g.setColor(new Color(42, 72, 78));
                    g.drawString(zones[i], tx + 14, ty + 15);
                    g.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                    g.setColor(new Color(112, 88, 72));
                    g.drawString(risks[i], tx + 14, ty + 29);
                }

                g.setColor(new Color(206, 228, 224));
                g.drawLine(x + 16, y + 118, x + width - 16, y + 118);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g.setColor(new Color(48, 86, 88));
                g.drawString("Protect 5 of 6 zones and reach 70% health. Right-click refunds a measure. "
                        + "There is no timer and no failure state.", x + 16, y + 136);
            }
            return y + h + 16;
        }

        private int drawEnergyGrid(Graphics2D g, int x, int y, int width, boolean paint) {
            int h = 152;
            if (paint) {
                panel(g, x, y, width, h, new Color(250, 243, 226));
                g.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g.setColor(new Color(126, 84, 32));
                g.drawString("FOUR DISTRICTS  <-  LIMITED CLEAN SOURCES  |  BUDGET 12  |  IMPACT <= 4",
                        x + 16, y + 23);

                String[] districts = {"Sunny Acres", "Windy Ridge", "River Town", "Geo Springs"};
                String[] demands = {"Demand 4", "Demand 4", "Demand 5", "Demand 3"};
                String[] preferred = {"Solar +1", "Wind +1", "Hydro +1", "Geo +1"};
                int gap = 8;
                int colW = (width - 32 - gap * 3) / 4;
                for (int i = 0; i < districts.length; i++) {
                    int tx = x + 16 + i * (colW + gap);
                    g.setColor(new Color(255, 255, 255, 180));
                    g.fillRoundRect(tx, y + 34, colW, 48, 8, 8);
                    g.setColor(new Color(192, 146, 62));
                    g.fillRoundRect(tx, y + 34, colW, 5, 4, 4);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g.setColor(new Color(74, 60, 40));
                    g.drawString(districts[i], tx + 8, y + 52);
                    g.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                    g.setColor(new Color(128, 92, 48));
                    g.drawString(demands[i], tx + 8, y + 65);
                    g.setColor(new Color(56, 116, 76));
                    g.drawString(preferred[i], tx + 8, y + 77);
                }

                String[] cards = {"Solar x2", "Wind x2", "Hydro x1", "Geo x1"};
                String[] detail = {"+3 / cost 2 / impact 0", "+3 / cost 2 / impact 0",
                        "+6 / cost 4 / impact 2", "+5 / cost 4 / impact 1"};
                for (int i = 0; i < cards.length; i++) {
                    int tx = x + 16 + i * (colW + gap);
                    g.setColor(new Color(255, 251, 240));
                    g.fillRoundRect(tx, y + 90, colW, 32, 7, 7);
                    g.setColor(new Color(206, 176, 112));
                    g.drawRoundRect(tx, y + 90, colW, 32, 7, 7);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 9));
                    g.setColor(new Color(96, 70, 34));
                    g.drawString(cards[i], tx + 7, y + 104);
                    g.setFont(new Font("Segoe UI", Font.PLAIN, 8));
                    g.setColor(new Color(124, 100, 64));
                    g.drawString(detail[i], tx + 7, y + 116);
                }

                g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g.setColor(new Color(112, 86, 48));
                g.drawString("Meet all four demands before the 180-second clock ends. ESC pauses the planning timer.",
                        x + 16, y + 142);
            }
            return y + h + 16;
        }

        private int drawControls(Graphics2D g, int x, int y, int width, boolean paint) {
            y = sectionHeader(g, "Controls", 2, x, y, width, paint, new Color(56, 126, 174));
            List<GameInstructions.Control> controls = content.getControls();
            int keyColumn = 166;
            for (int i = 0; i < controls.size(); i++) {
                GameInstructions.Control control = controls.get(i);
                g.setFont(new Font("Segoe UI", Font.BOLD, 11));
                FontMetrics keyFm = g.getFontMetrics();
                int keyW = Math.min(keyColumn - 16, keyFm.stringWidth(control.getKey()) + 20);
                g.setFont(EcoTheme.BODY);
                FontMetrics bodyFm = g.getFontMetrics();
                int textW = width - keyColumn - 8;
                int textH = wrappedHeight(g, control.getAction(), bodyFm, textW, 18);
                int rowH = Math.max(28, textH + 8);
                if (paint) {
                    g.setColor(new Color(246, 249, 244));
                    g.fillRoundRect(x, y, width, rowH, 10, 10);
                    g.setColor(new Color(212, 224, 208));
                    g.drawRoundRect(x, y, width, rowH, 10, 10);
                    g.setColor(new Color(238, 244, 250));
                    g.fillRoundRect(x + 6, y + 5, keyW, rowH - 10, 8, 8);
                    g.setColor(new Color(108, 146, 174));
                    g.drawRoundRect(x + 6, y + 5, keyW, rowH - 10, 8, 8);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    g.setColor(new Color(32, 82, 112));
                    FontMetrics fm = g.getFontMetrics();
                    g.drawString(control.getKey(), x + 6 + keyW / 2 - fm.stringWidth(control.getKey()) / 2,
                            y + rowH / 2 + fm.getAscent() / 2 - 2);
                    g.setFont(EcoTheme.BODY);
                    g.setColor(EcoTheme.TEXT);
                    drawWrapped(g, control.getAction(), x + keyColumn, y + 6, textW, bodyFm, 18, true);
                }
                y += rowH + 4;
            }
            return y + 12;
        }

        private int drawNumbered(Graphics2D g, String title, int number, List<String> lines,
                                 int x, int y, int width, boolean paint) {
            y = sectionHeader(g, title, number, x, y, width, paint, new Color(64, 132, 86));
            for (int i = 0; i < lines.size(); i++) {
                y = drawListLine(g, lines.get(i), x, y, width, paint,
                        new Color(64, 132, 86), String.valueOf(i + 1));
            }
            return y + 12;
        }

        private int drawBullets(Graphics2D g, String title, int number, List<String> lines,
                                int x, int y, int width, boolean paint, Color color) {
            y = sectionHeader(g, title, number, x, y, width, paint, color);
            for (int i = 0; i < lines.size(); i++) {
                y = drawListLine(g, lines.get(i), x, y, width, paint, color, null);
            }
            return y + 12;
        }

        private int drawListLine(Graphics2D g, String text, int x, int y, int width,
                                 boolean paint, Color color, String number) {
            g.setFont(EcoTheme.BODY);
            FontMetrics fm = g.getFontMetrics();
            int textW = width - 34;
            int h = wrappedHeight(g, text, fm, textW, 19);
            if (paint) {
                if (number == null) {
                    g.setColor(color);
                    g.fillOval(x + 4, y + 6, 7, 7);
                } else {
                    g.setColor(color);
                    g.fillOval(x, y + 1, 20, 20);
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    FontMetrics nfm = g.getFontMetrics();
                    g.drawString(number, x + 10 - nfm.stringWidth(number) / 2, y + 15);
                }
                g.setFont(EcoTheme.BODY);
                g.setColor(EcoTheme.TEXT);
                drawWrapped(g, text, x + 30, y + 2, textW, fm, 19, true);
            }
            return y + Math.max(22, h + 3);
        }

        private int drawWinLose(Graphics2D g, int x, int y, int width, boolean paint) {
            y = sectionHeader(g, "How to Win / How to Lose", 8, x, y, width, paint, new Color(64, 132, 86));
            int gap = 12;
            int cardW = (width - gap) / 2;
            int leftH = blockHeight(g, content.getWin(), cardW - 28);
            int rightH = blockHeight(g, content.getLose(), cardW - 28);
            int cardH = Math.max(leftH, rightH) + 48;
            if (paint) {
                drawWinLoseCard(g, "WIN", true, content.getWin(), x, y, cardW, cardH,
                        new Color(228, 242, 226), new Color(58, 140, 82));
                drawWinLoseCard(g, "LOSE", false, content.getLose(), x + cardW + gap, y, cardW, cardH,
                        new Color(250, 234, 228), new Color(178, 76, 62));
            }
            return y + cardH + 14;
        }

        private void drawWinLoseCard(Graphics2D g, String title, boolean isWin, List<String> lines,
                                     int x, int y, int width, int height, Color fill, Color accent) {
            g.setColor(fill);
            g.fillRoundRect(x, y, width, height, 14, 14);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 120));
            g.drawRoundRect(x, y, width, height, 14, 14);
            g.setColor(accent);
            g.setFont(new Font("Segoe UI", Font.BOLD, 13));
            if (isWin) {
                g.setStroke(new BasicStroke(2.2f));
                g.drawPolyline(new int[] {x + 15, x + 19, x + 26},
                        new int[] {y + 18, y + 22, y + 13}, 3);
                g.setStroke(new BasicStroke(1f));
                g.drawString(title, x + 31, y + 22);
            } else {
                g.drawString("x " + title, x + 14, y + 22);
            }
            g.setFont(EcoTheme.BODY);
            g.setColor(EcoTheme.TEXT);
            int ty = y + 42;
            for (int i = 0; i < lines.size(); i++) {
                ty = drawWrapped(g, lines.get(i), x + 14, ty, width - 28, g.getFontMetrics(), 18, true);
                ty += 4;
            }
        }

        private int drawNote(Graphics2D g, int x, int y, int width, boolean paint) {
            g.setFont(EcoTheme.SMALL);
            FontMetrics fm = g.getFontMetrics();
            int w = width - 28;
            int h = wrappedHeight(g, content.getNote(), fm, w, 17) + 22;
            if (paint) {
                g.setColor(new Color(255, 249, 226));
                g.fillRoundRect(x, y, width, h, 12, 12);
                g.setColor(new Color(208, 182, 112));
                g.drawRoundRect(x, y, width, h, 12, 12);
                g.setColor(new Color(112, 92, 42));
                drawWrapped(g, content.getNote(), x + 14, y + 16, w, fm, 17, true);
            }
            return y + h + 8;
        }

        private int sectionHeader(Graphics2D g, String title, int number, int x, int y,
                                  int width, boolean paint, Color color) {
            if (paint) {
                g.setColor(color);
                g.fillOval(x, y, 26, 26);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics nfm = g.getFontMetrics();
                String num = String.valueOf(number);
                g.drawString(num, x + 13 - nfm.stringWidth(num) / 2, y + 18);
                g.setFont(new Font("Segoe UI", Font.BOLD, 18));
                g.setColor(new Color(38, 70, 46));
                g.drawString(title.toUpperCase(), x + 36, y + 19);
                g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 90));
                g.drawLine(x + 36, y + 25, x + width, y + 25);
            }
            return y + 34;
        }

        private int blockHeight(Graphics2D g, List<String> lines, int width) {
            g.setFont(EcoTheme.BODY);
            FontMetrics fm = g.getFontMetrics();
            int h = 0;
            for (int i = 0; i < lines.size(); i++) {
                h += wrappedHeight(g, lines.get(i), fm, width, 18) + 4;
            }
            return h;
        }

        private int wrappedHeight(Graphics2D g, String text, FontMetrics fm, int maxWidth, int lineHeight) {
            List<String> lines = wrapText(text, fm, maxWidth);
            return Math.max(lineHeight, lines.size() * lineHeight);
        }

        private int drawWrapped(Graphics2D g, String text, int x, int y, int maxWidth,
                                FontMetrics fm, int lineHeight, boolean paint) {
            List<String> lines = wrapText(text, fm, maxWidth);
            int lineY = y + fm.getAscent();
            for (int i = 0; i < lines.size(); i++) {
                if (paint) g.drawString(lines.get(i), x, lineY);
                lineY += lineHeight;
            }
            return y + lines.size() * lineHeight;
        }

        private List<String> wrapText(String text, FontMetrics fm, int maxWidth) {
            java.util.ArrayList<String> result = new java.util.ArrayList<String>();
            if (text == null) return result;
            String[] words = text.split(" ");
            StringBuilder line = new StringBuilder();
            for (int i = 0; i < words.length; i++) {
                String candidate = line.length() == 0 ? words[i] : line + " " + words[i];
                if (fm.stringWidth(candidate) > maxWidth && line.length() > 0) {
                    result.add(line.toString());
                    line = new StringBuilder(words[i]);
                } else {
                    line = new StringBuilder(candidate);
                }
            }
            if (line.length() > 0) result.add(line.toString());
            return result;
        }

        private void panel(Graphics2D g, int x, int y, int width, int height, Color color) {
            g.setColor(color);
            g.fillRoundRect(x, y, width, height, 14, 14);
            g.setColor(new Color(148, 178, 150));
            g.drawRoundRect(x, y, width, height, 14, 14);
        }

        private void drawWasteItem(Graphics2D g, WasteCategory category, int x, int y) {
            g.setColor(category.getColor());
            g.fillRoundRect(x, y, 26, 26, 8, 8);
            g.setColor(category.getColor().darker());
            g.drawRoundRect(x, y, 26, 26, 8, 8);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g.drawString(category.getIcon(), x + 9, y + 18);
        }

        private void drawMiniBin(Graphics2D g, WasteCategory category, int x, int y) {
            g.setColor(category.getColor());
            g.fillRoundRect(x, y, 38, 40, 7, 7);
            g.setColor(category.getColor().brighter());
            g.fillRoundRect(x + 3, y - 7, 32, 12, 5, 5);
            g.setColor(category.getColor().darker());
            g.drawRoundRect(x, y, 38, 40, 7, 7);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g.drawString(category.getIcon(), x + 13, y + 27);
        }

        private void drawArrowRight(Graphics2D g, int x, int y) {
            g.setColor(new Color(70, 108, 88));
            g.setStroke(new BasicStroke(2f));
            g.drawLine(x, y, x + 28, y);
            g.drawLine(x + 20, y - 6, x + 28, y);
            g.drawLine(x + 20, y + 6, x + 28, y);
            g.setStroke(new BasicStroke(1f));
        }

        private void drawTerrainPattern(Graphics2D g, ForestTerrain terrain, int x, int y, int w, int h) {
            if (terrain == ForestTerrain.DAMAGED) {
                g.setColor(new Color(52, 46, 40, 180));
                g.drawLine(x + 8, y + 5, x + 15, y + 18);
                g.drawLine(x + 15, y + 18, x + 10, y + 27);
            } else if (terrain == ForestTerrain.WATER) {
                g.setColor(new Color(232, 250, 255, 190));
                g.drawArc(x + 4, y + 6, 20, 10, 10, 150);
            } else if (terrain == ForestTerrain.ROCK) {
                g.setColor(new Color(88, 92, 88, 170));
                g.fillPolygon(new int[] {x + 6, x + 17, x + 11}, new int[] {y + 22, y + 7, y + 4}, 3);
            } else if (terrain == ForestTerrain.RICH) {
                g.setColor(new Color(83, 56, 34, 160));
                g.fillOval(x + 7, y + 8, 3, 3);
                g.fillOval(x + 17, y + 15, 3, 3);
            } else if (terrain == ForestTerrain.DRY) {
                g.setColor(new Color(150, 126, 82, 160));
                g.drawLine(x + 7, y + 12, x + 14, y + 16);
                g.drawLine(x + 17, y + 6, x + 24, y + 11);
            } else {
                g.setColor(new Color(160, 218, 196, 180));
                g.drawLine(x + 5, y + 13, x + 15, y + 13);
                g.drawLine(x + 16, y + 19, x + 26, y + 19);
            }
        }
    }
}
