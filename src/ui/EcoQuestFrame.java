package ui;

import exceptions.EcoQuestException;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.EnumMap;
import java.util.Map;

/**
 * The EcoQuest application window and screen router.
 *
 * <p>All nine screens live in one {@link CardLayout}. The frame owns the shared
 * {@link GameSession}, applies navigation guards (no dashboard before a profile,
 * no mission screen without an active attempt) and asks for confirmation before
 * closing while a mission is running.</p>
 *
 * <p>This frame is production UI code. {@link UiPreviewLauncher} is only a
 * documented temporary way to open it while the team's final main class is
 * being assembled.</p>
 */
public final class EcoQuestFrame extends JFrame implements ScreenHost {

    private final GameSession session = new GameSession();
    private final CardLayout cards = new CardLayout();
    private final JPanel container = new JPanel(cards);
    private final Map<ScreenId, BaseScreen> screens = new EnumMap<>(ScreenId.class);
    private ScreenId current = ScreenId.WELCOME;

    public EcoQuestFrame() {
        super("EcoQuest - An Environmental Adventure Game");

        UiTheme.applyGlobalDefaults();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setIconImage(UiTheme.createAppIcon(64));
        setMinimumSize(new Dimension(1120, 720));

        container.setOpaque(true);
        container.setBackground(UiTheme.CREAM);
        setContentPane(container);

        register(new WelcomeScreen(this));
        register(new MainMenuScreen(this));
        register(new RegistrationScreen(this));
        register(new DashboardScreen(this));
        register(new LevelSelectScreen(this));
        register(new MissionScreen(this));
        register(new ResultsScreen(this));
        register(new AchievementsScreen(this));
        register(new InstructionsScreen(this));

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = Math.min(1340, screen.width - 80);
        int height = Math.min(860, screen.height - 80);
        setSize(Math.max(1120, width), Math.max(720, height));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                handleWindowClosing();
            }
        });

        showScreen(ScreenId.WELCOME);
    }

    private void register(BaseScreen screen) {
        ScreenId id = idOf(screen);
        if (id == null) {
            throw new IllegalStateException("Unregistered screen class: "
                    + screen.getClass().getName());
        }
        screens.put(id, screen);
        container.add(screen, id.getCardName());
    }

    private static ScreenId idOf(BaseScreen screen) {
        if (screen instanceof WelcomeScreen) {
            return ScreenId.WELCOME;
        }
        if (screen instanceof MainMenuScreen) {
            return ScreenId.MAIN_MENU;
        }
        if (screen instanceof RegistrationScreen) {
            return ScreenId.REGISTRATION;
        }
        if (screen instanceof DashboardScreen) {
            return ScreenId.DASHBOARD;
        }
        if (screen instanceof LevelSelectScreen) {
            return ScreenId.LEVEL_SELECT;
        }
        if (screen instanceof MissionScreen) {
            return ScreenId.MISSION;
        }
        if (screen instanceof ResultsScreen) {
            return ScreenId.RESULTS;
        }
        if (screen instanceof AchievementsScreen) {
            return ScreenId.ACHIEVEMENTS;
        }
        if (screen instanceof InstructionsScreen) {
            return ScreenId.INSTRUCTIONS;
        }
        return null;
    }

    @Override
    public void showScreen(ScreenId requested) {
        if (requested == null) {
            return;
        }

        ScreenId target = applyGuards(requested);
        BaseScreen screen = screens.get(target);
        if (screen == null) {
            return;
        }

        current = target;
        cards.show(container, target.getCardName());
        screen.onShow();
    }

    private ScreenId applyGuards(ScreenId requested) {
        if (requiresPlayer(requested) && !session.hasPlayer()) {
            return ScreenId.REGISTRATION;
        }
        if (requested == ScreenId.MISSION && !session.hasActiveMission()) {
            return ScreenId.LEVEL_SELECT;
        }
        if (requested == ScreenId.RESULTS) {
            if (!session.hasPlayer()) {
                return ScreenId.REGISTRATION;
            }
            if (session.getLastResult() == null) {
                return ScreenId.DASHBOARD;
            }
        }
        return requested;
    }

    private boolean requiresPlayer(ScreenId screen) {
        switch (screen) {
            case MAIN_MENU:
            case DASHBOARD:
            case LEVEL_SELECT:
            case MISSION:
            case RESULTS:
            case ACHIEVEMENTS:
                return true;
            default:
                return false;
        }
    }

    @Override
    public GameSession getSession() {
        return session;
    }

    @Override
    public JFrame getWindow() {
        return this;
    }

    @Override
    public void refreshCurrentScreen() {
        BaseScreen screen = screens.get(current);
        if (screen != null) {
            screen.onShow();
        }
    }

    private void handleWindowClosing() {
        if (session.hasActiveMission()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "A mission is in progress:\n\""
                            + session.getActiveMission().getTitle() + "\"\n\n"
                            + "If you exit, the current attempt will be abandoned and its "
                            + "temporary score and health changes rolled back.\n\n"
                            + "Exit EcoQuest?",
                    "Leave EcoQuest?", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                session.abandonMission();
            } catch (EcoQuestException ignored) {
                // The window is closing; failing to abandon must not trap the user.
            }
        } else {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Exit EcoQuest?\nYour saved profile will be kept.",
                    "Exit EcoQuest?", JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        session.saveProfile();
        dispose();
    }
}
