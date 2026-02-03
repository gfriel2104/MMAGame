package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

/**
 * Handles all striking mechanics for MMA fights.
 *
 * Manages:
 * - Strike type selection (punch vs kick, target selection)
 * - Accuracy and defense checks
 * - Critical and ultra-critical hits
 * - Damage calculation with modifiers
 * - Rocked status and knockdowns
 * - Cut mechanics
 * - Fight-ending strikes
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class StrikingEngine {

    // ========================================
    // CONSTANTS - Damage & Modifiers
    // ========================================

    /** Ultra critical minimum damage */
    private static final int ULTRA_CRIT_MIN_DAMAGE = 700;

    /** Ultra critical damage variance */
    private static final int ULTRA_CRIT_DAMAGE_RANGE = 600;

    /** Critical hit minimum damage */
    private static final int CRIT_MIN_DAMAGE = 100;

    /** Critical hit damage variance */
    private static final int CRIT_DAMAGE_RANGE = 300;

    /** Base damage minimum multiplier */
    private static final double BASE_DAMAGE_MIN = 0.2;

    /** Base damage variance range */
    private static final int BASE_DAMAGE_RANGE = 20;

    /** Ultra critical rocked turns */
    private static final int ULTRA_CRIT_ROCKED_TURNS = 6;

    /** Regular rocked turns */
    private static final int ROCKED_TURNS = 5;

    /** Eye poke effect duration (turns) */
    private static final int EYE_POKE_TURNS = 6;

    /** Eye poke skill/defense reduction */
    private static final double EYE_POKE_DEBUFF = 0.75;

    // ========================================
    // CONSTANTS - Stamina & Fatigue
    // ========================================

    /** Tired threshold (stamina < cardio/4) */
    private static final int TIRED_STAMINA_DIVISOR = 4;

    /** Tired fighter skill penalty */
    private static final double TIRED_SKILL_MODIFIER = 0.85;

    /** Rocked fighter attack penalty */
    private static final double ROCKED_ATTACK_PENALTY = 0.6;

    /** Bonus damage against rocked fighter */
    private static final double ROCKED_DEFENSE_PENALTY = 1.25;

    // ========================================
    // CONSTANTS - Arm Health
    // ========================================

    /** Maximum arm health */
    private static final int MAX_ARM_HEALTH = 250;

    /** Minimum arm health factor */
    private static final double MIN_ARM_FACTOR = 0.85;

    /** Arm health influence range */
    private static final double ARM_HEALTH_RANGE = 0.15;

    // ========================================
    // CONSTANTS - Blocking
    // ========================================

    /** Block threshold skill divisor */
    private static final int BLOCK_SKILL_DIVISOR = 4;

    /** Blocked punch arm damage minimum */
    private static final int BLOCKED_PUNCH_ARM_MIN = 5;

    /** Blocked punch arm damage range */
    private static final int BLOCKED_PUNCH_ARM_RANGE = 8;

    /** Blocked body kick arm damage minimum */
    private static final int BLOCKED_KICK_ARM_MIN = 3;

    /** Blocked body kick arm damage range */
    private static final int BLOCKED_KICK_ARM_RANGE = 6;

    /** Checked leg kick self-damage range */
    private static final int CHECKED_LEG_KICK_DAMAGE = 50;

    // ========================================
    // CONSTANTS - Critical Hits
    // ========================================

    /** Critical hit chance divisor */
    private static final int CRIT_CHANCE_DIVISOR = 10;

    /** Ultra critical base chance (%) */
    private static final int ULTRA_CRIT_BASE_CHANCE = 3;

    /** Ultra critical chance when defender rocked (%) */
    private static final int ULTRA_CRIT_ROCKED_CHANCE = 12;

    // ========================================
    // CONSTANTS - Cuts
    // ========================================

    /** Cut resistance damage divisor (initial cut) */
    private static final int CUT_RESISTANCE_DIVISOR = 25;

    /** Cut damage divisor (existing cut) */
    private static final int EXISTING_CUT_DIVISOR = 10;

    // ========================================
    // CONSTANTS - Stamina Costs
    // ========================================

    /** Stamina cost for missing */
    private static final int MISS_STAMINA_COST = 5;

    /** Stamina cost for blocked attack */
    private static final int BLOCKED_ATTACK_STAMINA = 3;

    /** Stamina cost for defending */
    private static final int DEFEND_STAMINA_COST = 2;

    /** Stamina cost for heavy strike */
    private static final int HEAVY_STRIKE_STAMINA = 15;

    /** Stamina cost for normal strike */
    private static final int NORMAL_STRIKE_STAMINA = 7;

    /** Base stamina cost for being hit */
    private static final int HIT_BASE_STAMINA = 6;

    /** Additional stamina cost for body/leg shots */
    private static final int BODY_LEG_STAMINA_BONUS = 3;

    // ========================================
    // MAIN STRIKING METHOD
    // ========================================

    /**
     * Executes a striking exchange between attacker and defender.
     *
     * Process:
     * 1. Determine strike type and target
     * 2. Calculate modifiers (stamina, arm health, rocked status)
     * 3. Check for hit/miss
     * 4. Check for block
     * 5. Calculate damage (regular, critical, or ultra-critical)
     * 6. Apply damage and effects (rocked, cuts, knockdowns)
     * 7. Check for fight-ending strike
     *
     * @param attacker Fighter throwing the strike
     * @param defender Fighter defending
     * @throws InterruptedException If thread is interrupted
     */
    static void strikingEngine(Fighter attacker, Fighter defender) throws InterruptedException {

        // Roll for strike outcome
        int accuracyCheck = RandomNumber.randomInt(100);
        int defenseCheck = RandomNumber.randomInt(100);
        int criticalCheck = RandomNumber.randomInt(100);
        int ultraCriticalCheck = RandomNumber.randomInt(100);

        // Determine strike type and target
        boolean isPunch = RandomNumber.randomInt(100) <= attacker.punchTendency;
        boolean targetHead = determineTarget(attacker, isPunch);
        boolean isLegKick = determineIfLegKick(attacker, isPunch, targetHead);

        // Calculate skill and power with modifiers
        double staminaModifier = attacker.stamina < attacker.cardio / TIRED_STAMINA_DIVISOR
                ? TIRED_SKILL_MODIFIER
                : 1.0;

        int attackSkill = (int) (isPunch
                ? attacker.punchSkill * staminaModifier
                : attacker.kickSkill * staminaModifier);

        // Apply eye poke debuff to attacker's skills
        if (attacker.eyePokeTurns > 0) {
            attackSkill = (int) (attackSkill * EYE_POKE_DEBUFF);
        }

        // Apply arm health modifiers
        double attackerArmFactor = calculateArmFactor(attacker.armHealth);
        double defenderArmFactor = calculateArmFactor(defender.armHealth);

        int basePower = (int) ((attacker.strength * attackerArmFactor) * staminaModifier + attackSkill);
        int modifiedDefense = (int) (defender.defense * defenderArmFactor *
                (defender.stamina < defender.cardio / TIRED_STAMINA_DIVISOR ? TIRED_SKILL_MODIFIER : 1.0));

        // Apply eye poke debuff to defender's defense
        if (defender.eyePokeTurns > 0) {
            modifiedDefense = (int) (modifiedDefense * EYE_POKE_DEBUFF);
        }

        // Apply rocked penalties
        if (attacker.rockedTurns > 0) {
            attackSkill = (int) (attackSkill * ROCKED_ATTACK_PENALTY);
        }
        if (defender.rockedTurns > 0) {
            basePower = (int) (basePower * ROCKED_DEFENSE_PENALTY);
        }

        // Check for miss
        boolean hit = accuracyCheck <= attackSkill;
        if (!hit) {
            handleMiss(attacker, defender, isPunch, targetHead, isLegKick);
            return;
        }

        // Check for block
        int blockThreshold = modifiedDefense - (attackSkill / BLOCK_SKILL_DIVISOR);
        if (blockThreshold > 0 && defenseCheck <= blockThreshold) {
            handleBlock(attacker, defender, isPunch, targetHead, isLegKick);
            return;
        }

        // Determine if critical or ultra-critical
        boolean crit = criticalCheck <= attackSkill / CRIT_CHANCE_DIVISOR;
        boolean ultraCrit = false;

        if (crit && targetHead) {
            int ultraChance = defender.rockedTurns > 0
                    ? ULTRA_CRIT_ROCKED_CHANCE
                    : ULTRA_CRIT_BASE_CHANCE;
            ultraCrit = ultraCriticalCheck <= ultraChance;
        }

        // Execute strike
        if (ultraCrit) {
            executeUltraCritical(attacker, defender);
        } else {
            executeStrike(attacker, defender, isPunch, targetHead, isLegKick, crit, basePower, modifiedDefense);
        }
    }

    // ========================================
    // STRIKE DETERMINATION
    // ========================================

    /**
     * Determines strike target (head or body/leg).
     */
    private static boolean determineTarget(Fighter attacker, boolean isPunch) {
        if (isPunch) {
            return RandomNumber.randomInt(100) <= attacker.headPunchTendency;
        } else {
            boolean highKick = RandomNumber.randomInt(100) <= attacker.highKickTendency;
            return highKick;
        }
    }

    /**
     * Determines if kick targets legs (vs body).
     */
    private static boolean determineIfLegKick(Fighter attacker, boolean isPunch, boolean targetHead) {
        if (!isPunch && !targetHead) {
            return RandomNumber.randomInt(100) > attacker.bodyKickTendency;
        }
        return false;
    }

    /**
     * Calculates arm health factor for power/defense.
     */
    private static double calculateArmFactor(int armHealth) {
        return MIN_ARM_FACTOR + ARM_HEALTH_RANGE * ((double) armHealth / MAX_ARM_HEALTH);
    }

    // ========================================
    // MISS HANDLING
    // ========================================

    /**
     * Handles a missed strike.
     */
    private static void handleMiss(
            Fighter attacker,
            Fighter defender,
            boolean isPunch,
            boolean targetHead,
            boolean isLegKick) throws InterruptedException {

        // Get appropriate miss message
        String message = getMissMessage(isPunch, targetHead, isLegKick);
        output.accept(attacker.name + " " + message);

        // Stamina cost
        Stamina.reduceStamina(attacker, MISS_STAMINA_COST, "for missing");

        // Defender can counter
        Counters.attemptStrikeCounter(defender, attacker);
    }

    /**
     * Gets appropriate miss message.
     */
    private static String getMissMessage(boolean isPunch, boolean targetHead, boolean isLegKick) {
        if (isPunch) {
            return targetHead
                    ? new Messages.MissedHeadPunchMessages().getRandomMessage()
                    : new Messages.MissedBodyPunchMessages().getRandomMessage();
        } else {
            if (targetHead) {
                return new Messages.MissedHeadKickMessages().getRandomMessage();
            } else {
                return isLegKick
                        ? new Messages.MissedLegKickMessages().getRandomMessage()
                        : new Messages.MissedBodyKickMessages().getRandomMessage();
            }
        }
    }

    // ========================================
    // BLOCK HANDLING
    // ========================================

    /**
     * Handles a blocked strike.
     */
    private static void handleBlock(
            Fighter attacker,
            Fighter defender,
            boolean isPunch,
            boolean targetHead,
            boolean isLegKick) throws InterruptedException {

        // Get appropriate block message
        String message = getBlockMessage(isPunch, targetHead, isLegKick);
        output.accept(defender.name + " " + message);

        // Stamina costs
        Stamina.reduceStamina(attacker, BLOCKED_ATTACK_STAMINA, "for blocked attack");
        Stamina.reduceStamina(defender, DEFEND_STAMINA_COST, "for defending");

        // Apply block damage
        if (isPunch) {
            // Blocked punches damage defender's arms
            int armDamage = BLOCKED_PUNCH_ARM_MIN + RandomNumber.randomInt(BLOCKED_PUNCH_ARM_RANGE);
            defender.armHealth -= armDamage;
            if (defender.armHealth < 1) defender.armHealth = 1;
            output.accept(defender.name + " takes " + armDamage + " damage to the arm from the block!");
        } else if (!isLegKick) {
            // Blocked body kicks damage defender's arms
            int armDamage = BLOCKED_KICK_ARM_MIN + RandomNumber.randomInt(BLOCKED_KICK_ARM_RANGE);
            defender.armHealth -= armDamage;
            if (defender.armHealth < 1) defender.armHealth = 1;
            output.accept(defender.name + " takes " + armDamage + " damage to the arm from the blocked kick!");
        }

        // Checked leg kicks damage attacker's leg
        if (!isPunch && isLegKick) {
            int selfDamage = RandomNumber.randomInt(CHECKED_LEG_KICK_DAMAGE);
            attacker.legHealth -= selfDamage;
            output.accept(attacker.name + " takes " + selfDamage + " damage to their leg from the check!");
        }
    }

    /**
     * Gets appropriate block message.
     */
    private static String getBlockMessage(boolean isPunch, boolean targetHead, boolean isLegKick) {
        if (isPunch) {
            return targetHead
                    ? new Messages.BlockedHeadPunchMessages().getRandomMessage()
                    : new Messages.BlockedBodyPunchMessages().getRandomMessage();
        } else {
            if (targetHead) {
                return new Messages.BlockedHeadKickMessages().getRandomMessage();
            } else {
                return isLegKick
                        ? new Messages.BlockedLegKickMessages().getRandomMessage()
                        : new Messages.BlockedBodyKickMessages().getRandomMessage();
            }
        }
    }

    // ========================================
    // ULTRA CRITICAL EXECUTION
    // ========================================

    /**
     * Executes an ultra-critical strike (devastating head shot).
     */
    private static void executeUltraCritical(Fighter attacker, Fighter defender)
            throws InterruptedException {

        int damage = ULTRA_CRIT_MIN_DAMAGE + RandomNumber.randomInt(ULTRA_CRIT_DAMAGE_RANGE);
        defender.health -= damage;
        defender.rockedTurns = ULTRA_CRIT_ROCKED_TURNS;

        output.accept(attacker.name + " lands an ULTRA CRITICAL on " +
                defender.name + " for " + damage + "!");
        output.accept(defender.name + " is OUT ON THEIR FEET!");

        // Check for knockdown
        KnockdownSystem.handleKnockdown(attacker, defender, damage);
    }

    // ========================================
    // REGULAR STRIKE EXECUTION
    // ========================================

    /**
     * Executes a regular or critical strike.
     */
    private static void executeStrike(
            Fighter attacker,
            Fighter defender,
            boolean isPunch,
            boolean targetHead,
            boolean isLegKick,
            boolean crit,
            int basePower,
            int modifiedDefense) throws InterruptedException {

        // Calculate damage
        int damage = crit
                ? CRIT_MIN_DAMAGE + RandomNumber.randomInt(CRIT_DAMAGE_RANGE)
                : (int) (basePower * (BASE_DAMAGE_MIN + RandomNumber.randomInt(BASE_DAMAGE_RANGE) / 100.0));

        // Dirty fighter check for illegal groin kick (kick to body or leg)
        // 0 = 0%, 1 = 2%, 2 = 4%, 3 = 6%, 4 = 8%, 5 = 10%
        boolean illegalGroinKick = false;
        if (!isPunch && !targetHead) {
            int illegalChance = attacker.dirtyFighterTendency * 2;
            if (illegalChance > 0 && RandomNumber.randomInt(100) < illegalChance) {
                illegalGroinKick = true;
            }
        }

        // Dirty fighter check for illegal eye poke (any strike to head)
        // 0 = 0%, 1 = 2%, 2 = 4%, 3 = 6%, 4 = 8%, 5 = 10%
        boolean illegalEyePoke = false;
        if (targetHead) {
            int illegalChance = attacker.dirtyFighterTendency * 2;
            if (illegalChance > 0 && RandomNumber.randomInt(100) < illegalChance) {
                illegalEyePoke = true;
            }
        }

        // Apply damage
        defender.health -= damage;
        if (!targetHead && isPunch) {
            defender.bodyHealth -= damage;
        }
        if (!targetHead && !isPunch) {
            if (illegalGroinKick) {
                // Illegal groin kick - damage goes to body, reduces speed
                defender.bodyHealth -= damage;
                defender.speed -= 5;
                if (defender.speed < 0) defender.speed = 0;
            } else if (isLegKick) {
                defender.legHealth -= damage;
            } else {
                defender.bodyHealth -= damage;
            }
        }

        // Apply eye poke effect - 6 turn debuff
        if (illegalEyePoke) {
            defender.eyePokeTurns = EYE_POKE_TURNS;
        }

        // Output strike message
        if (illegalEyePoke) {
            output.accept(attacker.name + " pokes " + defender.name + " in the eye for " + damage + " damage! ILLEGAL STRIKE!");
            output.accept(defender.name + " is blinded and struggling to see!");
        } else if (illegalGroinKick) {
            output.accept(attacker.name + " lands a GROIN KICK on " + defender.name + " for " + damage + " damage! ILLEGAL STRIKE!");
        } else {
            String flavour = getStrikeMessage(isPunch, targetHead, isLegKick, crit);
            output.accept(attacker.name + flavour + " on " + defender.name + " for " + damage + "!");
        }
        if (illegalEyePoke || illegalGroinKick) {
            Referee.checkFoulVision(attacker);
        }

        // Stamina costs
        if (crit) {
            Stamina.reduceStamina(attacker, HEAVY_STRIKE_STAMINA, "for heavy strike");
        } else {
            Stamina.reduceStamina(attacker, NORMAL_STRIKE_STAMINA, "for attacking");
        }
        Stamina.reduceStamina(defender, HIT_BASE_STAMINA + (targetHead ? 0 : BODY_LEG_STAMINA_BONUS), "for being hit");

        // Check for rocked status (non-critical head strikes only)
        if (!crit && targetHead && defender.rockedTurns == 0 &&
                RandomNumber.randomInt(1000) <= (basePower - modifiedDefense)) {
            defender.rockedTurns = ROCKED_TURNS;
            output.accept(defender.name + " is ROCKED!");

            // Check for knockdown
            KnockdownSystem.handleKnockdown(attacker, defender, damage);
        }

        // Update rocked status for both fighters
        updateRockedStatus(attacker);
        updateRockedStatus(defender);

        // Process cuts (head strikes only)
        if (targetHead) {
            processCuts(defender, damage);
        }

        // Check for fight ending
        if (defender.health <= 0 || defender.bodyHealth <= 0 ||
                defender.legHealth <= 0 || Referee.shouldStopForCuts(defender)) {
            outputFightEndingMessage(attacker, isPunch, targetHead, isLegKick);
        }
    }

    /**
     * Gets appropriate strike message.
     */
    private static String getStrikeMessage(boolean isPunch, boolean targetHead, boolean isLegKick, boolean crit) {
        if (isPunch) {
            if (targetHead) {
                return crit
                        ? new Messages.HeavyHeadPunchMessages().getRandomMessage()
                        : new Messages.LightHeadPunchMessages().getRandomMessage();
            } else {
                return crit
                        ? new Messages.HeavyBodyPunchMessages().getRandomMessage()
                        : new Messages.LightBodyPunchMessages().getRandomMessage();
            }
        } else {
            if (targetHead) {
                return crit
                        ? new Messages.HeavyHeadKickMessages().getRandomMessage()
                        : new Messages.LightHeadKickMessages().getRandomMessage();
            } else if (isLegKick) {
                return crit
                        ? new Messages.HeavyLegKickMessages().getRandomMessage()
                        : new Messages.LightLegKickMessages().getRandomMessage();
            } else {
                return crit
                        ? new Messages.HeavyBodyKickMessages().getRandomMessage()
                        : new Messages.LightBodyKickMessages().getRandomMessage();
            }
        }
    }

    /**
     * Updates rocked status and outputs recovery message if applicable.
     */
    private static void updateRockedStatus(Fighter fighter) {
        if (fighter.rockedTurns > 0) {
            fighter.rockedTurns--;
            if (fighter.rockedTurns == 0) {
                output.accept(fighter.name + " " + new Messages.RecoveredMessages().getRandomMessage());
            }
        }
        // Update eye poke status
        if (fighter.eyePokeTurns > 0) {
            fighter.eyePokeTurns--;
            if (fighter.eyePokeTurns == 0) {
                output.accept(fighter.name + "'s vision has cleared!");
            }
        }
    }

    /**
     * Processes cut damage from head strike.
     */
    private static void processCuts(Fighter defender, int damage) {
        if (!defender.isCut) {
            // Initial cut attempt
            int cutDamage = damage / CUT_RESISTANCE_DIVISOR;
            defender.lacerationResistance -= cutDamage;
            if (defender.lacerationResistance < 0) {
                defender.lacerationResistance = 0;
            }

            int cutRoll = RandomNumber.randomInt(100);
            if (cutRoll > defender.lacerationResistance) {
                defender.isCut = true;
                output.accept(defender.name + " has been CUT!");
            }
        } else {
            // Worsen existing cut
            int cutDamage = damage / EXISTING_CUT_DIVISOR;
            defender.cuts -= cutDamage;
            if (defender.cuts < 0) {
                defender.cuts = 0;
            }
        }
    }

    /**
     * Outputs fight-ending message.
     */
    private static void outputFightEndingMessage(Fighter attacker, boolean isPunch, boolean targetHead, boolean isLegKick) {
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