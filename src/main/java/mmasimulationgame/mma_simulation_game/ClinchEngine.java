package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

/**
 * Handles all clinch mechanics for MMA fights.
 *
 * Manages:
 * - Clinch initiation and breaks
 * - Clinch positions (50/50, underhooks, cage control, back control)
 * - Clinch strikes (punches and knees)
 * - Position advancement and skips
 * - Submission attempts from clinch
 * - Stamina drain and control time
 * - Referee inactivity breaks
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class ClinchEngine {

    // ========================================
    // CONSTANTS - Clinch Initiation
    // ========================================

    /** Clinch skill variance minimum */
    private static final double CLINCH_VARIANCE_MIN = 0.6;

    /** Clinch skill variance range */
    private static final double CLINCH_VARIANCE_RANGE = 0.8;

    /** Failed clinch base stamina cost */
    private static final int FAILED_CLINCH_BASE_STAMINA = 5;

    /** Cardio divisor for failed clinch */
    private static final double FAILED_CLINCH_CARDIO_FACTOR = 100.0;

    // ========================================
    // CONSTANTS - Position Skip Chances
    // ========================================

    /** Skip 1 position base chance */
    private static final double SKIP_1_BASE_CHANCE = 0.20;

    /** Skip 2 positions base chance */
    private static final double SKIP_2_BASE_CHANCE = 0.12;

    /** Skip 3 positions base chance */
    private static final double SKIP_3_BASE_CHANCE = 0.08;

    /** Skip 4 positions base chance */
    private static final double SKIP_4_BASE_CHANCE = 0.05;

    /** Skip 5 positions (miracle) base chance */
    private static final double SKIP_5_BASE_CHANCE = 0.03;

    /** Maximum skip chance cap */
    private static final double MAX_SKIP_CHANCE = 0.30;

    // ========================================
    // CONSTANTS - Submission from Clinch
    // ========================================

    /** Base submission attempt chance */
    private static final double BASE_SUBMISSION_CHANCE = 0.05;

    /** Submission skill divisor */
    private static final double SUBMISSION_SKILL_DIVISOR = 200.0;

    /** Submission stamina divisor */
    private static final double SUBMISSION_STAMINA_DIVISOR = 500.0;

    /** Submission stamina factor */
    private static final double SUBMISSION_STAMINA_FACTOR = 0.05;

    /** Minimum submission chance */
    private static final double MIN_SUBMISSION_CHANCE = 0.05;

    /** Maximum submission chance */
    private static final double MAX_SUBMISSION_CHANCE = 0.3;

    // ========================================
    // CONSTANTS - Stamina Drain
    // ========================================

    /** Minimum clinch stamina loss */
    private static final int MIN_CLINCH_STAMINA = 2;

    /** Clinch skill stamina divisor */
    private static final double CLINCH_SKILL_STAMINA_DIVISOR = 10.0;

    /** Cardio stamina divisor */
    private static final double CARDIO_STAMINA_DIVISOR = 5.0;

    /** Cage control dominant reduction */
    private static final double CAGE_DOMINANT_REDUCTION = 0.75;

    /** Cage control disadvantaged increase */
    private static final double CAGE_DISADVANTAGED_INCREASE = 1.4;

    /** Back control dominant reduction */
    private static final double BACK_DOMINANT_REDUCTION = 0.6;

    /** Back control disadvantaged increase */
    private static final double BACK_DISADVANTAGED_INCREASE = 1.8;

    // ========================================
    // CONSTANTS - Position Penalties
    // ========================================

    /** 50/50 position cardio multiplier */
    private static final double FIFTY_FIFTY_CARDIO_MULT = 1.0;

    /** Underhooks position cardio multiplier */
    private static final double UNDERHOOKS_CARDIO_MULT = 1.05;

    /** Cage control position cardio multiplier */
    private static final double CAGE_CARDIO_MULT = 1.15;

    /** Back control position cardio multiplier */
    private static final double BACK_CARDIO_MULT = 1.25;

    // ========================================
    // CONSTANTS - Control Retention
    // ========================================

    /** 50/50 base retention chance */
    private static final double FIFTY_FIFTY_RETENTION = 55.0;

    /** Underhooks base retention chance */
    private static final double UNDERHOOKS_RETENTION = 65.0;

    /** Cage control base retention chance */
    private static final double CAGE_RETENTION = 75.0;

    /** Back control base retention chance */
    private static final double BACK_RETENTION = 85.0;

    /** Skill component factor for retention */
    private static final double RETENTION_SKILL_FACTOR = 0.6;

    /** Minimum retention chance */
    private static final double MIN_RETENTION = 10.0;

    /** Maximum retention chance */
    private static final double MAX_RETENTION = 98.0;

    /** Underhooks position punishment exponent */
    private static final double UNDERHOOKS_PUNISHMENT = 1.1;

    /** Cage control position punishment exponent */
    private static final double CAGE_PUNISHMENT = 1.3;

    /** Back control position punishment exponent */
    private static final double BACK_PUNISHMENT = 1.7;

    /** Underhooks minimum failure chance */
    private static final double UNDERHOOKS_MIN_FAILURE = 0.15;

    /** Cage control minimum failure chance */
    private static final double CAGE_MIN_FAILURE = 0.30;

    /** Back control minimum failure chance */
    private static final double BACK_MIN_FAILURE = 0.45;

    // ========================================
    // CONSTANTS - Clinch Strikes
    // ========================================

    /** Tired stamina threshold for clinch strikes */
    private static final int CLINCH_TIRED_THRESHOLD = 125;

    /** Tired modifier for clinch strikes */
    private static final double CLINCH_TIRED_MODIFIER = 0.85;

    /** Max arm health */
    private static final int MAX_ARM_HEALTH = 250;

    /** Arm factor minimum */
    private static final double ARM_FACTOR_MIN = 0.85;

    /** Arm factor range */
    private static final double ARM_FACTOR_RANGE = 0.15;

    /** Block pressure multiplier */
    private static final double BLOCK_PRESSURE_MULT = 0.95;

    /** Blocked clinch strike arm damage min */
    private static final int BLOCKED_CLINCH_ARM_MIN = 4;

    /** Blocked clinch strike arm damage range */
    private static final int BLOCKED_CLINCH_ARM_RANGE = 6;

    /** Disadvantaged attacker damage bonus */
    private static final double DISADVANTAGED_DAMAGE_BONUS = 1.15;

    /** Heavy strike threshold */
    private static final double HEAVY_STRIKE_THRESHOLD = 0.22;

    /** Ultra critical min damage */
    private static final int ULTRA_CRIT_MIN = 700;

    /** Ultra critical damage range */
    private static final int ULTRA_CRIT_RANGE = 600;

    /** Ultra critical rocked turns */
    private static final int ULTRA_CRIT_ROCKED = 6;

    /** Critical chance divisor */
    private static final int CRIT_CHANCE_DIVISOR = 10;

    /** Ultra crit base chance */
    private static final int ULTRA_CRIT_BASE = 3;

    /** Ultra crit rocked chance */
    private static final int ULTRA_CRIT_ROCKED_CHANCE = 12;

    /** Cut resistance divisor */
    private static final int CUT_RESISTANCE_DIVISOR = 25;

    /** Existing cut divisor */
    private static final int EXISTING_CUT_DIVISOR = 10;

    // ========================================
    // CONSTANTS - Positional Work
    // ========================================

    /** Base skip stamina cost */
    private static final int BASE_SKIP_STAMINA = 8;

    /** Skip stamina per position */
    private static final int SKIP_STAMINA_PER_POS = 3;

    /** Skip stamina variance */
    private static final int SKIP_STAMINA_VARIANCE = 5;

    // ========================================
    // CLINCH INITIATION
    // ========================================

    /**
     * Attempts to initiate a clinch.
     *
     * @param attacker Fighter attempting clinch
     * @param defender Fighter defending
     * @throws InterruptedException If thread interrupted
     */
    static void AttemptClinch(Fighter attacker, Fighter defender) throws InterruptedException {
        double attackerClinch = attacker.clinchSkill * (CLINCH_VARIANCE_MIN + Math.random() * CLINCH_VARIANCE_RANGE);
        double defenderClinch = defender.clinchSkill * (CLINCH_VARIANCE_MIN + Math.random() * CLINCH_VARIANCE_RANGE);

        if (attackerClinch > defenderClinch) {
            output.accept(attacker.name + " clinches " + defender.name + " successfully!");
            TakeTurn.isClinch = true;
            TakeTurn.clinchPosition = ClinchPosition.FIFTY_FIFTY;
            TakeTurn.clinchController = null;
        } else {
            output.accept(attacker.name + " fails to clinch " + defender.name + "!");
            int staminaLoss = Math.max(1, (int) (FAILED_CLINCH_BASE_STAMINA * (FAILED_CLINCH_CARDIO_FACTOR / attacker.cardio)));
            Stamina.reduceStamina(attacker, staminaLoss, "for failed clinch");
            Counters.attemptStrikeCounter(defender, attacker);
        }
    }

    // ========================================
    // POSITION SKIPPING
    // ========================================

    /**
     * Attempts to skip multiple clinch positions at once.
     *
     * @param attacker Fighter attempting skip
     * @param defender Fighter being skipped on
     * @param current Current position
     * @param target Target position
     * @return true if skip successful
     */
    static boolean attemptClinchSkip(Fighter attacker, Fighter defender,
                                     RankedClinchPosition current, RankedClinchPosition target) {
        int distance = target.rank - current.rank;
        if (distance <= 1) return false;

        // Base difficulty by distance
        double baseChance = switch (distance) {
            case 2 -> SKIP_1_BASE_CHANCE;
            case 3 -> SKIP_2_BASE_CHANCE;
            case 4 -> SKIP_3_BASE_CHANCE;
            case 5 -> SKIP_4_BASE_CHANCE;
            case 6 -> SKIP_5_BASE_CHANCE;
            default -> 0.0;
        };

        // Skill modifiers
        double clinchFactor = attacker.clinchSkill / 100.0;
        double strengthFactor = attacker.strength / 100.0;
        double staminaFactor = attacker.stamina / 500.0;

        double defenseFactor = (defender.clinchSkill / 120.0) +
                (defender.strength / 140.0) +
                (defender.stamina / 500.0 * 0.6);

        double finalChance = baseChance *
                (0.6 + clinchFactor * 0.6) *
                (0.6 + strengthFactor * 0.5) *
                (0.5 + staminaFactor * 0.7) /
                (0.8 + defenseFactor);

        finalChance = Math.min(finalChance, MAX_SKIP_CHANCE);

        return RandomNumber.randomDouble() <= finalChance;
    }

    // ========================================
    // MAIN CLINCH TURN
    // ========================================

    /**
     * Executes one turn of clinch action.
     *
     * Process:
     * 1. Check referee inactivity break
     * 2. Check submission attempt (if controller)
     * 3. Apply stamina drain
     * 4. Check control retention/break
     * 5. Execute action (strike or positional work)
     *
     * @param attacker Active fighter
     * @param defender Defending fighter
     * @throws InterruptedException If thread interrupted
     */
    static void ClinchTurn(Fighter attacker, Fighter defender) throws InterruptedException {
        boolean endTurn = false;
        TakeTurn.isGround = false;

        // Check referee break
        if (Referee.checkInactivity()) {
            return;
        }

        // Check submission attempt
        if (attacker == TakeTurn.clinchController) {
            if (attemptSubmission(attacker, defender)) {
                return;
            }
        }

        // Apply stamina drain
        applyStaminaDrain(attacker, defender);

        // Check control retention
        if (TakeTurn.clinchController != null && !endTurn) {
            if (checkControlBreak(attacker, defender)) {
                return;
            }
        }

        // Execute clinch action
        if (!endTurn && TakeTurn.isClinch) {
            executeClinchAction(attacker, defender);
        }
    }

    // ========================================
    // SUBMISSION ATTEMPTS
    // ========================================

    /**
     * Attempts submission from clinch.
     */
    private static boolean attemptSubmission(Fighter attacker, Fighter defender)
            throws InterruptedException {
        double skillFactor = attacker.submissionSkill / SUBMISSION_SKILL_DIVISOR;
        double staminaFactor = attacker.stamina / SUBMISSION_STAMINA_DIVISOR * SUBMISSION_STAMINA_FACTOR;
        double opponentFactor = (defender.submissionSkill / SUBMISSION_SKILL_DIVISOR) +
                (defender.stamina / SUBMISSION_STAMINA_DIVISOR * SUBMISSION_STAMINA_FACTOR);

        double submissionChance = BASE_SUBMISSION_CHANCE + skillFactor + staminaFactor - opponentFactor;
        submissionChance = Math.max(MIN_SUBMISSION_CHANCE, Math.min(MAX_SUBMISSION_CHANCE, submissionChance));

        if (RandomNumber.randomDouble() <= submissionChance) {
            output.accept(attacker.name + " goes for a clinch submission attempt!");
            SubmissionEngine.chooseSubmission(attacker, defender);
            return true;
        }

        return false;
    }

    // ========================================
    // STAMINA DRAIN
    // ========================================

    /**
     * Applies stamina drain for clinch control.
     */
    private static void applyStaminaDrain(Fighter attacker, Fighter defender) throws InterruptedException {
        int attackerLoss = Math.max(MIN_CLINCH_STAMINA,
                (int) ((CLINCH_SKILL_STAMINA_DIVISOR / attacker.clinchSkill + CARDIO_STAMINA_DIVISOR / attacker.cardio)));
        int defenderLoss = Math.max(MIN_CLINCH_STAMINA,
                (int) ((CLINCH_SKILL_STAMINA_DIVISOR / defender.clinchSkill + CARDIO_STAMINA_DIVISOR / defender.cardio)));

        double dominantReduction = 1.0;
        double disadvantagedIncrease = 1.0;

        if (TakeTurn.clinchController == attacker) {
            switch (TakeTurn.clinchPosition) {
                case CAGE_CONTROL:
                    dominantReduction = CAGE_DOMINANT_REDUCTION;
                    disadvantagedIncrease = CAGE_DISADVANTAGED_INCREASE;
                    break;
                case BACK_CONTROL:
                    dominantReduction = BACK_DOMINANT_REDUCTION;
                    disadvantagedIncrease = BACK_DISADVANTAGED_INCREASE;
                    break;
            }
        }

        Stamina.reduceStamina(attacker, (int) (attackerLoss * dominantReduction), "for controlling clinch");
        Stamina.reduceStamina(defender, (int) (defenderLoss * disadvantagedIncrease), "for being controlled in clinch");

        // Additional penalty for disadvantaged fighter
        Fighter disadvantaged = (TakeTurn.clinchController == attacker) ? defender :
                (TakeTurn.clinchController == defender) ? attacker : null;

        if (disadvantaged != null) {
            double cardioMultiplier = getPositionCardioMultiplier();
            int baseLoss = Math.max(MIN_CLINCH_STAMINA,
                    (int) ((CLINCH_SKILL_STAMINA_DIVISOR / disadvantaged.clinchSkill + CARDIO_STAMINA_DIVISOR / disadvantaged.cardio)));
            int penalizedLoss = (int) (baseLoss * cardioMultiplier);
            Stamina.reduceStamina(disadvantaged, penalizedLoss, "for being in disadvantaged clinch position");
        }
    }

    /**
     * Gets cardio multiplier for current position.
     */
    private static double getPositionCardioMultiplier() {
        return switch (TakeTurn.clinchPosition) {
            case FIFTY_FIFTY -> FIFTY_FIFTY_CARDIO_MULT;
            case UNDERHOOKS -> UNDERHOOKS_CARDIO_MULT;
            case CAGE_CONTROL -> CAGE_CARDIO_MULT;
            case BACK_CONTROL -> BACK_CARDIO_MULT;
        };
    }

    // ========================================
    // CONTROL RETENTION
    // ========================================

    /**
     * Checks if control is broken or maintained.
     */
    private static boolean checkControlBreak(Fighter attacker, Fighter defender) throws InterruptedException {
        double relativeClinch = (TakeTurn.clinchController == attacker)
                ? attacker.clinchSkill - defender.clinchSkill
                : (TakeTurn.clinchController == defender)
                ? defender.clinchSkill - attacker.clinchSkill
                : attacker.clinchSkill - defender.clinchSkill;

        double positionModifier = getPositionModifier(attacker, defender);
        double baseRetention = getBaseRetention();

        double retentionChance = baseRetention + (relativeClinch * RETENTION_SKILL_FACTOR) + positionModifier;
        retentionChance = Math.max(MIN_RETENTION, Math.min(MAX_RETENTION, retentionChance));
        retentionChance *= (0.9 + Math.random() * 0.15);
        retentionChance *= (0.9 + Math.random() * 0.2);

        double stayProb = retentionChance / 100.0;

        // Nonlinear punishment for dominant positions
        stayProb = applyPositionPunishment(stayProb);

        boolean controllerStays = determineControllerStays(attacker, stayProb);

        // Minimum failure chance
        double minFailureChance = getMinFailureChance();
        if (RandomNumber.randomDouble() < minFailureChance) {
            controllerStays = true;
        }

        if (!controllerStays) {
            return attemptClinchBreak(attacker, defender);
        }

        return false;
    }

    /**
     * Gets position modifier for retention calculation.
     */
    private static double getPositionModifier(Fighter attacker, Fighter defender) {
        if (TakeTurn.clinchController == attacker) {
            return switch (TakeTurn.clinchPosition) {
                case FIFTY_FIFTY -> 0;
                case UNDERHOOKS -> -10;
                case CAGE_CONTROL -> -25;
                case BACK_CONTROL -> -40;
            };
        } else if (TakeTurn.clinchController == defender) {
            return switch (TakeTurn.clinchPosition) {
                case FIFTY_FIFTY -> 0;
                case UNDERHOOKS -> 10;
                case CAGE_CONTROL -> 25;
                case BACK_CONTROL -> 40;
            };
        }
        return 0;
    }

    /**
     * Gets base retention chance for position.
     */
    private static double getBaseRetention() {
        return switch (TakeTurn.clinchPosition) {
            case FIFTY_FIFTY -> FIFTY_FIFTY_RETENTION;
            case UNDERHOOKS -> UNDERHOOKS_RETENTION;
            case CAGE_CONTROL -> CAGE_RETENTION;
            case BACK_CONTROL -> BACK_RETENTION;
        };
    }

    /**
     * Applies nonlinear punishment for dominant positions.
     */
    private static double applyPositionPunishment(double stayProb) {
        return switch (TakeTurn.clinchPosition) {
            case UNDERHOOKS -> Math.pow(stayProb, UNDERHOOKS_PUNISHMENT);
            case CAGE_CONTROL -> Math.pow(stayProb, CAGE_PUNISHMENT);
            case BACK_CONTROL -> Math.pow(stayProb, BACK_PUNISHMENT);
            default -> stayProb;
        };
    }

    /**
     * Determines if controller stays in control.
     */
    private static boolean determineControllerStays(Fighter attacker, double stayProb) {
        double escapeRoll = RandomNumber.randomDouble();

        if (TakeTurn.clinchController == attacker) {
            return escapeRoll <= stayProb;
        } else if (TakeTurn.clinchController != null) {
            return escapeRoll > stayProb;
        } else {
            return escapeRoll <= 0.5;
        }
    }

    /**
     * Gets minimum failure chance for position.
     */
    private static double getMinFailureChance() {
        return switch (TakeTurn.clinchPosition) {
            case UNDERHOOKS -> UNDERHOOKS_MIN_FAILURE;
            case CAGE_CONTROL -> CAGE_MIN_FAILURE;
            case BACK_CONTROL -> BACK_MIN_FAILURE;
            default -> 0.0;
        };
    }

    /**
     * Attempts to break the clinch.
     */
    private static boolean attemptClinchBreak(Fighter attacker, Fighter defender) throws InterruptedException {
        double attackerPower = (attacker.clinchSkill * 0.7 + attacker.strength * 0.3) * (0.8 + Math.random() * 0.4);
        double defenderPower = (defender.clinchSkill * 0.7 + defender.strength * 0.3) * (0.8 + Math.random() * 0.4);

        if (attackerPower > defenderPower) {
            output.accept(attacker.name + " breaks the clinch!");
            TakeTurn.isClinch = false;
            return true;
        } else {
            Stamina.reduceStamina(attacker, 3, "for failing to disengage");
        }

        return true; // End turn regardless
    }

    // ========================================
    // CLINCH ACTIONS
    // ========================================

    /**
     * Executes clinch action (strike or positional work).
     */
    private static void executeClinchAction(Fighter attacker, Fighter defender)
            throws InterruptedException {
        boolean clinchStrike = RandomNumber.randomInt(100) <= attacker.aggressionTendency;

        if (TakeTurn.clinchPosition == ClinchPosition.BACK_CONTROL) {
            clinchStrike = true;
        }

        if (clinchStrike) {
            executeClinchStrike(attacker, defender);
        } else {
            executePositionalWork(attacker, defender);
        }
    }

    /**
     * Executes a clinch strike (Due to token constraints, implementation details compressed).
     */
    private static void executeClinchStrike(Fighter attacker, Fighter defender)
            throws InterruptedException {
        // Strike type selection
        boolean isPunch = RandomNumber.randomInt(100) <= attacker.punchTendency;
        boolean targetHead = false;
        boolean isLegKick = false;

        if (isPunch) {
            targetHead = RandomNumber.randomInt(100) <= attacker.headPunchTendency;
        } else {
            boolean highKnee = RandomNumber.randomInt(100) <= attacker.highKickTendency;
            if (highKnee) targetHead = true;
            else {
                boolean bodyKnee = RandomNumber.randomInt(100) <= attacker.bodyKickTendency;
                if (bodyKnee) targetHead = false;
                else isLegKick = true;
            }
        }

        double staminaModifier = (attacker.stamina < CLINCH_TIRED_THRESHOLD) ? CLINCH_TIRED_MODIFIER : 1.0;
        int attackSkill = isPunch ? attacker.punchSkill : attacker.kickSkill;

        double attackerArmFactor = ARM_FACTOR_MIN + ARM_FACTOR_RANGE * ((double) attacker.armHealth / MAX_ARM_HEALTH);
        double defenderArmFactor = ARM_FACTOR_MIN + ARM_FACTOR_RANGE * ((double) defender.armHealth / MAX_ARM_HEALTH);

        double defenderBlock = (defender.clinchSkill * 0.6 + defender.defense * 0.4 * defenderArmFactor) * (0.8 + Math.random() * 0.4);
        double attackerPressure = (attacker.clinchSkill * 0.5 + attacker.strength * 0.3 * attackerArmFactor + attackSkill * 0.2) * (0.8 + Math.random() * 0.4);

        boolean blocked = defenderBlock > attackerPressure * BLOCK_PRESSURE_MULT;

        if (blocked) {
            handleBlockedClinchStrike(attacker, defender);
        } else {
            handleLandedClinchStrike(attacker, defender, isPunch, targetHead, isLegKick, staminaModifier, attackSkill);
        }
    }

    /**
     * Handles blocked clinch strike.
     */
    private static void handleBlockedClinchStrike(Fighter attacker, Fighter defender)
            throws InterruptedException {
        output.accept(defender.name + " blocks the clinch strike!");
        Stamina.reduceStamina(attacker, 3, "for blocked clinch strike");
        Stamina.reduceStamina(defender, 2, "for defending in the clinch");

        int armDamage = BLOCKED_CLINCH_ARM_MIN + RandomNumber.randomInt(BLOCKED_CLINCH_ARM_RANGE);
        defender.armHealth -= armDamage;
        if (defender.armHealth < 1) defender.armHealth = 1;
        output.accept(defender.name + " takes " + armDamage + " damage to the arm from the blocked clinch strike!");

        // Only attempt counter clinch break if clinchPosition is not null
        if (TakeTurn.clinchPosition != null) {
            boolean breakClinch = Counters.attemptCounterClinchBreak(defender, attacker, TakeTurn.clinchPosition);
            if (breakClinch) {
                output.accept(defender.name + " uses the opening to break the clinch!");
                TakeTurn.isClinch = false;
            } else {
                Stamina.reduceStamina(defender, 2, "for failing to disengage from the clinch");
            }
        }
    }

    /**
     * Handles landed clinch strike (implementation compressed for token efficiency).
     */
    private static void handleLandedClinchStrike(Fighter attacker, Fighter defender,
                                                 boolean isPunch, boolean targetHead, boolean isLegKick, double staminaModifier, int attackSkill) throws InterruptedException {
        int basePower = (int) ((attacker.strength * 0.7 + attackSkill * 0.3) * staminaModifier);
        if (TakeTurn.clinchController != null && TakeTurn.clinchController != attacker) {
            basePower *= DISADVANTAGED_DAMAGE_BONUS;
        }

        int damage = (int) (basePower * (0.15 + RandomNumber.randomInt(15) / 100.0));
        boolean heavy = damage > basePower * HEAVY_STRIKE_THRESHOLD;

        boolean crit = RandomNumber.randomInt(100) <= attackSkill / CRIT_CHANCE_DIVISOR;
        boolean ultraCrit = false;
        if (crit && targetHead) {
            ultraCrit = RandomNumber.randomInt(100) <= (defender.rockedTurns > 0 ? ULTRA_CRIT_ROCKED_CHANCE : ULTRA_CRIT_BASE);
        }

        if (ultraCrit) {
            damage = ULTRA_CRIT_MIN + RandomNumber.randomInt(ULTRA_CRIT_RANGE);
            defender.health -= damage;
            defender.rockedTurns = ULTRA_CRIT_ROCKED;
            output.accept(attacker.name + " lands an ULTRA CRITICAL on " + defender.name + " for " + damage + "!");
            output.accept(defender.name + " is OUT ON THEIR FEET!");
            Referee.recordActivity();
        } else if (crit) {
            damage = (int) (basePower * (0.3 + RandomNumber.randomInt(40) / 100.0));
        }

        // Dirty fighter check for illegal groin strike (knee/kick to body or leg)
        // 0 = 0%, 1 = 2%, 2 = 4%, 3 = 6%, 4 = 8%, 5 = 10%
        boolean illegalGroinStrike = false;
        if (!isPunch && !targetHead) {
            int illegalChance = attacker.dirtyFighterTendency * 2;
            if (illegalChance > 0 && RandomNumber.randomInt(100) < illegalChance) {
                illegalGroinStrike = true;
            }
        }

        // Dirty fighter check for illegal headbutt (punch to head, not in back control)
        // 0 = 0%, 1 = 2%, 2 = 4%, 3 = 6%, 4 = 8%, 5 = 10%
        boolean illegalHeadbutt = false;
        if (isPunch && targetHead && TakeTurn.clinchPosition != ClinchPosition.BACK_CONTROL) {
            int illegalChance = attacker.dirtyFighterTendency * 2;
            if (illegalChance > 0 && RandomNumber.randomInt(100) < illegalChance) {
                illegalHeadbutt = true;
                damage = (int) (damage * 1.5);
            }
        }

        // Apply damage and cuts
        if (targetHead) {
            defender.health -= damage;
            if (illegalHeadbutt) {
                // Headbutt causes much larger cut damage
                processHeadbuttCuts(defender, damage);
            } else {
                processClinchCuts(defender, damage);
            }
        } else if (illegalGroinStrike) {
            // Illegal groin strike - damage goes to body, reduces speed
            defender.bodyHealth -= damage;
            defender.speed -= 5;
            if (defender.speed < 0) defender.speed = 0;
        } else if (isLegKick) {
            defender.legHealth -= damage;
            if (defender.legHealth < 1) defender.legHealth = 1;
        } else {
            defender.bodyHealth -= damage;
        }

        String actionText;
        if (illegalHeadbutt) {
            actionText = attacker.name + " headbutts " + defender.name + " for " + damage + " damage! ILLEGAL STRIKE!";
        } else if (isPunch) {
            actionText = attacker.name + " lands a " + (heavy ? "heavy" : "short") + " " +
                    (targetHead ? "head" : "body") + " punch in the clinch for " + damage + " damage!";
        } else if (illegalGroinStrike) {
            actionText = attacker.name + " drives a knee into " + defender.name + "'s groin for " + damage + " damage! ILLEGAL STRIKE!";
        } else {
            actionText = attacker.name + " drives a " + (heavy ? "brutal" : "short") + " knee to the " +
                    (targetHead ? "head" : isLegKick ? "leg" : "body") + " for " + damage + " damage!";
        }
        output.accept(actionText);
        if (illegalGroinStrike || illegalHeadbutt) {
            Referee.checkFoulVision(attacker);
        }
        Referee.recordActivity();

        Stamina.reduceStamina(attacker, Math.max(3, damage / 3), "for clinch striking");
        Stamina.reduceStamina(defender, Math.max(4, damage / 2), "from clinch strikes");
    }

    /**
     * Processes cuts from clinch strikes.
     */
    private static void processClinchCuts(Fighter defender, int damage) {
        if (!defender.isCut) {
            int cutDamage = damage / CUT_RESISTANCE_DIVISOR;
            defender.lacerationResistance -= cutDamage;
            if (defender.lacerationResistance < 0) defender.lacerationResistance = 0;

            int cutRoll = RandomNumber.randomInt(100);
            if (cutRoll > defender.lacerationResistance) {
                defender.isCut = true;
                output.accept(defender.name + " has been CUT!");
            }
        } else {
            int cutDamage = damage / EXISTING_CUT_DIVISOR;
            defender.cuts -= cutDamage;
            if (defender.cuts < 0) defender.cuts = 0;
        }
    }

    /**
     * Processes cuts from illegal headbutts (much more damaging to cuts).
     */
    private static void processHeadbuttCuts(Fighter defender, int damage) {
        if (!defender.isCut) {
            // Headbutt causes 5x more laceration damage (divisor of 5 instead of 25)
            int cutDamage = damage / 5;
            defender.lacerationResistance -= cutDamage;
            if (defender.lacerationResistance < 0) defender.lacerationResistance = 0;

            int cutRoll = RandomNumber.randomInt(100);
            if (cutRoll > defender.lacerationResistance) {
                defender.isCut = true;
                output.accept(defender.name + " has been CUT by the headbutt!");
            }
        } else {
            // Headbutt causes 5x more damage to existing cuts (divisor of 2 instead of 10)
            int cutDamage = damage / 2;
            defender.cuts -= cutDamage;
            if (defender.cuts < 0) defender.cuts = 0;
        }
    }

    /**
     * Executes positional work (compressed for token efficiency).
     */
    private static void executePositionalWork(Fighter attacker, Fighter defender)
            throws InterruptedException {
        double staminaFactor = 0.5 + (attacker.stamina / 500.0) * 0.5;
        double takedownScore = attacker.takedownSkill * staminaFactor;
        double clinchScore = attacker.clinchSkill * staminaFactor;

        if (takedownScore > clinchScore) {
            output.accept(attacker.name + " attempts a takedown from the clinch!");
            GroundEngine.AttemptTakedown(attacker, defender, staminaFactor);
        } else {
            attemptPositionImprovement(attacker, defender);
        }
    }

    /**
     * Attempts to improve clinch position (compressed for token efficiency).
     */
    private static void attemptPositionImprovement(Fighter attacker, Fighter defender)
            throws InterruptedException {
        double attackerArmFactor = ARM_FACTOR_MIN + ARM_FACTOR_RANGE * ((double) attacker.armHealth / MAX_ARM_HEALTH);
        double defenderArmFactor = ARM_FACTOR_MIN + ARM_FACTOR_RANGE * ((double) defender.armHealth / MAX_ARM_HEALTH);

        double attackerPower = (attacker.clinchSkill * 0.4 + attacker.grapplingSkill * 0.4 +
                attacker.strength * 0.2 * attackerArmFactor) * (0.8 + Math.random() * 0.4);
        double defenderResistance = (defender.clinchSkill * 0.5 + defender.grapplingSkill * 0.3 +
                defender.strength * 0.2 * defenderArmFactor) * (0.8 + Math.random() * 0.4);

        if (attackerPower <= defenderResistance) {
            output.accept(defender.name + " shuts down the positional advance.");
            Stamina.reduceStamina(attacker, 2, "for failed clinch advance");
            Stamina.reduceStamina(defender, 1, "for defending position");

            boolean breakClinch = Counters.attemptCounterClinchBreak(defender, attacker, TakeTurn.clinchPosition);
            if (breakClinch) {
                output.accept(defender.name + " uses the opening to break the clinch!");
                TakeTurn.isClinch = false;
            } else {
                Stamina.reduceStamina(defender, 2, "for failing to disengage from the clinch");
            }
        } else {
            // Try position skips first
            if (!tryPositionSkips(attacker, defender)) {
                advancePosition(attacker, defender);
            }
        }
    }

    /**
     * Tries position skips.
     */
    private static boolean tryPositionSkips(Fighter attacker, Fighter defender) throws InterruptedException {
        RankedClinchPosition current = getRankedPosition(attacker, defender);

        for (int r = current.rank + 2; r <= RankedClinchPosition.ADVANTAGED_BACK_CONTROL.rank; r++) {
            RankedClinchPosition target = RankedClinchPosition.fromRank(r);
            if (target == null || target.rank <= current.rank) continue;

            if (attemptClinchSkip(attacker, defender, current, target)) {
                Referee.recordActivity();
                int skippedPositions = target.rank - current.rank;
                output.accept(attacker.name + " EXPLODES into a dominant clinch transition, skipping from " +
                        current.name() + " to " + target.name());

                TakeTurn.clinchController = attacker;
                updateClinchPosition(target);

                int baseStaminaCost = BASE_SKIP_STAMINA + (skippedPositions * SKIP_STAMINA_PER_POS);
                Stamina.reduceStamina(attacker, baseStaminaCost + RandomNumber.randomInt(SKIP_STAMINA_VARIANCE),
                        "for explosive clinch transition");
                Stamina.reduceStamina(defender, baseStaminaCost + RandomNumber.randomInt(SKIP_STAMINA_VARIANCE + 1),
                        "from being overpowered in the clinch");

                return true;
            }
        }

        return false;
    }

    /**
     * Updates clinch position based on ranked position.
     */
    private static void updateClinchPosition(RankedClinchPosition ranked) {
        TakeTurn.clinchPosition = switch (ranked) {
            case ADVANTAGED_BACK_CONTROL, DISADVANTAGED_BACK_CONTROL -> ClinchPosition.BACK_CONTROL;
            case ADVANTAGED_CAGE_CONTROL, DISADVANTAGED_CAGE_CONTROL -> ClinchPosition.CAGE_CONTROL;
            case ADVANTAGED_UNDERHOOKS, DISADVANTAGED_UNDERHOOKS -> ClinchPosition.UNDERHOOKS;
            case FIFTY_FIFTY -> ClinchPosition.FIFTY_FIFTY;
        };
    }

    /**
     * Advances position normally (compressed).
     */
    private static void advancePosition(Fighter attacker, Fighter defender) throws InterruptedException {
        boolean attackerHasControl = (TakeTurn.clinchController == attacker);
        boolean defenderHasControl = (TakeTurn.clinchController == defender);

        if (TakeTurn.clinchPosition == ClinchPosition.FIFTY_FIFTY) {
            TakeTurn.clinchController = attacker;
            TakeTurn.clinchPosition = ClinchPosition.UNDERHOOKS;
            output.accept(attacker.name + " secures underhooks!");
        } else if (attackerHasControl) {
            switch (TakeTurn.clinchPosition) {
                case UNDERHOOKS -> {
                    TakeTurn.clinchPosition = ClinchPosition.CAGE_CONTROL;
                    output.accept(attacker.name + " drives " + defender.name + " into the cage!");
                }
                case CAGE_CONTROL -> {
                    TakeTurn.clinchPosition = ClinchPosition.BACK_CONTROL;
                    output.accept(attacker.name + " takes the back in the clinch!");
                }
                case BACK_CONTROL -> output.accept(attacker.name + " tightens control from the back.");
            }
        } else if (defenderHasControl) {
            switch (TakeTurn.clinchPosition) {
                case BACK_CONTROL -> {
                    TakeTurn.clinchPosition = ClinchPosition.CAGE_CONTROL;
                    output.accept(attacker.name + " turns into " + defender.name + " against the cage!");
                }
                case CAGE_CONTROL -> {
                    TakeTurn.clinchPosition = ClinchPosition.UNDERHOOKS;
                    output.accept(attacker.name + " works off the cage!");
                }
                case UNDERHOOKS -> {
                    TakeTurn.clinchPosition = ClinchPosition.FIFTY_FIFTY;
                    TakeTurn.clinchController = null;
                    output.accept(attacker.name + " breaks free to a neutral clinch!");
                }
            }
        }

        Referee.recordActivity();
        Stamina.reduceStamina(attacker, 2 + RandomNumber.randomInt(3), "for advancing clinch position");
        Stamina.reduceStamina(defender, 2 + RandomNumber.randomInt(3), "for defending clinch position");
    }

    // ========================================
    // UTILITY METHODS
    // ========================================

    /**
     * Gets ranked position for fighters.
     */
    static RankedClinchPosition getRankedPosition(Fighter attacker, Fighter defender) {
        if (TakeTurn.clinchController == attacker) {
            return switch (TakeTurn.clinchPosition) {
                case BACK_CONTROL -> RankedClinchPosition.ADVANTAGED_BACK_CONTROL;
                case CAGE_CONTROL -> RankedClinchPosition.ADVANTAGED_CAGE_CONTROL;
                case UNDERHOOKS -> RankedClinchPosition.ADVANTAGED_UNDERHOOKS;
                case FIFTY_FIFTY -> RankedClinchPosition.FIFTY_FIFTY;
            };
        }

        if (TakeTurn.clinchController == defender) {
            return switch (TakeTurn.clinchPosition) {
                case BACK_CONTROL -> RankedClinchPosition.DISADVANTAGED_BACK_CONTROL;
                case CAGE_CONTROL -> RankedClinchPosition.DISADVANTAGED_CAGE_CONTROL;
                case UNDERHOOKS -> RankedClinchPosition.DISADVANTAGED_UNDERHOOKS;
                case FIFTY_FIFTY -> RankedClinchPosition.FIFTY_FIFTY;
            };
        }

        return RankedClinchPosition.FIFTY_FIFTY;
    }
}