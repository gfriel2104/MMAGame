package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

public class Counters {
    static void attemptStrikeCounter(Fighter counterAttacker, Fighter originalAttacker) throws
            InterruptedException {
        // Step 1: Determine if defender wants to stay in clinch
        double relativeClinch = counterAttacker.clinchSkill - originalAttacker.clinchSkill;
        double retentionChance = 50 + (relativeClinch * 0.5);
        retentionChance = Math.max(10, Math.min(90, retentionChance));
        retentionChance *= (0.9 + Math.random() * 0.2);
        boolean wantsToClinch = RandomNumber.randomInt(100) <= retentionChance;

        // Step 2: Combine desire with wrestler tendency
        int counterRoll = RandomNumber.randomInt(100);
        // Step 1: Decide strike or grapple
        double strikeTendency = counterAttacker.aggressionTendency;  // or another metric
        double grappleTendency = 100 - strikeTendency;               // simplified
        boolean chooseStrike = RandomNumber.randomInt(100) <= strikeTendency;

        if (chooseStrike) {
            performCounterStrike(counterAttacker, originalAttacker);
        } else {
            // Step 2: Decide takedown vs clinch
            boolean attemptTakedown = GroundEngine.decideCounterTakedown(counterAttacker, originalAttacker);

            if (attemptTakedown) {
                GroundEngine.AttemptTakedown(counterAttacker, originalAttacker,
                        Math.min(1.0, counterAttacker.stamina / (double) counterAttacker.cardio));
            } else {
                performCounterClinch(counterAttacker, originalAttacker);
            }
        }

    }

    static void performCounterClinch(Fighter counterAttacker, Fighter originalAttacker) throws InterruptedException {
        // Attempt clinch as a counter
        double counterClinch = counterAttacker.clinchSkill * (0.6 + Math.random() * 0.8);
        double originalClinch = originalAttacker.clinchSkill * (0.6 + Math.random() * 0.8);

        if (counterClinch > originalClinch) {
            TakeTurn.isClinch = true;
            output.accept(counterAttacker.name + " successfully counter clinches " + originalAttacker.name + " as a counter!");
            // Optional: reduce stamina for being in clinch if desired
        } else {
            int staminaLoss = Math.max(1, (int) (5 * (100.0 / counterAttacker.cardio)));
            Stamina.reduceStamina(counterAttacker, staminaLoss, "for failed clinch counter");
            output.accept(counterAttacker.name + " fails to clinch " + originalAttacker.name + " as a counter!");
        }
    }

    static void performCounterStrike(Fighter attacker, Fighter defender) throws InterruptedException {
        int relevantSkill = RandomNumber.randomInt(100) < attacker.punchTendency ? attacker.punchSkill : attacker.kickSkill;

        double chance = (attacker.speed + relevantSkill) / 300.0;
        if (Math.random() < chance) {
            boolean isPunch = RandomNumber.randomInt(100) <= attacker.punchTendency;
            boolean targetHead = true;
            boolean isLegKick = false;

            if (isPunch) targetHead = RandomNumber.randomInt(100) <= attacker.headPunchTendency;
            else {
                boolean highKick = RandomNumber.randomInt(100) <= attacker.highKickTendency;
                if (!highKick) {
                    targetHead = false;
                    isLegKick = RandomNumber.randomInt(100) > attacker.bodyKickTendency;
                }
            }

            double staminaModifier = 1.0;
            if (attacker.stamina < attacker.cardio / 4) staminaModifier = 0.85;
            int attackSkill = (int) (isPunch ? attacker.punchSkill * staminaModifier : attacker.kickSkill * staminaModifier);
            int basePower = (int) ((attacker.strength) * staminaModifier + attackSkill);
            int damage = (int) (basePower * (0.2 + RandomNumber.randomInt(20) / 100.0) * 1.2); // COUNTER BONUS
            boolean fightEnding = false;
            defender.health -= damage;
            if (!targetHead && isPunch) defender.bodyHealth -= damage;
            if (!targetHead && !isPunch) {
                if (isLegKick) defender.legHealth -= damage;
                else defender.bodyHealth -= damage;
            }

            String flavour = isPunch
                    ? (targetHead ? "COUNTER STRIKE heavy head punch" : "COUNTER STRIKE body punch")
                    : (targetHead ? "COUNTER STRIKE head kick" : isLegKick ? "COUNTER STRIKE leg kick" : "COUNTER STRIKE body kick");

            Stamina.reduceStamina(attacker, 7, "for the landing a counter");
            Stamina.reduceStamina(defender, 6 + (targetHead ? 0 : 3), "from being being hit by a counter");

            output.accept(attacker.name + " " + flavour + " for " + damage + " damage!");

            // --- CUT MECHANIC ---
            if (targetHead) {
                if (!defender.isCut) {
                    int cutDamage = damage / 25;
                    defender.lacerationResistance -= cutDamage;
                    if (defender.lacerationResistance < 0) defender.lacerationResistance = 0;

                    int cutRoll = RandomNumber.randomInt(100);
                    if (cutRoll > defender.lacerationResistance) {
                        defender.isCut = true;
                        output.accept(defender.name + " has been CUT!");
                    }
                } else {
                    int cutDamage = damage / 10;
                    defender.cuts -= cutDamage;
                    if (defender.cuts < 0) defender.cuts = 0;

                    // <<< FIX: stoppage ONLY when cuts are actually reduced >>>
                    if (defender.cuts <= 0) {
                        output.accept(defender.name + " is bleeding badly!");
                        output.accept(attacker.name + " wins by Doctor's Stoppage! ===");
                        throw new Main.FightStoppedException();
                    }

                }
            }

            if (defender.health <= 0 || defender.bodyHealth <= 0 || defender.legHealth <= 0 || defender.cuts <= 0) {
                fightEnding = true;
            }

            if (fightEnding) {
                String fightEndingMessage = "";
                if (isPunch && targetHead)
                    fightEndingMessage = new Messages.FightEndingHeadPunch().getRandomMessage();
                else if (isPunch && !targetHead)
                    fightEndingMessage = new Messages.FightEndingBodyPunch().getRandomMessage();
                else if (!isPunch && targetHead)
                    fightEndingMessage = new Messages.FightEndingHeadKick().getRandomMessage();
                else if (!isPunch && !targetHead && !isLegKick)
                    fightEndingMessage = new Messages.FightEndingBodyKick().getRandomMessage();
                else if (!isPunch && isLegKick)
                    fightEndingMessage = new Messages.FightEndingLegKick().getRandomMessage();

                output.accept(attacker.name + " " + fightEndingMessage);
            }
        }
    }

    static boolean attemptCounterClinchBreak(Fighter defender, Fighter attacker, ClinchPosition clinchPosition) {
        double positionEscapeModifier;

        switch (clinchPosition) {
            case FIFTY_FIFTY:
                positionEscapeModifier = 1.0;
                break;
            case UNDERHOOKS:
                positionEscapeModifier = 0.7;
                break;
            case CAGE_CONTROL:
                positionEscapeModifier = 0.45;
                break;
            case BACK_CONTROL:
                positionEscapeModifier = 0.25;
                break;
            default:
                positionEscapeModifier = 1.0;
        }

        // Step 1: Check if defender actually wants to break
        double relativeClinch = defender.clinchSkill - attacker.clinchSkill;
        double retentionChance = 50 + (relativeClinch * 0.5);
        retentionChance = Math.max(10, Math.min(90, retentionChance));
        retentionChance *= (0.9 + Math.random() * 0.2);
        boolean defenderWantsToStay = RandomNumber.randomInt(100) <= retentionChance;

        if (defenderWantsToStay) {
            return false; // They prefer to stay, no break attempt
        }

        // Step 2: If they don’t want to stay, attempt to break based on power + variance
        double defenderPower =
                (defender.clinchSkill * 0.6 + defender.strength * 0.4)
                        * positionEscapeModifier
                        * (0.8 + Math.random() * 0.4);

        double attackerControl =
                (attacker.clinchSkill * 0.7 + attacker.strength * 0.3)
                        * (0.8 + Math.random() * 0.4);

        return defenderPower > attackerControl;
    }

    static boolean attemptCounterGroundStandup(Fighter defender, Fighter attacker, GroundPosition groundPosition) {
        double positionEscapeModifier;

        switch (groundPosition) {
            case FULL_GUARD:
                positionEscapeModifier = 0.5;
                break;
            case HALF_GUARD:
                positionEscapeModifier = 0.5;
                break;
            case SIDE_CONTROL:
                positionEscapeModifier = 0.25;
                break;
            case FULL_MOUNT:
                positionEscapeModifier = 0.1;
                break;
            case BACK_CONTROL:
                positionEscapeModifier = -0.1;
                break;
            default:
                positionEscapeModifier = 1.0;
        }

        // Step 1: Check if defender actually wants to stand up
        double relativeGrappling = defender.grapplingSkill - attacker.grapplingSkill;
        double retentionChance = 50 + (relativeGrappling * 0.5);
        retentionChance = Math.max(10, Math.min(90, retentionChance));
        retentionChance *= (0.9 + Math.random() * 0.2);
        boolean defenderWantsToStay = RandomNumber.randomInt(100) <= retentionChance;

        if (defenderWantsToStay) {
            return false; // They prefer to stay, no break attempt
        }

        // Step 2: If they don’t want to stay, attempt to break based on power + variance
        double defenderPower =
                (defender.grapplingSkill * 0.6 + defender.strength * 0.4)
                        * positionEscapeModifier
                        * (0.8 + Math.random() * 0.4);

        double attackerControl =
                (attacker.grapplingSkill * 0.7 + attacker.strength * 0.3)
                        * (0.8 + Math.random() * 0.4);

        return defenderPower > attackerControl;
    }

    static void attemptTakedownCounterStrike(Fighter defender, Fighter attacker)
            throws InterruptedException {

        double baseChance = 0.05; // submissions are relatively rare
        double skillFactor = defender.submissionSkill / 200.0;
        double staminaFactorChance = defender.stamina / (double) defender.cardio * 0.05;
        double opponentFactor = (attacker.submissionSkill / 200.0) + (attacker.stamina / (double) attacker.cardio * 0.05);

        double submissionChance = baseChance + skillFactor + staminaFactorChance - opponentFactor;

        // clamp between 5% and 30%
        submissionChance = Math.max(0.05, Math.min(0.3, submissionChance));

        if (RandomNumber.randomDouble() <= submissionChance) {
            // Fighter goes for submission
            output.accept(defender.name + " goes for a counter submission attempt!");
            SubmissionEngine.chooseSubmission(defender, attacker);
            boolean endTurn = true;
            return;
        } else {

            // Base chance for a counter knee
            double staminaFactor = defender.stamina / defender.cardio;
            // Rare version
            double counterChance =
                    5                     // base chance much lower
                            + (defender.kickSkill - attacker.takedownSkill) * 0.2  // smaller modifier
                            + (staminaFactor * 10);                               // smaller stamina influence

            counterChance = Math.max(1, Math.min(15, counterChance)); // max 15% chance

            if (RandomNumber.randomInt(100) > counterChance) {
                return; // No counter opportunity
            }

            // --- KNEE COUNTER ---
            double staminaModifier = 1.0;
            if (defender.stamina < defender.cardio / 4) staminaModifier = 0.8;

            int attackSkill = (int) (defender.kickSkill * staminaModifier);
            int basePower = (int) ((defender.strength * 1.3) + attackSkill);

            int damage = (int) (basePower * (0.35 + Math.random() * 0.35) * 1.6);

            attacker.health -= damage;

            Stamina.reduceStamina(defender, 10, "for landing a counter knee");
            Stamina.reduceStamina(attacker, 12, "from eating a counter knee");

            output.accept(defender.name +
                    " COUNTERS the takedown with a BRUTAL knee to the face for "
                    + damage + " damage!");

            // --- CUT LOGIC (HEAD STRIKE) ---
            if (!attacker.isCut) {
                int cutDamage = damage / 20;
                attacker.lacerationResistance -= cutDamage;
                if (attacker.lacerationResistance < 0)
                    attacker.lacerationResistance = 0;

                if (RandomNumber.randomInt(100) > attacker.lacerationResistance) {
                    attacker.isCut = true;
                    output.accept(attacker.name + " has been CUT by the knee!");
                }
            } else {
                attacker.cuts -= damage / 8;
                if (attacker.cuts <= 0) {
                    output.accept(attacker.name + " is bleeding badly!");
                    output.accept(defender.name + " wins by Doctor's Stoppage! ===");
                    throw new Main.FightStoppedException();
                }
            }

            // --- FIGHT END CHECK ---
            if (attacker.health <= 0) {
                output.accept(attacker.name + " has been KO’d!");
                output.accept(defender.name + " wins by KO/TKO! ===");
                throw new Main.FightStoppedException();
            }
        }
    }
}