package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

public class Referee {
    // Referee stats
    public int breakSensitivity;  // 1-100: Low = quick to break, High = patient
    public int cutSensitivity;    // 1-100: Placeholder for future cut stoppage feature

    // Inactivity tracking
    private static double lastActivityTime;
    private static Referee currentReferee;

    // Base threshold in seconds (at sensitivity 50)
    private static final double BASE_INACTIVITY_THRESHOLD = 45.0;

    /**
     * Constructor for creating a referee
     */
    public Referee(int breakSensitivity, int cutSensitivity) {
        this.breakSensitivity = breakSensitivity;
        this.cutSensitivity = cutSensitivity;
    }

    /**
     * Initialize the referee for a new fight
     * Sets the current referee and resets activity tracking
     */
    public static void initialize(int breakSensitivity, int cutSensitivity) {
        currentReferee = new Referee(breakSensitivity, cutSensitivity);
        lastActivityTime = 0.0;
        output.accept("Referee assigned - Break Sensitivity: " + breakSensitivity);
    }

    /**
     * Record that activity has occurred (successful action)
     * Resets the inactivity timer to current fight time
     */
    public static void recordActivity() {
        if (currentReferee == null) return;
        lastActivityTime = TakeTurn.currentFightTime;
    }

    /**
     * Check if inactivity threshold has been exceeded
     * Called at the start of ground/clinch turns
     *
     * @return true if referee breaks the clinch/ground, false otherwise
     */
    public static boolean checkInactivity() {
        if (currentReferee == null) return false;

        // Only check inactivity if in clinch or on ground
        if (!TakeTurn.isClinch && !TakeTurn.isGround) return false;

        // Calculate inactivity duration
        double inactivityDuration = TakeTurn.currentFightTime - lastActivityTime;

        // Calculate threshold based on referee's break sensitivity
        // Formula: baseTime * (sensitivity / 50.0)
        // Sensitivity 50 = baseline (45 seconds)
        // Sensitivity 100 = patient (90 seconds)
        // Sensitivity 1 = impatient (~1 second)
        double threshold = BASE_INACTIVITY_THRESHOLD * (currentReferee.breakSensitivity / 50.0);

        // Check if threshold exceeded
        if (inactivityDuration >= threshold) {
            // Referee breaks the action
            if (TakeTurn.isGround) {
                output.accept("The referee has seen enough! Fighters are stood up due to lack of activity.");
                TakeTurn.isGround = false;
                TakeTurn.groundController = null;
                TakeTurn.groundPosition = null;
            } else if (TakeTurn.isClinch) {
                output.accept("The referee breaks the clinch due to lack of activity!");
                TakeTurn.isClinch = false;
                TakeTurn.clinchController = null;
                TakeTurn.clinchPosition = null;
            }

            // Reset activity timer for next engagement
            recordActivity();

            return true; // Break occurred
        }

        return false; // No break, continue normal action
    }

    /**
     * Get the current referee's break sensitivity
     */
    public static int getBreakSensitivity() {
        if (currentReferee == null) return 50; // Default
        return currentReferee.breakSensitivity;
    }

    /**
     * Get the current inactivity duration
     * Useful for debugging or display purposes
     */
    public static double getCurrentInactivityDuration() {
        if (currentReferee == null) return 0.0;
        return TakeTurn.currentFightTime - lastActivityTime;
    }

    /**
     * Get the current inactivity threshold
     * Useful for debugging or display purposes
     */
    public static double getCurrentThreshold() {
        if (currentReferee == null) return BASE_INACTIVITY_THRESHOLD;
        return BASE_INACTIVITY_THRESHOLD * (currentReferee.breakSensitivity / 50.0);
    }
}