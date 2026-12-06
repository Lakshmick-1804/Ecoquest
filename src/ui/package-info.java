/**
 * The complete Java Swing frontend for EcoQuest.
 *
 * <p>This package contains only presentation code. It never re-implements
 * game rules, scoring, mission definitions, players or achievements. Instead it
 * calls the existing {@code missions.MissionManager}, {@code levels},
 * {@code actions} and {@code player} APIs and displays their results.</p>
 *
 * <p>Main entry points for the frontend:</p>
 * <ul>
 *   <li>{@link ui.EcoQuestFrame} - the resizable application window and router.</li>
 *   <li>{@link ui.GameSession} - the single integration adapter between Swing,
 *       {@code MissionManager} and {@code Player}/{@code ProgressManager}.</li>
 *   <li>{@link ui.UiPreviewLauncher} - a temporary UI-only launcher used while
 *       the team's final {@code main} class is being assembled.</li>
 * </ul>
 */
package ui;
