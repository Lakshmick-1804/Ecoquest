import energy.EnergySource;
import game.GameSession;
import missions.MissionResult;
import ocean.CoastalBoard;
import ocean.CoastalMeasure;
import ui.EcoQuestFrame;
import ui.components.EcoButton;
import ui.components.OverlayPanel;
import ui.screens.BaseScreen;
import ui.screens.CoastalPlannerScreen;
import ui.screens.EnergyPlannerScreen;
import ui.screens.ForestGuardianScreen;
import ui.screens.InstructionScreen;
import ui.screens.MissionResultsScreen;
import utilities.SaveManager;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;


/**
 * Constructs every current screen and paints it offscreen, then verifies the
 * instruction-first flow, timer gating, managed overlays, completion routing,
 * per-player saves and responsive scaling at several window sizes.
 */
public class UiSmokeTest {
    private static final String TEST_PLAYER = "UI Smoke 8f47";
    private static int checks = 0;

    public static void main(String[] args) throws Exception {
        final File profile = new File(SaveManager.getProfileSaveLocation(TEST_PLAYER));
        final byte[] backup = profile.exists() ? Files.readAllBytes(profile.toPath()) : null;
        deleteIfPresent(profile);

        Throwable failure = null;
        try {
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    try {
                        runUiChecks();
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                }
            });
            // finishMission persists on a short-lived daemon thread; give it a
            // moment before removing the isolated test profile.
            Thread.sleep(750);
        } catch (Throwable t) {
            failure = t;
        } finally {
            if (backup == null) {
                deleteIfPresent(profile);
            } else {
                File parent = profile.getParentFile();
                if (parent != null) parent.mkdirs();
                Files.write(profile.toPath(), backup);
            }
        }
        if (failure != null) {
            failure.printStackTrace();
            System.exit(1);
        }
        System.exit(0);
    }

    private static void runUiChecks() throws Exception {
        EcoQuestFrame frame = new EcoQuestFrame();
        check(frame.isResizable(), "window is manually resizable");
        check((frame.getExtendedState() & javax.swing.JFrame.MAXIMIZED_BOTH) != 0,
                "window opens maximized by default");
        GameSession session = frame.getSession();
        check(!session.register(TEST_PLAYER), "UI test player starts fresh");
        check(session.getRegisterStatus() == GameSession.RegisterStatus.NEW,
                "UI test profile reports NEW");
        frame.setSize(EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);

        String[] staticScreens = {"welcome", "register", "menu", "howto", "world",
                "achievements", "settings", "results", "congratulations"};
        for (int i = 0; i < staticScreens.length; i++) {
            frame.showScreen(staticScreens[i]);
            layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
            render(frame, staticScreens[i] + "_1000x700", EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
            checkNoOverflow(frame, staticScreens[i]);
            checkResponsive(frame, staticScreens[i] + "_min", 880, 616);
        }

        // Unlock all four worlds for the individual instruction/gameplay checks.
        for (int n = 1; n <= 3; n++) {
            session.applyMissionResult(n,
                    new MissionResult("Test " + n, true, 100 * n, 10 * n, 100, "test unlock"));
        }
        check(session.getUnlockedLevel() == 4, "all four worlds unlocked for UI checks");
        check(!session.isAllWorldsCompleted(), "UI test has not completed all worlds yet");

        String[] expectedScreens = {"game", "forest", "coastal", "energy"};
        for (int n = 1; n <= 4; n++) {
            frame.startLevel(n);
            layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
            check(frame.isShowingInstructions(), "world " + n + " opens instructions first");
            check(frame.getPendingLevelNumber() == n, "world " + n + " waits behind instructions");
            check(!frame.isTimerRunningForLevel(n), "world " + n + " timer gated before Start Game");
            check(!frame.hasGameplayMission(), "world " + n + " creates no action mission on instructions");

            InstructionScreen instructions = frame.getInstructionScreen();
            check(instructions.getInstructions() != null, "world " + n + " has instruction content");
            check(instructions.getInstructions().getLevelNumber() == n,
                    "world " + n + " instruction content is current");
            JScrollPane scroll = find(instructions, JScrollPane.class, null);
            check(scroll != null, "world " + n + " instructions have a scroll pane");
            check(scroll.getVerticalScrollBarPolicy()
                            == ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                    "world " + n + " instructions scroll vertically when needed");
            resizeViewport(scroll);
            layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
            EcoButton start = find(instructions, EcoButton.class, "Start Game");
            EcoButton back = find(instructions, EcoButton.class, "Back");
            check(start != null && start.isVisible(), "world " + n + " Start Game visible");
            check(back != null && back.isVisible(), "world " + n + " Back visible");
            checkInside(start, instructions, "world " + n + " Start Game inside screen");
            checkInside(back, instructions, "world " + n + " Back inside screen");
            checkBelow(start, scroll, "world " + n + " Start Game below instruction viewport");
            scroll.getVerticalScrollBar().setValue(0);
            render(frame, "instructions_" + n + "_top_1000x700",
                    EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
            scroll.getVerticalScrollBar().setValue(scroll.getVerticalScrollBar().getMaximum());
            render(frame, "instructions_" + n + "_1000x700",
                    EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);

            if (n == 1) {
                check(scroll.getVerticalScrollBar().getMaximum()
                                > scroll.getVerticalScrollBar().getVisibleAmount(),
                        "River instructions are scrollable");
                checkResponsive(frame, "instructions_river", 1366, 768);
                checkResponsive(frame, "instructions_river_min", 880, 616);
                layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
            }

            frame.startPendingLevel();
            layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
            check(expectedScreens[n - 1].equals(frame.getCurrentScreenName()),
                    "world " + n + " starts its dedicated screen");
            check(frame.getPendingLevelNumber() == -1, "world " + n + " pending level cleared");
            render(frame, "world_" + n + "_1000x700",
                    EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
            checkResponsive(frame, "world_" + n, 1366, 768);
            if (n >= 2) checkResponsive(frame, "world_" + n + "_min", 880, 616);
            layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);

            boolean timed = n == 1 || n == 4;
            check(frame.isTimerRunningForLevel(n) == timed,
                    "world " + n + " timer state matches timed=" + timed);
            if (n == 1) {
                check(frame.hasGameplayMission(), "River mission starts on Start Game");
                check(frame.getGameplayTimeRemainingSeconds() > 0,
                        "River countdown is active after Start Game");
            } else {
                check(!frame.hasGameplayMission(), "world " + n + " bypasses the action mission");
            }
            if (n == 4) {
                check(frame.getEnergyTimeRemainingSeconds() > 0,
                        "Energy planning clock is active after Start Game");
            }
            if (n == 3) {
                check(!((CoastalPlannerScreen) visibleScreen(frame)).isTimerRunning(),
                        "Coastal planning screen has no timer");
            }
            if (n == 2) {
                ForestGuardianScreen forest = frame.getForestGuardianScreen();
                check(forest.getStage() != null, "Forest campaign starts on Start Game");
                check(!forest.isTimerRunning(), "Forest campaign has no timer");
            }

            frame.showScreen("world");
            layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
            check(!frame.isTimerRunningForLevel(n),
                    "world " + n + " timer stops when leaving gameplay");
        }

        // Back from instructions returns safely without starting a timer.
        frame.startLevel(1);
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check(frame.isShowingInstructions(), "instructions reopen for Back check");
        frame.cancelInstructions();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check("world".equals(frame.getCurrentScreenName()), "instruction Back returns to world map");
        check(!frame.isTimerRunningForLevel(1), "cancelling instructions starts no timer");

        // Direct restart stays in the current game and does not show instructions.
        frame.startLevel(1);
        frame.startPendingLevel();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check(frame.isTimerRunningForLevel(1), "River timer runs before direct restart");
        frame.restartGameplayDirect();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check("game".equals(frame.getCurrentScreenName()), "direct restart stays in River gameplay");
        check(frame.isTimerRunningForLevel(1), "direct restart restarts the River timer");
        frame.goToWorldMap();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check(!frame.isTimerRunningForLevel(1), "leaving River stops its timer");

        // Coastal uses the same instruction flow but no clock or failure state.
        frame.startLevel(3);
        frame.startPendingLevel();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        CoastalPlannerScreen coastal = frame.getCoastalPlannerScreen();
        check("coastal".equals(frame.getCurrentScreenName()), "Coastal gameplay opens");
        check(!frame.isTimerRunningForLevel(3), "Coastal timer remains off");
        check(coastal.getBoard().getProtectedCount() == 0, "Coastal plan starts empty");
        CoastalBoard plan = coastal.getBoard();
        plan.place(CoastalMeasure.DUNE_FENCE, 0);
        plan.place(CoastalMeasure.CORAL_NURSERY, 1);
        plan.place(CoastalMeasure.WETLAND_FILTER, 2);
        plan.place(CoastalMeasure.CLEANUP_SKIMMER, 3);
        plan.place(CoastalMeasure.MANGROVE, 4);
        check(plan.isGoalMet(), "Coastal UI plan is solvable");
        EcoButton submitCoastal = find(coastal, EcoButton.class, "Submit Plan");
        check(submitCoastal != null && submitCoastal.isVisible(), "Coastal Submit Plan visible");
        checkInside(submitCoastal, coastal, "Coastal Submit Plan inside screen");
        submitCoastal.doClick();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check("results".equals(frame.getCurrentScreenName()), "Coastal success shows results");
        check(session.isLevelCompleted(3), "Coastal success records world completion");
        check(!frame.isTimerRunningForLevel(3), "Coastal results leave no timer running");
        render(frame, "coastal_results_1000x700",
                EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        frame.showScreen("world");
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);

        // Forest rules and completion use managed modal overlays.
        frame.startLevel(2);
        frame.startPendingLevel();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        ForestGuardianScreen forest = frame.getForestGuardianScreen();
        EcoButton rules = find(forest, EcoButton.class, "Rules (?)");
        check(rules != null && rules.isVisible(), "Forest Rules button visible");
        rules.doClick();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        OverlayPanel overlay = visibleOverlay(forest);
        check(overlay != null, "Forest rules overlay appears");
        check(isTopmost(overlay), "Forest rules overlay is on top");
        check(overlay.getCardX() >= 0 && overlay.getCardY() >= 0
                        && overlay.getCardX() + overlay.getCardWidth() <= BaseScreen.DESIGN_WIDTH
                        && overlay.getCardY() + overlay.getCardHeight() <= BaseScreen.DESIGN_HEIGHT,
                "Forest rules card fits the design canvas");
        EcoButton closeRules = find(overlay, EcoButton.class, "Close Rules");
        check(closeRules != null && closeRules.isVisible(), "Forest Close Rules button visible");
        checkInsideCard(closeRules, overlay, "Forest Close Rules button inside rules card");
        check(!rules.isVisible(), "Forest controls hide behind rules overlay");
        render(frame, "forest_rules_1000x700",
                EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        checkResponsive(frame, "forest_rules", 1366, 768);
        checkResponsive(frame, "forest_rules_min", 880, 616);
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        closeRules.doClick();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check(visibleOverlay(forest) == null, "Forest rules overlay closes");
        check(rules.isVisible(), "Forest controls return after closing rules");

        completeForestStage(forest, 1);
        forest.onShow();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        overlay = visibleOverlay(forest);
        check(overlay != null, "Forest Stage 1 completion overlay appears");
        EcoButton nextStage = find(overlay, EcoButton.class, "Next Stage");
        check(nextStage != null && nextStage.isVisible(), "Forest Next Stage visible");
        checkInsideCard(nextStage, overlay, "Forest Next Stage inside completion card");
        check(!rules.isVisible(), "Forest footer hides behind completion overlay");
        render(frame, "forest_stage1_complete_1000x700",
                EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        nextStage.doClick();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check(forest.getStage() != null && forest.getStage().getNumber() == 2,
                "Forest Next Stage opens Stage 2");
        check(visibleOverlay(forest) == null, "Forest Stage 2 starts without overlay");
        check(forest.getStage().getRestorationPoints() == 55,
                "Forest Stage 2 receives its 55 RP budget");

        completeForestStage(forest, 2);
        forest.onShow();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        overlay = visibleOverlay(forest);
        check(overlay != null, "Forest campaign completion overlay appears");
        EcoButton forestResults = find(overlay, EcoButton.class, "See Results");
        check(forestResults != null && forestResults.isVisible(), "Forest See Results visible");
        checkInsideCard(forestResults, overlay, "Forest See Results inside completion card");
        render(frame, "forest_complete_1000x700",
                EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        forestResults.doClick();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check("results".equals(frame.getCurrentScreenName()), "Forest results screen opens");
        check(session.isLevelCompleted(2), "Forest completion records world 2");
        frame.showScreen("world");
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);

        // Energy timer gating, pause overlay, and the first four-world finish.
        frame.startLevel(4);
        frame.startPendingLevel();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        EnergyPlannerScreen energy = frame.getEnergyPlannerScreen();
        check("energy".equals(frame.getCurrentScreenName()), "Energy gameplay opens");
        check(frame.isTimerRunningForLevel(4), "Energy timer starts only after Start Game");
        int beforePause = frame.getEnergyTimeRemainingSeconds();
        AbstractAction pause = (AbstractAction) energy.getActionMap().get("energy-pause");
        check(pause != null, "Energy pause action is installed");
        pause.actionPerformed(new ActionEvent(energy, ActionEvent.ACTION_PERFORMED, "pause"));
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check(energy.isPaused(), "Energy pauses on Escape");
        check(!frame.isTimerRunningForLevel(4), "Energy timer stops while paused");
        check(frame.getEnergyTimeRemainingSeconds() == beforePause,
                "Energy clock does not advance while paused");
        overlay = visibleOverlay(energy);
        check(overlay != null, "Energy pause overlay appears");
        check(isTopmost(overlay), "Energy pause overlay is on top");
        EcoButton submitEnergy = find(energy, EcoButton.class, "Submit Plan");
        EcoButton resume = find(overlay, EcoButton.class, "Resume");
        EcoButton restartEnergy = find(overlay, EcoButton.class, "Restart Mission");
        EcoButton menuEnergy = find(overlay, EcoButton.class, "World Map");
        check(submitEnergy != null && !submitEnergy.isVisible(),
                "Energy footer hides behind pause overlay");
        check(resume != null && resume.isVisible(), "Energy Resume visible");
        check(restartEnergy != null && restartEnergy.isVisible(), "Energy Restart visible");
        check(menuEnergy != null && menuEnergy.isVisible(), "Energy World Map visible");
        checkInsideCard(resume, overlay, "Energy Resume inside pause card");
        checkInsideCard(restartEnergy, overlay, "Energy Restart inside pause card");
        checkInsideCard(menuEnergy, overlay, "Energy World Map inside pause card");
        render(frame, "energy_paused_1000x700",
                EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        checkResponsive(frame, "energy_paused", 1366, 768);
        checkResponsive(frame, "energy_paused_min", 880, 616);
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        resume.doClick();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check(!energy.isPaused(), "Energy resumes from Resume");
        check(frame.isTimerRunningForLevel(4), "Energy timer resumes");
        check(submitEnergy.isVisible(), "Energy footer returns after resume");
        check(visibleOverlay(energy) == null, "Energy pause overlay closes");

        energy.getBoard().assign(0, EnergySource.SOLAR);
        energy.getBoard().assign(1, EnergySource.WIND);
        energy.getBoard().assign(2, EnergySource.HYDRO);
        energy.getBoard().assign(3, EnergySource.GEOTHERMAL);
        submitEnergy.doClick();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check("congratulations".equals(frame.getCurrentScreenName()),
                "first four-world completion opens Congratulations");
        check(session.isAllWorldsCompleted(), "session records all four worlds complete");
        check(session.getJourneyCompletions() == 1, "first journey completion is counted");
        check(!frame.isTimerRunningForLevel(4), "Energy timer stops at completion");
        EcoButton replayWorld = find((Container) visibleScreen(frame), EcoButton.class, "Replay a World");
        EcoButton playAgain = find((Container) visibleScreen(frame), EcoButton.class,
                "Play All Worlds Again");
        EcoButton mainMenu = find((Container) visibleScreen(frame), EcoButton.class, "Main Menu");
        EcoButton exit = find((Container) visibleScreen(frame), EcoButton.class, "Exit Game");
        check(replayWorld != null && replayWorld.isVisible(), "Completion Replay a World visible");
        check(playAgain != null && playAgain.isVisible(), "Completion Play All Worlds Again visible");
        check(mainMenu != null && mainMenu.isVisible(), "Completion Main Menu visible");
        check(exit != null && exit.isVisible(), "Completion Exit Game visible");
        checkInside(replayWorld, visibleScreen(frame), "Completion Replay button inside screen");
        checkInside(playAgain, visibleScreen(frame), "Completion Play Again button inside screen");
        checkInside(mainMenu, visibleScreen(frame), "Completion Main Menu inside screen");
        checkInside(exit, visibleScreen(frame), "Completion Exit Game inside screen");
        render(frame, "congratulations_1000x700",
                EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        checkResponsive(frame, "congratulations", 1366, 768);
        checkResponsive(frame, "congratulations_min", 880, 616);
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);

        // Replay a World must not erase the saved completion record.
        replayWorld.doClick();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check("world".equals(frame.getCurrentScreenName()),
                "Replay a World returns to World Selection");
        check(session.isAllWorldsCompleted(), "Replay a World keeps completion");
        check(session.getJourneyCompletions() == 1, "Replay a World keeps journey count");

        // A later four-world replay must show ordinary results, not the
        // once-only completion celebration.
        frame.startLevel(4);
        frame.startPendingLevel();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        EnergyPlannerScreen replayEnergy = frame.getEnergyPlannerScreen();
        replayEnergy.getBoard().assign(0, EnergySource.SOLAR);
        replayEnergy.getBoard().assign(1, EnergySource.WIND);
        replayEnergy.getBoard().assign(2, EnergySource.HYDRO);
        replayEnergy.getBoard().assign(3, EnergySource.GEOTHERMAL);
        EcoButton replaySubmit = find(replayEnergy, EcoButton.class, "Submit Plan");
        replaySubmit.doClick();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check("results".equals(frame.getCurrentScreenName()),
                "later replay uses ordinary mission results");
        check(session.isAllWorldsCompleted(), "later replay keeps completion");
        check(session.getJourneyCompletions() == 1, "later replay does not double-count journey");
        MissionResultsScreen results = frame.getResultsScreen();
        check(results != null, "replay results screen exists");
        render(frame, "replay_results_1000x700",
                EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);

        // Starting a fresh full journey via resetJourneyKeepPlayer celebrates again on completion.
        session.resetJourneyKeepPlayer();
        for (int n = 1; n <= 3; n++) {
            session.applyMissionResult(n,
                    new MissionResult("Journey2 " + n, true, 120 * n, 20, 100, "win"));
        }
        frame.startLevel(4);
        frame.startPendingLevel();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        EnergyPlannerScreen j2Energy = frame.getEnergyPlannerScreen();
        j2Energy.getBoard().assign(0, EnergySource.SOLAR);
        j2Energy.getBoard().assign(1, EnergySource.WIND);
        j2Energy.getBoard().assign(2, EnergySource.HYDRO);
        j2Energy.getBoard().assign(3, EnergySource.GEOTHERMAL);
        find(j2Energy, EcoButton.class, "Submit Plan").doClick();
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
        check("congratulations".equals(frame.getCurrentScreenName()),
                "Play All Worlds Again shows Congratulations after completing all 4 worlds again");
        check(session.getJourneyCompletions() == 2, "second journey completion is counted");

        frame.dispose();
        System.out.println("UI SMOKE TEST PASSED: " + checks + " checks, screenshots in build/ui-screens");
    }

    private static void completeForestStage(ForestGuardianScreen screen, int number) {
        check(screen.getStage().getNumber() == number, "Forest stage " + number + " ready");
        if (number == 1) {
            apply(screen, "PINE", 1, 1);
            apply(screen, "PINE", 7, 0);
            apply(screen, "OAK", 3, 2);
            apply(screen, "OAK", 2, 3);
            apply(screen, "RESTORE", 7, 2);
            apply(screen, "RESTORE", 6, 4);
        } else {
            apply(screen, "RESTORE", 2, 1);
            apply(screen, "RESTORE", 6, 1);
            apply(screen, "WATER", 5, 4);
            apply(screen, "PINE", 1, 1);
            apply(screen, "PINE", 0, 4);
            apply(screen, "OAK", 3, 1);
            apply(screen, "OAK", 2, 3);
            apply(screen, "WILLOW", 5, 2);
            apply(screen, "WILLOW", 6, 3);
            apply(screen, "HABITAT", 4, 2);
            apply(screen, "HABITAT", 2, 2);
        }
        check(screen.getStage().isComplete(), "Forest stage " + number + " completed in UI test");
    }

    private static void apply(ForestGuardianScreen screen, String toolName, int col, int row) {
        forest.ForestTool tool = forest.ForestTool.valueOf(toolName);
        String problem = screen.getStage().validate(tool, col, row);
        check(problem == null, "Forest UI plan accepts " + toolName + " at " + col + "," + row
                + (problem == null ? "" : " (" + problem + ")"));
        check(screen.getStage().apply(tool, col, row),
                "Forest UI plan applies " + toolName + " at " + col + "," + row);
    }

    private static void checkResponsive(EcoQuestFrame frame, String label, int width, int height) {
        layout(frame, width, height);
        String name = label + "_" + width + "x" + height;
        render(frame, name, width, height);
        checkNoOverflow(frame, name);
        layout(frame, EcoQuestFrame.WIDTH, EcoQuestFrame.HEIGHT);
    }

    private static void layout(EcoQuestFrame frame, int width, int height) {
        Container root = frame.getContentPane();
        root.setSize(width, height);
        layoutTree(root);
    }

    private static void layoutTree(Container container) {
        container.doLayout();
        Component[] children = container.getComponents();
        for (int i = 0; i < children.length; i++) {
            if (children[i] instanceof Container) {
                layoutTree((Container) children[i]);
            }
        }
    }

    private static void resizeViewport(JScrollPane scroll) {
        JViewport viewport = scroll.getViewport();
        viewport.dispatchEvent(new ComponentEvent(viewport, ComponentEvent.COMPONENT_RESIZED));
        Component view = viewport.getView();
        if (view instanceof Container) {
            layoutTree((Container) view);
        }
    }

    private static BaseScreen visibleScreen(EcoQuestFrame frame) {
        Component[] components = frame.getContentPane().getComponents();
        for (int i = 0; i < components.length; i++) {
            if (components[i].isVisible() && components[i] instanceof BaseScreen) {
                return (BaseScreen) components[i];
            }
        }
        throw new RuntimeException("No visible BaseScreen");
    }

    private static void checkNoOverflow(EcoQuestFrame frame, String label) {
        BaseScreen screen = visibleScreen(frame);
        Component[] children = screen.getComponents();
        for (int i = 0; i < children.length; i++) {
            Component child = children[i];
            if (!child.isVisible() || child.getWidth() <= 0 || child.getHeight() <= 0) continue;
            Rectangle r = child.getBounds();
            check(r.x >= -1 && r.y >= -1
                            && r.x + r.width <= screen.getWidth() + 1
                            && r.y + r.height <= screen.getHeight() + 1,
                    label + ": visible control " + child.getClass().getSimpleName()
                            + " stays inside the window");
        }
        checkButtonLabels(screen, label);
    }

    private static void checkButtonLabels(Container root, String label) {
        Component[] children = root.getComponents();
        for (int i = 0; i < children.length; i++) {
            Component child = children[i];
            if (child instanceof EcoButton && child.isVisible()) {
                EcoButton button = (EcoButton) child;
                String text = button.getText() == null ? "" : button.getText();
                int needed = button.getFontMetrics(button.getFont()).stringWidth(text) + 10;
                check(needed <= button.getWidth(),
                        label + ": button label fits (\"" + text + "\" needs "
                                + needed + "px, button is " + button.getWidth() + "px)");
            }
            if (child instanceof Container) {
                checkButtonLabels((Container) child, label);
            }
        }
    }

    private static void checkInside(Component child, Container parent, String message) {
        Rectangle r = SwingUtilities.convertRectangle(child.getParent(), child.getBounds(), parent);
        check(r.x >= 0 && r.y >= 0
                        && r.x + r.width <= parent.getWidth() + 1
                        && r.y + r.height <= parent.getHeight() + 1,
                message);
    }

    private static void checkBelow(Component child, Component other, String message) {
        Container parent = child.getParent();
        Rectangle childBounds = SwingUtilities.convertRectangle(parent, child.getBounds(),
                other.getParent());
        check(childBounds.y >= other.getY() + other.getHeight() - 1, message);
    }

    private static void checkInsideCard(Component child, OverlayPanel overlay, String message) {
        Rectangle r = SwingUtilities.convertRectangle(child.getParent(), child.getBounds(), overlay);
        int left = overlay.getCardX();
        int top = overlay.getCardY();
        int right = left + overlay.getCardWidth();
        int bottom = top + overlay.getCardHeight();
        check(r.x >= left && r.y >= top && r.x + r.width <= right && r.y + r.height <= bottom,
                message);
    }

    private static boolean isTopmost(Component component) {
        Container parent = component.getParent();
        return parent != null && parent.getComponentZOrder(component) == 0;
    }

    private static OverlayPanel visibleOverlay(Container root) {
        Component[] children = root.getComponents();
        for (int i = 0; i < children.length; i++) {
            if (children[i] instanceof OverlayPanel && children[i].isVisible()) {
                return (OverlayPanel) children[i];
            }
            if (children[i] instanceof Container) {
                OverlayPanel found = visibleOverlay((Container) children[i]);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static <T extends Component> T find(Container root, Class<T> type, String text) {
        Component[] children = root.getComponents();
        for (int i = 0; i < children.length; i++) {
            Component child = children[i];
            if (type.isInstance(child)) {
                if (text == null || (child instanceof AbstractButton
                        && text.equals(((AbstractButton) child).getText()))) {
                    return type.cast(child);
                }
            }
            if (child instanceof Container) {
                T found = find((Container) child, type, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void render(EcoQuestFrame frame, String name, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            frame.getContentPane().paint(g);
        } finally {
            g.dispose();
        }
        try {
            File dir = new File("build", "ui-screens");
            if (!dir.exists()) dir.mkdirs();
            ImageIO.write(image, "png", new File(dir, name + ".png"));
        } catch (IOException ex) {
            throw new RuntimeException("Could not write screenshot " + name, ex);
        }
    }

    private static void deleteIfPresent(File file) {
        if (file.exists() && !file.delete()) {
            throw new RuntimeException("Could not delete test profile: " + file);
        }
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new RuntimeException("FAILED: " + message);
    }
}
