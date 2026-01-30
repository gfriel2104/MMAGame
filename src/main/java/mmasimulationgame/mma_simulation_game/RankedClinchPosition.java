package mmasimulationgame.mma_simulation_game;

/**
 * Ranked clinch positions for position advancement/escape calculations.
 *
 * Assigns a numeric rank (0-6) to each clinch position from the perspective
 * of being advantaged or disadvantaged. Higher ranks = better position.
 *
 * This enum is used for calculating position transitions - fighters can
 * attempt to advance to higher ranks or escape/retreat to lower ranks.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public enum RankedClinchPosition {

    /** Advantaged fighter has back control (best clinch position) */
    ADVANTAGED_BACK_CONTROL(6),

    /** Advantaged fighter has cage control */
    ADVANTAGED_CAGE_CONTROL(5),

    /** Advantaged fighter has underhooks */
    ADVANTAGED_UNDERHOOKS(4),

    /** 50/50 neutral position (no advantage either way) */
    FIFTY_FIFTY(3),

    /** Disadvantaged fighter being controlled with underhooks */
    DISADVANTAGED_UNDERHOOKS(2),

    /** Disadvantaged fighter being controlled against cage */
    DISADVANTAGED_CAGE_CONTROL(1),

    /** Disadvantaged fighter has back taken (worst clinch position) */
    DISADVANTAGED_BACK_CONTROL(0);

    /** Numeric rank of this position (0-6, higher is better) */
    public final int rank;

    /**
     * Creates a ranked clinch position with the specified rank.
     *
     * @param rank Position rank (0-6)
     */
    RankedClinchPosition(int rank) {
        this.rank = rank;
    }

    /**
     * Gets the ranked position corresponding to a numeric rank.
     *
     * @param rank Position rank (0-6)
     * @return RankedClinchPosition with that rank, or null if invalid
     */
    public static RankedClinchPosition fromRank(int rank) {
        for (RankedClinchPosition position : values()) {
            if (position.rank == rank) {
                return position;
            }
        }
        return null;
    }
}