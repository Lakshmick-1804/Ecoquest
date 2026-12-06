package ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;

/**
 * Factory helpers that keep screen code short and visually consistent.
 */
public final class UiComponents {

    private UiComponents() {
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text == null ? "" : text);
        label.setFont(font);
        label.setForeground(color);
        // Most labels live in vertical BoxLayouts. Left alignment by default
        // keeps headings aligned with the paragraph text below them while
        // callers that truly want centering can still override this.
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public static JTextArea body(String text) {
        return body(text, UiTheme.BODY, UiTheme.INK_SOFT);
    }

    public static JTextArea body(String text, Font font, Color color) {
        JTextArea area = new WrappingTextArea(text == null ? "" : text);
        area.setFont(font);
        area.setForeground(color);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder());
        area.setMargin(new java.awt.Insets(0, 0, 0, 0));
        area.setBackground(new Color(0, 0, 0, 0));
        area.setRows(0);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    public static JPanel vertical() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    public static JPanel horizontal() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        return panel;
    }

    public static JPanel rowLeft(Component... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setOpaque(false);
        for (Component component : components) {
            panel.add(component);
        }
        return panel;
    }

    public static Component spacer(int width, int height) {
        return Box.createRigidArea(new Dimension(width, height));
    }

    public static Component hGlue() {
        return Box.createHorizontalGlue();
    }

    public static Component vGlue() {
        return Box.createVerticalGlue();
    }

    public static PillLabel chip(String text, Color background, Color foreground) {
        return new PillLabel(text, background, foreground);
    }

    public static JComponent divider() {
        return divider(UiTheme.LINE);
    }

    public static JComponent divider(Color color) {
        JPanel line = new JPanel();
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(1, 1));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, color));
        return line;
    }

    public static JScrollPane scroll(Component component) {
        // A plain JPanel inside a viewport keeps its own preferred width, which
        // leaves the page content cramped against the left edge on wide windows.
        // The wrapper implements Scrollable and tracks the viewport width so the
        // content always stretches to the full available area.
        JPanel view = new ScrollableView();
        view.add(component, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(view);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.getVerticalScrollBar().setOpaque(false);
        return scroll;
    }

    /**
     * Viewport view that always matches the available width but keeps its
     * natural height so vertical scrolling still works.
     */
    private static final class ScrollableView extends JPanel implements Scrollable {

        ScrollableView() {
            setOpaque(false);
            setLayout(new BorderLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation,
                                              int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation,
                                               int direction) {
            return orientation == SwingConstants.VERTICAL
                    ? visibleRect.height : visibleRect.width;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    public static JPanel sectionHeader(String eyebrow, String title, String subtitle) {
        JPanel panel = vertical();
        if (eyebrow != null && !eyebrow.trim().isEmpty()) {
            JLabel kicker = label(eyebrow.toUpperCase(), UiTheme.TINY_BOLD, UiTheme.EMERALD);
            kicker.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(kicker);
            panel.add(spacer(0, 4));
        }
        JLabel heading = label(title, UiTheme.H1, UiTheme.INK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(heading);
        if (subtitle != null && !subtitle.trim().isEmpty()) {
            panel.add(spacer(0, 6));
            JTextArea description = body(subtitle);
            description.setAlignmentX(Component.LEFT_ALIGNMENT);
            description.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
            panel.add(description);
        }
        return panel;
    }

    public static JPanel infoRow(GlyphIcon.Glyph glyph, String title, String text) {
        JPanel row = horizontal();
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel badge = new RoundedPanel(UiTheme.MINT, 12);
        badge.setBorder(BorderFactory.createEmptyBorder(9, 9, 9, 9));
        badge.setPreferredSize(new Dimension(42, 42));
        badge.setMaximumSize(new Dimension(42, 42));
        badge.setMinimumSize(new Dimension(42, 42));
        badge.setLayout(new BorderLayout());
        badge.add(new JLabel(new GlyphIcon(glyph, 22, UiTheme.FOREST_700)),
                BorderLayout.CENTER);
        row.add(badge);
        row.add(spacer(12, 0));

        JPanel textBlock = vertical();
        textBlock.add(label(title, UiTheme.BODY_BOLD, UiTheme.INK));
        JTextArea description = body(text, UiTheme.SMALL, UiTheme.INK_SOFT);
        description.setMaximumSize(new Dimension(400, 50));
        textBlock.add(description);
        row.add(textBlock);
        return row;
    }

    public static RoundedPanel card() {
        RoundedPanel panel = new RoundedPanel();
        panel.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        return panel;
    }

    public static JPanel titledCard(String title, String subtitle, JComponent content) {
        RoundedPanel card = card();
        JPanel top = vertical();
        top.add(label(title, UiTheme.H3, UiTheme.INK));
        if (subtitle != null && !subtitle.isEmpty()) {
            top.add(spacer(0, 3));
            JTextArea body = body(subtitle, UiTheme.SMALL, UiTheme.MUTED);
            body.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            top.add(body);
        }
        card.add(top, BorderLayout.NORTH);
        if (content != null) {
            card.add(content, BorderLayout.CENTER);
        }
        return card;
    }

    public static JPanel banner(String text, Color background, Color foreground,
                                GlyphIcon.Glyph glyph) {
        RoundedPanel banner = new RoundedPanel(background, UiTheme.RADIUS_SMALL);
        banner.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        banner.setLayout(new BorderLayout());
        JPanel row = horizontal();
        if (glyph != null) {
            row.add(new JLabel(new GlyphIcon(glyph, 18, foreground)));
            row.add(spacer(9, 0));
        }
        row.add(label(text, UiTheme.SMALL_BOLD, foreground));
        banner.add(row, BorderLayout.WEST);
        return banner;
    }

    public static void setMaxWidth(JComponent component, int width) {
        component.setMaximumSize(new Dimension(width, component.getMaximumSize().height));
    }

    /**
     * Installs the same click listener on a component and every descendant.
     * This lets large card panels behave like one clickable target while still
     * using ordinary JLabels and panels inside them.
     */
    public static void installClickListener(java.awt.Component component,
                                            java.awt.event.MouseListener listener) {
        component.addMouseListener(listener);
        component.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        if (component instanceof java.awt.Container) {
            java.awt.Container container = (java.awt.Container) component;
            for (java.awt.Component child : container.getComponents()) {
                installClickListener(child, listener);
            }
        }
    }

    /**
     * A wrapping text area that reports the height needed for its current
     * width. A plain {@code JTextArea} with {@code rows == 0} reports a
     * one-line preferred height before the layout manager assigns its width,
     * which made long paragraphs appear cut off inside BoxLayouts.
     */
    private static final class WrappingTextArea extends JTextArea {

        WrappingTextArea(String text) {
            super(text);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension base = super.getPreferredSize();
            int width = availableTextWidth();
            if (width <= 0) {
                return new Dimension(Math.min(base.width, 320),
                        wrappedHeight(this, 260));
            }
            return new Dimension(Math.min(base.width, width),
                    wrappedHeight(this, width));
        }

        @Override
        public Dimension getMinimumSize() {
            Dimension base = super.getMinimumSize();
            int width = availableTextWidth();
            if (width <= 0) {
                return new Dimension(base.width, wrappedHeight(this, 260));
            }
            return new Dimension(base.width, wrappedHeight(this, width));
        }

        private int availableTextWidth() {
            int width = getWidth();
            if (width <= 0 && getParent() != null) {
                width = getParent().getWidth();
            }
            if (width > 0) {
                java.awt.Insets insets = getInsets();
                width -= insets.left + insets.right;
            }
            return width;
        }

        /**
         * Greedy word-wrap estimate used only for sizing; Swing still performs
         * the real painting wrap. This avoids mutating the component inside
         * {@code getPreferredSize()}.
         */
        private static int wrappedHeight(JTextArea area, int width) {
            java.awt.FontMetrics metrics = area.getFontMetrics(area.getFont());
            int lineHeight = metrics.getHeight();
            int lines = 0;
            for (String paragraph : area.getText().split("\n", -1)) {
                if (paragraph.isEmpty()) {
                    lines++;
                    continue;
                }
                int lineWidth = 0;
                for (String word : paragraph.split(" ")) {
                    int wordWidth = metrics.stringWidth(word);
                    int space = lineWidth == 0 ? 0 : metrics.stringWidth(" ");
                    if (lineWidth > 0 && lineWidth + space + wordWidth > width) {
                        lines++;
                        lineWidth = wordWidth;
                    } else {
                        lineWidth += space + wordWidth;
                    }
                }
                lines++;
            }
            return Math.max(1, lines) * lineHeight + 2;
        }
    }
}
