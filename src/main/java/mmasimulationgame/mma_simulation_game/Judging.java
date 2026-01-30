package mmasimulationgame.mma_simulation_game;

/**
 * Handles fight judging and scoring for MMA matches.
 *
 * Uses the 10-point must system where the winner of each round receives 10 points
 * and the loser receives 9, 8, or (rarely) 7 points depending on round dominance.
 *
 * Scoring factors:
 * - Damage dealt (head, body, legs, cuts)
 * - Oxygen depletion (from chokes)
 * - Rocked moments (with knockdown multiplier)
 * - Control time (clinch and ground)
 * - Judge variance (decisiveness, dominance sensitivity, noise)
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class Judging {

    // ========================================
    // CONSTANTS
    // ========================================

    /** Base weight for cut damage in scoring (cuts count half as much as health) */
    private static final double CUT_DAMAGE_WEIGHT = 0.5;

    /** Base weight for control time in scoring */
    private static final double CONTROL_TIME_WEIGHT = 0.5;

    /** Oxygen damage conversion rate (higher = chokes more impactful) */
    private static final double OXYGEN_DAMAGE_CONVERSION = 0.05;

    /** Base threshold for determining close rounds */
    private static final double BASE_CLOSE_THRESHOLD = 25.0;

    /** Base threshold for determining dominant rounds (10-8) */
    private static final double BASE_DOMINANT_THRESHOLD = 120.0;

    /** Multiplier for dominant threshold (makes 10-8s rarer) */
    private static final double DOMINANT_THRESHOLD_MULTIPLIER = 1.3;

    /** Base impact per rocked turn (before knockdown multiplier) */
    private static final double BASE_ROCKED_IMPACT = 10.0;

    /** Knockdown multiplier increment (each knockdown adds 50% to rocked impact) */
    private static final double KNOCKDOWN_MULTIPLIER_INCREMENT = 0.5;

    /** Maximum knockdown multiplier (caps at 2.5x) */
    private static final double MAX_KNOCKDOWN_MULTIPLIER = 2.5;

    // Judge variance ranges
    private static final double MIN_DECISIVENESS = 0.8;
    private static final double MAX_DECISIVENESS = 1.15;
    private static final double MIN_DOMINANCE_SENSITIVITY = 0.9;
    private static final double MAX_DOMINANCE_SENSITIVITY = 1.2;
    private static final double MIN_NOISE_FACTOR = 0.7;
    private static final double MAX_NOISE_FACTOR = 1.4;

    // ========================================
    // PUBLIC METHODS
    // ========================================

    /**
     * Calculates judge scores for a completed round.
     *
     * Three judges independently score the round based on:
     * - Damage difference
     * - Rocked moments (enhanced by knockdowns)
     * - Control time
     *
     * Each judge has randomized variance in their scoring tendencies.
     *
     * @param fighterA First fighter
     * @param fighterB Second fighter
     * @param fighterAStartHealth Fighter A's health at round start
     * @param fighterAStartBody Fighter A's body health at round start
     * @param fighterAStartLeg Fighter A's leg health at round start
     * @param fighterAStartCuts Fighter A's cut health at round start
     * @param fighterBStartHealth Fighter B's health at round start
     * @param fighterBStartBody Fighter B's body health at round start
     * @param fighterBStartLeg Fighter B's leg health at round start
     * @param fighterBStartCuts Fighter B's cut health at round start
     * @param fighterAScores Array to accumulate Fighter A's scores
     * @param fighterBScores Array to accumulate Fighter B's scores
     * @param fighterAControlTime Fighter A's control time this round
     * @param fighterBControlTime Fighter B's control time this round
     * @param fighterAOxygenDealt Oxygen damage Fighter A dealt
     * @param fighterBOxygenDealt Oxygen damage Fighter B dealt
     */
    public static void calculateJudgeScores(
            Fighter fighterA, Fighter fighterB,
            int fighterAStartHealth, int fighterAStartBody, int fighterAStartLeg, int fighterAStartCuts,
            int fighterBStartHealth, int fighterBStartBody, int fighterBStartLeg, int fighterBStartCuts,
            int[] fighterAScores, int[] fighterBScores,
            double fighterAControlTime, double fighterBControlTime,
            double fighterAOxygenDealt, double fighterBOxygenDealt) {

        // Three judges score independently
        for (int judgeNumber = 0; judgeNumber < 3; judgeNumber++) {

            // Generate judge-specific variance
            double decisiveness = MIN_DECISIVENESS +
                    Math.random() * (MAX_DECISIVENESS - MIN_DECISIVENESS);
            double dominanceSensitivity = MIN_DOMINANCE_SENSITIVITY +
                    Math.random() * (MAX_DOMINANCE_SENSITIVITY - MIN_DECISIVENESS);
            double noiseFactor = MIN_NOISE_FACTOR +
                    Math.random() * (MAX_NOISE_FACTOR - MIN_NOISE_FACTOR);

            // Calculate damage difference (positive = Fighter A advantage)
            double diff = calculateDamageDifference(
                    fighterA, fighterB,
                    fighterAStartHealth, fighterAStartBody, fighterAStartLeg, fighterAStartCuts,
                    fighterBStartHealth, fighterBStartBody, fighterBStartLeg, fighterBStartCuts
            );

            // Factor in oxygen damage from chokes
            double oxygenDiff = calculateOxygenDifference(
                    fighterA, fighterB,
                    fighterAOxygenDealt, fighterBOxygenDealt
            );
            diff += oxygenDiff;

            // Factor in rocked moments and knockdowns
            double rockedDiff = calculateRockedDifference(fighterA, fighterB);
            diff += rockedDiff;

            // Factor in control time
            double controlTimeDiff = fighterAControlTime - fighterBControlTime;

            // Combine all factors with judge variance
            double adjustedDiff = diff * noiseFactor * decisiveness +
                    controlTimeDiff * CONTROL_TIME_WEIGHT;

            // Determine round scores based on adjusted difference
            int[] roundScores = determineRoundScores(
                    adjustedDiff,
                    decisiveness,
                    dominanceSensitivity
            );

            // Accumulate scores
            fighterAScores[judgeNumber] += roundScores[0];
            fighterBScores[judgeNumber] += roundScores[1];
        }
    }

    // ========================================
    // PRIVATE HELPER METHODS
    // ========================================

    /**
     * Calculates the damage difference between fighters.
     *
     * Positive result = Fighter A dealt more damage
     * Negative result = Fighter B dealt more damage
     *
     * @return Damage difference (positive favors A, negative favors B)
     */
    private static double calculateDamageDifference(
            Fighter fighterA, Fighter fighterB,
            int fighterAStartHealth, int fighterAStartBody, int fighterAStartLeg, int fighterAStartCuts,
            int fighterBStartHealth, int fighterBStartBody, int fighterBStartLeg, int fighterBStartCuts) {

        // Calculate damage dealt to each fighter
        int damageToA =
                (fighterAStartHealth - fighterA.health) +
                        (fighterAStartBody - fighterA.bodyHealth) +
                        (fighterAStartLeg - fighterA.legHealth) +
                        (int) ((fighterAStartCuts - fighterA.cuts) * CUT_DAMAGE_WEIGHT);

        int damageToB =
                (fighterBStartHealth - fighterB.health) +
                        (fighterBStartBody - fighterB.bodyHealth) +
                        (fighterBStartLeg - fighterB.legHealth) +
                        (int) ((fighterBStartCuts - fighterB.cuts) * CUT_DAMAGE_WEIGHT);

        // Positive = A dealt more damage, Negative = B dealt more damage
        return damageToB - damageToA;
    }

    /**
     * Calculates the oxygen damage difference between fighters.
     *
     * Converts oxygen depletion from chokes into equivalent damage score.
     *
     * @return Oxygen damage difference (positive favors A, negative favors B)
     */
    private static double calculateOxygenDifference(
            Fighter fighterA, Fighter fighterB,
            double fighterAOxygenDealt, double fighterBOxygenDealt) {

        // Calculate net oxygen damage each fighter took
        double fighterAOxygenDamage = fighterA.oxygenDepleted - fighterAOxygenDealt;
        double fighterBOxygenDamage = fighterB.oxygenDepleted - fighterBOxygenDealt;

        // Convert to scoring (positive = A was more effective with chokes)
        return (fighterAOxygenDamage - fighterBOxygenDamage) * OXYGEN_DAMAGE_CONVERSION;
    }

    /**
     * Calculates the rocked impact difference with knockdown multiplier.
     *
     * Knockdowns significantly increase the value of being rocked:
     * - 0 knockdowns: 1.0x multiplier (10 points per rocked turn)
     * - 1 knockdown: 1.5x multiplier (15 points per rocked turn)
     * - 2 knockdowns: 2.0x multiplier (20 points per rocked turn)
     * - 3+ knockdowns: 2.5x multiplier (25 points per rocked turn, capped)
     *
     * @return Rocked impact difference (positive favors A, negative favors B)
     */
    private static double calculateRockedDifference(Fighter fighterA, Fighter fighterB) {
        // Calculate impact for each fighter with knockdown multiplier
        double fighterAImpact = calculateRockedImpact(fighterA.rockedTurns, fighterA.knockdowns);
        double fighterBImpact = calculateRockedImpact(fighterB.rockedTurns, fighterB.knockdowns);

        // Positive = B was rocked more (advantage A), Negative = A was rocked more
        return fighterBImpact - fighterAImpact;
    }

    /**
     * Calculates the judging impact of rocked moments with knockdown multiplier.
     *
     * Formula: baseImpact * multiplier * rockedTurns
     * where multiplier = 1.0 + (knockdowns * 0.5), capped at 2.5
     *
     * @param rockedTurns Number of turns spent rocked
     * @param knockdowns Number of knockdowns suffered
     * @return Total impact score for judging
     */
    private static double calculateRockedImpact(int rockedTurns, int knockdowns) {
        if (rockedTurns == 0) return 0;

        // Calculate knockdown multiplier (1.0 + 0.5 per knockdown, max 2.5)
        double knockdownMultiplier = 1.0 + (knockdowns * KNOCKDOWN_MULTIPLIER_INCREMENT);
        knockdownMultiplier = Math.min(MAX_KNOCKDOWN_MULTIPLIER, knockdownMultiplier);

        return BASE_ROCKED_IMPACT * knockdownMultiplier * rockedTurns;
    }

    /**
     * Determines round scores based on adjusted difference and judge variance.
     *
     * Returns array: [fighterAScore, fighterBScore]
     *
     * Possible scores:
     * - 10-10: Very close round
     * - 10-9: Standard winning round
     * - 10-8: Dominant round
     *
     * @param adjustedDiff Adjusted damage/control difference
     * @param decisiveness Judge's decisiveness (affects close round threshold)
     * @param dominanceSensitivity Judge's dominance sensitivity (affects 10-8 threshold)
     * @return Array of [fighterAScore, fighterBScore]
     */
    private static int[] determineRoundScores(
            double adjustedDiff,
            double decisiveness,
            double dominanceSensitivity) {

        // Calculate judge-specific thresholds
        double effectiveCloseThreshold = BASE_CLOSE_THRESHOLD / decisiveness;
        double effectiveDominantThreshold = BASE_DOMINANT_THRESHOLD *
                dominanceSensitivity *
                DOMINANT_THRESHOLD_MULTIPLIER;

        int fighterAScore;
        int fighterBScore;

        // Very close round (10-10)
        if (Math.abs(adjustedDiff) < effectiveCloseThreshold) {
            fighterAScore = 10;
            fighterBScore = 10;
        }
        // Dominant round (10-8)
        else if (Math.abs(adjustedDiff) >= effectiveDominantThreshold) {
            if (adjustedDiff > 0) {
                fighterAScore = 10;
                fighterBScore = 8;
            } else {
                fighterAScore = 8;
                fighterBScore = 10;
            }
        }
        // Standard winning round (10-9)
        else {
            if (adjustedDiff > 0) {
                fighterAScore = 10;
                fighterBScore = 9;
            } else {
                fighterAScore = 9;
                fighterBScore = 10;
            }
        }

        return new int[] { fighterAScore, fighterBScore };
    }
}