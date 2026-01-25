package mmasimulationgame.mma_simulation_game;

public enum RankedGroundPosition {
    ADVANTAGED_BACK_CONTROL(9),
    ADVANTAGED_FULL_MOUNT(8),
    ADVANTAGED_SIDE_CONTROL(7),
    ADVANTAGED_HALF_GUARD(6),
    ADVANTAGED_FULL_GUARD(5),
    DISADVANTAGED_FULL_GUARD(4),
    DISADVANTAGED_HALF_GUARD(3),
    DISADVANTAGED_SIDE_CONTROL(2),
    DISADVANTAGED_FULL_MOUNT(1),
    DISADVANTAGED_BACK_CONTROL(0);

    public final int rank;

    RankedGroundPosition(int rank) {
        this.rank = rank;
    }

    public static RankedGroundPosition fromRank(int rank) {
        for (RankedGroundPosition p : values()) {
            if (p.rank == rank) return p;
        }
        return null;
    }
}
