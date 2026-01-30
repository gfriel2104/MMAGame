package mmasimulationgame.mma_simulation_game;

/**
 * Ranked ground positions for position advancement/escape calculations.
 *
 * Assigns a numeric rank (0-9) to each ground position from the perspective
 * of being advantaged or disadvantaged. Higher ranks = better position.
 *
 * This enum is used for calculating position transitions - fighters can
 * attempt to advance to higher ranks or escape to lower ranks.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public enum RankedGroundPosition {

    /** Advantaged fighter has back control (best position) */
    ADVANTAGED_BACK_CONTROL(9),

    /** Advantaged fighter is in full mount */
    ADVANTAGED_FULL_MOUNT(8),

    /** Advantaged fighter is in side control */
    ADVANTAGED_SIDE_CONTROL(7),

    /** Advantaged fighter is in half guard */
    ADVANTAGED_HALF_GUARD(6),

    /** Advantaged fighter is in full guard (least dominant advantaged position) */
    ADVANTAGED_FULL_GUARD(5),

    /** Disadvantaged fighter is in full guard (best disadvantaged position) */
    DISADVANTAGED_FULL_GUARD(4),

    /** Disadvantaged fighter is in half guard */
    DISADVANTAGED_HALF_GUARD(3),

    /** Disadvantaged fighter is in side control */
    DISADVANTAGED_SIDE_CONTROL(2),

    /** Disadvantaged fighter is in full mount */
    DISADVANTAGED_FULL_MOUNT(1),

    /** Disadvantaged fighter has back taken (worst position) */
    DISADVANTAGED_BACK_CONTROL(0);

    /** Numeric rank of this position (0-9, higher is better) */
    public final int rank;

    /**
     * Creates a ranked ground position with the specified rank.
     *
     * @param rank Position rank (0-9)
     */
    RankedGroundPosition(int rank) {
        this.rank = rank;
    }

    /**
     * Gets the ranked position corresponding to a numeric rank.
     *
     * @param rank Position rank (0-9)
     * @return RankedGroundPosition with that rank, or null if invalid
     */
    public static RankedGroundPosition fromRank(int rank) {
        for (RankedGroundPosition position : values()) {
            if (position.rank == rank) {
                return position;
            }
        }
        return null;
    }
}