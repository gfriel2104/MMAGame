package mmasimulationgame.mma_simulation_game;

import java.util.HashMap;
import java.util.Map;

import static mmasimulationgame.mma_simulation_game.Main.output;

/**
 * Manages referee behavior during MMA fights.
 *
 * The referee monitors fights and can:
 * - Break clinches/ground fighting due to inactivity
 * - Stop fights due to severe cuts
 *
 * Referee personality is defined by two sensitivity ratings:
 * - Break Sensitivity: How patient they are with inactivity (1-100)
 * - Cut Sensitivity: How much cut damage they tolerate (1-100)
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class Referee {

    // ========================================
    // CONSTANTS
    // ========================================

    /** Base inactivity threshold in seconds (at sensitivity 50) */
    private static final double BASE_INACTIVITY_THRESHOLD = 45.0;

    /** Minimum cut stoppage threshold (most lenient - stops at 0 cuts) */
    private static final int MIN_CUT_THRESHOLD = 0;

    /** Maximum cut stoppage threshold (most strict - stops at 20 cuts) */
    private static final int MAX_CUT_THRESHOLD = 20;

    /** Cut threshold range (20 cuts) */
    private static final double CUT_THRESHOLD_RANGE = 20.0;

    /** Maximum cut sensitivity value (100 = most lenient) */
    private static final double MAX_CUT_SENSITIVITY = 100.0;

    /** Escalation factor per warning issued (added to strictness for deduction chance) */
    private static final int FOUL_ESCALATION_PER_WARNING = 15;

    // ========================================
    // INSTANCE FIELDS
    // ========================================

    /**
     * Break sensitivity (1-100).
     * Low = impatient (quick to break clinches/ground)
     * High = patient (allows more inactivity)
     */
    public int breakSensitivity;

    /**
     * Cut sensitivity (1-100).
     * Low = protective (stops fight early for cuts)
     * High = lenient (allows more cut damage)
     */
    public int cutSensitivity;

    /**
     * Vision (1-100).
     * Low = poor vision (less likely to spot fouls)
     * High = sharp-eyed (more likely to catch fouls)
     */
    public int vision;

    /**
     * Strictness (1-100).
     * Low = lenient (warnings, lets fouls slide)
     * High = strict (quick to penalize fouls)
     */
    public int strictness;

    /** Number of fouls spotted per fighter (persists across rounds) */
    private Map<Fighter, Integer> foulsSeen = new HashMap<>();

    /** Number of warnings issued per fighter (persists across rounds) */
    private Map<Fighter, Integer> warningsIssued = new HashMap<>();

    /** Point deductions accumulated for the current round per fighter (reset each round) */
    private Map<Fighter, Integer> pointDeductions = new HashMap<>();

    // ========================================
    // STATIC FIELDS (Current Fight State)
    // ========================================

    /** The referee assigned to the current fight */
    private static Referee currentReferee;

    /** Last time activity was recorded (in fight seconds) */
    private static double lastActivityTime;

    // ========================================
    // CONSTRUCTOR
    // ========================================

    /**
     * Creates a new referee with specified sensitivity ratings.
     *
     * @param breakSensitivity Break sensitivity (1-100)
     * @param cutSensitivity Cut sensitivity (1-100)
     */
    public Referee(int breakSensitivity, int cutSensitivity, int vision, int strictness) {
        this.breakSensitivity = breakSensitivity;
        this.cutSensitivity = cutSensitivity;
        this.vision = vision;
        this.strictness = strictness;
    }

    // ========================================
    // INITIALIZATION
    // ========================================

    /**
     * Initializes the referee for a new fight.
     *
     * Sets the current referee and resets activity tracking.
     * Outputs referee assignment message with sensitivities.
     *
     * @param breakSensitivity Break sensitivity (1-100)
     * @param cutSensitivity Cut sensitivity (1-100)
     */
    public static void initialize(int breakSensitivity, int cutSensitivity, int vision, int strictness) {
        currentReferee = new Referee(breakSensitivity, cutSensitivity, vision, strictness);
        lastActivityTime = 0.0;

        output.accept(
                "Referee assigned - Break Sensitivity: " + breakSensitivity +
                        ", Cut Sensitivity: " + cutSensitivity +
                        " (stops at " + getCutStoppageThreshold() + " cuts)" +
                        ", Vision: " + vision +
                        ", Strictness: " + strictness
        );
    }

    // ========================================
    // ACTIVITY TRACKING
    // ========================================

    /**
     * Records that activity has occurred (successful action).
     *
     * Resets the inactivity timer to current fight time.
     * Called when fighters successfully execute actions in clinch/ground.
     */
    public static void recordActivity() {
        if (currentReferee == null) return;
        lastActivityTime = TakeTurn.currentFightTime;
    }

    /**
     * Checks if inactivity threshold has been exceeded.
     *
     * Called at the start of ground/clinch turns to determine if
     * the referee should break the action due to lack of activity.
     *
     * Inactivity threshold formula:
     * threshold = BASE_INACTIVITY_THRESHOLD * (breakSensitivity / 50.0)
     *
     * Examples:
     * - Sensitivity 50: 45 seconds (baseline)
     * - Sensitivity 10: 9 seconds (impatient)
     * - Sensitivity 100: 90 seconds (very patient)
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
        double threshold = BASE_INACTIVITY_THRESHOLD *
                (currentReferee.breakSensitivity / 50.0);

        // Check if threshold exceeded
        if (inactivityDuration >= threshold) {
            // Break the action
            breakAction();
            recordActivity(); // Reset timer for next engagement
            return true;
        }

        return false;
    }

    /**
     * Breaks the current action (clinch or ground) due to inactivity.
     *
     * Outputs appropriate message and resets game state.
     */
    private static void breakAction() {
        if (TakeTurn.isGround) {
            output.accept("The referee has seen enough! Fighters are stood up due to lack of activity.");
            TakeTurn.isGround = false;
            TakeTurn.groundController = null;
            TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
        } else if (TakeTurn.isClinch) {
            output.accept("The referee breaks the clinch due to lack of activity!");
            TakeTurn.isClinch = false;
            TakeTurn.clinchController = null;
            TakeTurn.clinchPosition = ClinchPosition.FIFTY_FIFTY;
        }
    }

    // ========================================
    // FOUL DETECTION
    // ========================================

    /**
     * Checks whether the referee spots a foul based on their vision.
     * If the foul is spotted, the referee takes action based on their strictness.
     *
     * Rolls against the referee's vision attribute:
     * - Roll < vision → referee saw the foul → handleFoul() decides action
     * - Roll >= vision → referee missed the foul
     *
     * Examples:
     * - Vision 1: 1% chance to spot fouls (nearly blind)
     * - Vision 50: 50% chance to spot fouls (average)
     * - Vision 100: 100% chance to spot fouls (eagle-eyed)
     *
     * @param offender The fighter who committed the foul
     * @return true if the referee saw the foul, false if they missed it
     */
    public static boolean checkFoulVision(Fighter offender) {
        if (currentReferee == null) return true;

        int roll = RandomNumber.randomInt(100);
        if (roll < currentReferee.vision) {
            output.accept("The referee saw the foul!");
            currentReferee.incrementFoulsSeen(offender);
            currentReferee.handleFoul(offender);
            return true;
        } else {
            output.accept("The referee didn't see the foul!");
            return false;
        }
    }

    /**
     * Determines the referee's response to a spotted foul.
     *
     * First offence is always a warning. Subsequent fouls use strictness
     * plus escalation (warningsIssued * 15) to determine if a point is deducted.
     *
     * @param offender The fighter who committed the foul
     */
    private void handleFoul(Fighter offender) {
        int fouls = foulsSeen.getOrDefault(offender, 0);
        int warnings = warningsIssued.getOrDefault(offender, 0);

        if (fouls <= 1) {
            // First offence — always warn
            warningsIssued.merge(offender, 1, Integer::sum);
            output.accept("The referee warns " + offender.name + " for the foul!");
        } else {
            // 2nd+ offence — strictness + escalation determines action
            int deductionChance = Math.min(100, strictness + (warnings * FOUL_ESCALATION_PER_WARNING));
            if (RandomNumber.randomInt(100) < deductionChance) {
                pointDeductions.merge(offender, 1, Integer::sum);
                output.accept("The referee deducts a point from " + offender.name + "!");
            } else {
                warningsIssued.merge(offender, 1, Integer::sum);
                output.accept("The referee warns " + offender.name + " for the foul!");
            }
        }
    }

    /**
     * Increments the foul count for a fighter.
     */
    private void incrementFoulsSeen(Fighter fighter) {
        foulsSeen.merge(fighter, 1, Integer::sum);
    }

    /**
     * Gets the number of point deductions for a fighter in the current round.
     *
     * @param fighter The fighter to check
     * @return Number of point deductions this round
     */
    public static int getPointDeductions(Fighter fighter) {
        if (currentReferee == null) return 0;
        return currentReferee.pointDeductions.getOrDefault(fighter, 0);
    }

    /**
     * Resets point deductions for the current round.
     * Called at the end of each round after deductions have been applied to scorecards.
     */
    public static void resetRoundDeductions() {
        if (currentReferee == null) return;
        currentReferee.pointDeductions.clear();
    }

    // ========================================
    // CUT STOPPAGE
    // ========================================

    /**
     * Calculates the cut threshold for this referee.
     *
     * Lower sensitivity = stops fight earlier (higher threshold)
     * Higher sensitivity = allows more damage (lower threshold, closer to 0)
     *
     * Formula: threshold = 20 - (cutSensitivity / 100.0 * 20)
     *
     * Examples:
     * - Sensitivity 1: ~20 (stops fight very early)
     * - Sensitivity 50: 10 (moderate)
     * - Sensitivity 100: 0 (only stops when cuts reach 0)
     *
     * @return The cut threshold (fight stops when cuts <= this value)
     */
    public static int getCutStoppageThreshold() {
        if (currentReferee == null) return MIN_CUT_THRESHOLD;

        // Scale from 20 (strict) to 0 (lenient)
        double threshold = CUT_THRESHOLD_RANGE -
                (currentReferee.cutSensitivity / MAX_CUT_SENSITIVITY * CUT_THRESHOLD_RANGE);

        return (int) Math.round(threshold);
    }

    /**
     * Checks if fight should be stopped due to cuts.
     *
     * @param fighter The fighter to check
     * @return true if fight should be stopped (cuts at or below threshold)
     */
    public static boolean shouldStopForCuts(Fighter fighter) {
        if (currentReferee == null) {
            return fighter.cuts <= MIN_CUT_THRESHOLD;
        }

        int threshold = getCutStoppageThreshold();
        return fighter.cuts <= threshold;
    }

    // ========================================
    // GETTERS
    // ========================================

    /**
     * Gets the current referee's break sensitivity.
     *
     * @return Break sensitivity (1-100), or 50 if no referee assigned
     */
    public static int getBreakSensitivity() {
        if (currentReferee == null) return 50;
        return currentReferee.breakSensitivity;
    }

    /**
     * Gets the current referee's cut sensitivity.
     *
     * @return Cut sensitivity (1-100), or 50 if no referee assigned
     */
    public static int getCutSensitivity() {
        if (currentReferee == null) return 50;
        return currentReferee.cutSensitivity;
    }

    /**
     * Gets the current referee's vision.
     *
     * @return Vision (1-100), or 50 if no referee assigned
     */
    public static int getVision() {
        if (currentReferee == null) return 50;
        return currentReferee.vision;
    }

    /**
     * Gets the current referee's strictness.
     *
     * @return Strictness (1-100), or 50 if no referee assigned
     */
    public static int getStrictness() {
        if (currentReferee == null) return 50;
        return currentReferee.strictness;
    }

    /**
     * Gets the current inactivity duration.
     *
     * Useful for debugging or display purposes.
     *
     * @return Current inactivity duration in seconds
     */
    public static double getCurrentInactivityDuration() {
        if (currentReferee == null) return 0.0;
        return TakeTurn.currentFightTime - lastActivityTime;
    }

    /**
     * Gets the current inactivity threshold.
     *
     * Useful for debugging or display purposes.
     *
     * @return Current inactivity threshold in seconds
     */
    public static double getCurrentThreshold() {
        if (currentReferee == null) return BASE_INACTIVITY_THRESHOLD;
        return BASE_INACTIVITY_THRESHOLD * (currentReferee.breakSensitivity / 50.0);
    }
}