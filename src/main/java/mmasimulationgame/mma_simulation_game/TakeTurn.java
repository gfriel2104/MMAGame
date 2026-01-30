package mmasimulationgame.mma_simulation_game;

/**
 * Manages fight state and turn execution for MMA matches.
 *
 * This class maintains the current state of the fight including:
 * - Position (standing, clinch, or ground)
 * - Controllers (who has dominant position)
 * - Submissions (active submission attempts)
 * - Fight time tracking
 *
 * The takeTurn() method is the main entry point that determines which
 * engine (Striking, Clinch, or Ground) should handle the current turn.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class TakeTurn {

    // ========================================
    // CONSTANTS
    // ========================================

    /** Stamina ratio threshold for increased wrestle tendency */
    private static final double LOW_STAMINA_THRESHOLD = 0.5;

    /** Maximum wrestle tendency value (capped to prevent overflow) */
    private static final int MAX_WRESTLE_TENDENCY = 100;

    /** Base stamina factor when choosing takedown vs clinch */
    private static final double BASE_STAMINA_FACTOR = 0.5;

    // ========================================
    // FIGHT STATE - Position & Control
    // ========================================

    /** Whether fighters are currently in clinch */
    public static boolean isClinch = false;

    /** Current clinch position */
    public static ClinchPosition clinchPosition = ClinchPosition.FIFTY_FIFTY;

    /** Fighter who controls the clinch (has dominant position) */
    public static Fighter clinchController = null;

    /** Whether fighters are currently on the ground */
    public static boolean isGround = false;

    /** Current ground position */
    public static GroundPosition groundPosition = GroundPosition.FULL_GUARD;

    /** Fighter who controls ground (has dominant position - usually on top) */
    public static Fighter groundController = null;

    // ========================================
    // FIGHT STATE - Submissions
    // ========================================

    /** Whether a limb submission is currently being attempted */
    public static boolean inLimbSubmission = false;

    /** Current limb submission type (if any) */
    public static LimbSubmission limbSubmissionPosition = null;

    /** Whether a choke submission is currently being attempted */
    public static boolean inChokeSubmission = false;

    /** Current choke submission type (if any) */
    public static ChokeSubmission chokeSubmissionPosition = null;

    /** Fighter attempting the submission */
    public static Fighter submissionAttacker = null;

    /** Fighter defending the submission */
    public static Fighter submissionDefender = null;

    /** Whether any submission is active (limb or choke) */
    public static boolean inSubmission = false;

    /** Type of current submission (for tracking) */
    public static Object submissionType;

    // ========================================
    // FIGHT STATE - Time Tracking
    // ========================================

    /** Current fight time in seconds (for referee activity tracking) */
    public static double currentFightTime = 0.0;

    // ========================================
    // MAIN TURN EXECUTION
    // ========================================

    /**
     * Executes one turn of combat for the attacking fighter.
     *
     * Flow:
     * 1. Process bleeding (cut damage over time)
     * 2. Determine action type based on current state:
     *    - Standing: Choose between wrestling (clinch/takedown) or striking
     *    - Clinch: Execute clinch turn
     *    - Ground: Execute ground turn
     * 3. Route to appropriate engine (Striking, Clinch, or Ground)
     *
     * @param attacker Fighter taking their turn
     * @param defender Fighter being acted upon
     * @param deltaTime Time elapsed since last turn (for bleeding)
     * @throws InterruptedException If thread is interrupted during turn execution
     */
    public static void takeTurn(Fighter attacker, Fighter defender, double deltaTime)
            throws InterruptedException {

        // Process bleeding from cuts
        processFighterBleeding(attacker, defender);

        // Calculate stamina-based modifiers
        double staminaRatio = attacker.stamina / (double) attacker.maxStamina;
        double staminaFactor = calculateStaminaFactor(staminaRatio);

        // Modify wrestle tendency based on stamina (tired fighters wrestle more)
        int modifiedWrestleTendency = calculateModifiedWrestleTendency(
                attacker.wrestleTendency,
                staminaFactor
        );

        // Route to appropriate engine based on current state
        if (!isClinch && !isGround) {
            // Standing - decide between wrestling or striking
            executeStandingTurn(attacker, defender, modifiedWrestleTendency);
        }
        else if (isClinch) {
            // In clinch - execute clinch turn
            ClinchEngine.ClinchTurn(attacker, defender);
        }
        else if (isGround) {
            // On ground - execute ground turn
            GroundEngine.GroundTurn(attacker, defender, staminaFactor);
        }
    }

    // ========================================
    // PRIVATE HELPER METHODS
    // ========================================

    /**
     * Processes bleeding damage from cuts.
     *
     * Each turn, fighters with cuts lose 1 point of cut health.
     *
     * @param attacker Current attacker
     * @param defender Current defender
     */
    private static void processFighterBleeding(Fighter attacker, Fighter defender) {
        if (attacker.isCut) {
            attacker.cuts--;
        }
        if (defender.isCut) {
            defender.cuts--;
        }
    }

    /**
     * Calculates stamina factor for action effectiveness.
     *
     * Stamina factor affects how tired fighters perform actions.
     * Formula uses exponential scaling to penalize very low stamina more severely.
     *
     * Formula:
     * - Base: 1 + (1 - staminaRatio)^2
     * - Below 50%: Additional penalty of 0.5 * ((0.5 - ratio) / 0.5)
     *
     * Examples:
     * - 100% stamina: factor = 1.0 (no penalty)
     * - 50% stamina: factor = 1.25
     * - 25% stamina: factor = 1.875
     * - 0% stamina: factor = 2.5
     *
     * @param staminaRatio Current stamina as ratio of maximum (0.0 to 1.0)
     * @return Stamina factor (higher = more tired, worse performance)
     */
    private static double calculateStaminaFactor(double staminaRatio) {
        double factor = 1.0 + Math.pow(1.0 - staminaRatio, 2);

        // Additional penalty below 50% stamina
        if (staminaRatio < LOW_STAMINA_THRESHOLD) {
            double additionalPenalty = 0.5 * ((LOW_STAMINA_THRESHOLD - staminaRatio) / LOW_STAMINA_THRESHOLD);
            factor += additionalPenalty;
        }

        return factor;
    }

    /**
     * Calculates modified wrestle tendency based on stamina.
     *
     * Tired fighters are more likely to wrestle (to avoid striking exchanges).
     * The stamina factor increases wrestle tendency, capped at 100.
     *
     * @param baseTendency Fighter's base wrestle tendency
     * @param staminaFactor Current stamina factor (higher = more tired)
     * @return Modified wrestle tendency (0-100)
     */
    private static int calculateModifiedWrestleTendency(int baseTendency, double staminaFactor) {
        return (int) Math.min(MAX_WRESTLE_TENDENCY, baseTendency * staminaFactor);
    }

    /**
     * Executes a turn while standing (not in clinch or on ground).
     *
     * Determines whether to attempt wrestling (clinch/takedown) or striking
     * based on the fighter's modified wrestle tendency.
     *
     * If wrestling, chooses between takedown and clinch based on which
     * skill is higher (adjusted for current stamina).
     *
     * @param attacker Attacking fighter
     * @param defender Defending fighter
     * @param modifiedWrestleTendency Wrestle tendency adjusted for stamina
     * @throws InterruptedException If thread is interrupted during execution
     */
    private static void executeStandingTurn(
            Fighter attacker,
            Fighter defender,
            int modifiedWrestleTendency) throws InterruptedException {

        // Roll to determine if attempting wrestling
        int wrestleRoll = RandomNumber.randomInt(100);

        if (wrestleRoll <= modifiedWrestleTendency) {
            // Attempt wrestling - choose between takedown and clinch
            executeWrestlingAttempt(attacker, defender);
        } else {
            // Attempt striking
            StrikingEngine.strikingEngine(attacker, defender);
        }
    }

    /**
     * Executes a wrestling attempt (either takedown or clinch).
     *
     * Compares effective takedown skill vs effective clinch skill
     * (both adjusted for stamina) to determine which to attempt.
     *
     * @param attacker Attacking fighter
     * @param defender Defending fighter
     * @throws InterruptedException If thread is interrupted during execution
     */
    private static void executeWrestlingAttempt(Fighter attacker, Fighter defender)
            throws InterruptedException {

        // Calculate stamina factor for skill comparison (0.5 to 1.0)
        double staminaFactor = BASE_STAMINA_FACTOR +
                (attacker.stamina / (double) attacker.maxStamina) * BASE_STAMINA_FACTOR;

        // Calculate effective skills
        double effectiveTakedown = attacker.takedownSkill * staminaFactor;
        double effectiveClinch = attacker.clinchSkill * staminaFactor;

        // Choose based on better skill
        if (effectiveTakedown > effectiveClinch) {
            GroundEngine.AttemptTakedown(attacker, defender, staminaFactor);
        } else {
            ClinchEngine.AttemptClinch(attacker, defender);
        }
    }

    // ========================================
    // STATE RESET METHODS
    // ========================================

    /**
     * Resets fight state to standing (clears all position/submission state).
     *
     * Called when fighters are separated or stood up by referee.
     */
    public static void resetToStanding() {
        isClinch = false;
        isGround = false;
        inSubmission = false;
        inLimbSubmission = false;
        inChokeSubmission = false;
        clinchController = null;
        groundController = null;
        submissionAttacker = null;
        submissionDefender = null;
        clinchPosition = ClinchPosition.FIFTY_FIFTY;
        groundPosition = GroundPosition.FULL_GUARD;
        limbSubmissionPosition = null;
        chokeSubmissionPosition = null;
        submissionType = null;
    }
}