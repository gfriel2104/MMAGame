package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

/**
 * Applies stat modifications based on physical attributes, fight context, and injuries.
 *
 * Physical Attributes:
 * - Height/Weight: Size advantages/disadvantages
 *
 * Fight Context:
 * - Momentum: Recent performance affecting motivation (-3 to +3)
 * - Hometown: Home crowd advantage
 * - Experience: Career fight experience
 *
 * Injuries:
 * - Leg/Arm/Body/Head injuries reduce health at fight start
 * - Minor/Moderate/Major severity levels
 *
 * @author MMA Simulation Game
 * @version 3.0
 */
public class PrefightAttributeModifier {

    // ========================================
    // HEIGHT MODIFIERS (per inch difference)
    // ========================================

    private static final int TALLER_CLINCH_BONUS = 2;
    private static final int TALLER_PUNCH_BONUS = 1;
    private static final int TALLER_KICK_BONUS = 1;
    private static final int SHORTER_TAKEDOWN_BONUS = 2;
    private static final int SHORTER_TAKEDOWN_DEF_BONUS = 2;

    // ========================================
    // WEIGHT MODIFIERS (per 10 lbs difference)
    // ========================================

    private static final int HEAVIER_STRENGTH_BONUS = 3;
    private static final int HEAVIER_SPEED_PENALTY = 1;
    private static final int HEAVIER_CARDIO_PENALTY = 1;
    private static final int LIGHTER_SPEED_BONUS = 2;
    private static final int LIGHTER_CARDIO_BONUS = 2;
    private static final int LIGHTER_STRENGTH_PENALTY = 2;
    private static final int WEIGHT_UNIT = 10;

    // ========================================
    // MOMENTUM MODIFIERS (per momentum level)
    // ========================================

    private static final int MOMENTUM_SPEED_MOD = 3;
    private static final int MOMENTUM_STRENGTH_MOD = 3;
    private static final int MOMENTUM_CARDIO_MOD = 2;

    // ========================================
    // HOMETOWN MODIFIERS
    // ========================================

    private static final int HOMETOWN_SPEED_BONUS = 5;
    private static final int HOMETOWN_STRENGTH_BONUS = 5;
    private static final int HOMETOWN_CARDIO_BONUS = 5;

    // ========================================
    // EXPERIENCE MODIFIERS (per fight)
    // ========================================

    private static final double EXPERIENCE_PUNCH_BONUS = 0.1;
    private static final double EXPERIENCE_KICK_BONUS = 0.1;
    private static final double EXPERIENCE_CLINCH_BONUS = 0.1;
    private static final double EXPERIENCE_GRAPPLING_BONUS = 0.1;
    private static final double EXPERIENCE_TAKEDOWN_BONUS = 0.1;
    private static final double EXPERIENCE_TAKEDOWN_DEF_BONUS = 0.1;
    private static final double EXPERIENCE_SUBMISSION_BONUS = 0.1;
    private static final double EXPERIENCE_DEFENSE_BONUS = 0.1;

    // ========================================
    // INJURY DAMAGE VALUES
    // ========================================

    private static final int MINOR_LEG_DAMAGE = 25;
    private static final int MODERATE_LEG_DAMAGE = 50;
    private static final int MAJOR_LEG_DAMAGE = 75;

    private static final int MINOR_ARM_DAMAGE = 25;
    private static final int MODERATE_ARM_DAMAGE = 50;
    private static final int MAJOR_ARM_DAMAGE = 75;

    private static final int MINOR_BODY_DAMAGE = 25;
    private static final int MODERATE_BODY_DAMAGE = 50;
    private static final int MAJOR_BODY_DAMAGE = 75;

    private static final int MINOR_HEAD_DAMAGE = 50;
    private static final int MODERATE_HEAD_DAMAGE = 75;
    private static final int MAJOR_HEAD_DAMAGE = 100;

    // ========================================
    // CONSTANTS
    // ========================================

    private static final int MIN_STAT_VALUE = 1;
    private static final int MIN_HEALTH_VALUE = 1;

    // ========================================
    // PUBLIC API
    // ========================================

    /**
     * Applies all pre-fight modifiers to both fighters.
     */
    public static void applyAllModifiers(Fighter fighterA, Fighter fighterB,
                                         FighterDatabase.FighterData dataA,
                                         FighterDatabase.FighterData dataB) {
        output.accept("\n╔════════════════════════════════════════╗");
        output.accept("║     PRE-FIGHT ATTRIBUTE ANALYSIS       ║");
        output.accept("╚════════════════════════════════════════╝");

        // Physical attributes
        applyPhysicalModifiers(fighterA, fighterB,
                dataA.heightInches, dataA.weightLbs,
                dataB.heightInches, dataB.weightLbs);

        // Fight context modifiers
        applyContextModifiers(fighterA, fighterB, dataA, dataB);

        // Injury modifiers
        applyInjuryModifiers(fighterA, fighterB, dataA, dataB);

        output.accept("╔════════════════════════════════════════╗");
        output.accept("║     ALL MODIFIERS APPLIED - READY!     ║");
        output.accept("╚════════════════════════════════════════╝\n");
    }

    // ========================================
    // PHYSICAL MODIFIERS
    // ========================================

    private static void applyPhysicalModifiers(Fighter fighterA, Fighter fighterB,
                                               int heightA, int weightA,
                                               int heightB, int weightB) {
        output.accept("\n=== Physical Attributes ===");
        output.accept(fighterA.name + ": " + formatHeight(heightA) + ", " + weightA + " lbs");
        output.accept(fighterB.name + ": " + formatHeight(heightB) + ", " + weightB + " lbs");

        int heightDiff = Math.abs(heightA - heightB);
        int weightDiff = Math.abs(weightA - weightB);

        if (heightDiff > 0 || weightDiff > 0) {
            output.accept("\n--- Size-Based Adjustments ---");

            if (heightDiff > 0) {
                applyHeightModifiers(fighterA, fighterB, heightA, heightB, heightDiff);
            }

            if (weightDiff > 0) {
                applyWeightModifiers(fighterA, fighterB, weightA, weightB, weightDiff);
            }
        } else {
            output.accept("Both fighters same size - no physical adjustments");
        }
    }

    private static void applyHeightModifiers(Fighter fighterA, Fighter fighterB,
                                             int heightA, int heightB, int heightDiff) {
        Fighter taller = (heightA > heightB) ? fighterA : fighterB;
        Fighter shorter = (heightA > heightB) ? fighterB : fighterA;

        int clinchBonus = heightDiff * TALLER_CLINCH_BONUS;
        int punchBonus = heightDiff * TALLER_PUNCH_BONUS;
        int kickBonus = heightDiff * TALLER_KICK_BONUS;

        taller.clinchSkill += clinchBonus;
        taller.punchSkill += punchBonus;
        taller.kickSkill += kickBonus;

        output.accept(taller.name + " (+" + heightDiff + "\" reach): +" + clinchBonus +
                " clinch, +" + punchBonus + " punch, +" + kickBonus + " kick");

        int takedownBonus = heightDiff * SHORTER_TAKEDOWN_BONUS;
        int tdDefBonus = heightDiff * SHORTER_TAKEDOWN_DEF_BONUS;

        shorter.takedownSkill += takedownBonus;
        shorter.takedownDefSkill += tdDefBonus;

        output.accept(shorter.name + " (lower COG): +" + takedownBonus +
                " takedown, +" + tdDefBonus + " TD defense");
    }

    private static void applyWeightModifiers(Fighter fighterA, Fighter fighterB,
                                             int weightA, int weightB, int weightDiff) {
        int weightUnits = weightDiff / WEIGHT_UNIT;
        if (weightUnits == 0) return;

        Fighter heavier = (weightA > weightB) ? fighterA : fighterB;
        Fighter lighter = (weightA > weightB) ? fighterB : fighterA;

        int strengthBonus = weightUnits * HEAVIER_STRENGTH_BONUS;
        int speedPenalty = weightUnits * HEAVIER_SPEED_PENALTY;
        int cardioPenalty = weightUnits * HEAVIER_CARDIO_PENALTY;

        heavier.strength += strengthBonus;
        heavier.speed = Math.max(MIN_STAT_VALUE, heavier.speed - speedPenalty);
        heavier.cardio = Math.max(MIN_STAT_VALUE, heavier.cardio - cardioPenalty);

        output.accept(heavier.name + " (+" + (weightUnits * WEIGHT_UNIT) + " lbs): +" +
                strengthBonus + " str, -" + speedPenalty + " spd, -" + cardioPenalty + " cardio");

        int speedBonus = weightUnits * LIGHTER_SPEED_BONUS;
        int cardioBonus = weightUnits * LIGHTER_CARDIO_BONUS;
        int strengthPenalty = weightUnits * LIGHTER_STRENGTH_PENALTY;

        lighter.speed += speedBonus;
        lighter.cardio += cardioBonus;
        lighter.strength = Math.max(MIN_STAT_VALUE, lighter.strength - strengthPenalty);

        output.accept(lighter.name + " (lighter): +" + speedBonus + " spd, +" +
                cardioBonus + " cardio, -" + strengthPenalty + " str");
    }

    // ========================================
    // CONTEXT MODIFIERS
    // ========================================

    private static void applyContextModifiers(Fighter fighterA, Fighter fighterB,
                                              FighterDatabase.FighterData dataA,
                                              FighterDatabase.FighterData dataB) {
        output.accept("\n=== Fight Context ===");

        applyMomentumModifiers(fighterA, fighterB, dataA.momentum, dataB.momentum);
        applyHometownModifiers(fighterA, fighterB, dataA.isHometownFighter, dataB.isHometownFighter);
        applyExperienceModifiers(fighterA, fighterB, dataA.careerFights, dataB.careerFights);
    }

    private static void applyMomentumModifiers(Fighter fighterA, Fighter fighterB,
                                               int momentumA, int momentumB) {
        if (momentumA != 0) {
            applyMomentumToFighter(fighterA, momentumA);
        }

        if (momentumB != 0) {
            applyMomentumToFighter(fighterB, momentumB);
        }

        if (momentumA == 0 && momentumB == 0) {
            output.accept("Momentum: Both fighters neutral (0)");
        }
    }

    private static void applyMomentumToFighter(Fighter fighter, int momentum) {
        int speedMod = momentum * MOMENTUM_SPEED_MOD;
        int strengthMod = momentum * MOMENTUM_STRENGTH_MOD;
        int cardioMod = momentum * MOMENTUM_CARDIO_MOD;

        fighter.speed = Math.max(MIN_STAT_VALUE, fighter.speed + speedMod);
        fighter.strength = Math.max(MIN_STAT_VALUE, fighter.strength + strengthMod);
        fighter.cardio = Math.max(MIN_STAT_VALUE, fighter.cardio + cardioMod);

        String momentumDesc = getMomentumDescription(momentum);
        String sign = momentum > 0 ? "+" : "";

        output.accept(fighter.name + " momentum " + momentumDesc + " (" + sign + momentum + "): " +
                sign + speedMod + " spd, " + sign + strengthMod + " str, " +
                sign + cardioMod + " cardio");
    }

    private static String getMomentumDescription(int momentum) {
        return switch (momentum) {
            case -3 -> "DEVASTATED";
            case -2 -> "LOW";
            case -1 -> "DECLINING";
            case 1 -> "RISING";
            case 2 -> "HIGH";
            case 3 -> "UNSTOPPABLE";
            default -> "NEUTRAL";
        };
    }

    private static void applyHometownModifiers(Fighter fighterA, Fighter fighterB,
                                               boolean hometownA, boolean hometownB) {
        if (hometownA) {
            fighterA.speed += HOMETOWN_SPEED_BONUS;
            fighterA.strength += HOMETOWN_STRENGTH_BONUS;
            fighterA.cardio += HOMETOWN_CARDIO_BONUS;

            output.accept(fighterA.name + " HOMETOWN ADVANTAGE: +" + HOMETOWN_SPEED_BONUS +
                    " spd, +" + HOMETOWN_STRENGTH_BONUS + " str, +" +
                    HOMETOWN_CARDIO_BONUS + " cardio");
        }

        if (hometownB) {
            fighterB.speed += HOMETOWN_SPEED_BONUS;
            fighterB.strength += HOMETOWN_STRENGTH_BONUS;
            fighterB.cardio += HOMETOWN_CARDIO_BONUS;

            output.accept(fighterB.name + " HOMETOWN ADVANTAGE: +" + HOMETOWN_SPEED_BONUS +
                    " spd, +" + HOMETOWN_STRENGTH_BONUS + " str, +" +
                    HOMETOWN_CARDIO_BONUS + " cardio");
        }

        if (!hometownA && !hometownB) {
            output.accept("Hometown: Neither fighter has home advantage");
        }
    }

    private static void applyExperienceModifiers(Fighter fighterA, Fighter fighterB,
                                                 int fightsA, int fightsB) {
        if (fightsA > 0) {
            applyExperienceToFighter(fighterA, fightsA);
        }

        if (fightsB > 0) {
            applyExperienceToFighter(fighterB, fightsB);
        }

        if (fightsA == 0 && fightsB == 0) {
            output.accept("Experience: Both fighters debuting (0 fights)");
        }
    }

    private static void applyExperienceToFighter(Fighter fighter, int fights) {
        int punchBonus = (int) (fights * EXPERIENCE_PUNCH_BONUS);
        int kickBonus = (int) (fights * EXPERIENCE_KICK_BONUS);
        int clinchBonus = (int) (fights * EXPERIENCE_CLINCH_BONUS);
        int grapplingBonus = (int) (fights * EXPERIENCE_GRAPPLING_BONUS);
        int takedownBonus = (int) (fights * EXPERIENCE_TAKEDOWN_BONUS);
        int tdDefBonus = (int) (fights * EXPERIENCE_TAKEDOWN_DEF_BONUS);
        int submissionBonus = (int) (fights * EXPERIENCE_SUBMISSION_BONUS);
        int defenseBonus = (int) (fights * EXPERIENCE_DEFENSE_BONUS);

        fighter.punchSkill += punchBonus;
        fighter.kickSkill += kickBonus;
        fighter.clinchSkill += clinchBonus;
        fighter.grapplingSkill += grapplingBonus;
        fighter.takedownSkill += takedownBonus;
        fighter.takedownDefSkill += tdDefBonus;
        fighter.submissionSkill += submissionBonus;
        fighter.defense += defenseBonus;

        int totalBonus = punchBonus + kickBonus + clinchBonus + grapplingBonus +
                takedownBonus + tdDefBonus + submissionBonus + defenseBonus;

        output.accept(fighter.name + " experience (" + fights + " fights): +" +
                totalBonus + " total technical skills");
    }

    // ========================================
    // INJURY MODIFIERS
    // ========================================

    /**
     * Applies injury damage to fighters at fight start.
     */
    private static void applyInjuryModifiers(Fighter fighterA, Fighter fighterB,
                                             FighterDatabase.FighterData dataA,
                                             FighterDatabase.FighterData dataB) {
        boolean anyInjuries = false;

        if (!dataA.injury.equals("None")) {
            if (!anyInjuries) {
                output.accept("\n=== Pre-Fight Injuries ===");
                anyInjuries = true;
            }
            applyInjuryToFighter(fighterA, dataA.injury);
        }

        if (!dataB.injury.equals("None")) {
            if (!anyInjuries) {
                output.accept("\n=== Pre-Fight Injuries ===");
                anyInjuries = true;
            }
            applyInjuryToFighter(fighterB, dataB.injury);
        }

        if (!anyInjuries) {
            output.accept("\n=== Pre-Fight Injuries ===");
            output.accept("Both fighters are healthy - no injuries");
        }
    }

    /**
     * Applies specific injury damage to a fighter.
     */
    private static void applyInjuryToFighter(Fighter fighter, String injury) {
        int damage = 0;
        String bodyPart = "";
        String severity = "";

        switch (injury) {
            // Leg injuries
            case "Minor Leg Injury" -> {
                damage = MINOR_LEG_DAMAGE;
                fighter.legHealth = Math.max(MIN_HEALTH_VALUE, fighter.legHealth - damage);
                bodyPart = "leg";
                severity = "MINOR";
            }
            case "Moderate Leg Injury" -> {
                damage = MODERATE_LEG_DAMAGE;
                fighter.legHealth = Math.max(MIN_HEALTH_VALUE, fighter.legHealth - damage);
                bodyPart = "leg";
                severity = "MODERATE";
            }
            case "Major Leg Injury" -> {
                damage = MAJOR_LEG_DAMAGE;
                fighter.legHealth = Math.max(MIN_HEALTH_VALUE, fighter.legHealth - damage);
                bodyPart = "leg";
                severity = "MAJOR";
            }

            // Arm injuries
            case "Minor Arm Injury" -> {
                damage = MINOR_ARM_DAMAGE;
                fighter.armHealth = Math.max(MIN_HEALTH_VALUE, fighter.armHealth - damage);
                bodyPart = "arm";
                severity = "MINOR";
            }
            case "Moderate Arm Injury" -> {
                damage = MODERATE_ARM_DAMAGE;
                fighter.armHealth = Math.max(MIN_HEALTH_VALUE, fighter.armHealth - damage);
                bodyPart = "arm";
                severity = "MODERATE";
            }
            case "Major Arm Injury" -> {
                damage = MAJOR_ARM_DAMAGE;
                fighter.armHealth = Math.max(MIN_HEALTH_VALUE, fighter.armHealth - damage);
                bodyPart = "arm";
                severity = "MAJOR";
            }

            // Body injuries
            case "Minor Body Injury" -> {
                damage = MINOR_BODY_DAMAGE;
                fighter.bodyHealth = Math.max(MIN_HEALTH_VALUE, fighter.bodyHealth - damage);
                bodyPart = "body";
                severity = "MINOR";
            }
            case "Moderate Body Injury" -> {
                damage = MODERATE_BODY_DAMAGE;
                fighter.bodyHealth = Math.max(MIN_HEALTH_VALUE, fighter.bodyHealth - damage);
                bodyPart = "body";
                severity = "MODERATE";
            }
            case "Major Body Injury" -> {
                damage = MAJOR_BODY_DAMAGE;
                fighter.bodyHealth = Math.max(MIN_HEALTH_VALUE, fighter.bodyHealth - damage);
                bodyPart = "body";
                severity = "MAJOR";
            }

            // Head injuries
            case "Minor Head Injury" -> {
                damage = MINOR_HEAD_DAMAGE;
                fighter.health = Math.max(MIN_HEALTH_VALUE, fighter.health - damage);
                bodyPart = "head";
                severity = "MINOR";
            }
            case "Moderate Head Injury" -> {
                damage = MODERATE_HEAD_DAMAGE;
                fighter.health = Math.max(MIN_HEALTH_VALUE, fighter.health - damage);
                bodyPart = "head";
                severity = "MODERATE";
            }
            case "Major Head Injury" -> {
                damage = MAJOR_HEAD_DAMAGE;
                fighter.health = Math.max(MIN_HEALTH_VALUE, fighter.health - damage);
                bodyPart = "head";
                severity = "MAJOR";
            }

            default -> {
                output.accept(fighter.name + " has unknown injury: " + injury);
                return;
            }
        }

        output.accept(fighter.name + " [" + severity + " " + bodyPart.toUpperCase() + " INJURY]: -" +
                damage + " " + bodyPart + " health");
    }

    // ========================================
    // UTILITY METHODS
    // ========================================

    private static String formatHeight(int inches) {
        int feet = inches / 12;
        int remainingInches = inches % 12;
        return feet + "'" + remainingInches + "\"";
    }
}