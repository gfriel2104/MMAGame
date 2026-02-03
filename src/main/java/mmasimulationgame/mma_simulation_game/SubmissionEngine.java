package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

/**
 * Handles all submission mechanics for MMA fights.
 *
 * Manages:
 * - Submission selection (position-specific chokes and joint locks)
 * - Submission attempts (escape chances and damage)
 * - Choke submissions (oxygen depletion)
 * - Limb submissions (arm and leg damage)
 * - Intelligent submission type selection based on opponent condition
 * - Position-specific submission options
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class SubmissionEngine {

    // ========================================
    // CONSTANTS - Escape Chances (Ground)
    // ========================================

    /** Base escape chance from full guard */
    private static final double FULL_GUARD_ESCAPE = 0.25;

    /** Base escape chance from half guard */
    private static final double HALF_GUARD_ESCAPE = 0.20;

    /** Base escape chance from side control */
    private static final double SIDE_CONTROL_ESCAPE = 0.15;

    /** Base escape chance from mount */
    private static final double MOUNT_ESCAPE = 0.10;

    /** Base escape chance from back control */
    private static final double BACK_CONTROL_ESCAPE = 0.05;

    /** Default base escape chance */
    private static final double DEFAULT_ESCAPE = 0.20;

    // ========================================
    // CONSTANTS - Escape Chances (Clinch)
    // ========================================

    /** Escape chance from 50/50 clinch */
    private static final double FIFTY_FIFTY_CLINCH_ESCAPE = 0.20;

    /** Escape chance from underhooks clinch */
    private static final double UNDERHOOKS_CLINCH_ESCAPE = 0.15;

    /** Escape chance from cage control clinch */
    private static final double CAGE_CLINCH_ESCAPE = 0.10;

    /** Escape chance from back control clinch */
    private static final double BACK_CLINCH_ESCAPE = 0.05;

    // ========================================
    // CONSTANTS - Escape Modifiers
    // ========================================

    /** Defender skill influence on escape */
    private static final double DEFENDER_SKILL_ESCAPE_WEIGHT = 0.15;

    /** Defender stamina influence on escape */
    private static final double DEFENDER_STAMINA_ESCAPE_WEIGHT = 0.10;

    /** Attacker skill penalty on escape */
    private static final double ATTACKER_SKILL_ESCAPE_PENALTY = 0.15;

    /** Skill divisor for escape calculation */
    private static final double ESCAPE_SKILL_DIVISOR = 150.0;

    /** Stamina divisor for escape calculation */
    private static final double ESCAPE_STAMINA_DIVISOR = 500.0;

    /** Minimum escape chance */
    private static final double MIN_ESCAPE_CHANCE = 0.05;

    /** Maximum escape chance */
    private static final double MAX_ESCAPE_CHANCE = 0.75;

    /** Very tired stamina threshold */
    private static final int VERY_TIRED_THRESHOLD = 20;

    /** Very tired escape penalty */
    private static final double VERY_TIRED_ESCAPE_MULT = 0.3;

    // ========================================
    // CONSTANTS - Choke Submissions
    // ========================================

    /** Base oxygen depletion per turn */
    private static final double BASE_OXYGEN_DEPLETION = 80.0;

    /** Minimum stamina multiplier for oxygen */
    private static final double MIN_OXYGEN_STAMINA_MULT = 0.25;

    /** Maximum additional stamina multiplier */
    private static final double MAX_OXYGEN_STAMINA_MULT = 0.75;

    /** Attacker skill multiplier base */
    private static final double ATTACKER_SKILL_MULT_BASE = 1.0;

    /** Attacker skill influence */
    private static final double ATTACKER_SKILL_INFLUENCE = 0.15;

    /** Attacker skill divisor */
    private static final double ATTACKER_SKILL_DIVISOR = 100.0;

    /** Defender skill multiplier base */
    private static final double DEFENDER_SKILL_MULT_BASE = 1.0;

    /** Defender skill influence */
    private static final double DEFENDER_SKILL_INFLUENCE = 0.15;

    /** Defender skill divisor */
    private static final double DEFENDER_SKILL_DIVISOR = 100.0;

    /** Random factor minimum */
    private static final double RANDOM_FACTOR_MIN = 0.9;

    /** Random factor range */
    private static final double RANDOM_FACTOR_RANGE = 0.2;

    // ========================================
    // CONSTANTS - Limb Submissions
    // ========================================

    /** Base limb damage per turn */
    private static final int BASE_LIMB_DAMAGE = 20;

    /** Submission skill damage bonus */
    private static final double SUB_SKILL_DAMAGE_BONUS = 40.0;

    /** Submission skill divisor */
    private static final double SUB_SKILL_DIVISOR = 100.0;

    /** Stamina damage bonus */
    private static final double STAMINA_DAMAGE_BONUS = 30.0;

    /** Minimum limb damage */
    private static final int MIN_LIMB_DAMAGE = 5;

    // ========================================
    // CONSTANTS - Submission Type Selection
    // ========================================

    /** Stamina ratio divisor */
    private static final double STAMINA_RATIO_DIVISOR = 500.0;

    /** Variance range for submission choice */
    private static final double CHOICE_VARIANCE = 0.2;

    /** Minimum score to prevent zero */
    private static final double MIN_CHOICE_SCORE = 0.01;

    // ========================================
    // SUBMISSION SELECTION
    // ========================================

    /**
     * Chooses an appropriate submission based on position.
     *
     * Submissions are position-specific:
     * - Ground positions: Different subs for advantaged/disadvantaged
     * - Clinch positions: Flying/standing submissions
     * - Intelligent selection based on opponent condition
     *
     * @param attacker Fighter attempting submission
     * @param defender Fighter defending
     */
    static void chooseSubmission(Fighter attacker, Fighter defender) {
        Fighter advantaged = TakeTurn.groundController;
        Fighter disadvantaged = (TakeTurn.groundController == attacker) ? defender : attacker;
        boolean isAttackerAdvantaged = (attacker == advantaged);

        // Intelligently choose choke vs limb
        int submissionChoice = chooseSubmissionType(attacker, defender);

        if (TakeTurn.isGround) {
            selectGroundSubmission(attacker, defender, isAttackerAdvantaged, submissionChoice);
        } else if (TakeTurn.isClinch) {
            selectClinchSubmission(attacker, defender, submissionChoice);
        } else {
            selectCounterSubmission(attacker, defender);
        }

        // Set submission state
        String position = TakeTurn.isGround
                ? TakeTurn.groundPosition.toString()
                : TakeTurn.clinchPosition.toString();

        output.accept(attacker.name + " chooses " + TakeTurn.submissionType + " from " + position);
        Referee.recordActivity();

        TakeTurn.inSubmission = true;
        TakeTurn.submissionAttacker = attacker;
        TakeTurn.submissionDefender = defender;
    }

    /**
     * Selects submission from ground position.
     */
    private static void selectGroundSubmission(Fighter attacker, Fighter defender,
                                               boolean isAttackerAdvantaged, int choice) {
        switch (TakeTurn.groundPosition) {
            case FULL_GUARD -> {
                if (isAttackerAdvantaged) {
                    setSubmission(choice, ChokeSubmission.EZEKIEL, LimbSubmission.HEEL_HOOK,
                            "Ezekiel Choke", "Heel Hook");
                } else {
                    setSubmission(choice, ChokeSubmission.TRIANGLE, LimbSubmission.BOTTOM_ARMBAR,
                            "Triangle Choke", "Armbar");
                }
            }
            case HALF_GUARD -> {
                if (isAttackerAdvantaged) {
                    setSubmission(choice, ChokeSubmission.ARM_TRIANGLE, LimbSubmission.KNEEBAR,
                            "Arm Triangle", "Kneebar");
                } else {
                    setSubmission(choice, ChokeSubmission.DARCE, LimbSubmission.KNEEBAR,
                            "D'Arce Choke", "Kneebar");
                }
            }
            case SIDE_CONTROL -> {
                if (isAttackerAdvantaged) {
                    setSubmission(choice, ChokeSubmission.NORTH_SOUTH, LimbSubmission.KIMURA,
                            "North/South Choke", "Kimura");
                }
            }
            case FULL_MOUNT -> {
                if (isAttackerAdvantaged) {
                    setSubmission(choice, ChokeSubmission.GOGOPLATA, LimbSubmission.AMERICANA,
                            "Gogoplata", "Americana");
                }
            }
            case BACK_CONTROL -> {
                if (isAttackerAdvantaged) {
                    setSubmission(choice, ChokeSubmission.REAR_NAKED, LimbSubmission.TOP_ARMBAR,
                            "Rear Naked Choke", "Armbar");
                }
            }
            default -> output.accept("SUBMISSION CODE BROKEN!");
        }
    }

    /**
     * Selects submission from clinch position.
     */
    private static void selectClinchSubmission(Fighter attacker, Fighter defender, int choice) {
        switch (TakeTurn.clinchPosition) {
            case FIFTY_FIFTY -> {
                setSubmission(choice, ChokeSubmission.FLYING_TRIANGLE, LimbSubmission.FLYING_ARMBAR,
                        "Flying Triangle", "Flying Armbar");
            }
            case UNDERHOOKS -> {
                setSubmission(choice, ChokeSubmission.GUILLOTINE, LimbSubmission.FLYING_ARMBAR,
                        "Jumping Guillotine", "Flying Armbar");
            }
            case CAGE_CONTROL -> {
                setSubmission(choice, ChokeSubmission.STANDING_GUILLOTINE, LimbSubmission.STANDING_KIMURA,
                        "Standing Guillotine", "Standing Kimura");
            }
            case BACK_CONTROL -> {
                setSubmission(choice, ChokeSubmission.REAR_NAKED, LimbSubmission.KNEEBAR,
                        "Rear Naked Choke", "Kneebar");
            }
            default -> output.accept("SUBMISSION CODE BROKEN!");
        }

        // Clinch submissions bring fight to ground
        String clinchSubmissionPosition = TakeTurn.clinchPosition.toString();
        TakeTurn.isGround = true;
        TakeTurn.isClinch = false;
        TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
        TakeTurn.groundController = attacker;

        output.accept(attacker.name + " chooses " + TakeTurn.submissionType +
                " from " + clinchSubmissionPosition);

        TakeTurn.inSubmission = true;
        TakeTurn.submissionAttacker = attacker;
        TakeTurn.submissionDefender = defender;
    }

    /**
     * Selects counter submission (standing counter).
     */
    private static void selectCounterSubmission(Fighter attacker, Fighter defender) {
        output.accept("Counter guillotine");

        // Set ground state
        TakeTurn.isGround = true;
        TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
        TakeTurn.groundController = attacker;  // FIXED: Set ground controller

        // Set submission type
        TakeTurn.submissionType = ChokeSubmission.GUILLOTINE;
        TakeTurn.inChokeSubmission = true;

        output.accept("Submission is a Counter Guillotine!");

        // FIXED: Set submission state
        TakeTurn.inSubmission = true;
        TakeTurn.submissionAttacker = attacker;
        TakeTurn.submissionDefender = defender;
    }

    /**
     * Sets the submission type and outputs message.
     */
    private static void setSubmission(int choice, ChokeSubmission choke, LimbSubmission limb,
                                      String chokeName, String limbName) {
        if (choice == 0) {
            TakeTurn.submissionType = choke;
            TakeTurn.inChokeSubmission = true;
            output.accept("Submission is a " + chokeName + "!");
        } else {
            TakeTurn.submissionType = limb;
            TakeTurn.inLimbSubmission = true;
            output.accept("Submission is a " + limbName + "!");
        }
    }

    // ========================================
    // SUBMISSION TURN EXECUTION
    // ========================================

    /**
     * Executes one turn of active submission.
     *
     * Process:
     * 1. Calculate escape chance based on position
     * 2. Apply skill and stamina modifiers
     * 3. Roll for escape
     * 4. If escape fails, apply damage (oxygen or limb)
     * 5. Check for submission victory
     *
     * @param attacker Active fighter
     * @param defender Defending fighter
     */
    static void submissionTurn(Fighter attacker, Fighter defender) {
        if (!TakeTurn.inSubmission) return;

        // Use the actual submission attacker/defender, not the turn attacker/defender
        Fighter submissionAttacker = TakeTurn.submissionAttacker;
        Fighter submissionDefender = TakeTurn.submissionDefender;

        if (submissionAttacker == null || submissionDefender == null) {
            output.accept("ERROR: Submission state corrupted, clearing submission");
            TakeTurn.inSubmission = false;
            return;
        }

        // Calculate base escape chance
        double baseEscapeChance = calculateBaseEscapeChance();

        // Apply modifiers
        double escapeChance = calculateFinalEscapeChance(baseEscapeChance, submissionAttacker, submissionDefender);

        // Roll for escape
        if (RandomNumber.randomDouble() <= escapeChance) {
            executeSubmissionEscape(submissionAttacker, submissionDefender);
        } else {
            executeSubmissionDamage(submissionAttacker, submissionDefender);
        }
    }

    /**
     * Calculates base escape chance based on position.
     */
    private static double calculateBaseEscapeChance() {
        if (TakeTurn.isGround) {
            return switch (TakeTurn.groundPosition) {
                case FULL_GUARD -> FULL_GUARD_ESCAPE;
                case HALF_GUARD -> HALF_GUARD_ESCAPE;
                case SIDE_CONTROL -> SIDE_CONTROL_ESCAPE;
                case FULL_MOUNT -> MOUNT_ESCAPE;
                case BACK_CONTROL -> BACK_CONTROL_ESCAPE;
                default -> DEFAULT_ESCAPE;
            };
        } else if (TakeTurn.isClinch) {
            return switch (TakeTurn.clinchPosition) {
                case FIFTY_FIFTY -> FIFTY_FIFTY_CLINCH_ESCAPE;
                case UNDERHOOKS -> UNDERHOOKS_CLINCH_ESCAPE;
                case CAGE_CONTROL -> CAGE_CLINCH_ESCAPE;
                case BACK_CONTROL -> BACK_CLINCH_ESCAPE;
                default -> DEFAULT_ESCAPE;
            };
        }
        return DEFAULT_ESCAPE;
    }

    /**
     * Calculates final escape chance with modifiers.
     */
    private static double calculateFinalEscapeChance(double baseChance,
                                                     Fighter attacker, Fighter defender) {
        double defenderSkillFactor = defender.submissionSkill / ESCAPE_SKILL_DIVISOR;
        double attackerSkillFactor = attacker.submissionSkill / ESCAPE_SKILL_DIVISOR;
        double defenderStaminaFactor = defender.stamina / ESCAPE_STAMINA_DIVISOR;

        double escapeChance = baseChance
                + DEFENDER_SKILL_ESCAPE_WEIGHT * defenderSkillFactor
                + DEFENDER_STAMINA_ESCAPE_WEIGHT * defenderStaminaFactor
                - ATTACKER_SKILL_ESCAPE_PENALTY * attackerSkillFactor;

        // Clamp to range
        escapeChance = Math.max(MIN_ESCAPE_CHANCE, Math.min(MAX_ESCAPE_CHANCE, escapeChance));

        // Severe penalty for exhausted fighters
        if (defender.stamina < VERY_TIRED_THRESHOLD) {
            escapeChance *= VERY_TIRED_ESCAPE_MULT;
        }

        return escapeChance;
    }

    /**
     * Executes successful submission escape.
     */
    private static void executeSubmissionEscape(Fighter submissionAttacker, Fighter submissionDefender) {
        if (TakeTurn.isClinch) {
            TakeTurn.isClinch = false;
            TakeTurn.isGround = true;
            TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
        }

        // Clear submission state
        TakeTurn.inSubmission = false;
        TakeTurn.submissionAttacker = null;
        TakeTurn.submissionDefender = null;
        TakeTurn.inChokeSubmission = false;
        TakeTurn.inLimbSubmission = false;

        // Reset oxygen - FIXED: use correct parameter names
        submissionAttacker.oxygen = 100;
        submissionDefender.oxygen = 100;

        output.accept(submissionDefender.name + " escapes the submission attempt!");
    }

    /**
     * Applies submission damage (choke or limb).
     */
    private static void executeSubmissionDamage(Fighter submissionAttacker, Fighter submissionDefender) {
        output.accept(submissionAttacker.name + " is locked in a submission is still in the submission.");

        if (TakeTurn.submissionType instanceof ChokeSubmission) {
            applyChokeDamage();
        } else if (TakeTurn.submissionType instanceof LimbSubmission limbSubmission) {
            applyLimbDamage(limbSubmission);
        }
    }

    // ========================================
    // CHOKE DAMAGE
    // ========================================

    /**
     * Applies choke submission damage (oxygen depletion).
     */
    private static void applyChokeDamage() {
        Fighter target = TakeTurn.submissionDefender;
        if (target == null) return;

        // Calculate oxygen depletion
        double staminaRatio = target.stamina / ESCAPE_STAMINA_DIVISOR;
        double staminaMultiplier = MIN_OXYGEN_STAMINA_MULT +
                (1.0 - staminaRatio) * MAX_OXYGEN_STAMINA_MULT;

        double attackerSkillFactor = ATTACKER_SKILL_MULT_BASE +
                TakeTurn.submissionAttacker.submissionSkill / ATTACKER_SKILL_DIVISOR * ATTACKER_SKILL_INFLUENCE;

        double defenderSkillFactor = DEFENDER_SKILL_MULT_BASE -
                TakeTurn.submissionDefender.submissionSkill / DEFENDER_SKILL_DIVISOR * DEFENDER_SKILL_INFLUENCE;

        double skillModifier = attackerSkillFactor * defenderSkillFactor;
        double randomFactor = RANDOM_FACTOR_MIN + RandomNumber.randomDouble() * RANDOM_FACTOR_RANGE;

        double oxygenReduction = BASE_OXYGEN_DEPLETION * staminaMultiplier * skillModifier * randomFactor;

        // Apply oxygen damage
        target.oxygen -= oxygenReduction;
        target.oxygen = Math.max(0.0, target.oxygen);

        // Track for judging
        TakeTurn.submissionAttacker.oxygenDepleted += oxygenReduction;

        output.accept(target.name + "'s oxygen drops to " + (int) target.oxygen + "!");

        // Check for knockout
        if (target.oxygen <= 0) {
            output.accept(TakeTurn.submissionDefender.name + " has been choked unconscious!");

            // Dirty fighter check - attacker holds choke after the finish
            // 0 = 0%, 1 = 2%, 2 = 4%, 3 = 6%, 4 = 8%, 5 = 10%
            int illegalChance = TakeTurn.submissionAttacker.dirtyFighterTendency * 2;
            if (illegalChance > 0 && RandomNumber.randomInt(100) < illegalChance) {
                output.accept(TakeTurn.submissionAttacker.name + " holds on to the choke! The referee has to physically pull " + TakeTurn.submissionAttacker.name + " off!");
            }
        }
    }

    // ========================================
    // LIMB DAMAGE
    // ========================================

    /**
     * Applies limb submission damage.
     */
    private static void applyLimbDamage(LimbSubmission limbSubmission) {
        double submissionFactor = TakeTurn.submissionAttacker.submissionSkill / SUB_SKILL_DIVISOR;
        double staminaRatio = TakeTurn.submissionDefender.stamina / ESCAPE_STAMINA_DIVISOR;
        staminaRatio = Math.max(0.0, Math.min(1.0, staminaRatio));
        double staminaFactor = 1.0 - staminaRatio;

        int limbDamage = (int) (BASE_LIMB_DAMAGE +
                (submissionFactor * SUB_SKILL_DAMAGE_BONUS) +
                (staminaFactor * STAMINA_DAMAGE_BONUS));

        limbDamage = Math.abs(limbDamage);
        limbDamage = Math.max(MIN_LIMB_DAMAGE, limbDamage);

        Fighter target = TakeTurn.submissionDefender;

        switch (limbSubmission.getTargetLimb()) {
            case ARM -> applyArmDamage(target, limbDamage);
            case LEG -> applyLegDamage(target, limbDamage);
        }
    }

    /**
     * Applies damage to arm from limb submission.
     */
    private static void applyArmDamage(Fighter target, int damage) {
        target.armHealth -= damage;
        if (target.armHealth < 0) target.armHealth = 0;

        output.accept(target.name + "'s arm takes " + damage + " damage!");

        if (target.armHealth <= 0) {
            output.accept(target.name + " taps out! " +
                    TakeTurn.submissionAttacker.name + " wins by submission!");

            // Dirty fighter check - attacker holds submission after the tap
            // 0 = 0%, 1 = 2%, 2 = 4%, 3 = 6%, 4 = 8%, 5 = 10%
            int illegalChance = TakeTurn.submissionAttacker.dirtyFighterTendency * 2;
            if (illegalChance > 0 && RandomNumber.randomInt(100) < illegalChance) {
                output.accept(TakeTurn.submissionAttacker.name + " holds on to the submission! The referee has to physically pull " + TakeTurn.submissionAttacker.name + " off!");
            }
        }
    }

    /**
     * Applies damage to leg from limb submission.
     */
    private static void applyLegDamage(Fighter target, int damage) {
        target.legHealth -= damage;
        if (target.legHealth < 0) target.legHealth = 0;

        output.accept(target.name + "'s leg takes " + damage + " damage!");

        if (target.legHealth <= 0) {
            output.accept(target.name + " taps out! " +
                    TakeTurn.submissionAttacker.name + " wins by submission!");

            // Dirty fighter check - attacker holds submission after the tap
            // 0 = 0%, 1 = 2%, 2 = 4%, 3 = 6%, 4 = 8%, 5 = 10%
            int illegalChance = TakeTurn.submissionAttacker.dirtyFighterTendency * 2;
            if (illegalChance > 0 && RandomNumber.randomInt(100) < illegalChance) {
                output.accept(TakeTurn.submissionAttacker.name + " holds on to the submission! The referee has to physically pull " + TakeTurn.submissionAttacker.name + " off!");
            }
        }
    }

    // ========================================
    // INTELLIGENT SUBMISSION TYPE SELECTION
    // ========================================

    /**
     * Intelligently chooses submission type based on opponent's condition.
     *
     * Factors:
     * - Low stamina favors chokes (harder to defend, oxygen depletes faster)
     * - Damaged limbs favor joint locks (structural weakness)
     * - Adds variance to prevent predictability
     *
     * @param attacker Fighter attempting submission
     * @param defender Fighter defending
     * @return 0 for choke, 1 for limb submission
     */
    static int chooseSubmissionType(Fighter attacker, Fighter defender) {
        // Calculate defender's condition
        double staminaRatio = defender.stamina / STAMINA_RATIO_DIVISOR;
        double limbHealthRatio = (defender.armHealth + defender.legHealth) /
                (double) (defender.maxArmHealth + defender.maxLegHealth);

        // Calculate favorability scores
        double chokeScore = (1.0 - staminaRatio); // Low stamina favors chokes
        double limbScore = (1.0 - limbHealthRatio); // Damaged limbs favor joint locks

        // Add variance for unpredictability
        chokeScore += (RandomNumber.randomDouble() - 0.5) * CHOICE_VARIANCE;
        limbScore += (RandomNumber.randomDouble() - 0.5) * CHOICE_VARIANCE;

        // Ensure positive scores
        chokeScore = Math.max(MIN_CHOICE_SCORE, chokeScore);
        limbScore = Math.max(MIN_CHOICE_SCORE, limbScore);

        // Normalize to probabilities
        double total = chokeScore + limbScore;
        double chokeProbability = chokeScore / total;

        return (RandomNumber.randomDouble() < chokeProbability) ? 0 : 1;
    }
}