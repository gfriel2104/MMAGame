package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

// ---------- Turn Logic ----------
public class TakeTurn {
    static boolean isClinch = false;
    static ClinchPosition clinchPosition = ClinchPosition.FIFTY_FIFTY; // default starting position
    static Fighter clinchController = null;
    static boolean isGround = false;
    static GroundPosition groundPosition = GroundPosition.FULL_GUARD; // default starting position
    static Fighter groundController = null; // fighter in dominant ground position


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

        // FIGHTER BLEEDING
        if (attacker.isCut) {
            attacker.cuts--;
        } else if (defender.isCut) {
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
        if (!isClinch && !isGround) {
            //DECIDE IF CLINCH OR TAKEDOWN
            int wrestleRoll = RandomNumber.randomInt(100);
            if (wrestleRoll <= modifiedWrestleTendency) {
                // Determine stamina factor modifier
                staminaFactor = 0.5 + (attacker.stamina / (double) attacker.cardio) * 0.5; // scales 0.5-1.0

                // Effective skill scores
                double effectiveTakedown = attacker.takedownSkill * staminaFactor;
                double effectiveClinch = attacker.clinchSkill * staminaFactor;

                if (effectiveTakedown > effectiveClinch) {
                    // --- TAKEDOWN ATTEMPT LOGIC ---
                    // Attacker power: takedownSkill + strength, scaled by stamina
                    double attackPower = (attacker.takedownSkill * 0.7 + attacker.strength * 0.3) * staminaFactor;
                    attackPower *= 0.95 + Math.random() * 0.1; // add randomness

                    // Defender block power: takedownDefSkill + strength, scaled by stamina
                    double defenderStaminaFactor = Math.min(1.0, defender.stamina / (double) defender.cardio);
                    double defensePower = (defender.takedownDefSkill * 0.6 + defender.strength * 0.4) * defenderStaminaFactor;
                    defensePower *= 0.95 + Math.random() * 0.1;

                    // Roll outcome
                    double successChance = attackPower / (attackPower + defensePower);  // ratio 0-1
                    if (RandomNumber.randomDouble() <= successChance) {
                        // Successful takedown
                        output.accept(attacker.name + " takes " + defender.name + " down successfully!");
                        isGround = true;
                        groundPosition = GroundPosition.FULL_GUARD; // always start from FULL GUARD
                        groundController = attacker; // attacker is dominant

                        // Clear clinch state
                        isClinch = false;
                        clinchPosition = ClinchPosition.FIFTY_FIFTY;
                        clinchController = null;

                        // Stamina reduction
                        Stamina.reduceStamina(attacker, 10 + RandomNumber.randomInt(5), "for successful takedown");
                        Stamina.reduceStamina(defender, 10 + RandomNumber.randomInt(5), "for being taken down");
                        return; // skip rest of takeTurn for this action
                    } else {
                        output.accept(defender.name + " blocks the takedown attempt by " + attacker.name + "!");

                        if (!isGround) {
                            // Attempt to convert failed shot into clinch
                            if (resolveFailedTakedownToClinch(attacker, defender)) {

                                output.accept(attacker.name + " keeps hold and forces a clinch!");

                                isClinch = true;
                                isGround = false;
                                clinchPosition = ClinchPosition.FIFTY_FIFTY;

                                // Decide who controls the clinch
                                double attackerControl =
                                        attacker.clinchSkill * (0.8 + Math.random() * 0.4);
                                double defenderControl =
                                        defender.clinchSkill * (0.8 + Math.random() * 0.4);

                                clinchController =
                                        attackerControl > defenderControl ? attacker : defender;

                                // Scramble stamina tax
                                Stamina.reduceStamina(attacker, 6 + RandomNumber.randomInt(4), "for chaining into clinch");
                                Stamina.reduceStamina(defender, 6 + RandomNumber.randomInt(4), "for defending takedown scramble");

                                return;
                            }
                        }

                        // Otherwise: clean defense → counter window
                        Counters.attemptTakedownCounter(defender, attacker);

                        // Stamina reduction
                        Stamina.reduceStamina(attacker, 15 + RandomNumber.randomInt(5), "for failed takedown");
                        Stamina.reduceStamina(defender, 6 + RandomNumber.randomInt(4), "for defending takedown");

                        return;
                    }

                } else {
                    // Attempt clinch (existing logic)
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
            } else {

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
                    return;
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
        } else if (isClinch) {
            // -----------------------------
            // CLINCH TURN LOGIC
            // -----------------------------
            boolean endTurn = false;
            isGround = false;

            // compute relative clinch for both retention and positional work
            double relativeClinch = attacker.clinchSkill - defender.clinchSkill;
            if (clinchController == attacker) relativeClinch = attacker.clinchSkill - defender.clinchSkill;
            else if (clinchController == defender) relativeClinch = defender.clinchSkill - attacker.clinchSkill;


            // Stamina drain for controlling / being controlled
            int clinchStaminaLossAttacker = Math.max(2, (int) ((10.0 / attacker.clinchSkill + 5.0 / attacker.cardio)));
            int clinchStaminaLossDefender = Math.max(2, (int) ((10.0 / defender.clinchSkill + 5.0 / defender.cardio)));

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

            // Apply stamina drain (not an action)
            Stamina.reduceStamina(attacker, (int) (clinchStaminaLossAttacker * dominantReduction), "for controlling clinch");
            Stamina.reduceStamina(defender, (int) (clinchStaminaLossDefender * disadvantagedIncrease), "for being controlled in clinch");


            // Positional penalty for disadvantaged fighter
            Fighter disadvantaged = (clinchController == attacker) ? defender :
                    (clinchController == defender) ? attacker : null;

            if (disadvantaged != null) {
                double cardioMultiplier = 1.0;
                double damageMultiplier = 1.0;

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

                int baseStaminaLossDisadvantaged = Math.max(2, (int) ((10.0 / disadvantaged.clinchSkill + 5.0 / disadvantaged.cardio)));
                int penalizedStaminaLoss = (int) (baseStaminaLossDisadvantaged * cardioMultiplier);
                Stamina.reduceStamina(disadvantaged, penalizedStaminaLoss, "for being in disadvantaged clinch position");
            }

            // -----------------------------
            // CONTROL RETENTION / BREAK CLINCH
            // -----------------------------
            if (clinchController != null && !endTurn) {
                relativeClinch =
                        (clinchController == attacker)
                                ? attacker.clinchSkill - defender.clinchSkill
                                : (clinchController == defender)
                                ? defender.clinchSkill - attacker.clinchSkill
                                : attacker.clinchSkill - defender.clinchSkill;

                double positionModifier = 0;
                if (clinchController == attacker) {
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
                } else if (clinchController == defender) {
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

                double baseRetention = switch (clinchPosition) {
                    case FIFTY_FIFTY -> 55;
                    case UNDERHOOKS -> 65;
                    case CAGE_CONTROL -> 75;
                    case BACK_CONTROL -> 85;
                };

                double skillComponent = relativeClinch * 0.6;
                double retentionChance = baseRetention + skillComponent + positionModifier;
                retentionChance = Math.max(10, Math.min(98, retentionChance));
                retentionChance *= (0.9 + Math.random() * 0.15);
                retentionChance *= (0.9 + Math.random() * 0.2);

                double escapeRoll = RandomNumber.randomDouble();
                double stayProb = retentionChance / 100.0;

                // Nonlinear punishment for dominant positions
                switch (clinchPosition) {
                    case UNDERHOOKS -> stayProb = Math.pow(stayProb, 1.1);
                    case CAGE_CONTROL -> stayProb = Math.pow(stayProb, 1.3);
                    case BACK_CONTROL -> stayProb = Math.pow(stayProb, 1.7);
                }

                boolean controllerStays;
                if (clinchController == attacker) controllerStays = escapeRoll <= stayProb;
                else if (clinchController == defender) controllerStays = escapeRoll > stayProb;
                else controllerStays = escapeRoll <= 0.5;

                double minFailureChance = switch (clinchPosition) {
                    case UNDERHOOKS -> 0.15;
                    case CAGE_CONTROL -> 0.30;
                    case BACK_CONTROL -> 0.45;
                    default -> 0.0;
                };

                if (RandomNumber.randomDouble() < minFailureChance) controllerStays = true;

                if (!controllerStays && !endTurn) {
                    double attackerPower = (attacker.clinchSkill * 0.7 + attacker.strength * 0.3) * (0.8 + Math.random() * 0.4);
                    double defenderPower = (defender.clinchSkill * 0.7 + defender.strength * 0.3) * (0.8 + Math.random() * 0.4);

                    if (attackerPower > defenderPower) {
                        output.accept(attacker.name + " breaks the clinch!");
                        isClinch = false;
                        endTurn = true;
                    } else {
                        Stamina.reduceStamina(attacker, 3, "for failing to disengage");
                    }

                    endTurn = true; // only one action per clinch turn
                }
            }

            // -----------------------------
            // DECIDE CLINCH ACTION (strike or positional work)
            // -----------------------------
            if (!endTurn && isClinch) {

                boolean clinchStrike = RandomNumber.randomInt(100) <= attacker.aggressionTendency;

                if (clinchStrike) {
                    // -----------------------------
                    // CLINCH STRIKE
                    // -----------------------------
                    boolean isPunch = RandomNumber.randomInt(100) <= attacker.punchTendency;
                    boolean targetHead = false;
                    boolean isLegKick = false;

                    if (isPunch) targetHead = RandomNumber.randomInt(100) <= attacker.headPunchTendency;
                    else {
                        boolean highKnee = RandomNumber.randomInt(100) <= attacker.highKickTendency;
                        if (highKnee) targetHead = true;
                        else {
                            boolean bodyKnee = RandomNumber.randomInt(100) <= attacker.bodyKickTendency;
                            if (bodyKnee) targetHead = false;
                            else isLegKick = true;
                        }
                    }

                    double staminaModifier = (attacker.stamina < attacker.cardio / 4) ? 0.85 : 1.0;
                    int attackSkill = isPunch ? attacker.punchSkill : attacker.kickSkill;

                    double defenderBlock = (defender.clinchSkill * 0.6 + defender.defense * 0.4) * (0.8 + Math.random() * 0.4);
                    double attackerPressure = (attacker.clinchSkill * 0.5 + attacker.strength * 0.3 + attackSkill * 0.2) * (0.8 + Math.random() * 0.4);

                    boolean blocked = defenderBlock > attackerPressure * 0.95;
                    if (blocked) {
                        output.accept(defender.name + " blocks the clinch strike!");
                        Stamina.reduceStamina(attacker, 3, "for blocked clinch strike");
                        Stamina.reduceStamina(defender, 2, "for defending in the clinch");

                        boolean breakClinch = Counters.attemptClinchBreak(defender, attacker, clinchPosition);
                        if (breakClinch) {
                            output.accept(defender.name + " uses the opening to break the clinch!");
                            isClinch = false;
                            endTurn = true;
                        } else {
                            Stamina.reduceStamina(defender, 2, "for failing to disengage from the clinch");
                        }
                        endTurn = true;
                    } else {
                        int basePower = (int) ((attacker.strength * 0.7 + attackSkill * 0.3) * staminaModifier);
                        if ((clinchController != null && clinchController != attacker))
                            basePower *= 1.15; // disadvantaged
                        int damage = (int) (basePower * (0.15 + RandomNumber.randomInt(15) / 100.0));
                        boolean heavy = damage > basePower * 0.22;

                        boolean crit = RandomNumber.randomInt(100) <= attackSkill / 10;
                        boolean ultraCrit = false;
                        if (crit && targetHead)
                            ultraCrit = RandomNumber.randomInt(100) <= (defender.rockedTurns > 0 ? 12 : 3);

                        if (ultraCrit) {
                            damage = 700 + RandomNumber.randomInt(600);
                            defender.health -= damage;
                            defender.rockedTurns = 6;
                            output.accept(attacker.name + " lands an ULTRA CRITICAL on " + defender.name + " for " + damage + "!");
                            output.accept(defender.name + " is OUT ON THEIR FEET!");
                        } else if (crit) damage = (int) (basePower * (0.3 + RandomNumber.randomInt(40) / 100.0));

                        if (targetHead) defender.health -= damage;
                        else if (isLegKick) defender.legHealth -= damage;
                        else defender.bodyHealth -= damage;

                        String actionText;
                        if (isPunch)
                            actionText = attacker.name + " lands a " + (heavy ? "heavy" : "short") + " " + (targetHead ? "head" : "body") + " punch in the clinch for " + damage + " damage!";
                        else
                            actionText = attacker.name + " drives a " + (heavy ? "brutal" : "short") + " knee to the " + (targetHead ? "head" : isLegKick ? "leg" : "body") + " for " + damage + " damage!";
                        output.accept(actionText);

                        Stamina.reduceStamina(attacker, Math.max(3, damage / 3), "for clinch striking");
                        Stamina.reduceStamina(defender, Math.max(4, damage / 2), "from clinch strikes");

                        endTurn = true; // action completed
                    }
                }

                // -----------------------------
                // POSITIONAL WORK (only if no strike was done)
                // -----------------------------
                if (!endTurn) {
                    boolean attackerHasControl = (clinchController == attacker);
                    boolean defenderHasControl = (clinchController == defender);

                    staminaFactor = attacker.stamina / (double) attacker.cardio;

                    // Determine intent
                    double breakIntent = 0.35 * staminaFactor + 0.35 * Math.max(0, -relativeClinch) / 50.0 + 0.30 * (clinchPosition == ClinchPosition.BACK_CONTROL ? 1.0 : 0.0);
                    double improveIntent = 0.45 * attacker.grapplingSkill / 100.0 + 0.25 * attacker.clinchSkill / 100.0 + 0.20 * staminaFactor + 0.10 * (clinchPosition == ClinchPosition.BACK_CONTROL ? 1.0 : 0.0);
                    double intentSum = breakIntent + improveIntent;
                    breakIntent /= intentSum;
                    improveIntent /= intentSum;

                    double intentRoll = RandomNumber.randomDouble();
                    if (intentRoll <= improveIntent) {
                        double attackerPower = (attacker.clinchSkill * 0.4 + attacker.grapplingSkill * 0.4 + attacker.strength * 0.2) * (0.8 + Math.random() * 0.4);
                        double defenderResistance = (defender.clinchSkill * 0.5 + defender.grapplingSkill * 0.3 + defender.strength * 0.2) * (0.8 + Math.random() * 0.4);

                        if (attackerPower <= defenderResistance) {
                            output.accept(defender.name + " shuts down the positional advance.");
                            Stamina.reduceStamina(attacker, 2, "for failed clinch advance");
                            Stamina.reduceStamina(defender, 1, "for defending position");
                        } else {
                            // Success: upgrade position
                            if (clinchPosition == ClinchPosition.FIFTY_FIFTY) {
                                clinchController = attacker;
                                clinchPosition = ClinchPosition.UNDERHOOKS;
                                output.accept(attacker.name + " secures underhooks!");
                            } else if (attackerHasControl) {
                                switch (clinchPosition) {
                                    case UNDERHOOKS -> {
                                        clinchPosition = ClinchPosition.CAGE_CONTROL;
                                        output.accept(attacker.name + " drives " + defender.name + " into the cage!");
                                    }
                                    case CAGE_CONTROL -> {
                                        clinchPosition = ClinchPosition.BACK_CONTROL;
                                        output.accept(attacker.name + " takes the back in the clinch!");
                                    }
                                    case BACK_CONTROL ->
                                            output.accept(attacker.name + " tightens control from the back.");
                                }
                            } else if (defenderHasControl) {
                                switch (clinchPosition) {
                                    case BACK_CONTROL -> {
                                        clinchPosition = ClinchPosition.CAGE_CONTROL;
                                        output.accept(attacker.name + " turns into " + defender.name + " against the cage!");
                                    }
                                    case CAGE_CONTROL -> {
                                        clinchPosition = ClinchPosition.UNDERHOOKS;
                                        output.accept(attacker.name + " works off the cage!");
                                    }
                                    case UNDERHOOKS -> {
                                        clinchPosition = ClinchPosition.FIFTY_FIFTY;
                                        clinchController = null;
                                        output.accept(attacker.name + " breaks free to a neutral clinch!");
                                    }
                                }
                            }
                            Stamina.reduceStamina(attacker, 2 + RandomNumber.randomInt(3), "for advancing clinch position");
                            Stamina.reduceStamina(defender, 2 + RandomNumber.randomInt(3), "for defending clinch position");
                        }

                        endTurn = true; // positional work counts as action
                    } else {
                        output.accept(attacker.name + " stalls in the clinch.");
                    }
                }
            }
        }
        // -----------------------------
        // GROUND TURN LOGIC
        // -----------------------------
        else if (isGround) {
            isClinch = false;
            boolean endTurn = false;

            Fighter advantaged = groundController;
            Fighter disadvantaged = (groundController == attacker) ? defender : attacker;

            // -----------------------------
            // GROUND STAMINA DRAIN (POSITIONAL)
            // -----------------------------
            double topBaseDrain;
            double bottomBaseDrain;

            switch (groundPosition) {
                case FULL_GUARD -> {
                    topBaseDrain = 2.0;
                    bottomBaseDrain = 4.5;
                }
                case HALF_GUARD -> {
                    topBaseDrain = 2.5;
                    bottomBaseDrain = 6.0;
                }
                case SIDE_CONTROL -> {
                    topBaseDrain = 3.0;
                    bottomBaseDrain = 7.5;
                }
                case FULL_MOUNT -> {
                    topBaseDrain = 3.5;
                    bottomBaseDrain = 9.0;
                }
                case BACK_CONTROL -> {
                    topBaseDrain = 4.0;
                    bottomBaseDrain = 11.0;
                }
                default -> {
                    topBaseDrain = 2.0;
                    bottomBaseDrain = 4.5;
                }
            }

            // Cardio scaling (same philosophy as clinch)
            double topCardioFactor = 100.0 / advantaged.cardio;
            double bottomCardioFactor = 100.0 / disadvantaged.cardio;

            // Grappling mitigation (better grapplers waste less energy)
            double topSkillFactor = 1.0 - (advantaged.grapplingSkill / 200.0);
            double bottomSkillFactor = 1.0 - (disadvantaged.grapplingSkill / 200.0);

            // Clamp mitigation so it never trivializes drain
            topSkillFactor = Math.max(0.6, topSkillFactor);
            bottomSkillFactor = Math.max(0.6, bottomSkillFactor);

            double groundDrainMultiplier = 1.7; // Increase overall ground stamina drain

            // Final stamina costs
            int topStaminaLoss = (int) Math.round(topBaseDrain * topCardioFactor * topSkillFactor * groundDrainMultiplier);
            int bottomStaminaLoss = (int) Math.round(bottomBaseDrain * bottomCardioFactor * bottomSkillFactor * groundDrainMultiplier);
            // Apply
            Stamina.reduceStamina(advantaged, topStaminaLoss, "for controlling on the ground");
            Stamina.reduceStamina(disadvantaged, bottomStaminaLoss, "for defending from bottom");

            double topAdvanceMultiplier;
            double bottomDefenseMultiplier;

            switch (groundPosition) {
                case FULL_GUARD -> {
                    topAdvanceMultiplier = 1.0;
                    bottomDefenseMultiplier = 1.0;
                }
                case HALF_GUARD -> {
                    topAdvanceMultiplier = 1.1;
                    bottomDefenseMultiplier = 1.2;
                }
                case SIDE_CONTROL -> {
                    topAdvanceMultiplier = 1.25;
                    bottomDefenseMultiplier = 1.45;
                }
                case FULL_MOUNT -> {
                    topAdvanceMultiplier = 1.4;
                    bottomDefenseMultiplier = 1.7;
                }
                case BACK_CONTROL -> {
                    topAdvanceMultiplier = 1.6;
                    bottomDefenseMultiplier = 2.0;
                }
                default -> {
                    topAdvanceMultiplier = 1.0;
                    bottomDefenseMultiplier = 1.0;
                }
            }

            if (attacker == advantaged) {

                // -----------------------------
                // GROUND STRIKE DECISION
                // -----------------------------
                double strikeChance = 0.5 * (advantaged.punchSkill / 100.0)
                        + 0.3 * (advantaged.aggressionTendency / 100.0);
                boolean doStrike = RandomNumber.randomDouble() <= strikeChance;

                if (doStrike) {
                    boolean isPunch = RandomNumber.randomInt(100) <= advantaged.punchTendency;
                    boolean targetHead = false;

                    if (isPunch) targetHead = RandomNumber.randomInt(100) <= advantaged.headPunchTendency;

                    double staminaModifier = (advantaged.stamina < advantaged.cardio / 4) ? 0.85 : 1.0;

                    // Defender block incorporates defense and grappling skill (top fighter is advantaged)
                    double defenderBlock = (defender.grapplingSkill * 0.3 + defender.defense * 0.4)
                            * (0.8 + Math.random() * 0.4);
                    double attackerPower = (advantaged.strength * 0.7 + advantaged.punchSkill * 0.3) * staminaModifier;

                    boolean blocked = defenderBlock > attackerPower * 0.95;
                    if (blocked) {
                        output.accept(defender.name + " blocks the ground strike!");
                        Stamina.reduceStamina(advantaged, 3, "for blocked ground strike");
                        Stamina.reduceStamina(defender, 2, "for defending ground strike");
                    } else {
                        int damage = (int) (attackerPower * (0.15 + RandomNumber.randomInt(15) / 100.0));
                        boolean crit = RandomNumber.randomInt(100) <= advantaged.punchSkill / 10;
                        if (crit) damage *= 1.5;

                        if (targetHead) defender.health -= damage;
                        else defender.bodyHealth -= damage;

                        output.accept(advantaged.name + " hits " +
                                defender.name + (targetHead ? " with a head punch for " + damage + " damage": " with a body punch for " + damage + " damage"));

                        Stamina.reduceStamina(advantaged, Math.max(3, damage / 3), "for ground striking");
                        Stamina.reduceStamina(defender, Math.max(4, damage / 2), "from ground strikes");
                    }

                    endTurn = true; // only one action per turn
                } else {
                    // -----------------------------
                    // GROUND ADVANCE / STALL DECISION
                    // -----------------------------
                    if (attacker == advantaged && !endTurn) {
                        staminaFactor = advantaged.stamina / (double) advantaged.cardio;

                        // Relative grappling skill (advantaged vs disadvantaged)
                        double relativeSkill = advantaged.grapplingSkill - disadvantaged.grapplingSkill;

                        // Position modifier for dominant top positions
                        double positionModifier = 0.0;
                        switch (groundPosition) {
                            case FULL_GUARD -> positionModifier = 0.0;
                            case HALF_GUARD -> positionModifier = 0.05;
                            case SIDE_CONTROL -> positionModifier = 0.10;
                            case FULL_MOUNT -> positionModifier = 0.20;
                            case BACK_CONTROL -> positionModifier = 0.30; // top is already dominant
                        }

                        // Compute intent components (mirroring clinch logic)
                        double stallIntent = 0.35 * (1 - staminaFactor) + 0.35 * Math.max(0, -relativeSkill) / 50.0 + 0.30 * positionModifier;
                        double advanceIntent = 0.45 * (relativeSkill / 100.0) + 0.20 * staminaFactor + 0.10 * positionModifier;

                        // Normalize
                        // Bias top fighter toward advancing by boosting advanceIntent
                        advanceIntent += 0.10 + 0.05 * staminaFactor; // more likely if fresh
                        advanceIntent = Math.min(1.0, advanceIntent);
                        stallIntent = 1.0 - advanceIntent;


                        // Roll for decision
                        double intentRoll = RandomNumber.randomDouble();
                        boolean attemptAdvance = intentRoll <= advanceIntent;

                        if (attemptAdvance) {
                            // --- ATTEMPT TO ADVANCE POSITION ---
                            switch (groundPosition) {
                                case FULL_GUARD -> {
                                    topAdvanceMultiplier = 1.0;
                                    bottomDefenseMultiplier = 1.0;
                                }
                                case HALF_GUARD -> {
                                    topAdvanceMultiplier = 1.1;
                                    bottomDefenseMultiplier = 1.2;
                                }
                                case SIDE_CONTROL -> {
                                    topAdvanceMultiplier = 1.25;
                                    bottomDefenseMultiplier = 1.45;
                                }
                                case FULL_MOUNT -> {
                                    topAdvanceMultiplier = 1.4;
                                    bottomDefenseMultiplier = 1.7;
                                }
                                case BACK_CONTROL -> {
                                    topAdvanceMultiplier = 1.6;
                                    bottomDefenseMultiplier = 2.0;
                                }
                                default -> {
                                    topAdvanceMultiplier = 1.0;
                                    bottomDefenseMultiplier = 1.0;
                                }
                            }

                            double successChance = 0.4 + (relativeSkill / 200.0); // skill-based success
                            successChance = Math.min(0.9, Math.max(0.05, successChance));

                            if (RandomNumber.randomDouble() <= successChance) {
                                // Successful advance
                                switch (groundPosition) {
                                    case FULL_GUARD -> {
                                        groundPosition = GroundPosition.HALF_GUARD;
                                        output.accept(advantaged.name + " moves to HALF GUARD!");
                                    }
                                    case HALF_GUARD -> {
                                        groundPosition = GroundPosition.SIDE_CONTROL;
                                        output.accept(advantaged.name + " advances to SIDE CONTROL!");
                                    }
                                    case SIDE_CONTROL -> {
                                        groundPosition = GroundPosition.FULL_MOUNT;
                                        output.accept(advantaged.name + " moves to FULL MOUNT!");
                                    }
                                    case FULL_MOUNT -> {
                                        groundPosition = GroundPosition.BACK_CONTROL;
                                        output.accept(advantaged.name + " takes the BACK CONTROL!");
                                    }
                                    case BACK_CONTROL -> { /* Already max position */ }
                                }

                                int topAdvanceCost = (int) ((8.0 / advantaged.grapplingSkill + 5.0 / advantaged.cardio) * topAdvanceMultiplier * groundDrainMultiplier);
                                int bottomAdvancedUponCost = (int) ((10.0 / disadvantaged.grapplingSkill + 6.0 / disadvantaged.cardio) * bottomDefenseMultiplier * groundDrainMultiplier);

                                Stamina.reduceStamina(advantaged, topAdvanceCost, "for advancing ground position");
                                Stamina.reduceStamina(disadvantaged, bottomAdvancedUponCost, "for being advanced on the ground");

                            } else {
                                // Failed advance → still costs some stamina
                                int failedAdvanceCost = (int) ((6.0 / advantaged.grapplingSkill + 4.0 / advantaged.cardio) * topAdvanceMultiplier * groundDrainMultiplier);
                                int successfulBlockCost = (int) ((5.0 / disadvantaged.grapplingSkill + 3.0 / disadvantaged.cardio) * bottomDefenseMultiplier * groundDrainMultiplier * 0.6);

                                Stamina.reduceStamina(advantaged, failedAdvanceCost, "for failed ground advance");
                                Stamina.reduceStamina(disadvantaged, successfulBlockCost, "for blocking ground advance");
                                output.accept(advantaged.name + " attempts to advance but " + disadvantaged.name + " holds position.");
                            }

                            endTurn = true;

                        } else {
                            // --- STALL / HOLD POSITION ---
                            output.accept(advantaged.name + " holds position on the ground.");
                            endTurn = true;
                        }

                    }
                }
            } else {
                double escapeBase = 0.2; // 20% base chance
                double escapeModifier = 0.0;
                switch (groundPosition) {
                    case FULL_GUARD -> escapeModifier = 0.1; // easiest to stand
                    case HALF_GUARD -> escapeModifier = 0.05;
                    case SIDE_CONTROL -> escapeModifier = 0.0;
                    case FULL_MOUNT -> escapeModifier = -0.05;
                    case BACK_CONTROL -> escapeModifier = -0.1; // hardest to escape
                }
                double escapeChance = escapeBase + escapeModifier + (disadvantaged.grapplingSkill - advantaged.grapplingSkill) / 200.0;
                escapeChance = Math.min(0.8, Math.max(0.05, escapeChance));

                if (RandomNumber.randomDouble() <= escapeChance) {
                    // Move backward or stand up
                    switch (groundPosition) {
                        case HALF_GUARD -> {
                            groundPosition = GroundPosition.FULL_GUARD;
                            output.accept(disadvantaged.name + " regresses to FULL GUARD!");
                        }
                        case SIDE_CONTROL -> {
                            groundPosition = GroundPosition.HALF_GUARD;
                            output.accept(disadvantaged.name + " escapes to HALF GUARD!");
                        }
                        case FULL_MOUNT -> {
                            groundPosition = GroundPosition.SIDE_CONTROL;
                            output.accept(disadvantaged.name + " drops back to SIDE CONTROL!");
                        }
                        case BACK_CONTROL -> {
                            groundPosition = GroundPosition.FULL_MOUNT;
                            output.accept(disadvantaged.name + " slips from BACK CONTROL to FULL MOUNT!");
                        }
                        case FULL_GUARD -> {
                            // Attempt to stand up
                            isGround = false;
                            groundController = null;
                            output.accept(disadvantaged.name + " stands up from the ground!");
                        }
                    }
                    int topAdvanceCost = Math.max(
                            2,
                            (int) ((8.0 / advantaged.grapplingSkill + 5.0 / advantaged.cardio)
                                    * topAdvanceMultiplier)
                    );

                    int bottomAdvancedUponCost = Math.max(
                            3,
                            (int) ((10.0 / disadvantaged.grapplingSkill + 6.0 / disadvantaged.cardio)
                                    * bottomDefenseMultiplier)
                    );

                    Stamina.reduceStamina(disadvantaged, bottomAdvancedUponCost, "for advancing ground position");
                    Stamina.reduceStamina(advantaged, topAdvanceCost, "for being advanced on the ground");
                    endTurn = true;
                } else {
                    staminaFactor = disadvantaged.stamina / (double) disadvantaged.cardio;

                    // Relative grappling skill (bottom vs top)
                    double relativeSkill = disadvantaged.grapplingSkill - advantaged.grapplingSkill;

                    // Position modifier (more difficult positions reduce escape likelihood)
                    double positionModifier = 0.0;
                    switch (groundPosition) {
                        case FULL_GUARD -> positionModifier = 0.0;       // easiest to work from
                        case HALF_GUARD -> positionModifier = -0.05;
                        case SIDE_CONTROL -> positionModifier = -0.10;
                        case FULL_MOUNT -> positionModifier = -0.20;
                        case BACK_CONTROL -> positionModifier = -0.30;  // hardest to escape
                        default -> positionModifier = 0.0;
                    }

                    // Compute intents (mirror clinch logic)
                    double stallIntent = 0.35 * (1 - staminaFactor) + 0.35 * Math.max(0, -relativeSkill) / 50.0 + 0.30 * positionModifier;
                    double escapeIntent = 0.45 * (relativeSkill / 100.0) + 0.20 * staminaFactor + 0.10 * Math.max(0, -positionModifier);

                    // Normalize
                    // Bias bottom fighter toward escaping / advancing position
                    escapeIntent += 0.10 + 0.05 * staminaFactor; // more likely if fresh
                    escapeIntent = Math.min(1.0, escapeIntent);
                    stallIntent = 1.0 - escapeIntent;


                    // Roll for decision
                    double intentRoll = RandomNumber.randomDouble();
                    boolean attemptEscape = intentRoll <= escapeIntent;

                    if (attemptEscape) {
                        // --- ATTEMPT TO ESCAPE / REGRESS ---
                        double escapeBaseChance = 0.2; // base chance
                        switch (groundPosition) {
                            case FULL_GUARD -> escapeModifier = 0.1;
                            case HALF_GUARD -> escapeModifier = 0.05;
                            case SIDE_CONTROL -> escapeModifier = 0.0;
                            case FULL_MOUNT -> escapeModifier = -0.05;
                            case BACK_CONTROL -> escapeModifier = -0.10;
                            default -> escapeModifier = 0.0;
                        }

                        double successChance = escapeBaseChance + escapeModifier + relativeSkill / 200.0;
                        successChance = Math.min(0.8, Math.max(0.05, successChance));

                        if (RandomNumber.randomDouble() <= successChance) {
                            // Successful escape / regression
                            switch (groundPosition) {
                                case HALF_GUARD -> { groundPosition = GroundPosition.FULL_GUARD; output.accept(disadvantaged.name + " regresses to FULL GUARD!"); }
                                case SIDE_CONTROL -> { groundPosition = GroundPosition.HALF_GUARD; output.accept(disadvantaged.name + " escapes to HALF GUARD!"); }
                                case FULL_MOUNT -> { groundPosition = GroundPosition.SIDE_CONTROL; output.accept(disadvantaged.name + " drops back to SIDE CONTROL!"); }
                                case BACK_CONTROL -> { groundPosition = GroundPosition.FULL_MOUNT; output.accept(disadvantaged.name + " slips from BACK CONTROL to FULL MOUNT!"); }
                                case FULL_GUARD -> { isGround = false; groundController = null; output.accept(disadvantaged.name + " stands up from the ground!"); }
                            }

                            int topCost = (int) ((8.0 / advantaged.grapplingSkill + 5.0 / advantaged.cardio) * topAdvanceMultiplier * groundDrainMultiplier);
                            int bottomCost = (int) ((10.0 / disadvantaged.grapplingSkill + 6.0 / disadvantaged.cardio) * bottomDefenseMultiplier * groundDrainMultiplier);

                            Stamina.reduceStamina(disadvantaged, bottomCost, "for successful escape or stand-up");
                            Stamina.reduceStamina(advantaged, topCost, "for allowing bottom to escape");

                        } else {
                            // Failed escape / regression
                            int failedEscapeCost = (int) ((6.0 / disadvantaged.grapplingSkill + 4.0 / disadvantaged.cardio) * bottomDefenseMultiplier * groundDrainMultiplier);
                            int topResistCost = (int) ((5.0 / advantaged.grapplingSkill + 3.0 / advantaged.cardio) * topAdvanceMultiplier * groundDrainMultiplier * 0.6);

                            Stamina.reduceStamina(disadvantaged, failedEscapeCost, "for failed ground escape");
                            Stamina.reduceStamina(advantaged, topResistCost, "for resisting bottom's escape");

                            output.accept(disadvantaged.name + " tries to escape but " + advantaged.name + " holds position.");
                        }

                        endTurn = true;

                    } else {
                        // --- HOLD / STALL ---
                        output.accept(disadvantaged.name + " maintains position on the bottom.");
                        endTurn = true;
                    }
                }
            }
        }
    }


    private static boolean resolveFailedTakedownToClinch(Fighter attacker, Fighter defender) {

        // Stamina factors (tired fighters struggle to scramble)
        double atkStamina = attacker.stamina / (double) attacker.cardio;
        double defStamina = defender.stamina / (double) defender.cardio;

        // Attacker chaining ability
        double attackerScore =
                (attacker.takedownSkill * 0.6 + attacker.clinchSkill * 0.4)
                        * (0.75 + atkStamina * 0.25)
                        * (0.85 + Math.random() * 0.3);

        // Defender sprawl / separation ability
        double defenderScore =
                (defender.takedownDefSkill * 0.6 + defender.clinchSkill * 0.4)
                        * (0.75 + defStamina * 0.25)
                        * (0.85 + Math.random() * 0.3);

        // Success probability
        double clinchChance = attackerScore / (attackerScore + defenderScore);

        return RandomNumber.randomDouble() <= clinchChance;
    }

}