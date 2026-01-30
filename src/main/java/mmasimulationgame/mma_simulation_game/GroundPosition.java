package mmasimulationgame.mma_simulation_game;

/**
 * Represents the different positions available in ground fighting.
 *
 * Positions are ordered roughly from least to most dominant (from the
 * top fighter's perspective). Each position offers different offensive
 * and defensive options.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public enum GroundPosition {

    /**
     * Full guard - Bottom fighter has both legs wrapped around top fighter.
     * Most neutral ground position, good for sweeps and submissions from bottom.
     */
    FULL_GUARD,

    /**
     * Half guard - Bottom fighter has one leg trapped.
     * Top fighter has more control than full guard but less than side control.
     */
    HALF_GUARD,

    /**
     * Side control - Top fighter perpendicular to bottom fighter.
     * Dominant position, good for ground and pound and submission attempts.
     */
    SIDE_CONTROL,

    /**
     * Full mount - Top fighter sitting on bottom fighter's chest.
     * Very dominant position, excellent for strikes and submissions.
     */
    FULL_MOUNT,

    /**
     * Back control - Top fighter has bottom fighter's back with hooks in.
     * Most dominant ground position, prime for rear-naked chokes.
     */
    BACK_CONTROL
}