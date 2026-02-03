package mmasimulationgame.mma_simulation_game;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;

import java.util.concurrent.CountDownLatch;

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

    /** ImageView for Fighter A's picture */
    @FXML
    private ImageView fighterAImage;

    /** ImageView for Fighter B's picture */
    @FXML
    private ImageView fighterBImage;

    // ========================================
    // FIGHTER DATA
    // ========================================

    /** First fighter in the match */
    private Fighter fighterA;

    /** Second fighter in the match */
    private Fighter fighterB;

    // ========================================
    // TURN-BY-TURN PLAYBACK STATE
    // ========================================

    /** Latch that blocks the fight thread until the user presses spacebar */
    private volatile CountDownLatch turnLatch;

    /** Buffer collecting output lines for the current turn */
    private final StringBuilder turnBuffer = new StringBuilder();

    /** Whether a fight is currently in progress */
    private volatile boolean fightInProgress = false;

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

        // Load default fighter images
        loadFighterImages(FighterDatabase.DEFAULT_FIGHTER_A_ID, FighterDatabase.DEFAULT_FIGHTER_B_ID);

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
        
        // Load fighter images
        loadFighterImages(fighterAId, fighterBId);
        
        // Display fighter names immediately
        fighterAName.setText(fighterA.name);
        fighterBName.setText(fighterB.name);
        
        // Display fighter stats immediately
        updateStatsDisplay(new Fighter[]{fighterA, fighterB});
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
     * Event handler for the fight button click (called by FXML).
     * Alias for startFight() to match FXML onAction.
     */
    @FXML
    public void onFightButtonClick() {
        startFight();
    }

    /**
     * Starts the fight on a background thread with turn-by-turn playback.
     *
     * Creates a new thread to run the fight simulation. After each turn,
     * the fight thread blocks until the user presses spacebar to advance.
     * Each spacebar press clears the text area and shows the next turn.
     */
    @FXML
    public void startFight() {
        fightText.clear();
        fightInProgress = true;

        // Register spacebar listener on the scene
        Platform.runLater(() -> {
            fightText.getScene().setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.SPACE && fightInProgress) {
                    // Release the fight thread to continue to the next turn
                    CountDownLatch latch = turnLatch;
                    if (latch != null) {
                        latch.countDown();
                    }
                    event.consume();
                }
            });
            // Ensure the scene can receive key events
            fightText.getScene().getRoot().requestFocus();
        });

        new Thread(() -> {
            try {
                // Display fighter names
                Platform.runLater(() -> {
                    fighterAName.setText(fighterA.name);
                    fighterBName.setText(fighterB.name);
                    updateStatsDisplay(new Fighter[]{fighterA, fighterB});
                });

                // Run fight with turn-by-turn callback
                Main.runFight(
                        this::bufferFightText,
                        this::updateStatsDisplay,
                        this::updateRoundDisplay,
                        fighterA,
                        fighterB,
                        this::onTurnComplete
                );

            } catch (InterruptedException e) {
                Platform.runLater(() ->
                        fightText.appendText("\n\nFight interrupted: " + e.getMessage()));
            } finally {
                // Flush any remaining buffered text (fight result / stoppage)
                flushRemainingBuffer();
                fightInProgress = false;
                // Remove the key listener when the fight is over
                Platform.runLater(() -> {
                    if (fightText.getScene() != null) {
                        fightText.getScene().setOnKeyPressed(null);
                    }
                });
            }
        }).start();
    }

    /**
     * Called by the fight thread after each turn completes.
     *
     * Flushes the buffered turn text to the TextArea, then blocks
     * the fight thread until the user presses spacebar.
     */
    private void onTurnComplete() {
        // Flush buffered text to the UI
        String turnText = turnBuffer.toString();
        turnBuffer.setLength(0);

        // Create latch BEFORE updating UI so it's ready when spacebar is pressed
        turnLatch = new CountDownLatch(1);

        Platform.runLater(() -> {
            fightText.clear();
            fightText.setText(turnText);
        });

        // Block fight thread until spacebar is pressed
        try {
            turnLatch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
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
     * Buffers fight text for the current turn.
     * Text is accumulated and displayed all at once when the turn completes.
     *
     * @param text Text to buffer
     */
    private void bufferFightText(String text) {
        turnBuffer.append(text).append("\n");
    }

    /**
     * Flushes any remaining buffered text to the UI (e.g., fight result).
     * Does not wait for spacebar — just displays the final output.
     */
    private void flushRemainingBuffer() {
        if (turnBuffer.length() > 0) {
            String remaining = turnBuffer.toString();
            turnBuffer.setLength(0);
            Platform.runLater(() -> {
                fightText.clear();
                fightText.setText(remaining);
            });
        }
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
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("""
                Health: %d/%d
                Body: %d/%d
                Leg: %d/%d
                Arm: %d/%d
                Stamina: %d/%d""",
                fighter.health, fighter.maxHealth,
                fighter.bodyHealth, fighter.maxBodyHealth,
                fighter.legHealth, fighter.maxLegHealth,
                fighter.armHealth, fighter.maxArmHealth,
                fighter.stamina, fighter.maxStamina));

        // Show cuts if the fighter is cut
        if (fighter.isCut) {
            sb.append(String.format("\nCuts: %d/100", fighter.cuts));
        }

        // Show oxygen if the fighter is being choked
        if (TakeTurn.inChokeSubmission && TakeTurn.submissionDefender == fighter) {
            sb.append(String.format("\nOxygen: %d/100", (int) fighter.oxygen));
        }

        sb.append(String.format("""


                Skills:
                Punch: %d | Kick: %d
                Clinch: %d | Grappling: %d
                Takedown: %d | TD Def: %d
                Submission: %d | Defense: %d

                Attributes:
                Speed: %d | Strength: %d
                Cardio: %d
                """,
                fighter.punchSkill, fighter.kickSkill,
                fighter.clinchSkill, fighter.grapplingSkill,
                fighter.takedownSkill, fighter.takedownDefSkill,
                fighter.submissionSkill, fighter.defense,
                fighter.speed, fighter.strength,
                fighter.cardio));

        return sb.toString();
    }

    /**
     * Loads the fighter images based on their database picture settings.
     *
     * @param fighterAId Fighter A's database ID
     * @param fighterBId Fighter B's database ID
     */
    private void loadFighterImages(int fighterAId, int fighterBId) {
        // Get fighter data to access fightPicture field
        FighterDatabase.FighterData dataA = FighterDatabase.getAllFighters().stream()
                .filter(f -> f.id == fighterAId)
                .findFirst()
                .orElse(null);

        FighterDatabase.FighterData dataB = FighterDatabase.getAllFighters().stream()
                .filter(f -> f.id == fighterBId)
                .findFirst()
                .orElse(null);

        // Load images
        if (dataA != null && fighterAImage != null) {
            try {
                javafx.scene.image.Image imageA = new javafx.scene.image.Image(
                        getClass().getResourceAsStream("images/" + dataA.fightPicture)
                );
                
                if (imageA.isError()) {
                    System.err.println("Failed to load image for Fighter A: images/" + dataA.fightPicture);
                } else {
                    fighterAImage.setImage(imageA);
                    System.out.println("Loaded Fighter A image: " + dataA.fightPicture);
                }
            } catch (Exception e) {
                System.err.println("Exception loading Fighter A image: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.err.println("Fighter A data or ImageView is null");
        }

        if (dataB != null && fighterBImage != null) {
            try {
                javafx.scene.image.Image imageB = new javafx.scene.image.Image(
                        getClass().getResourceAsStream("images/" + dataB.fightPicture)
                );
                
                if (imageB.isError()) {
                    System.err.println("Failed to load image for Fighter B: images/" + dataB.fightPicture);
                } else {
                    fighterBImage.setImage(imageB);
                    System.out.println("Loaded Fighter B image: " + dataB.fightPicture);
                }
            } catch (Exception e) {
                System.err.println("Exception loading Fighter B image: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.err.println("Fighter B data or ImageView is null");
        }
    }

}