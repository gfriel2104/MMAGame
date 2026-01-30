package mmasimulationgame.mma_simulation_game;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

/**
 * JavaFX controller for the fight screen interface.
 *
 * Manages the UI components for displaying and controlling MMA fights:
 * - Fighter names and stats
 * - Fight commentary text
 * - Round information
 *
 * This controller initializes test fighters and handles fight execution
 * on a background thread with UI updates.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class FightController {

    // ========================================
    // FXML UI COMPONENTS
    // ========================================

    /** Label displaying Fighter A's name */
    @FXML
    private Label fighterAName;

    /** Label displaying Fighter B's name */
    @FXML
    private Label fighterBName;

    /** Text area displaying Fighter A's stats */
    @FXML
    private TextArea fighterAStats;

    /** Text area displaying Fighter B's stats */
    @FXML
    private TextArea fighterBStats;

    /** Text area displaying fight commentary */
    @FXML
    private TextArea fightText;

    /** Text area displaying round information */
    @FXML
    private TextArea roundInfo;

    // ========================================
    // FIGHTER DATA
    // ========================================

    /** First fighter in the match */
    private Fighter fighterA;

    /** Second fighter in the match */
    private Fighter fighterB;

    // ========================================
    // INITIALIZATION
    // ========================================

    /**
     * Initializes the controller and creates test fighters.
     *
     * Called automatically by JavaFX after FXML loading.
     * Creates two fighters with predefined stats for testing.
     */
    @FXML
    public void initialize() {
        // Create test fighters
        fighterA = createSkipMaster();
        fighterB = createGroundDummy();
    }

    /**
     * Creates "Skip Master" fighter - grappling specialist.
     *
     * @return Configured grappling-focused fighter
     */
    private Fighter createSkipMaster() {
        return new Fighter(
                "Skip Master",
                1, 1,                      // Minimal punching/kicking
                1, 100,                    // Minimal clinch, max grappling
                50, 50,                    // Moderate takedown/defense
                100,                       // Max submission
                50,                        // Moderate defense
                500, 250, 250, 250,       // Health, body, leg, arm
                600,                       // High stamina
                60,                        // High speed
                100, 100,                  // Max strength/cardio
                10, 10,                    // Low punch tendencies
                5, 5,                      // Low kick tendencies
                50,                        // Moderate aggression
                100,                       // Max wrestle tendency
                0.0, 0                     // Initial control time/oxygen
        );
    }

    /**
     * Creates "Ground Dummy" fighter - weak opponent for testing.
     *
     * @return Configured weak fighter
     */
    private Fighter createGroundDummy() {
        return new Fighter(
                "Ground Dummy",
                1, 1,                      // Minimal punching/kicking
                100, 1,                    // Max clinch, minimal grappling
                1, 10,                     // Minimal takedown, low defense
                1,                         // Minimal submission
                30,                        // Low defense
                500, 250, 250, 250,       // Health, body, leg, arm
                600,                       // High stamina
                50,                        // Moderate speed
                30, 100,                   // Low strength, max cardio
                10, 10,                    // Low punch tendencies
                5, 5,                      // Low kick tendencies
                1,                         // Minimal aggression
                100,                       // Max wrestle tendency
                0.0, 0                     // Initial control time/oxygen
        );
    }

    // ========================================
    // FIGHT CONTROL
    // ========================================

    /**
     * Handles the fight button click event.
     *
     * Clears the display and starts a fight on a background thread.
     * Updates are sent back to the UI thread via callbacks.
     */
    @FXML
    protected void onFightButtonClick() {
        // Clear previous fight text
        fightText.clear();

        // Run fight on background thread to avoid blocking UI
        Thread fightThread = new Thread(() -> {
            try {
                Main.runFight(
                        this::appendFightText,                              // Fight commentary callback
                        fighters -> updateFighterStats(fighters[0], fighters[1]),  // Stats update callback
                        this::appendRoundInfo,                              // Round info callback
                        fighterA,
                        fighterB
                );
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        // Set as daemon so it doesn't prevent application exit
        fightThread.setDaemon(true);
        fightThread.start();
    }

    // ========================================
    // UI UPDATE METHODS
    // ========================================

    /**
     * Updates both fighters' stats display.
     *
     * Must be called on JavaFX application thread.
     * Displays health, body, leg, stamina, and cuts for each fighter.
     *
     * @param fighterA First fighter
     * @param fighterB Second fighter
     */
    public void updateFighterStats(Fighter fighterA, Fighter fighterB) {
        Platform.runLater(() -> {
            // Update Fighter A
            fighterAName.setText(fighterA.name);
            fighterAStats.clear();
            fighterAStats.appendText(buildStatsText(fighterA));

            // Update Fighter B
            fighterBName.setText(fighterB.name);
            fighterBStats.clear();
            fighterBStats.appendText(buildStatsText(fighterB));
        });
    }

    /**
     * Builds formatted stats text for a fighter.
     *
     * @param fighter Fighter to build stats for
     * @return Formatted stats string
     */
    private String buildStatsText(Fighter fighter) {
        return String.format(
                "Health: %d\nBody: %d\nLeg: %d\nStamina: %d\nCuts: %d",
                fighter.health,
                fighter.bodyHealth,
                fighter.legHealth,
                fighter.stamina,
                fighter.cuts
        );
    }

    /**
     * Appends a message to the fight commentary text area.
     *
     * Called from background thread, uses Platform.runLater for thread safety.
     * Auto-scrolls to bottom after adding text.
     *
     * @param message Message to append
     */
    public void appendFightText(String message) {
        Platform.runLater(() -> {
            fightText.appendText(message + "\n");
            fightText.setScrollTop(Double.MAX_VALUE); // Auto-scroll to bottom
        });
    }

    /**
     * Appends a message to the round information text area.
     *
     * Called from background thread, uses Platform.runLater for thread safety.
     * Auto-scrolls to bottom after adding text.
     *
     * @param message Message to append
     */
    public void appendRoundInfo(String message) {
        Platform.runLater(() -> {
            roundInfo.appendText(message + "\n");
            roundInfo.setScrollTop(Double.MAX_VALUE); // Auto-scroll to bottom
        });
    }
}