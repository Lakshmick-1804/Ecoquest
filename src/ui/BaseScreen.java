package ui;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * Base class for every screen.
 *
 * <p>Screens are lightweight panels inside a {@link java.awt.CardLayout}. They
 * rebuild their content in {@link #onShow()} so they always read fresh values
 * from the shared {@link GameSession}. The base class also paints the common
 * EcoQuest background and provides small dialog/confirmation helpers.</p>
 */
public abstract class BaseScreen extends JPanel {

    protected final ScreenHost host;
    protected final GameSession session;

    protected BaseScreen(ScreenHost host) {
        this.host = host;
        this.session = host.getSession();
        setOpaque(false);
        setLayout(new BorderLayout());
    }

    /**
     * Called by the router every time this screen becomes visible.
     */
    public void onShow() {
        rebuild();
    }

    /**
     * Removes the previous content and calls {@link #build()}.
     */
    protected final void rebuild() {
        removeAll();
        build();
        revalidate();
        repaint();
        // Wrapping text areas only know their final width after the first
        // layout pass. Revalidating once more on the next EDT cycle lets
        // BoxLayout-based sections grow to fit wrapped paragraphs instead of
        // clipping the last line.
        javax.swing.SwingUtilities.invokeLater(() -> {
            revalidate();
            repaint();
        });
    }

    /**
     * Builds the screen. Implementations should add a header and a body.
     */
    protected abstract void build();

    protected final JPanel header(ScreenId active) {
        return new AppHeader(host, active);
    }

    protected final JPanel body() {
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(10, UiTheme.PAGE_GAP, 24,
                UiTheme.PAGE_GAP));
        return body;
    }

    protected final void showError(String message) {
        JOptionPane.showMessageDialog(host.getWindow(), message,
                "EcoQuest", JOptionPane.WARNING_MESSAGE);
    }

    protected final void showInfo(String message) {
        JOptionPane.showMessageDialog(host.getWindow(), message,
                "EcoQuest", JOptionPane.INFORMATION_MESSAGE);
    }

    protected final boolean confirm(String message, String title) {
        return JOptionPane.showConfirmDialog(host.getWindow(), message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        UiTheme.paintAppBackground(g2, getWidth(), getHeight());
        g2.dispose();
    }
}
