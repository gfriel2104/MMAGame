package mmasimulationgame.mma_simulation_game;

/**
 * Represents the different positions available in clinch fighting.
 *
 * Positions range from neutral to highly dominant. The dominant fighter
 * in clinch can land strikes, attempt takedowns, or transition to better positions.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public enum ClinchPosition {

    /**
     * 50/50 neutral clinch position.
     * Neither fighter has a clear advantage, both can strike and attempt takedowns.
     */
    FIFTY_FIFTY,

    /**
     * Attacker has underhooks on defender.
     * Good control position, advantageous for takedowns and dirty boxing.
     */
    UNDERHOOKS,

    /**
     * Attacker has pushed defender against the cage.
     * Dominant position for controlling opponent and landing strikes/knees.
     */
    CAGE_CONTROL,

    /**
     * Attacker has taken the back in clinch (standing back control).
     * Very dominant position, excellent for rear-naked choke or slam takedowns.
     */
    BACK_CONTROL
}