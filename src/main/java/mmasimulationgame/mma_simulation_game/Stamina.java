package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

/**
 * Utility class for managing fighter stamina.
 *
 * Handles stamina reduction with variance and cardio-based modifiers.
 * Higher cardio reduces stamina loss, while random variance adds realism.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class Stamina {

    // ========================================
    // CONSTANTS
    // ========================================

    /** Minimum stamina loss per action (prevents zero-cost actions) */
    private static final int MIN_STAMINA_LOSS = 2;

    /** Minimum variance multiplier (80% of base cost) */
    private static final double MIN_VARIANCE = 0.8;

    /** Maximum variance multiplier (120% of base cost) */
    private static final double MAX_VARIANCE = 1.2;

    /** Base cardio value for stamina calculations */
    private static final double BASE_CARDIO = 100.0;

    // ========================================
    // PUBLIC METHODS
    // ========================================

    /**
     * Reduces a fighter's stamina with cardio modification and random variance.
     *
     * Calculation:
     * 1. Apply random variance (80%-120% of base cost)
     * 2. Adjust by cardio (higher cardio = less stamina loss)
     * 3. Enforce minimum stamina loss
     * 4. Apply to fighter and output message
     *
     * Formula:
     * finalLoss = max(baseStaminaLoss * (100 / cardio) * variance, MIN_STAMINA_LOSS)
     *
     * Examples:
     * - Cardio 100, base 10: Loss = 10 * (100/100) * 0.8-1.2 = 8-12
     * - Cardio 50, base 10: Loss = 10 * (100/50) * 0.8-1.2 = 16-24
     * - Cardio 200, base 10: Loss = 10 * (100/200) * 0.8-1.2 = 4-6
     *
     * @param fighter Fighter whose stamina to reduce
     * @param baseStaminaLoss Base stamina cost before modifiers
     * @param reason Description of why stamina is being lost (for output)
     * @throws InterruptedException If thread is interrupted during output
     */
    public static void reduceStamina(Fighter fighter, double baseStaminaLoss, String reason)
            throws InterruptedException {

        // Apply random variance (80% to 120% of base)
        double variance = MIN_VARIANCE + (Math.random() * (MAX_VARIANCE - MIN_VARIANCE));

        // Adjust by cardio (higher cardio reduces loss)
        // Formula: baseLoss * (100 / cardio) * variance
        int calculatedLoss = (int) (baseStaminaLoss * (BASE_CARDIO / fighter.cardio) * variance);

        // Enforce minimum stamina loss
        int finalLoss = Math.max(calculatedLoss, MIN_STAMINA_LOSS);

        // Apply stamina loss
        fighter.stamina -= finalLoss;

        // Prevent negative stamina
        if (fighter.stamina < 0) {
            fighter.stamina = 0;
        }

        // Output stamina loss message
        output.accept(fighter.name + " loses " + finalLoss + " stamina " + reason + ".");
    }
}