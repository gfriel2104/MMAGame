package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.ClinchPosition.CAGE_CONTROL;
import static mmasimulationgame.mma_simulation_game.Main.output;

public class SubmissionEngine {
    static void chooseSubmission(Fighter attacker, Fighter defender) {
        ChokeSubmission choke = null;
        LimbSubmission limb = null;

        // Determine which fighter is advantaged / disadvantaged
        Fighter advantaged = TakeTurn.groundController;
        Fighter disadvantaged = (TakeTurn.groundController == attacker) ? defender : attacker;

        boolean isAttackerAdvantaged = (attacker == advantaged);

        // Intelligent submission type selection based on opponent's condition
        int rand = chooseSubmissionType(attacker, defender);
        if (TakeTurn.isGround) {
            switch (TakeTurn.groundPosition) {
                case FULL_GUARD -> {
                    if (isAttackerAdvantaged) {
                        // Advantaged fighter in FULL_GUARD
                        choke = ChokeSubmission.EZEKIEL;
                        limb = LimbSubmission.HEEL_HOOK;
                        if (rand == 0) {
                            TakeTurn.submissionType = choke;
                            output.accept("Submisssion is an Ezekiel Choke!");
                            TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                        } else {
                            TakeTurn.submissionType = limb;
                            output.accept("Submisssion is a Heel Hook!");
                            TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;
                        }

                    } else {
                        // Disadvantaged fighter in FULL_GUARD
                        choke = ChokeSubmission.TRIANGLE;
                        limb = LimbSubmission.BOTTOM_ARMBAR;
                        if (rand == 0) {
                            TakeTurn.submissionType = choke;
                            output.accept("Submisssion is a Triangle Choke!");
                            TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                        } else {
                            TakeTurn.submissionType = limb;
                            output.accept("Submisssion is an Armbar!");
                            TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;
                        }
                    }
                }
                case HALF_GUARD -> {
                    if (isAttackerAdvantaged) {
                        choke = ChokeSubmission.ARM_TRIANGLE;
                        limb = LimbSubmission.KNEEBAR;
                        if (rand == 0) {
                            TakeTurn.submissionType = choke;
                            output.accept("Submisssion is an Arm Triangle!");
                            TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                        } else {
                            TakeTurn.submissionType = limb;
                            output.accept("Submisssion is a Kneebar!");
                            TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;
                        }
                    } else {
                        choke = ChokeSubmission.DARCE;
                        limb = LimbSubmission.KNEEBAR;
                        if (rand == 0) {
                            TakeTurn.submissionType = choke;
                            output.accept("Submisssion is an D'Arce Choke!");
                            TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                        } else {
                            TakeTurn.submissionType = limb;
                            output.accept("Submisssion is a Kneebar!");
                            TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;
                        }
                    }
                }
                case SIDE_CONTROL -> {
                    if (isAttackerAdvantaged) {
                        choke = ChokeSubmission.NORTH_SOUTH;
                        limb = LimbSubmission.KIMURA;
                        if (rand == 0) {
                            TakeTurn.submissionType = choke;
                            output.accept("Submisssion is a North/South Choke!");
                            TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                        } else {
                            TakeTurn.submissionType = limb;
                            output.accept("Submisssion is a Kimura!");
                            TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;
                        }
                    }
                }
                case FULL_MOUNT -> {
                    if (isAttackerAdvantaged) {
                        choke = ChokeSubmission.GOGOPLATA;
                        limb = LimbSubmission.AMERICANA;
                        if (rand == 0) {
                            TakeTurn.submissionType = choke;
                            output.accept("Submisssion is a Gogoplata!");
                            TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                        } else {
                            TakeTurn.submissionType = limb;
                            output.accept("Submisssion is an Americana!");
                            TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;
                        }
                    }
                }
                case BACK_CONTROL -> {
                    if (isAttackerAdvantaged) {
                        choke = ChokeSubmission.REAR_NAKED;
                        limb = LimbSubmission.TOP_ARMBAR;
                        if (rand == 0) {
                            TakeTurn.submissionType = choke;
                            output.accept("Submisssion is a Rear Naked Choke!");
                            TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                        } else {
                            TakeTurn.submissionType = limb;
                            output.accept("Submisssion is an Armbar!");
                            TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;
                        }
                    }
                }
                default -> {
                    // fallback, error
                    output.accept("SUBMISSION CODE BROKEN!");
                }
            }
        } else if (TakeTurn.isClinch) {
            switch (TakeTurn.clinchPosition) {
                case FIFTY_FIFTY -> {
                    // Advantaged fighter in FULL_GUARD
                    choke = ChokeSubmission.FLYING_TRIANGLE;
                    limb = LimbSubmission.FLYING_ARMBAR;
                    if (rand == 0) {
                        TakeTurn.submissionType = choke;
                        output.accept("Submisssion is an Flying Triangle!");
                        TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                    } else {
                        TakeTurn.submissionType = limb;
                        output.accept("Submisssion is a Flying Armbar!");
                        TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;
                    }
                }
                case UNDERHOOKS -> {
                    choke = ChokeSubmission.GUILLOTINE;
                    limb = LimbSubmission.FLYING_ARMBAR;
                    if (rand == 0) {
                        TakeTurn.submissionType = choke;
                        output.accept("Submisssion is a Jumping Guillotine!");
                        TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                    } else {
                        TakeTurn.submissionType = limb;
                        output.accept("Submisssion is a Flying Armbar!");
                        TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;

                    }
                }
                case CAGE_CONTROL -> {
                    choke = ChokeSubmission.STANDING_GUILLOTINE;
                    limb = LimbSubmission.STANDING_KIMURA;
                    if (rand == 0) {
                        TakeTurn.submissionType = choke;
                        output.accept("Submisssion is a Standing Guillotine!");
                        TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                    } else {
                        TakeTurn.submissionType = limb;
                        output.accept("Submisssion is a Standing Kimura!");
                        TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;
                    }
                }

                case BACK_CONTROL -> {
                    choke = ChokeSubmission.REAR_NAKED;
                    limb = LimbSubmission.KNEEBAR;
                    if (rand == 0) {
                        TakeTurn.submissionType = choke;
                        output.accept("Submisssion is a Rear Naked Choke!");
                        TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                    } else {
                        TakeTurn.submissionType = limb;
                        output.accept("Submisssion is an Kneebar!");
                        TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;
                    }
                }
                default -> {
                    // fallback, error
                    output.accept("SUBMISSION CODE BROKEN!");
                }
            }


            // Capture clinch position BEFORE transitioning to ground
            String clinchSubmissionPosition = TakeTurn.clinchPosition.toString();

            // Clinch submissions bring the fight to the ground
            TakeTurn.isGround = true;
            TakeTurn.isClinch = false;
            TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
            TakeTurn.groundController = attacker; // Attacker initiated, gets top position

            // Output and set submission state for clinch submissions
            output.accept(attacker.name + " chooses "
                    + TakeTurn.submissionType + " from "
                    + clinchSubmissionPosition);
            TakeTurn.inSubmission = true;
            TakeTurn.submissionAttacker = attacker;
            TakeTurn.submissionDefender = defender;
            return;
        } else {
            output.accept("Counter guillotine");
            TakeTurn.isGround = true;
            TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
            choke = ChokeSubmission.GUILLOTINE;
            TakeTurn.submissionType = choke;
            output.accept("Submisssion is an Countrt Guillotine!");
            TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
        }


        // Output submission choice with correct position
        String position = TakeTurn.isGround
                ? TakeTurn.groundPosition.toString()
                : TakeTurn.clinchPosition.toString();
        output.accept(attacker.name + " chooses "
                + TakeTurn.submissionType + " from "
                + position);
        Referee.recordActivity();
        TakeTurn.inSubmission = true;
        TakeTurn.submissionAttacker = attacker;
        TakeTurn.submissionDefender = defender;
        return;
    }

    static void submissionTurn(Fighter attacker, Fighter defender) {
        if (TakeTurn.inSubmission) {
            // --- Determine escape difficulty based on ground position ---
            double baseEscapeChance = 0.20; // higher = easier to escape
            if (TakeTurn.isGround) {
                switch (TakeTurn.groundPosition) {
                    case FULL_GUARD -> baseEscapeChance = 0.25;
                    case HALF_GUARD -> baseEscapeChance = 0.20;
                    case SIDE_CONTROL -> baseEscapeChance = 0.15;
                    case FULL_MOUNT -> baseEscapeChance = 0.10;
                    case BACK_CONTROL -> baseEscapeChance = 0.05;
                    default -> baseEscapeChance = 0.20;
                }
            } else if (TakeTurn.isClinch) {
                switch (TakeTurn.clinchPosition) {
                    case FIFTY_FIFTY -> baseEscapeChance = 0.20;
                    case UNDERHOOKS -> baseEscapeChance = 0.15;
                    case CAGE_CONTROL -> baseEscapeChance = 0.10;
                    case BACK_CONTROL -> baseEscapeChance = 0.05;
                    default -> baseEscapeChance = 0.20;
                }
            }


            // --- Adjust escape chance based on submission skill and stamina ---
            double defenderSkillFactor = defender.submissionSkill / 150.0; // scales 0 → ~0.66
            double attackerSkillFactor = attacker.submissionSkill / 150.0; // scales 0 → ~0.66
            double defenderStaminaFactor = defender.stamina / (double) defender.cardio; // 0 → 1

            double escapeChance = baseEscapeChance
                    + 0.15 * defenderSkillFactor
                    + 0.10 * defenderStaminaFactor
                    - 0.15 * attackerSkillFactor;

            // Compute final escape probability
            escapeChance = Math.max(0.05, Math.min(0.75, escapeChance));

            if (defender.stamina < 20) escapeChance *= 0.3; // very tired → escapes ~1/3 as likely

            // --- Roll for escape ---
            if (RandomNumber.randomDouble() <= escapeChance) {
                // Defender escapes!
                if (TakeTurn.isClinch) {
                    TakeTurn.isClinch = false;
                    TakeTurn.isGround = true;
                    TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
                }
                TakeTurn.inSubmission = false;
                TakeTurn.submissionAttacker = null;
                TakeTurn.submissionDefender = null;
                TakeTurn.inChokeSubmission = false;
                TakeTurn.inLimbSubmission = false;
                attacker.oxygen = 100;
                defender.oxygen = 100;
                output.accept(defender.name + " escapes the submission attempt!");
                return;
            } else {
                output.accept(TakeTurn.submissionAttacker.name + " is locked in a submission is still in the submission.");
                if (TakeTurn.submissionType instanceof ChokeSubmission) {
                    // Ensure we always target the defender
                    Fighter target = TakeTurn.submissionDefender;
                    if (target == null) return;

                    double staminaRatio = target.stamina / 500.0;       // 0 → 1
                    double staminaMultiplier = 0.25 + (1.0 - staminaRatio) * 0.75;
                    double baseOxygen = 80;

                    attackerSkillFactor = 1.0 + TakeTurn.submissionAttacker.submissionSkill / 100.0 * 0.15;  // 0 → 1.15
                    defenderSkillFactor = 1.0 - TakeTurn.submissionDefender.submissionSkill / 100.0 * 0.15;  // 0 → 0.85
                    double skillModifier = attackerSkillFactor * defenderSkillFactor;

                    // small randomness
                    double randomFactor = 0.9 + RandomNumber.randomDouble() * 0.2; // 0.9 → 1.1

                    // final oxygen reduction
                    double oxygenReduction = baseOxygen * staminaMultiplier * skillModifier * randomFactor;

                    // apply
                    target.oxygen -= oxygenReduction;
                    target.oxygen = Math.max(0.0, target.oxygen);

                    // Track choke effectiveness for judging
                    TakeTurn.submissionAttacker.oxygenDepleted = TakeTurn.submissionAttacker.oxygenDepleted + oxygenReduction;

                    output.accept(target.name + "'s oxygen drops to " + (int) target.oxygen + "!");


                    // --- Check for choke knockout ---
                    if (target.oxygen <= 0) {
                        output.accept(defender.name + " has been choked unconscious!");
                        // Apply KO logic, e.g., end fight, stop turn, etc.
                        return;
                    }
                    return;
                } else if (TakeTurn.submissionType instanceof LimbSubmission limbSubmission) {
                    int baseDamage = 20;
                    double submissionFactor = attacker.submissionSkill / 100.0; // 0.0 → 1.0

                    double staminaRatio = defender.stamina / (double) defender.cardio;
                    staminaRatio = Math.max(0.0, Math.min(1.0, staminaRatio));

                    double staminaFactor = 1.0 - staminaRatio; // tired = more damage

                    int limbDamage = (int) (
                            baseDamage
                                    + (submissionFactor * 40)   // up to +40
                                    + (staminaFactor * 30)      // up to +30
                    );

                    // safety clamp
                    limbDamage = Math.abs(limbDamage);
                    limbDamage = Math.max(5, limbDamage);


                    switch (limbSubmission.getTargetLimb()) {
                        case ARM -> {
                            limbDamage = Math.abs(limbDamage);
                            Fighter target = TakeTurn.submissionDefender;
                            target.armHealth -= limbDamage;
                            if (target.armHealth < 0) target.armHealth = 0;

                            output.accept(target.name + "'s arm takes "
                                    + limbDamage + " damage!");

                            // Check for submission victory
                            if (target.armHealth <= 0) {
                                output.accept(target.name + " taps out! " + TakeTurn.submissionAttacker.name + " wins by submission!");
                                // Fight should end - set appropriate flags or call end fight logic
                                return;
                            }
                        }
                        case LEG -> {
                            limbDamage = Math.abs(limbDamage);
                            Fighter target = TakeTurn.submissionDefender;
                            target.legHealth -= limbDamage;
                            if (target.legHealth < 0) target.legHealth = 0;

                            output.accept(target.name + "'s leg takes "
                                    + limbDamage + " damage!");

                            // Check for submission victory
                            if (target.legHealth <= 0) {
                                output.accept(target.name + " taps out! " + TakeTurn.submissionAttacker.name + " wins by submission!");
                                // Fight should end - set appropriate flags or call end fight logic
                                return;
                            }
                        }
                    }
                }
                return;
            }
        }
    }
    /**
     * Intelligently choose submission type based on opponent's condition
     * Returns 0 for choke submission, 1 for limb submission
     */
    static int chooseSubmissionType(Fighter attacker, Fighter defender) {
        // Calculate defender's condition
        double staminaRatio = defender.stamina / (double) defender.cardio;
        double limbHealthRatio = (defender.armHealth + defender.legHealth) /
                (double) (defender.maxArmHealth + defender.maxLegHealth);

        // Calculate favorability scores
        // Low stamina (exhaustion) favors chokes - harder to defend, less oxygen
        double chokeScore = (1.0 - staminaRatio); // 0.0 to 1.0

        // Damaged limbs favor joint locks - structural weakness, easier to break
        double limbScore = (1.0 - limbHealthRatio); // 0.0 to 1.0

        // Add some variance so it's not completely deterministic
        chokeScore += (RandomNumber.randomDouble() - 0.5) * 0.2; // +/- 10%
        limbScore += (RandomNumber.randomDouble() - 0.5) * 0.2; // +/- 10%

        // Ensure scores are positive
        chokeScore = Math.max(0.01, chokeScore);
        limbScore = Math.max(0.01, limbScore);

        // Normalize to get probabilities
        double total = chokeScore + limbScore;
        double chokeProbability = chokeScore / total;

        // Make weighted random choice
        return (RandomNumber.randomDouble() < chokeProbability) ? 0 : 1;
    }
}