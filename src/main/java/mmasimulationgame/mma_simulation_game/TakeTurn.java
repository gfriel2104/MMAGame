package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

// ---------- Turn Logic ----------
public class TakeTurn {
    static boolean isClinch = false;
    static ClinchPosition clinchPosition = ClinchPosition.FIFTY_FIFTY; // default starting position
    static Fighter clinchController = null;

    public static void takeTurn(Fighter attacker, Fighter defender,
                                Messages.MissedHeadPunchMessages missedHeadPunchMessages,
                                Messages.BlockedHeadPunchMessages blockedHeadPunchMessages,
                                Messages.MissedBodyPunchMessages missedBodyPunchMessages,
                                Messages.BlockedBodyPunchMessages blockedBodyPunchMessages,
                                Messages.MissedLegKickMessages missedLegKickMessages,
                                Messages.BlockedLegKickMessages blockedLegKickMessages,
                                Messages.MissedBodyKickMessages missedBodyKickMessages,
                                Messages.BlockedBodyKickMessages blockedBodyKickMessages,
                                Messages.MissedHeadKickMessages missedHeadKickMessages,
                                Messages.BlockedHeadKickMessages blockedHeadKickMessages,
                                Messages.LightBodyPunchMessages lightBodyPunchMessages,
                                Messages.HeavyBodyPunchMessages heavyBodyPunchMessages,
                                Messages.LightHeadPunchMessages lightHeadPunchMessages,
                                Messages.HeavyHeadPunchMessages heavyHeadPunchMessages,
                                Messages.LightLegKickMessages lightLegKickMessages,
                                Messages.HeavyLegKickMessages heavyLegKickMessages,
                                Messages.LightBodyKickMessages lightBodyKickMessages,
                                Messages.HeavyBodyKickMessages heavyBodyKickMessages,
                                Messages.LightHeadKickMessages lightHeadKickMessages,
                                Messages.HeavyHeadKickMessages heavyHeadKickMessages,
                                Messages.RecoveredMessages recoveredMessages,
                                double deltaTime) throws InterruptedException {
        boolean fightEnding = false;

        if (attacker.isCut) {
            attacker.cuts--;
        }
        else if (defender.isCut) {
            defender.cuts--;
        }

        // --- Original takeTurn logic as in your current code ---
        int accuracyCheck = RandomNumber.randomInt(100);
        int defenseCheck = RandomNumber.randomInt(100);
        int criticalCheck = RandomNumber.randomInt(100);
        int ultraCriticalCheck = RandomNumber.randomInt(100);

        double staminaRatio = attacker.stamina / (double) attacker.cardio;
        double staminaFactor = 1 + Math.pow(1 - staminaRatio, 2); //

        if (staminaRatio < 0.5) {
            staminaFactor += 0.5 * (0.5 - staminaRatio) / 0.5;
        }
        int modifiedWrestleTendency = (int) Math.min(100, attacker.wrestleTendency * staminaFactor);

        // At the start of attacker turn
        if (!isClinch) {
            int wrestleRoll = RandomNumber.randomInt(100);
            if (wrestleRoll <= modifiedWrestleTendency) {
                double attackerClinch = attacker.clinchSkill * (0.6 + Math.random() * 0.8);
                double defenderClinch = defender.clinchSkill * (0.6 + Math.random() * 0.8);

                if (attackerClinch > defenderClinch) {
                    output.accept(attacker.name + " clinches " + defender.name + " successfully!");
                    isClinch = true;
                    clinchPosition = ClinchPosition.FIFTY_FIFTY;
                    clinchController = null;
                    return;
                } else {
                    output.accept(attacker.name + " fails to clinch " + defender.name + "!");
                    int staminaLoss = Math.max(1, (int) (5 * (100.0 / attacker.cardio)));
                    Stamina.reduceStamina(attacker, staminaLoss, "for failed clinch");
                    Counters.attemptCounter(defender, attacker);
                    return;
                }
            }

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
            int modifiedDefense = (int) (defender.defense * (defender.stamina < defender.cardio / 4 ? 0.85 : 1.0));

            if (attacker.rockedTurns > 0) attackSkill *= 0.6;
            if (defender.rockedTurns > 0) basePower *= 1.25;

            boolean hit = accuracyCheck <= attackSkill;
            if (!hit) {
                output.accept(attacker.name + " " +
                        (isPunch
                                ? (targetHead ? missedHeadPunchMessages.getRandomMessage() : missedBodyPunchMessages.getRandomMessage())
                                : (targetHead ? missedHeadKickMessages.getRandomMessage()
                                : isLegKick ? missedLegKickMessages.getRandomMessage()
                                : missedBodyKickMessages.getRandomMessage())
                        ));
                Stamina.reduceStamina(attacker, 5, "for missing");
                Counters.attemptCounter(defender, attacker);
                return;
            }

            int blockThreshold = modifiedDefense - (attackSkill / 4);
            if (blockThreshold > 0 && defenseCheck <= blockThreshold) {
                output.accept(defender.name + " " +
                        (isPunch
                                ? (targetHead ? blockedHeadPunchMessages.getRandomMessage() : blockedBodyPunchMessages.getRandomMessage())
                                : (targetHead ? blockedHeadKickMessages.getRandomMessage()
                                : isLegKick ? blockedLegKickMessages.getRandomMessage()
                                : blockedBodyKickMessages.getRandomMessage())
                        ));

                Stamina.reduceStamina(attacker, 3, "for blocked attack");
                Stamina.reduceStamina(defender, 2, "for defending");
                if (!isPunch && isLegKick) {
                    int selfDamage = RandomNumber.randomInt(50);
                    attacker.legHealth -= selfDamage;
                    output.accept(attacker.name + " takes " + selfDamage + " damage to their leg from the check!");
                }
                return;
            }

            boolean crit = criticalCheck <= attackSkill / 10;
            boolean ultraCrit = false;
            if (crit && targetHead) {
                int ultraChance = defender.rockedTurns > 0 ? 12 : 3;
                ultraCrit = ultraCriticalCheck <= ultraChance;
            }

            int damage;

            if (ultraCrit) {
                damage = 700 + RandomNumber.randomInt(600);
                defender.health -= damage;
                defender.rockedTurns = 6;
                output.accept(attacker.name + " lands an ULTRA CRITICAL on " +
                        defender.name + " for " + damage + "!");
                output.accept(defender.name + " is OUT ON THEIR FEET!");
            } else {
                damage = crit
                        ? 100 + RandomNumber.randomInt(300)
                        : (int) (basePower * (0.2 + RandomNumber.randomInt(20) / 100.0));

                defender.health -= damage;
                if (!targetHead && isPunch) defender.bodyHealth -= damage;
                if (!targetHead && !isPunch) {
                    if (isLegKick) defender.legHealth -= damage;
                    else defender.bodyHealth -= damage;
                }

                String flavour =
                        isPunch
                                ? (targetHead
                                ? (crit ? heavyHeadPunchMessages.getRandomMessage() : lightHeadPunchMessages.getRandomMessage())
                                : (crit ? heavyBodyPunchMessages.getRandomMessage() : lightBodyPunchMessages.getRandomMessage()))
                                : (targetHead
                                ? (crit ? heavyHeadKickMessages.getRandomMessage() : lightHeadKickMessages.getRandomMessage())
                                : isLegKick
                                ? (crit ? heavyLegKickMessages.getRandomMessage() : lightLegKickMessages.getRandomMessage())
                                : (crit ? heavyBodyKickMessages.getRandomMessage() : lightBodyKickMessages.getRandomMessage()));

                output.accept(attacker.name + flavour + " on " +
                        defender.name + " for " + damage + "!");

                if (crit) Stamina.reduceStamina(attacker, 15, "for heavy strike");
                else Stamina.reduceStamina(attacker, 7, "for attacking");
                Stamina.reduceStamina(defender, 6 + (targetHead ? 0 : 3), "for being hit");

                if (!ultraCrit && targetHead && defender.rockedTurns == 0 &&
                        RandomNumber.randomInt(1000) <= (basePower - modifiedDefense)) {
                    defender.rockedTurns = 5;
                    output.accept(defender.name + " is ROCKED!");
                }

                if (attacker.rockedTurns > 0 && --attacker.rockedTurns == 0)
                    output.accept(attacker.name + " " + recoveredMessages.getRandomMessage());
                if (defender.rockedTurns > 0 && --defender.rockedTurns == 0)
                    output.accept(defender.name + " " + recoveredMessages.getRandomMessage());

                if (defender.health <= 0 || defender.bodyHealth <= 0 || defender.legHealth <= 0 || defender.cuts <= 0)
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
        } else {
            // -----------------------------
            // CLINCH TURN LOGIC
            // -----------------------------
            int clinchStaminaLossAttacker =
                    Math.max(2, (int) ((10.0 / attacker.clinchSkill + 5.0 / attacker.cardio)));
            int clinchStaminaLossDefender =
                    Math.max(2, (int) ((10.0 / defender.clinchSkill + 5.0 / defender.cardio)));

            double dominantReduction = 1.0;
            double disadvantagedIncrease = 1.0;

            if (clinchController == attacker) {
                switch (clinchPosition) {
                    case CAGE_CONTROL:
                        dominantReduction = 0.75;
                        disadvantagedIncrease = 1.4;
                        break;
                    case BACK_CONTROL:
                        dominantReduction = 0.6;
                        disadvantagedIncrease = 1.8;
                        break;
                }
            }

            Stamina.reduceStamina(attacker,
                    (int) (clinchStaminaLossAttacker * dominantReduction),
                    "for controlling clinch");

            Stamina.reduceStamina(defender,
                    (int) (clinchStaminaLossDefender * disadvantagedIncrease),
                    "for being controlled in clinch");

            Stamina.reduceStamina(defender, clinchStaminaLossDefender, "for being in clinch");

            // -----------------------------
            // POSITONAL PENALTIES
            // -----------------------------
            Fighter disadvantaged = (clinchController == attacker) ? defender :
                    (clinchController == defender) ? attacker : null;

            double cardioMultiplier = 1.0; // extra stamina penalty
            double damageMultiplier = 1.0; // extra damage taken

            if (disadvantaged != null) {
                switch (clinchPosition) {
                    case FIFTY_FIFTY:
                        cardioMultiplier = 1.0;
                        damageMultiplier = 1.0;
                        break;
                    case UNDERHOOKS:
                        cardioMultiplier = 1.05;
                        damageMultiplier = 1.05;
                        break;
                    case CAGE_CONTROL:
                        cardioMultiplier = 1.15;
                        damageMultiplier = 1.15;
                        break;
                    case BACK_CONTROL:
                        cardioMultiplier = 1.25;
                        damageMultiplier = 1.25;
                        break;
                }

                int baseStaminaLossDisadvantaged =
                        Math.max(2, (int) ((10.0 / disadvantaged.clinchSkill + 5.0 / disadvantaged.cardio)));
                int penalizedStaminaLoss = (int) (baseStaminaLossDisadvantaged * cardioMultiplier);
                Stamina.reduceStamina(disadvantaged, penalizedStaminaLoss,
                        "for being in disadvantaged clinch position");
            }

            // -----------------------------
            // CONTROL RETENTION CHECK (with positional modifiers)
            // -----------------------------
            double relativeClinch = attacker.clinchSkill - defender.clinchSkill;

            double positionModifier = 0;
            if (clinchController == attacker) { // Attacker has control, defender trying to break
                switch (clinchPosition) {
                    case FIFTY_FIFTY:
                        positionModifier = 0;
                        break;
                    case UNDERHOOKS:
                        positionModifier = -10;
                        break;
                    case CAGE_CONTROL:
                        positionModifier = -25;
                        break;
                    case BACK_CONTROL:
                        positionModifier = -40;
                        break;
                }
            } else if (clinchController == defender) { // Defender has control, attacker trying to break
                switch (clinchPosition) {
                    case FIFTY_FIFTY:
                        positionModifier = 0;
                        break;
                    case UNDERHOOKS:
                        positionModifier = 10;
                        break;
                    case CAGE_CONTROL:
                        positionModifier = 25;
                        break;
                    case BACK_CONTROL:
                        positionModifier = 40;
                        break;
                }
            }

            double baseRetention = 55;

// Position base advantage
            switch (clinchPosition) {
                case FIFTY_FIFTY:
                    baseRetention = 55;
                    break;
                case UNDERHOOKS:
                    baseRetention = 65;
                    break;
                case CAGE_CONTROL:
                    baseRetention = 75;
                    break;
                case BACK_CONTROL:
                    baseRetention = 85;
                    break;
            }

            // Relative skill scaling (still symmetric)
            double skillComponent = relativeClinch * 0.6;

            // Final chance
            double retentionChance = baseRetention + skillComponent;

            // Clamp
            retentionChance = Math.max(10, Math.min(98, retentionChance));

            // Noise
            retentionChance *= (0.9 + Math.random() * 0.15);

            retentionChance *= (0.9 + Math.random() * 0.2);

            double escapeRoll = RandomNumber.randomDouble(); // 0.0–1.0

            // Convert retentionChance to 0–1
            double stayProb = retentionChance / 100.0;

            // Nonlinear punishment for dominant positions
            switch (clinchPosition) {
                case UNDERHOOKS:
                    stayProb = Math.pow(stayProb, 1.1);
                    break;
                case CAGE_CONTROL:
                    stayProb = Math.pow(stayProb, 1.3);
                    break;
                case BACK_CONTROL:
                    stayProb = Math.pow(stayProb, 1.7);
                    break;
            }

            // Final decision
            boolean controllerStays;

            if (clinchController == attacker) {
                controllerStays = escapeRoll <= stayProb;
            } else if (clinchController == defender) {
                controllerStays = escapeRoll > stayProb; // defender tries to keep control
            } else {
                controllerStays = escapeRoll <= 0.5; // neutral clinch
            }


            double minFailureChance = 0.0;

            switch (clinchPosition) {
                case UNDERHOOKS: minFailureChance = 0.15; break;
                case CAGE_CONTROL: minFailureChance = 0.30; break;
                case BACK_CONTROL: minFailureChance = 0.45; break;
            }

            if (RandomNumber.randomDouble() < minFailureChance) {
                controllerStays = true;
            }

            if (!controllerStays) {
                double attackerPower =
                        (attacker.clinchSkill * 0.7 + attacker.strength * 0.3)
                                * (0.8 + Math.random() * 0.4);
                double defenderPower =
                        (defender.clinchSkill * 0.7 + defender.strength * 0.3)
                                * (0.8 + Math.random() * 0.4);

                if (attackerPower > defenderPower) {
                    output.accept(attacker.name + " breaks the clinch!");
                    isClinch = false;
                    return;
                } else {
                    Stamina.reduceStamina(attacker, 3, "for failing to disengage");
                    return;
                }
            }

            // -----------------------------
            // DECIDE ACTION
            // -----------------------------
            boolean clinchStrike = RandomNumber.randomInt(100) <= attacker.aggressionTendency;

            if (clinchStrike) {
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

                double staminaModifier = 1.0;
                if (attacker.stamina < attacker.cardio / 4) staminaModifier = 0.85;

                int attackSkill = isPunch
                        ? (int) (attacker.punchSkill)
                        : (int) (attacker.kickSkill);

                double defenderBlock =
                        (defender.clinchSkill * 0.6 + defender.defense * 0.4)
                                * (0.8 + Math.random() * 0.4);

                double attackerPressure =
                        (attacker.clinchSkill * 0.5 + attacker.strength * 0.3 + attackSkill * 0.2)
                                * (0.8 + Math.random() * 0.4);

                boolean blocked = defenderBlock > attackerPressure * 0.95;

                if (blocked) {
                    output.accept(defender.name + " blocks the clinch strike!");
                    Stamina.reduceStamina(attacker, 3, "for blocked clinch strike");
                    Stamina.reduceStamina(defender, 2, "for defending in the clinch");

                    double counterEscapePenalty = 1.0;

                    switch (clinchPosition) {
                        case UNDERHOOKS: counterEscapePenalty = 0.75; break;
                        case CAGE_CONTROL: counterEscapePenalty = 0.45; break;
                        case BACK_CONTROL: counterEscapePenalty = 0.25; break;
                    }

                    boolean breakClinch = Counters.attemptClinchBreak(
                            defender,
                            attacker,
                            TakeTurn.clinchPosition
                    );

                    if (breakClinch) {
                        output.accept(defender.name + " uses the opening to break the clinch!");
                        TakeTurn.isClinch = false;
                    } else {
                        Stamina.reduceStamina(defender, 2, "for failing to disengage from the clinch");
                    }
                    return;
                }

                int basePower = (int) ((attacker.strength * 0.7 + attackSkill * 0.3) * staminaModifier);
                if (disadvantaged == defender) basePower = (int) (basePower * damageMultiplier);
                int damage = (int) (basePower * (0.15 + RandomNumber.randomInt(15) / 100.0));
                boolean heavy = damage > basePower * 0.22;

                boolean crit = RandomNumber.randomInt(100) <= attackSkill / 10;
                boolean ultraCrit = false;
                if (crit && targetHead) {
                    int ultraChance = defender.rockedTurns > 0 ? 12 : 3;
                    ultraCrit = RandomNumber.randomInt(100) <= ultraChance;
                }

                if (ultraCrit) {
                    damage = 700 + RandomNumber.randomInt(600);
                    defender.health -= damage;
                    defender.rockedTurns = 6;
                    output.accept(attacker.name + " lands an ULTRA CRITICAL on " + defender.name + " for " + damage + "!");
                    output.accept(defender.name + " is OUT ON THEIR FEET!");
                } else if (crit) {
                    damage = (int) (basePower * (0.3 + RandomNumber.randomInt(40) / 100.0));
                }

                if (targetHead) defender.health -= damage;
                else if (isLegKick) defender.legHealth -= damage;
                else defender.bodyHealth -= damage;

                if (isPunch) {
                    String punchTarget = targetHead ? "head" : "body";
                    output.accept(attacker.name + " lands a " +
                            (heavy ? "heavy" : "short") + " " + punchTarget + " punch in the clinch for " +
                            damage + " damage!");
                } else {
                    String kneeTarget = targetHead ? "head" : isLegKick ? "leg" : "body";
                    output.accept(attacker.name + " drives a " +
                            (heavy ? "brutal" : "short") + " knee to the " + kneeTarget + " for " + damage + " damage!");
                }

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
                        if (defender.cuts <= 0) {
                            output.accept(defender.name + " is bleeding badly!");
                            output.accept(attacker.name + " wins by Doctor's Stoppage! ===");
                            throw new Main.FightStoppedException();
                        }
                    }
                }

                int attackerStaminaLoss = Math.max(3, damage / 3);
                Stamina.reduceStamina(attacker, attackerStaminaLoss, "for clinch striking");
                int defenderStaminaLoss = Math.max(4, damage / 2);
                Stamina.reduceStamina(defender, defenderStaminaLoss, "from clinch strikes");

                if (defender.health <= 0 || defender.bodyHealth <= 0 || defender.legHealth <= 0 || defender.cuts <= 0) {
                    output.accept(attacker.name + " finishes the fight!");
                    fightEnding = true;
                }

            } else {
                // -----------------------------
                // POSITIONAL WORK
                // -----------------------------
                output.accept(attacker.name + " works for position in the clinch.");
                staminaFactor = attacker.stamina / (double) attacker.cardio;
                double advanceIntent =
                        0.5 * attacker.grapplingSkill / 100.0 +
                                0.3 * attacker.aggressionTendency / 100.0 +
                                0.2 * staminaFactor +
                                0.1 * Math.max(0, relativeClinch) / 50.0;

                advanceIntent = Math.min(0.9, Math.max(0.1, advanceIntent));
                boolean wantsToAdvance = RandomNumber.randomDouble() <= advanceIntent;

                if (!wantsToAdvance) {
                    output.accept(attacker.name + " stalls and maintains position.");
                    Stamina.reduceStamina(attacker, 1, "for holding clinch");
                    Stamina.reduceStamina(defender, 1, "for defending clinch");
                    return;
                }

                // -----------------------------
                // POWER VS RESISTANCE CHECK
                // -----------------------------
                double attackerPower =
                        (attacker.clinchSkill * 0.4 +
                                attacker.grapplingSkill * 0.4 +
                                attacker.strength * 0.2)
                                * (0.8 + Math.random() * 0.4);

                double defenderResistance =
                        (defender.clinchSkill * 0.5 +
                                defender.grapplingSkill * 0.3 +
                                defender.strength * 0.2)
                                * (0.8 + Math.random() * 0.4);

                if (attackerPower <= defenderResistance) {
                    output.accept(defender.name + " shuts down the advance attempt.");
                    Stamina.reduceStamina(attacker, 2, "for failed clinch advance");
                    Stamina.reduceStamina(defender, 1, "for defending position");
                    return;
                }

                // -----------------------------
                // SUCCESSFUL POSITION CHANGE
                // -----------------------------
                boolean attackerHasControl = (clinchController == attacker);
                boolean defenderHasControl = (clinchController == defender);

                if (clinchPosition == ClinchPosition.FIFTY_FIFTY) {
                    clinchController = attacker;
                    clinchPosition = ClinchPosition.UNDERHOOKS;
                    output.accept(attacker.name + " secures underhooks!");

                } else if (attackerHasControl) {
                    switch (clinchPosition) {
                        case UNDERHOOKS:
                            clinchPosition = ClinchPosition.CAGE_CONTROL;
                            output.accept(attacker.name + " drives " + defender.name + " into the cage!");
                            break;

                        case CAGE_CONTROL:
                            clinchPosition = ClinchPosition.BACK_CONTROL;
                            output.accept(attacker.name + " takes the back in the clinch!");
                            break;

                        case BACK_CONTROL:
                            output.accept(attacker.name + " tightens control from the back.");
                            break;
                    }

                } else if (defenderHasControl) {
                    switch (clinchPosition) {
                        case BACK_CONTROL:
                            clinchPosition = ClinchPosition.CAGE_CONTROL;
                            output.accept(attacker.name + " turns into " + defender.name + " against the cage!");
                            break;

                        case CAGE_CONTROL:
                            clinchPosition = ClinchPosition.UNDERHOOKS;
                            output.accept(attacker.name + " works off the cage!");
                            break;

                        case UNDERHOOKS:
                            clinchPosition = ClinchPosition.FIFTY_FIFTY;
                            clinchController = null;
                            output.accept(attacker.name + " breaks free from the underhooks!");
                            break;
                    }
                }

                Stamina.reduceStamina(attacker, 2 + RandomNumber.randomInt(3), "for advancing clinch position");
                Stamina.reduceStamina(defender, 2 + RandomNumber.randomInt(3), "for defending clinch position");
            }
        }

        // -----------------------------
        // END OF TURN: CLINCH CONTROL TIME ACCUMULATION
        // -----------------------------
        // Use deltaTime passed from Main
        if (isClinch && clinchController != null) {
            double posMultiplier = 1.0;
            switch (clinchPosition) {
                case FIFTY_FIFTY:
                    posMultiplier = 1.0;
                    break;
                case UNDERHOOKS:
                    posMultiplier = 1.4;
                    break;
                case CAGE_CONTROL:
                    posMultiplier = 1.9;
                    break;
                case BACK_CONTROL:
                    posMultiplier = 2.6;
                    break;
            }

            if (clinchController == attacker) {
                attacker.controlTime += deltaTime * posMultiplier;
            } else if (clinchController == defender) {
                defender.controlTime += deltaTime * posMultiplier;
            }
        }
    }

    // --- Custom exception for fight stoppage ---
    public static class FightStoppedException extends Exception {
    }
}
