package mmasimulationgame.mma_simulation_game;

/**
 * Represents the different types of limb submissions available in MMA.
 *
 * Limb submissions target the opponent's arms or legs by applying joint locks.
 * These submissions damage the target limb's health and can lead to injury stoppage.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public enum LimbSubmission {

    /** Armbar from bottom position (guard, etc.) */
    BOTTOM_ARMBAR,

    /** Kneebar - Leg lock targeting the knee */
    KNEEBAR,

    /** Heel hook - Leg lock targeting the heel/ankle */
    HEEL_HOOK,

    /** Kimura - Double wristlock, targets shoulder */
    KIMURA,

    /** Americana - Keylock, targets shoulder */
    AMERICANA,

    /** Armbar from top position (mount, side control) */
    TOP_ARMBAR,

    /** Flying armbar - Armbar applied while jumping */
    FLYING_ARMBAR,

    /** Standing kimura - Kimura applied from standing/clinch */
    STANDING_KIMURA;

    // ========================================
    // NESTED ENUM
    // ========================================

    /**
     * Indicates which limb type a submission targets.
     */
    public enum TargetLimb {
        /** Targets arm (damages armHealth) */
        ARM,

        /** Targets leg (damages legHealth) */
        LEG
    }

    // ========================================
    // HELPER METHODS
    // ========================================

    /**
     * Gets which limb type this submission targets.
     *
     * @return ARM for arm submissions, LEG for leg submissions
     */
    public TargetLimb getTargetLimb() {
        return switch (this) {
            case BOTTOM_ARMBAR, KIMURA, AMERICANA, TOP_ARMBAR, FLYING_ARMBAR, STANDING_KIMURA ->
                    TargetLimb.ARM;
            case KNEEBAR, HEEL_HOOK ->
                    TargetLimb.LEG;
        };
    }
}