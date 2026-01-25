package mmasimulationgame.mma_simulation_game;

public enum RankedClinchPosition {
    ADVANTAGED_BACK_CONTROL(6),
    ADVANTAGED_CAGE_CONTROL(5),
    ADVANTAGED_UNDERHOOKS(4),
    FIFTY_FIFTY(3),
    DISADVANTAGED_UNDERHOOKS(2),
    DISADVANTAGED_CAGE_CONTROL(1),
    DISADVANTAGED_BACK_CONTROL(0);

    public final int rank;

    RankedClinchPosition(int rank) {
        this.rank = rank;
    }

    public static RankedClinchPosition fromRank(int rank) {
        for (RankedClinchPosition p : values()) {
            if (p.rank == rank) return p;
        }
        return null;
    }
}
