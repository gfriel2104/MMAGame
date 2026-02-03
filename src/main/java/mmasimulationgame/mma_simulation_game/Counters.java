package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

/**
 * Handles counter-attack mechanics for various fight situations.
 *
 * Fighters can counter:
 * - Strikes with strikes, clinches, or takedowns
 * - Clinch attempts with breaks
 * - Takedowns with knees or submissions
 * - Ground control with stand-ups
 *
 * Counter success based on skill differentials, stamina, and position.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class Counters {

    // ========================================
    // CONSTANTS - Counter Strike
    // ========================================

    /** Counter strike damage bonus multiplier */
    private static final double COUNTER_DAMAGE_BONUS = 1.2;

    /** Base damage range minimum for counters */
    private static final double MIN_DAMAGE_MULTIPLIER = 0.2;

    /** Base damage range maximum for counters */
    private static final double MAX_DAMAGE_MULTIPLIER = 0.4;

    /** Tired fighter skill reduction (below 25% stamina) */
    private static final double TIRED_SKILL_MODIFIER = 0.85;

    /** Stamina threshold for tired status (cardio/4) */
    private static final int TIRED_STAMINA_DIVISOR = 4;

    // ========================================
    // CONSTANTS - Position Escape Modifiers
    // ========================================

    /** Full guard escape difficulty */
    private static final double FULL_GUARD_ESCAPE_MOD = 0.5;

    /** Half guard escape difficulty */
    private static final double HALF_GUARD_ESCAPE_MOD = 0.5;

    /** Side control escape difficulty */
    private static final double SIDE_CONTROL_ESCAPE_MOD = 0.25;

    /** Full mount escape difficulty */
    private static final double FULL_MOUNT_ESCAPE_MOD = 0.1;

    /** Back control escape difficulty (nearly impossible) */
    private static final double BACK_CONTROL_ESCAPE_MOD = -0.1;

    /** 50/50 clinch break difficulty */
    private static final double FIFTY_FIFTY_BREAK_MOD = 1.0;

    /** Underhooks clinch break difficulty */
    private static final double UNDERHOOKS_BREAK_MOD = 0.7;

    /** Cage control clinch break difficulty */
    private static final double CAGE_CONTROL_BREAK_MOD = 0.45;

    /** Back control clinch break difficulty */
    private static final double BACK_CLINCH_BREAK_MOD = 0.25;

    // ========================================
    // CONSTANTS - Retention & Escape
    // ========================================

    /** Base retention chance (50/50) */
    private static final double BASE_RETENTION_CHANCE = 50.0;

    /** Skill influence on retention */
    private static final double SKILL_RETENTION_FACTOR = 0.5;

    /** Minimum retention chance */
    private static final double MIN_RETENTION_CHANCE = 10.0;

    /** Maximum retention chance */
    private static final double MAX_RETENTION_CHANCE = 90.0;

    /** Retention variance range minimum */
    private static final double MIN_RETENTION_VARIANCE = 0.9;

    /** Retention variance range maximum */
    private static final double MAX_RETENTION_VARIANCE = 1.1;

    // ========================================
    // CONSTANTS - Counter Takedown Knee
    // ========================================

    /** Base chance for counter knee (%) */
    private static final int BASE_COUNTER_KNEE_CHANCE = 5;

    /** Skill differential impact on counter knee */
    private static final double COUNTER_KNEE_SKILL_FACTOR = 0.2;

    /** Stamina impact on counter knee */
    private static final int COUNTER_KNEE_STAMINA_FACTOR = 10;

    /** Minimum counter knee chance */
    private static final int MIN_COUNTER_KNEE_CHANCE = 1;

    /** Maximum counter knee chance */
    private static final int MAX_COUNTER_KNEE_CHANCE = 15;

    /** Counter knee strength multiplier */
    private static final double COUNTER_KNEE_STRENGTH_MULT = 1.3;

    /** Counter knee damage bonus */
    private static final double COUNTER_KNEE_DAMAGE_MULT = 1.6;

    /** Counter knee tired modifier */
    private static final double COUNTER_KNEE_TIRED_MOD = 0.8;

    // ========================================
    // CONSTANTS - Counter Submission
    // ========================================

    /** Base submission counter chance */
    private static final double BASE_SUBMISSION_COUNTER_CHANCE = 0.05;

    /** Submission skill divisor */
    private static final double SUBMISSION_SKILL_DIVISOR = 200.0;

    /** Submission stamina influence */
    private static final double SUBMISSION_STAMINA_INFLUENCE = 0.05;

    /** Minimum submission counter chance */
    private static final double MIN_SUBMISSION_CHANCE = 0.05;

    /** Maximum submission counter chance */
    private static final double MAX_SUBMISSION_CHANCE = 0.3;

    // ========================================
    // STRIKE COUNTERS
    // ========================================

    /**
     * Attempts a counter-attack in response to a strike.
     *
     * Fighter can choose to:
     * - Counter strike
     * - Counter clinch
     * - Counter takedown
     *
     * @param counterAttacker Fighter attempting the counter
     * @param originalAttacker Fighter who threw the original strike
     * @throws InterruptedException If thread is interrupted
     */
    static void attemptStrikeCounter(Fighter counterAttacker, Fighter originalAttacker)
            throws InterruptedException {

        // Determine if wants to stay in clinch (if applicable)
        double relativeClinch = counterAttacker.clinchSkill - originalAttacker.clinchSkill;
        double retentionChance = BASE_RETENTION_CHANCE + (relativeClinch * SKILL_RETENTION_FACTOR);
        retentionChance = Math.max(MIN_RETENTION_CHANCE, Math.min(MAX_RETENTION_CHANCE, retentionChance));
        retentionChance *= (MIN_RETENTION_VARIANCE + Math.random() * (MAX_RETENTION_VARIANCE - MIN_RETENTION_VARIANCE));

        // Decide between striking and grappling
        double strikeTendency = counterAttacker.aggressionTendency;
        boolean chooseStrike = RandomNumber.randomInt(100) <= strikeTendency;

        if (chooseStrike) {
            performCounterStrike(counterAttacker, originalAttacker);
        } else {
            // Decide takedown vs clinch
            boolean attemptTakedown = GroundEngine.decideCounterTakedown(counterAttacker, originalAttacker);

            if (attemptTakedown) {
                double staminaFactor = Math.min(1.0, counterAttacker.stamina / (double) counterAttacker.cardio);
                GroundEngine.AttemptTakedown(counterAttacker, originalAttacker, staminaFactor);
            } else {
                performCounterClinch(counterAttacker, originalAttacker);
            }
        }
    }

    /**
     * Performs a counter clinch attempt.
     *
     * @param counterAttacker Fighter attempting counter clinch
     * @param originalAttacker Fighter being counter-clinched
     * @throws InterruptedException If thread is interrupted
     */
    static void performCounterClinch(Fighter counterAttacker, Fighter originalAttacker)
            throws InterruptedException {

        // Compare clinch skills with variance
        double counterClinch = counterAttacker.clinchSkill * (0.6 + Math.random() * 0.8);
        double originalClinch = originalAttacker.clinchSkill * (0.6 + Math.random() * 0.8);

        if (counterClinch > originalClinch) {
            TakeTurn.isClinch = true;
            output.accept(counterAttacker.name + " successfully counter clinches " +
                    originalAttacker.name + " as a counter!");
        } else {
            int staminaLoss = Math.max(1, (int) (5 * (100.0 / counterAttacker.cardio)));
            Stamina.reduceStamina(counterAttacker, staminaLoss, "for failed clinch counter");
            output.accept(counterAttacker.name + " fails to clinch " +
                    originalAttacker.name + " as a counter!");
        }
    }

    /**
     * Performs a counter strike.
     *
     * Counter strikes deal bonus damage (1.2x multiplier).
     *
     * @param attacker Fighter throwing counter strike
     * @param defender Fighter being counter-struck
     * @throws InterruptedException If thread is interrupted
     */
    static void performCounterStrike(Fighter attacker, Fighter defender)
            throws InterruptedException {

        // Determine relevant skill
        int relevantSkill = RandomNumber.randomInt(100) < attacker.punchTendency
                ? attacker.punchSkill
                : attacker.kickSkill;

        // Counter strike chance
        double chance = (attacker.speed + relevantSkill) / 300.0;
        if (Math.random() >= chance) {
            return; // Counter misses
        }

        // Determine strike type and target
        boolean isPunch = RandomNumber.randomInt(100) <= attacker.punchTendency;
        boolean targetHead = true;
        boolean isLegKick = false;

        if (isPunch) {
            targetHead = RandomNumber.randomInt(100) <= attacker.headPunchTendency;
        } else {
            boolean highKick = RandomNumber.randomInt(100) <= attacker.highKickTendency;
            if (!highKick) {
                targetHead = false;
                isLegKick = RandomNumber.randomInt(100) > attacker.bodyKickTendency;
            }
        }

        // Calculate damage with counter bonus
        double staminaModifier = attacker.stamina < attacker.cardio / TIRED_STAMINA_DIVISOR
                ? TIRED_SKILL_MODIFIER
                : 1.0;

        int attackSkill = (int) (isPunch
                ? attacker.punchSkill * staminaModifier
                : attacker.kickSkill * staminaModifier);

        int basePower = (int) ((attacker.strength) * staminaModifier + attackSkill);
        int damage = (int) (basePower * (MIN_DAMAGE_MULTIPLIER + RandomNumber.randomInt(20) / 100.0) * COUNTER_DAMAGE_BONUS);

        // Apply damage
        boolean fightEnding = false;
        defender.health -= damage;

        if (!targetHead && isPunch) {
            defender.bodyHealth -= damage;
        }
        if (!targetHead && !isPunch) {
            if (isLegKick) {
                defender.legHealth -= damage;
            } else {
                defender.bodyHealth -= damage;
            }
        }

        // Generate message
        String flavour = isPunch
                ? (targetHead ? "COUNTER STRIKE heavy head punch" : "COUNTER STRIKE body punch")
                : (targetHead ? "COUNTER STRIKE head kick" : isLegKick ? "COUNTER STRIKE leg kick" : "COUNTER STRIKE body kick");

        // Stamina costs
        Stamina.reduceStamina(attacker, 7, "for the landing a counter");
        Stamina.reduceStamina(defender, 6 + (targetHead ? 0 : 3), "from being being hit by a counter");

        output.accept(attacker.name + " " + flavour + " for " + damage + " damage!");

        // Process cuts (head strikes only)
        if (targetHead) {
            processCutDamage(attacker, defender, damage);
        }

        // Check for fight ending
        if (defender.health <= 0 || defender.bodyHealth <= 0 || defender.legHealth <= 0 || defender.cuts <= 0) {
            fightEnding = true;
        }

        if (fightEnding) {
            outputFightEndingMessage(attacker, isPunch, targetHead, isLegKick);
        }
    }

    // ========================================
    // CLINCH COUNTERS
    // ========================================

    /**
     * Attempts to break from clinch as a counter.
     *
     * Success depends on:
     * - Position difficulty
     * - Skill differential
     * - Strength differential
     * - Fighter's desire to escape
     *
     * @param defender Fighter attempting break
     * @param attacker Fighter maintaining clinch
     * @param clinchPosition Current clinch position
     * @return true if break successful
     */
    static boolean attemptCounterClinchBreak(Fighter defender, Fighter attacker, ClinchPosition clinchPosition) {

        // Get position difficulty modifier
        double positionEscapeModifier = getClinchhEscapeModifier(clinchPosition);

        // Check if defender wants to escape
        double relativeClinch = defender.clinchSkill - attacker.clinchSkill;
        double retentionChance = BASE_RETENTION_CHANCE + (relativeClinch * SKILL_RETENTION_FACTOR);
        retentionChance = Math.max(MIN_RETENTION_CHANCE, Math.min(MAX_RETENTION_CHANCE, retentionChance));
        retentionChance *= (MIN_RETENTION_VARIANCE + Math.random() * (MAX_RETENTION_VARIANCE - MIN_RETENTION_VARIANCE));

        boolean defenderWantsToStay = RandomNumber.randomInt(100) <= retentionChance;
        if (defenderWantsToStay) {
            return false; // Prefers to stay
        }

        // Calculate escape power
        double defenderPower = (defender.clinchSkill * 0.6 + defender.strength * 0.4)
                * positionEscapeModifier
                * (0.8 + Math.random() * 0.4);

        double attackerControl = (attacker.clinchSkill * 0.7 + attacker.strength * 0.3)
                * (0.8 + Math.random() * 0.4);

        return defenderPower > attackerControl;
    }

    // ========================================
    // GROUND COUNTERS
    // ========================================

    /**
     * Attempts to stand up from ground as a counter.
     *
     * Success depends on:
     * - Ground position difficulty
     * - Grappling skill differential
     * - Strength differential
     * - Fighter's desire to escape
     *
     * @param defender Fighter attempting standup
     * @param attacker Fighter maintaining control
     * @param groundPosition Current ground position
     * @return true if standup successful
     */
    static boolean attemptCounterGroundStandup(Fighter defender, Fighter attacker, GroundPosition groundPosition) {

        // Get position difficulty modifier
        double positionEscapeModifier = getGroundEscapeModifier(groundPosition);

        // Check if defender wants to stand
        double relativeGrappling = defender.grapplingSkill - attacker.grapplingSkill;
        double retentionChance = BASE_RETENTION_CHANCE + (relativeGrappling * SKILL_RETENTION_FACTOR);
        retentionChance = Math.max(MIN_RETENTION_CHANCE, Math.min(MAX_RETENTION_CHANCE, retentionChance));
        retentionChance *= (MIN_RETENTION_VARIANCE + Math.random() * (MAX_RETENTION_VARIANCE - MIN_RETENTION_VARIANCE));

        boolean defenderWantsToStay = RandomNumber.randomInt(100) <= retentionChance;
        if (defenderWantsToStay) {
            return false; // Prefers to stay
        }

        // Calculate escape power
        double defenderPower = (defender.grapplingSkill * 0.6 + defender.strength * 0.4)
                * positionEscapeModifier
                * (0.8 + Math.random() * 0.4);

        double attackerControl = (attacker.grapplingSkill * 0.7 + attacker.strength * 0.3)
                * (0.8 + Math.random() * 0.4);

        return defenderPower > attackerControl;
    }

    // ========================================
    // TAKEDOWN COUNTERS
    // ========================================

    /**
     * Attempts to counter a takedown with a strike or submission.
     *
     * Can result in:
     * - Counter knee to the face (5-15% chance)
     * - Counter submission attempt (5-30% chance)
     *
     * @param defender Fighter defending the takedown
     * @param attacker Fighter shooting the takedown
     * @throws InterruptedException If thread is interrupted
     */
    static void attemptTakedownCounterStrike(Fighter defender, Fighter attacker)
            throws InterruptedException {

        // Check for counter submission first
        if (tryCounterSubmission(defender, attacker)) {
            return;
        }

        // Try counter knee
        tryCounterKnee(defender, attacker);
    }

    // ========================================
    // PRIVATE HELPER METHODS
    // ========================================

    /**
     * Gets escape difficulty modifier for clinch position.
     */
    private static double getClinchhEscapeModifier(ClinchPosition position) {
        return switch (position) {
            case FIFTY_FIFTY -> FIFTY_FIFTY_BREAK_MOD;
            case UNDERHOOKS -> UNDERHOOKS_BREAK_MOD;
            case CAGE_CONTROL -> CAGE_CONTROL_BREAK_MOD;
            case BACK_CONTROL -> BACK_CLINCH_BREAK_MOD;
            default -> 1.0;
        };
    }

    /**
     * Gets escape difficulty modifier for ground position.
     */
    private static double getGroundEscapeModifier(GroundPosition position) {
        return switch (position) {
            case FULL_GUARD -> FULL_GUARD_ESCAPE_MOD;
            case HALF_GUARD -> HALF_GUARD_ESCAPE_MOD;
            case SIDE_CONTROL -> SIDE_CONTROL_ESCAPE_MOD;
            case FULL_MOUNT -> FULL_MOUNT_ESCAPE_MOD;
            case BACK_CONTROL -> BACK_CONTROL_ESCAPE_MOD;
            default -> 1.0;
        };
    }

    /**
     * Attempts counter submission during takedown.
     */
    private static boolean tryCounterSubmission(Fighter defender, Fighter attacker)
            throws InterruptedException {

        double skillFactor = defender.submissionSkill / SUBMISSION_SKILL_DIVISOR;
        double staminaFactor = defender.stamina / (double) defender.cardio * SUBMISSION_STAMINA_INFLUENCE;
        double opponentFactor = (attacker.submissionSkill / SUBMISSION_SKILL_DIVISOR) +
                (attacker.stamina / (double) attacker.cardio * SUBMISSION_STAMINA_INFLUENCE);

        double submissionChance = BASE_SUBMISSION_COUNTER_CHANCE + skillFactor + staminaFactor - opponentFactor;
        submissionChance = Math.max(MIN_SUBMISSION_CHANCE, Math.min(MAX_SUBMISSION_CHANCE, submissionChance));

        if (RandomNumber.randomDouble() <= submissionChance) {
            output.accept(defender.name + " goes for a counter submission attempt!");
            SubmissionEngine.chooseSubmission(defender, attacker);
            return true;
        }

        return false;
    }

    /**
     * Attempts counter knee during takedown.
     */
    private static void tryCounterKnee(Fighter defender, Fighter attacker)
            throws InterruptedException {

        double staminaFactor = defender.stamina / (double) defender.cardio;
        double counterChance = BASE_COUNTER_KNEE_CHANCE
                + (defender.kickSkill - attacker.takedownSkill) * COUNTER_KNEE_SKILL_FACTOR
                + (staminaFactor * COUNTER_KNEE_STAMINA_FACTOR);

        counterChance = Math.max(MIN_COUNTER_KNEE_CHANCE, Math.min(MAX_COUNTER_KNEE_CHANCE, counterChance));

        if (RandomNumber.randomInt(100) > counterChance) {
            return; // No counter
        }

        // Dirty fighter check for illegal soccer kick
        // 0 = 0%, 1 = 2%, 2 = 4%, 3 = 6%, 4 = 8%, 5 = 10%
        boolean illegalSoccerKick = false;
        int illegalChance = defender.dirtyFighterTendency * 2;
        if (illegalChance > 0 && RandomNumber.randomInt(100) < illegalChance) {
            illegalSoccerKick = true;
        }

        // Execute counter knee
        double staminaModifier = defender.stamina < defender.cardio / TIRED_STAMINA_DIVISOR
                ? COUNTER_KNEE_TIRED_MOD
                : 1.0;

        int attackSkill = (int) (defender.kickSkill * staminaModifier);
        int basePower = (int) ((defender.strength * COUNTER_KNEE_STRENGTH_MULT) + attackSkill);
        int damage = (int) (basePower * (0.35 + Math.random() * 0.35) * COUNTER_KNEE_DAMAGE_MULT);

        // Soccer kick is an ultra crit (700-1300 damage) and instantly rocks opponent
        if (illegalSoccerKick) {
            damage = 700 + RandomNumber.randomInt(600);
            attacker.rockedTurns = 5;
        }

        attacker.health -= damage;

        // Stamina costs
        Stamina.reduceStamina(defender, 10, "for landing a counter knee");
        Stamina.reduceStamina(attacker, 12, "from eating a counter knee");

        if (illegalSoccerKick) {
            output.accept(defender.name +
                    " lands a SOCCER KICK to " + attacker.name + "'s head for " + damage + " damage! ILLEGAL STRIKE!");
            output.accept(attacker.name + " is ROCKED!");
            Referee.checkFoulVision(defender);
        } else {
            output.accept(defender.name +
                    " COUNTERS the takedown with a BRUTAL knee to the face for " + damage + " damage!");
        }

        // Process cuts
        processCutDamage(defender, attacker, damage);

        // Check for KO
        if (attacker.health <= 0) {
            output.accept(attacker.name + " has been KO'd!");
            output.accept(defender.name + " wins by KO/TKO! ===");
            throw new Main.FightStoppedException();
        }
    }

    /**
     * Processes cut damage from head strike.
     */
    private static void processCutDamage(Fighter attacker, Fighter defender, int damage)
            throws InterruptedException {

        if (!defender.isCut) {
            int cutDamage = damage / 25;
            defender.lacerationResistance -= cutDamage;
            if (defender.lacerationResistance < 0) {
                defender.lacerationResistance = 0;
            }

            if (RandomNumber.randomInt(100) > defender.lacerationResistance) {
                defender.isCut = true;
                output.accept(defender.name + " has been CUT!");
            }
        } else {
            int cutDamage = damage / 10;
            defender.cuts -= cutDamage;
            if (defender.cuts < 0) {
                defender.cuts = 0;
            }

            if (Referee.shouldStopForCuts(defender)) {
                output.accept(defender.name + " is bleeding badly!");
                output.accept(attacker.name + " wins by Doctor's Stoppage! ===");
                throw new Main.FightStoppedException();
            }
        }
    }

    /**
     * Outputs fight-ending message based on strike type.
     */
    private static void outputFightEndingMessage(Fighter attacker, boolean isPunch,
                                                 boolean targetHead, boolean isLegKick) {
        String message = "";

        if (isPunch && targetHead) {
            message = new Messages.FightEndingHeadPunch().getRandomMessage();
        } else if (isPunch && !targetHead) {
            message = new Messages.FightEndingBodyPunch().getRandomMessage();
        } else if (!isPunch && targetHead) {
            message = new Messages.FightEndingHeadKick().getRandomMessage();
        } else if (!isPunch && !targetHead && !isLegKick) {
            message = new Messages.FightEndingBodyKick().getRandomMessage();
        } else if (!isPunch && isLegKick) {
            message = new Messages.FightEndingLegKick().getRandomMessage();
        }

        output.accept(attacker.name + " " + message);
    }
}