package mmasimulationgame.mma_simulation_game;

/**
 * Represents an MMA fighter with all their skills, attributes, and current state.
 *
 * This is a data class that holds fighter information. All game logic related to
 * fighters should be in separate engine or utility classes.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class Fighter {

    // ========================================
    // BASIC INFORMATION
    // ========================================

    /** Fighter's name */
    public String name;

    // ========================================
    // SKILLS (Offensive & Defensive)
    // ========================================

    /** Punching skill level (1-100) */
    public int punchSkill;

    /** Kicking skill level (1-100) */
    public int kickSkill;

    /** Clinch fighting skill level (1-100) */
    public int clinchSkill;

    /** Ground grappling skill level (1-100) */
    public int grapplingSkill;

    /** Takedown execution skill level (1-100) */
    public int takedownSkill;

    /** Takedown defense skill level (1-100) */
    public int takedownDefSkill;

    /** Submission skill level (1-100) */
    public int submissionSkill;

    /** General defensive ability (1-100) */
    public int defense;

    // ========================================
    // PHYSICAL ATTRIBUTES
    // ========================================

    /** Current head health (0 = KO) */
    public int health;

    /** Current body health (0 = body TKO) */
    public int bodyHealth;

    /** Current leg health (0 = leg TKO) */
    public int legHealth;

    /** Current arm health (0 = arm injury) */
    public int armHealth;

    /** Current stamina (0 = exhausted) */
    public int stamina;

    /** Cardiovascular fitness level (affects stamina drain) */
    public int cardio;

    /** Speed attribute (affects strike success) */
    public int speed;

    /** Strength attribute (affects damage and grappling) */
    public int strength;

    // ========================================
    // MAXIMUM VALUES
    // ========================================

    /** Maximum head health */
    public int maxHealth;

    /** Maximum body health */
    public int maxBodyHealth;

    /** Maximum leg health */
    public int maxLegHealth;

    /** Maximum arm health */
    public int maxArmHealth;

    /** Maximum stamina */
    public int maxStamina;

    // ========================================
    // FIGHT STATE TRACKING
    // ========================================

    /** Number of turns currently rocked (decrements each turn) */
    public int rockedTurns = 0;

    /** Number of times knocked down this round (for judging) */
    public int knockdowns = 0;

    /** Whether fighter currently has cuts */
    public boolean isCut = false;

    /** Current cut health (100 = no cuts, 0 = severe cuts, stops fight) */
    public int cuts = 100;

    /** Resistance to getting cut (higher = harder to cut) */
    public int lacerationResistance = 70;

    /** Current oxygen level (100 = normal, 0 = unconscious from choke) */
    public double oxygen = 100;

    /** Total oxygen depleted this round (for judging) */
    public double oxygenDepleted = 0;

    /** Total control time (clinch + ground) this round (for judging) */
    public double controlTime = 0;

    // ========================================
    // AI TENDENCIES (Decision Making)
    // ========================================

    /** Likelihood to throw punches vs kicks (higher = more punches) */
    public int punchTendency;

    /** Likelihood to target head vs body with punches (higher = more head shots) */
    public int headPunchTendency;

    /** Likelihood to throw high kicks vs other kicks (higher = more high kicks) */
    public int highKickTendency;

    /** Likelihood to throw body kicks vs leg kicks (higher = more body kicks) */
    public int bodyKickTendency;

    /** Aggression level (higher = more offensive) */
    public int aggressionTendency;

    /** Wrestling preference (higher = more likely to shoot takedowns) */
    public int wrestleTendency;

    // Note: This appears to be a duplicate of takedownDefSkill - consider removing
    public int getTakedownDefSkill;

    // ========================================
    // CONSTRUCTOR
    // ========================================

    /**
     * Creates a new fighter with the specified attributes.
     *
     * @param name Fighter's name
     * @param punchSkill Punching skill (1-100)
     * @param kickSkill Kicking skill (1-100)
     * @param clinchSkill Clinch skill (1-100)
     * @param grapplingSkill Grappling skill (1-100)
     * @param takedownSkill Takedown skill (1-100)
     * @param takedownDefSkill Takedown defense skill (1-100)
     * @param submissionSkill Submission skill (1-100)
     * @param defense Defensive ability (1-100)
     * @param health Head health
     * @param bodyHealth Body health
     * @param legHealth Leg health
     * @param armHealth Arm health
     * @param stamina Starting stamina
     * @param speed Speed attribute
     * @param strength Strength attribute
     * @param cardio Cardio/fitness level
     * @param punchTendency Punching tendency
     * @param headPunchTendency Head punch tendency
     * @param highKickTendency High kick tendency
     * @param bodyKickTendency Body kick tendency
     * @param aggressionTendency Aggression level
     * @param wrestleTendency Wrestling preference
     * @param controlTime Initial control time (usually 0)
     * @param oxygenDepleted Initial oxygen depletion (usually 0)
     */
    public Fighter(String name,
                   int punchSkill, int kickSkill, int clinchSkill, int grapplingSkill,
                   int takedownSkill, int takedownDefSkill, int submissionSkill,
                   int defense,
                   int health, int bodyHealth, int legHealth, int armHealth,
                   int stamina, int speed, int strength, int cardio,
                   int punchTendency, int headPunchTendency,
                   int highKickTendency, int bodyKickTendency,
                   int aggressionTendency, int wrestleTendency,
                   double controlTime, double oxygenDepleted) {

        // Basic information
        this.name = name;

        // Skills
        this.punchSkill = punchSkill;
        this.kickSkill = kickSkill;
        this.clinchSkill = clinchSkill;
        this.grapplingSkill = grapplingSkill;
        this.takedownSkill = takedownSkill;
        this.takedownDefSkill = takedownDefSkill;
        this.submissionSkill = submissionSkill;
        this.defense = defense;

        // Physical attributes
        this.health = health;
        this.bodyHealth = bodyHealth;
        this.legHealth = legHealth;
        this.armHealth = armHealth;
        this.stamina = stamina;
        this.speed = speed;
        this.strength = strength;
        this.cardio = cardio;

        // Store maximum values
        this.maxHealth = health;
        this.maxBodyHealth = bodyHealth;
        this.maxLegHealth = legHealth;
        this.maxArmHealth = armHealth;
        this.maxStamina = stamina;

        // AI tendencies
        this.punchTendency = punchTendency;
        this.headPunchTendency = headPunchTendency;
        this.highKickTendency = highKickTendency;
        this.bodyKickTendency = bodyKickTendency;
        this.aggressionTendency = aggressionTendency;
        this.wrestleTendency = wrestleTendency;

        // State tracking
        this.controlTime = controlTime;
        this.oxygenDepleted = oxygenDepleted;
    }

    // ========================================
    // SIMPLE UTILITY METHODS
    // ========================================

    /**
     * Resets per-round state for a new round.
     * Should be called at the start of each round.
     */
    public void resetRoundState() {
        this.rockedTurns = 0;
        this.knockdowns = 0;
        this.controlTime = 0;
        this.oxygenDepleted = 0;
    }

    /**
     * Checks if the fighter is currently rocked.
     *
     * @return true if fighter has any rocked turns remaining
     */
    public boolean isRocked() {
        return this.rockedTurns > 0;
    }

    /**
     * Checks if the fighter is currently cut.
     *
     * @return true if fighter has cuts
     */
    public boolean isCut() {
        return this.isCut;
    }

    /**
     * Checks if the fighter is conscious (oxygen above 0).
     *
     * @return true if fighter is conscious
     */
    public boolean isConscious() {
        return this.oxygen > 0;
    }

    /**
     * Gets the fighter's current health percentage.
     *
     * @return health as percentage of maximum (0.0 to 1.0)
     */
    public double getHealthPercentage() {
        return (double) this.health / this.maxHealth;
    }

    /**
     * Gets the fighter's current stamina percentage.
     *
     * @return stamina as percentage of maximum (0.0 to 1.0)
     */
    public double getStaminaPercentage() {
        return (double) this.stamina / this.maxStamina;
    }
}