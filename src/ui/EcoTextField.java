package ui;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Rounded text field with a friendly placeholder and a visible focus state.
 */
public class EcoTextField extends JTextField {

    private String placeholder = "";
    private boolean hover;

    public EcoTextField() {
        setOpaque(false);
        setFont(UiTheme.BODY);
        setForeground(UiTheme.INK);
        setCaretColor(UiTheme.FOREST_800);
        setSelectionColor(UiTheme.MINT_DEEP);
        setSelectedTextColor(UiTheme.INK);
        setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent event) {
                repaint();
            }
        });
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent event) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent event) {
                hover = false;
                repaint();
            }
        });
    }

    public EcoTextField(String placeholder) {
        this();
        this.placeholder = placeholder == null ? "" : placeholder;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        return new Dimension(Math.max(220, size.width), 48);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        Color border = hasFocus()
                ? UiTheme.EMERALD
                : (hover ? UiTheme.alpha(UiTheme.EMERALD, 110) : UiTheme.LINE);
        g2.setColor(UiTheme.PAPER);
        g2.fill(new RoundRectangle2D.Double(0, 0, width - 1, height - 1,
                UiTheme.RADIUS_SMALL, UiTheme.RADIUS_SMALL));
        g2.setColor(border);
        g2.setStroke(new BasicStroke(hasFocus() ? 1.8f : 1.0f));
        g2.draw(new RoundRectangle2D.Double(0.5, 0.5, width - 2, height - 2,
                UiTheme.RADIUS_SMALL, UiTheme.RADIUS_SMALL));
        g2.dispose();

        super.paintComponent(graphics);

        if (getText().isEmpty() && !placeholder.isEmpty()) {
            Graphics2D hint = (Graphics2D) graphics.create();
            hint.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            hint.setColor(UiTheme.MUTED);
            hint.setFont(getFont());
            FontMetrics metrics = hint.getFontMetrics();
            int baseline = (height - metrics.getHeight()) / 2 + metrics.getAscent();
            hint.drawString(placeholder, getInsets().left, baseline);
            hint.dispose();
        }
    }
}
