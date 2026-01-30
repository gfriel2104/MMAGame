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
 * This controller loads fighters from the database and handles fight execution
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
     * Initializes the controller and loads fighters from database.
     *
     * Called automatically by JavaFX after FXML loading.
     * Loads the default fighters from the database.
     */
    @FXML
    public void initialize() {
        // Initialize database
        FighterDatabase.initialize();

        // Load default fighters from database
        Fighter[] defaultFighters = FighterDatabase.getDefaultFighters();
        fighterA = defaultFighters[0];
        fighterB = defaultFighters[1];

        System.out.println("Loaded fighters: " + fighterA.name + " vs " + fighterB.name);
    }

    // ========================================
    // FIGHTER SELECTION (for future UI)
    // ========================================

    /**
     * Sets the fighters for the match.
     * This method can be called before starting a fight to use custom fighters.
     *
     * @param fighterAId Database ID of fighter A
     * @param fighterBId Database ID of fighter B
     */
    public void setFighters(int fighterAId, int fighterBId) {
        this.fighterA = FighterDatabase.getFighterById(fighterAId);
        this.fighterB = FighterDatabase.getFighterById(fighterBId);

        if (this.fighterA == null || this.fighterB == null) {
            System.err.println("Error loading fighters from database, using defaults");
            Fighter[] defaults = FighterDatabase.getDefaultFighters();
            if (this.fighterA == null) this.fighterA = defaults[0];
            if (this.fighterB == null) this.fighterB = defaults[1];
        }
    }

    /**
     * Sets the fighters for the match by name.
     *
     * @param fighterAName Name of fighter A
     * @param fighterBName Name of fighter B
     */
    public void setFightersByName(String fighterAName, String fighterBName) {
        this.fighterA = FighterDatabase.getFighterByName(fighterAName);
        this.fighterB = FighterDatabase.getFighterByName(fighterBName);

        if (this.fighterA == null || this.fighterB == null) {
            System.err.println("Error loading fighters from database, using defaults");
            Fighter[] defaults = FighterDatabase.getDefaultFighters();
            if (this.fighterA == null) this.fighterA = defaults[0];
            if (this.fighterB == null) this.fighterB = defaults[1];
        }
    }

    // ========================================
    // FIGHT EXECUTION
    // ========================================

    /**
     * Starts the fight on a background thread.
     *
     * Creates a new thread to run the fight simulation while updating
     * the UI with fight commentary and stats.
     */
    @FXML
    public void startFight() {
        fightText.clear();

        new Thread(() -> {
            try {
                // Display fighter names
                Platform.runLater(() -> {
                    fighterAName.setText(fighterA.name);
                    fighterBName.setText(fighterB.name);
                    updateStatsDisplay(new Fighter[]{fighterA, fighterB});
                });

                // Run fight
                Main.runFight(
                        this::appendToFightText,
                        this::updateStatsDisplay,
                        this::updateRoundDisplay,
                        fighterA,
                        fighterB
                );

            } catch (InterruptedException e) {
                Platform.runLater(() ->
                        fightText.appendText("\n\nFight interrupted: " + e.getMessage()));
            }
        }).start();
    }

    // ========================================
    // UI UPDATE METHODS
    // ========================================

    /**
     * Appends text to the fight commentary area.
     * Thread-safe method for updating UI from background thread.
     *
     * @param text Text to append
     */
    private void appendToFightText(String text) {
        Platform.runLater(() -> fightText.appendText(text + "\n"));
    }

    /**
     * Updates the stats display for both fighters.
     * Thread-safe method for updating UI from background thread.
     *
     * @param fighters Array containing [fighterA, fighterB]
     */
    private void updateStatsDisplay(Fighter[] fighters) {
        Platform.runLater(() -> {
            fighterAStats.setText(buildStatsText(fighters[0]));
            fighterBStats.setText(buildStatsText(fighters[1]));
        });
    }

    /**
     * Updates the round information display.
     * Thread-safe method for updating UI from background thread.
     *
     * @param round Round text to display
     */
    private void updateRoundDisplay(String round) {
        Platform.runLater(() -> roundInfo.setText(round));
    }

    /**
     * Builds formatted stats text for a fighter.
     *
     * @param fighter Fighter to display stats for
     * @return Formatted stats string
     */
    private String buildStatsText(Fighter fighter) {
        return String.format("""
                Health: %d/%d
                Body: %d/%d
                Leg: %d/%d
                Arm: %d/%d
                Stamina: %d/%d
                
                Skills:
                Punch: %d | Kick: %d
                Clinch: %d | Grappling: %d
                Takedown: %d | TD Def: %d
                Submission: %d | Defense: %d
                
                Attributes:
                Speed: %d | Strength: %d
                Cardio: %d
                """,
                fighter.health, fighter.maxHealth,
                fighter.bodyHealth, fighter.maxBodyHealth,
                fighter.legHealth, fighter.maxLegHealth,
                fighter.armHealth, fighter.maxArmHealth,
                fighter.stamina, fighter.cardio,
                fighter.punchSkill, fighter.kickSkill,
                fighter.clinchSkill, fighter.grapplingSkill,
                fighter.takedownSkill, fighter.takedownDefSkill,
                fighter.submissionSkill, fighter.defense,
                fighter.speed, fighter.strength,
                fighter.cardio
        );
    }
}