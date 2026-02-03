package mmasimulationgame.mma_simulation_game;

import java.util.function.Consumer;

/**
 * Main game controller for MMA fight simulation.
 *
 * Manages:
 * - Fight initialization and state
 * - Round loop (3 rounds, 5 minutes each)
 * - Turn execution
 * - Scoring and judging
 * - Fight ending conditions
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class Main {

    // ========================================
    // CONSTANTS
    // ========================================

    /** Maximum round duration in seconds */
    private static final double ROUND_DURATION = 300.0;

    /** Number of rounds in a fight */
    private static final int TOTAL_ROUNDS = 3;

    /** Number of judges scoring the fight */
    private static final int NUMBER_OF_JUDGES = 3;

    /** Base seconds per turn */
    private static final double BASE_SECONDS_PER_TURN = 20.0;

    /** Aggression influence on turn speed */
    private static final double AGGRESSION_TURN_FACTOR = 0.15;

    /** Turn time variance range (±1 second) */
    private static final double TURN_TIME_VARIANCE = 1.0;

    /** Minimum turn duration */
    private static final double MIN_TURN_DURATION = 0.5;

    /** Round start time minimum */
    private static final double MIN_ROUND_START_TIME = 4.0;

    /** Round start time variance */
    private static final double ROUND_START_VARIANCE = 11.0;

    /** Default referee break sensitivity */
    private static final int DEFAULT_BREAK_SENSITIVITY = 50;

    /** Default referee cut sensitivity */
    private static final int DEFAULT_CUT_SENSITIVITY = 50;

    /** Default referee vision */
    private static final int DEFAULT_VISION = 50;

    /** Default referee strictness */
    private static final int DEFAULT_STRICTNESS = 50;

    // ========================================
    // STATIC FIELDS
    // ========================================

    /** Output consumer for fight commentary */
    public static Consumer<String> output;

    /** Previous round time (for delta calculations) */
    static double previousRoundTime = 0.0;

    // ========================================
    // MAIN FIGHT LOOP
    // ========================================

    /** Callback invoked after each turn completes, allowing the caller to pause execution */
    private static Runnable turnCompleteCallback;

    /**
     * Runs a complete MMA fight simulation.
     *
     * @param out Output consumer for fight text
     * @param fighterConsumer Consumer for live fighter stat updates
     * @param roundConsumer Consumer for round information
     * @param fighterA First fighter
     * @param fighterB Second fighter
     * @throws InterruptedException If thread is interrupted
     */
    public static void runFight(
            Consumer<String> out,
            Consumer<Fighter[]> fighterConsumer,
            Consumer<String> roundConsumer,
            Fighter fighterA,
            Fighter fighterB) throws InterruptedException {
        runFight(out, fighterConsumer, roundConsumer, fighterA, fighterB, null);
    }

    /**
     * Runs a complete MMA fight simulation with turn-by-turn control.
     *
     * @param out Output consumer for fight text
     * @param fighterConsumer Consumer for live fighter stat updates
     * @param roundConsumer Consumer for round information
     * @param fighterA First fighter
     * @param fighterB Second fighter
     * @param onTurnComplete Callback invoked after each turn; can block to wait for user input
     * @throws InterruptedException If thread is interrupted
     */
    public static void runFight(
            Consumer<String> out,
            Consumer<Fighter[]> fighterConsumer,
            Consumer<String> roundConsumer,
            Fighter fighterA,
            Fighter fighterB,
            Runnable onTurnComplete) throws InterruptedException {

        turnCompleteCallback = onTurnComplete;

        output = out;

        // Initialize fight state
        initializeFightState(fighterConsumer, fighterA, fighterB);

        int totalSpeed = fighterA.speed + fighterB.speed;
        int turn = 1;
        int round = 1;
        double roundTime;
        boolean fightStopped = false;

        // Initialize scoring
        int[] fighterAScores = new int[NUMBER_OF_JUDGES];
        int[] fighterBScores = new int[NUMBER_OF_JUDGES];

        // Initialize referee
        Referee.initialize(DEFAULT_BREAK_SENSITIVITY, DEFAULT_CUT_SENSITIVITY, DEFAULT_VISION, DEFAULT_STRICTNESS);
        TakeTurn.currentFightTime = 0.0;

        // Apply pre-fight attribute modifiers
        FighterDatabase.FighterData dataA = FighterDatabase.getAllFighters().stream()
                .filter(f -> f.name.equals(fighterA.name))
                .findFirst()
                .orElse(null);

        FighterDatabase.FighterData dataB = FighterDatabase.getAllFighters().stream()
                .filter(f -> f.name.equals(fighterB.name))
                .findFirst()
                .orElse(null);

        if (dataA != null && dataB != null) {
            PrefightAttributeModifier.applyAllModifiers(
                    fighterA, fighterB,
                    dataA, dataB
            );
        }

        // Wait for user to advance past pre-fight info
        waitForTurnAdvance();

        // Main round loop
        while (!fightStopped && round <= TOTAL_ROUNDS && bothFightersActive(fighterA, fighterB)) {

            // Start new round
            roundTime = MIN_ROUND_START_TIME + (Math.random() * ROUND_START_VARIANCE);
            previousRoundTime = roundTime;

            // Reset per-round state
            RoundStats roundStats = initializeRound(fighterA, fighterB, round);

            // Wait for user to advance past round announcement
            waitForTurnAdvance();

            // Turn loop
            while (roundTime < ROUND_DURATION && bothFightersActive(fighterA, fighterB)) {

                // Display turn info
                outputTurnInfo(turn, round, roundTime);
                turn++;

                Messages.StartTurnMessages(fighterA, fighterB);

                // Determine attacker
                Fighter attacker = TakeTurn.isClinch
                        ? decideClinchTurn(fighterA, fighterB)
                        : decideStrikingTurn(fighterA, fighterB, totalSpeed);
                Fighter defender = attacker == fighterA ? fighterB : fighterA;

                if (attacker.rockedTurns > 0) {
                    output.accept(attacker.name + " is rocked");
                }

                try {
                    // Execute turn
                    double deltaTime = roundTime - previousRoundTime;
                    TakeTurn.takeTurn(attacker, defender, deltaTime);
                    TakeTurn.currentFightTime += deltaTime;
                    previousRoundTime = roundTime;

                    // Update round time
                    roundTime += calculateTurnDuration(fighterA, fighterB);

                    // Display stats
                    outputFighterStats(fighterA, fighterB, fighterConsumer);

                    // Wait for user to advance to next turn
                    waitForTurnAdvance();

                } catch (FightStoppedException e) {
                    // Flush the turn's combat text as its own screen
                    outputFighterStats(fighterA, fighterB, fighterConsumer);
                    waitForTurnAdvance();
                    // Announce result on a separate screen
                    announceStoppageMethod(fighterA, fighterB);
                    fightStopped = true;
                    return;
                }
            }

            // Check for stoppage
            if (!bothFightersActive(fighterA, fighterB)) {
                fightStopped = true;
                break;
            }

            // End of round - recovery and judging
            if (!fightStopped) {
                if (round < 3) {
                    output.accept("--------------------");
                    FighterRecovery.recoverFighter(fighterA);
                    FighterRecovery.recoverFighter(fighterB);
                }

                // Score the round
                Judging.calculateJudgeScores(
                        fighterA, fighterB,
                        roundStats.fighterAStartHealth, roundStats.fighterAStartBody,
                        roundStats.fighterAStartLeg, roundStats.fighterAStartCuts,
                        roundStats.fighterBStartHealth, roundStats.fighterBStartBody,
                        roundStats.fighterBStartLeg, roundStats.fighterBStartCuts,
                        fighterAScores, fighterBScores,
                        fighterA.controlTime, fighterB.controlTime,
                        roundStats.fighterAOxygenDealtStart, roundStats.fighterBOxygenDealtStart
                );

                // Apply point deductions for fouls this round
                int deductionsA = Referee.getPointDeductions(fighterA);
                int deductionsB = Referee.getPointDeductions(fighterB);
                for (int j = 0; j < NUMBER_OF_JUDGES; j++) {
                    fighterAScores[j] -= deductionsA;
                    fighterBScores[j] -= deductionsB;
                }
                Referee.resetRoundDeductions();

                // Wait for user to advance past round summary
                waitForTurnAdvance();
            } else {
                output.accept("\n=== Fight ended by stoppage! ===");
            }

            // Prepare for next round
            round++;
            if (roundConsumer != null) {
                roundConsumer.accept("Round: " + (round - 1));
            }
            resetRoundState();
        }

        // Announce fight result
        announceFightResult(fighterA, fighterB, fighterAScores, fighterBScores, fightStopped);
    }

    // ========================================
    // INITIALIZATION
    // ========================================

    /**
     * Initializes fight state at start of fight.
     */
    private static void initializeFightState(
            Consumer<Fighter[]> fighterConsumer,
            Fighter fighterA,
            Fighter fighterB) {

        if (fighterConsumer != null) {
            fighterConsumer.accept(new Fighter[]{fighterA, fighterB});
        }

        TakeTurn.isClinch = false;
        TakeTurn.isGround = false;
        previousRoundTime = 0.0;
    }

    /**
     * Initializes state for a new round.
     */
    private static RoundStats initializeRound(Fighter fighterA, Fighter fighterB, int round) {
        // Reset control time
        fighterA.controlTime = 0.0;
        fighterB.controlTime = 0.0;

        // Reset rocked and knockdown counters
        fighterA.rockedTurns = 0;
        fighterA.knockdowns = 0;
        fighterB.rockedTurns = 0;
        fighterB.knockdowns = 0;

        // Clear submission state
        TakeTurn.inSubmission = false;
        TakeTurn.submissionAttacker = null;
        TakeTurn.submissionDefender = null;
        TakeTurn.submissionType = null;

        output.accept(String.format("\n=== Round %d Begins ===\n", round));

        // Capture round start stats
        return new RoundStats(fighterA, fighterB);
    }

    /**
     * Resets fight state between rounds.
     */
    private static void resetRoundState() {
        TakeTurn.isClinch = false;
        TakeTurn.clinchPosition = ClinchPosition.FIFTY_FIFTY;
        TakeTurn.clinchController = null;
        TakeTurn.isGround = false;
        TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
        TakeTurn.groundController = null;
    }

    // ========================================
    // TURN MANAGEMENT
    // ========================================

    /**
     * Decides which fighter attacks during standing exchange.
     * Based on speed differential.
     */
    private static Fighter decideStrikingTurn(Fighter fighterA, Fighter fighterB, int totalSpeed) {
        return RandomNumber.randomInt(totalSpeed) <= fighterA.speed ? fighterA : fighterB;
    }

    /**
     * Decides which fighter attacks during clinch.
     * Based on strength differential.
     */
    private static Fighter decideClinchTurn(Fighter fighterA, Fighter fighterB) {
        int totalStrength = fighterA.strength + fighterB.strength;
        return RandomNumber.randomInt(totalStrength) <= fighterA.strength ? fighterA : fighterB;
    }

    /**
     * Calculates duration of current turn based on fighter aggression.
     *
     * More aggressive fighters = faster paced fight = shorter turns
     */
    private static double calculateTurnDuration(Fighter fighterA, Fighter fighterB) {
        double avgAggression = (fighterA.aggressionTendency + fighterB.aggressionTendency) / 2.0;
        double secondsPerTurn = BASE_SECONDS_PER_TURN - (avgAggression * AGGRESSION_TURN_FACTOR);
        double variation = (Math.random() * 2.0 * TURN_TIME_VARIANCE) - TURN_TIME_VARIANCE;
        return Math.max(MIN_TURN_DURATION, secondsPerTurn + variation);
    }

    // ========================================
    // STATUS CHECKS
    // ========================================

    /**
     * Checks if both fighters can continue fighting.
     */
    private static boolean bothFightersActive(Fighter fighterA, Fighter fighterB) {
        return isFighterActive(fighterA) && isFighterActive(fighterB);
    }

    /**
     * Checks if a fighter can continue fighting.
     */
    private static boolean isFighterActive(Fighter fighter) {
        return fighter.health > 0
                && fighter.bodyHealth > 0
                && fighter.armHealth > 0
                && fighter.legHealth > 0
                && !Referee.shouldStopForCuts(fighter)
                && fighter.oxygen > 0;
    }

    // ========================================
    // OUTPUT
    // ========================================

    /**
     * Outputs turn information header.
     */
    private static void outputTurnInfo(int turn, int round, double roundTime) {
        output.accept(String.format("\nTurn %d | Round %d | Time %02d:%02d\n",
                turn, round, (int) (roundTime / 60), (int) (roundTime % 60)));
    }

    /**
     * Outputs current fighter stats.
     */
    private static void outputFighterStats(
            Fighter fighterA,
            Fighter fighterB,
            Consumer<Fighter[]> fighterConsumer) {

        output.accept("--------------------");
        output.accept(buildStatsString(fighterA));
        output.accept(buildStatsString(fighterB));

        // Update UI
        if (fighterConsumer != null) {
            fighterConsumer.accept(new Fighter[]{fighterA, fighterB});
        }
    }

    /**
     * Builds stats string for a fighter.
     */
    private static String buildStatsString(Fighter fighter) {
        StringBuilder stats = new StringBuilder();
        stats.append(fighter.name)
                .append(" Health: ").append(fighter.health)
                .append(" | Body: ").append(fighter.bodyHealth)
                .append(" | Arm: ").append(fighter.armHealth)
                .append(" | Leg: ").append(fighter.legHealth)
                .append(" | Stamina: ").append(fighter.stamina);

        if (fighter.isCut) {
            stats.append(" | Cuts: ").append(fighter.cuts);
        }

        // Show oxygen only if being choked
        if (TakeTurn.inChokeSubmission && TakeTurn.submissionDefender == fighter) {
            stats.append(" | Oxygen: ").append((int) fighter.oxygen).append("/100");
        }

        return stats.toString();
    }

    /**
     * Announces final fight result.
     */
    private static void announceFightResult(
            Fighter fighterA,
            Fighter fighterB,
            int[] fighterAScores,
            int[] fighterBScores,
            boolean fightStopped) {

        if (!fightStopped) {
            // Decision - display scorecards
            output.accept("\n=== Final Scores ===");
            for (int j = 0; j < NUMBER_OF_JUDGES; j++) {
                output.accept("Judge " + (j + 1) + ": " + fighterA.name + " " +
                        fighterAScores[j] + " - " + fighterBScores[j] + " " + fighterB.name);
            }

            // Determine winner
            int fighterAWins = 0;
            int fighterBWins = 0;
            for (int j = 0; j < NUMBER_OF_JUDGES; j++) {
                if (fighterAScores[j] > fighterBScores[j]) fighterAWins++;
                else if (fighterBScores[j] > fighterAScores[j]) fighterBWins++;
            }

            output.accept("\n=== Fight Result: ");
            if (fighterAWins > fighterBWins) {
                output.accept("=== " + fighterA.name + " wins by decision! ===");
            } else if (fighterBWins > fighterAWins) {
                output.accept("=== " + fighterB.name + " wins by decision! ===");
            } else {
                output.accept("=== Draw! ===");
            }
        } else {
            // Stoppage - determine method
            announceStoppageMethod(fighterA, fighterB);
        }
    }

    /**
     * Announces the method of stoppage.
     */
    private static void announceStoppageMethod(Fighter fighterA, Fighter fighterB) {
        // Check submissions (oxygen or limbs)
        if (TakeTurn.inSubmission &&
                (fighterA.oxygen <= 0 || fighterA.armHealth <= 0 || fighterA.legHealth <= 0)) {
            output.accept("=== " + fighterB.name + " wins by submission! ===");
        } else if (TakeTurn.inSubmission &&
                (fighterB.oxygen <= 0 || fighterB.armHealth <= 0 || fighterB.legHealth <= 0)) {
            output.accept("=== " + fighterA.name + " wins by submission! ===");
        }
        // Check KO/TKO
        else if (fighterA.health <= 0 || fighterA.bodyHealth <= 0 ||
                fighterA.armHealth <= 0 || fighterA.legHealth <= 0 || fighterA.oxygen <= 0) {
            output.accept("=== " + fighterB.name + " wins by KO/TKO! ===");
        } else if (fighterB.health <= 0 || fighterB.bodyHealth <= 0 ||
                fighterB.armHealth <= 0 || fighterB.legHealth <= 0 || fighterB.oxygen <= 0) {
            output.accept("=== " + fighterA.name + " wins by KO/TKO! ===");
        }
        // Check doctor stoppage
        else if (Referee.shouldStopForCuts(fighterA)) {
            output.accept("=== " + fighterB.name + " wins by Doctor's Stoppage! ===");
        } else if (Referee.shouldStopForCuts(fighterB)) {
            output.accept("=== " + fighterA.name + " wins by Doctor's Stoppage! ===");
        }
    }

    // ========================================
    // TURN SYNCHRONIZATION
    // ========================================

    /**
     * Blocks the fight thread until the user advances to the next turn.
     * If no callback is set, returns immediately (original behaviour).
     */
    private static void waitForTurnAdvance() {
        if (turnCompleteCallback != null) {
            turnCompleteCallback.run();
        }
    }

    // ========================================
    // HELPER CLASSES
    // ========================================

    /**
     * Stores round start statistics for judging.
     */
    private static class RoundStats {
        int fighterAStartHealth, fighterAStartBody, fighterAStartLeg, fighterAStartCuts;
        int fighterBStartHealth, fighterBStartBody, fighterBStartLeg, fighterBStartCuts;
        double fighterAOxygenDealtStart, fighterBOxygenDealtStart;

        RoundStats(Fighter fighterA, Fighter fighterB) {
            this.fighterAStartHealth = fighterA.health;
            this.fighterAStartBody = fighterA.bodyHealth;
            this.fighterAStartLeg = fighterA.legHealth;
            this.fighterAStartCuts = fighterA.cuts;

            this.fighterBStartHealth = fighterB.health;
            this.fighterBStartBody = fighterB.bodyHealth;
            this.fighterBStartLeg = fighterB.legHealth;
            this.fighterBStartCuts = fighterB.cuts;

            this.fighterAOxygenDealtStart = fighterA.oxygenDepleted;
            this.fighterBOxygenDealtStart = fighterB.oxygenDepleted;
        }
    }

    /**
     * Exception thrown when fight is stopped early.
     */
    static class FightStoppedException extends RuntimeException {
    }

    // ========================================
    // ENTRY POINT
    // ========================================

    /**
     * Main method for testing.
     */
    public static void main(String[] args) throws InterruptedException {
        runFight(System.out::println, null, null, null, null);
    }
}