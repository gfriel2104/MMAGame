package mmasimulationgame.mma_simulation_game;

public enum LimbSubmission {
    BOTTOM_ARMBAR,
    KNEEBAR,
    HEEL_HOOK,
    KIMURA,
    AMERICANA,
    TOP_ARMBAR,
    FLYING_ARMBAR,
    STANDING_KIMURA;

    public enum TargetLimb {
        ARM,
        LEG
    }

    public TargetLimb getTargetLimb() {
        return switch (this) {
            case BOTTOM_ARMBAR, KIMURA, AMERICANA, TOP_ARMBAR, FLYING_ARMBAR, STANDING_KIMURA -> TargetLimb.ARM;
            case KNEEBAR, HEEL_HOOK -> TargetLimb.LEG;
        };
    }
}