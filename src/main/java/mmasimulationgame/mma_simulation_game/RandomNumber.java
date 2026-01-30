package mmasimulationgame.mma_simulation_game;

import java.util.Random;

/**
 * Utility class for generating random numbers throughout the game.
 *
 * Provides centralized random number generation with consistent behavior.
 * Note: Currently creates new Random instance per call - could be optimized
 * with a shared Random instance if performance becomes an issue.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class RandomNumber {

    // ========================================
    // PUBLIC METHODS
    // ========================================

    /**
     * Generates a random integer from 1 to max (inclusive).
     *
     * Examples:
     * - randomInt(100) returns 1-100
     * - randomInt(6) returns 1-6 (like a dice roll)
     *
     * @param max Maximum value (inclusive)
     * @return Random integer from 1 to max
     */
    public static int randomInt(int max) {
        return new Random().nextInt(max) + 1;
    }

    /**
     * Generates a random double from 0.0 to 1.0 (exclusive of 1.0).
     *
     * Useful for:
     * - Probability checks (e.g., if (randomDouble() < 0.3))
     * - Percentage calculations
     * - Randomizing multipliers
     *
     * @return Random double from 0.0 to 1.0 (exclusive)
     */
    public static double randomDouble() {
        return new Random().nextDouble();
    }
}