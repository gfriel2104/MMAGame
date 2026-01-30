package mmasimulationgame.mma_simulation_game;

import java.util.Random;

import static mmasimulationgame.mma_simulation_game.Main.output;

/**
 * Utility class for handling fighter recovery between rounds.
 *
 * Fighters recover health, stamina, and cuts during the rest period
 * between rounds. Recovery amounts are randomized within ranges to
 * simulate variability in recovery ability.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class FighterRecovery {

    // ========================================
    // CONSTANTS
    // ========================================

    /** Minimum stamina recovery rate (5% of missing stamina) */
    private static final double MIN_STAMINA_RECOVERY_RATE = 0.05;

    /** Maximum stamina recovery rate (12% of missing stamina) */
    private static final double MAX_STAMINA_RECOVERY_RATE = 0.12;

    /** Minimum health recovery rate (1% of missing health) */
    private static final double MIN_HEALTH_RECOVERY_RATE = 0.01;

    /** Maximum health recovery rate (2% of missing health) */
    private static final double MAX_HEALTH_RECOVERY_RATE = 0.02;

    /** Minimum body/leg/arm recovery rate (3% of missing health) */
    private static final double MIN_LIMB_RECOVERY_RATE = 0.03;

    /** Maximum body/leg/arm recovery rate (5% of missing health) */
    private static final double MAX_LIMB_RECOVERY_RATE = 0.05;

    /** Minimum cut recovery rate (5% of cut damage) */
    private static final double MIN_CUT_RECOVERY_RATE = 0.05;

    /** Maximum cut recovery rate (8% of cut damage) */
    private static final double MAX_CUT_RECOVERY_RATE = 0.08;

    /** Maximum cut health (no cuts) */
    private static final int MAX_CUTS = 100;

    // ========================================
    // RECOVERY METHODS
    // ========================================

    /**
     * Applies recovery to a fighter between rounds.
     *
     * Recovers:
     * - Stamina (5-12% of missing stamina)
     * - Health (1-2% of missing health)
     * - Body health (3-5% of missing body health)
     * - Leg health (3-5% of missing leg health)
     * - Arm health (3-5% of missing arm health)
     * - Cuts (5-8% of cut damage, if fighter is cut)
     *
     * @param fighter The fighter to recover
     */
    public static void recoverFighter(Fighter fighter) {
        Random rand = new Random();

        // Calculate recovery amounts
        int staminaRecovery = calculateRecovery(
                fighter.maxStamina - fighter.stamina,
                MIN_STAMINA_RECOVERY_RATE,
                MAX_STAMINA_RECOVERY_RATE,
                rand
        );

        int healthRecovery = calculateRecovery(
                fighter.maxHealth - fighter.health,
                MIN_HEALTH_RECOVERY_RATE,
                MAX_HEALTH_RECOVERY_RATE,
                rand
        );

        int bodyRecovery = calculateRecovery(
                fighter.maxBodyHealth - fighter.bodyHealth,
                MIN_LIMB_RECOVERY_RATE,
                MAX_LIMB_RECOVERY_RATE,
                rand
        );

        int legRecovery = calculateRecovery(
                fighter.maxLegHealth - fighter.legHealth,
                MIN_LIMB_RECOVERY_RATE,
                MAX_LIMB_RECOVERY_RATE,
                rand
        );

        int armRecovery = calculateRecovery(
                fighter.maxArmHealth - fighter.armHealth,
                MIN_LIMB_RECOVERY_RATE,
                MAX_LIMB_RECOVERY_RATE,
                rand
        );

        // Apply recovery
        fighter.stamina += staminaRecovery;
        fighter.health += healthRecovery;
        fighter.bodyHealth += bodyRecovery;
        fighter.legHealth += legRecovery;
        fighter.armHealth += armRecovery;

        // Cap at maximums
        if (fighter.stamina > fighter.maxStamina) fighter.stamina = fighter.maxStamina;
        if (fighter.health > fighter.maxHealth) fighter.health = fighter.maxHealth;
        if (fighter.bodyHealth > fighter.maxBodyHealth) fighter.bodyHealth = fighter.maxBodyHealth;
        if (fighter.legHealth > fighter.maxLegHealth) fighter.legHealth = fighter.maxLegHealth;
        if (fighter.armHealth > fighter.maxArmHealth) fighter.armHealth = fighter.maxArmHealth;

        // Recover cuts if fighter is cut
        int cutRecovery = 0;
        if (fighter.isCut) {
            cutRecovery = calculateRecovery(
                    MAX_CUTS - fighter.cuts,
                    MIN_CUT_RECOVERY_RATE,
                    MAX_CUT_RECOVERY_RATE,
                    rand
            );

            fighter.cuts += cutRecovery;
            if (fighter.cuts > MAX_CUTS) fighter.cuts = MAX_CUTS;
        }

        // Output recovery message
        outputRecoveryMessage(
                fighter.name,
                staminaRecovery,
                healthRecovery,
                bodyRecovery,
                armRecovery,
                legRecovery,
                cutRecovery,
                fighter.isCut
        );
    }

    // ========================================
    // PRIVATE HELPER METHODS
    // ========================================

    /**
     * Calculates recovery amount for a given health pool.
     *
     * @param missing Amount of health missing
     * @param minRate Minimum recovery rate (0.0 to 1.0)
     * @param maxRate Maximum recovery rate (0.0 to 1.0)
     * @param rand Random number generator
     * @return Amount to recover
     */
    private static int calculateRecovery(int missing, double minRate, double maxRate, Random rand) {
        double recoveryRate = minRate + rand.nextDouble() * (maxRate - minRate);
        return (int) (missing * recoveryRate);
    }

    /**
     * Outputs a formatted message showing what the fighter recovered.
     *
     * @param fighterName Name of the fighter
     * @param stamina Stamina recovered
     * @param health Health recovered
     * @param body Body health recovered
     * @param arm Arm health recovered
     * @param leg Leg health recovered
     * @param cuts Cut recovery (only shown if fighter is cut)
     * @param isCut Whether fighter has cuts
     */
    private static void outputRecoveryMessage(
            String fighterName,
            int stamina,
            int health,
            int body,
            int arm,
            int leg,
            int cuts,
            boolean isCut) {

        // Build base recovery message
        String message = String.format(
                "%s recovers %d stamina, %d health, %d body, %d arm, %d leg",
                fighterName, stamina, health, body, arm, leg
        );

        output.accept(message);

        // Add cut recovery if applicable
        if (isCut && cuts > 0) {
            output.accept(String.format(", and %d cuts", cuts));
        }
    }
}