package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

public class ClinchEngine {
    static void AttemptClinch(Fighter attacker, Fighter defender) throws InterruptedException {
        // Attempt clinch (existing logic)
        double attackerClinch = attacker.clinchSkill * (0.6 + Math.random() * 0.8);
        double defenderClinch = defender.clinchSkill * (0.6 + Math.random() * 0.8);

        if (attackerClinch > defenderClinch) {
            output.accept(attacker.name + " clinches " + defender.name + " successfully!");
            TakeTurn.isClinch = true;
            TakeTurn.clinchPosition = ClinchPosition.FIFTY_FIFTY;
            TakeTurn.clinchController = null;
            return;
        } else {
            output.accept(attacker.name + " fails to clinch " + defender.name + "!");
            int staminaLoss = Math.max(1, (int) (5 * (100.0 / attacker.cardio)));
            Stamina.reduceStamina(attacker, staminaLoss, "for failed clinch");
            Counters.attemptStrikeCounter(defender, attacker);
            return;
        }
    }

    static boolean attemptClinchSkip(Fighter attacker, Fighter defender, RankedClinchPosition current, RankedClinchPosition target) {
        int distance = target.rank - current.rank;
        if (distance <= 1) return false; // normal progression only

        // ---- Base difficulty by distance (INCREASED) ----
        double baseChance = switch (distance) {
            case 2 -> 0.20;  // 20% base for skipping 1 position (was 10%)
            case 3 -> 0.12;  // 12% base for skipping 2 positions (was 4%)
            case 4 -> 0.08;  // 8% base for skipping 3 positions (was 1.5%)
            case 5 -> 0.05;  // 5% base for skipping 4 positions (was 0.6%)
            case 6 -> 0.03;  // 3% base miracle reversal (was 0.4%)
            default -> 0.0;
        };

        // ---- Skill modifiers ----
        double clinchFactor = attacker.clinchSkill / 100.0;
        double strengthFactor = attacker.strength / 100.0;
        double staminaFactor = attacker.stamina / (double) attacker.cardio;

        double defenseFactor =
                (defender.clinchSkill / 120.0) +
                        (defender.strength / 140.0) +
                        (defender.stamina / (double) defender.cardio * 0.6);

        double finalChance =
                baseChance *
                        (0.6 + clinchFactor * 0.6) *
                        (0.6 + strengthFactor * 0.5) *
                        (0.5 + staminaFactor * 0.7) /
                        (0.8 + defenseFactor);

        finalChance = Math.min(finalChance, 0.30); // higher cap for increased skip chance

        return RandomNumber.randomDouble() <= finalChance;
    }

    static void ClinchTurn(Fighter attacker, Fighter defender) throws InterruptedException {
        boolean endTurn = false;
        TakeTurn.isGround = false;

        // -----------------------------
        // DECIDE IF ATTEMPT SUBMISSION
        // -----------------------------
        // CHECK FOR REFEREE BREAK DUE TO INACTIVITY
        if (Referee.checkInactivity()) {
            return; // Referee broke the clinch, end turn
        }

        if (attacker == TakeTurn.clinchController) {
            double baseChance = 0.05; // submissions are relatively rare
            double skillFactor = TakeTurn.clinchController.submissionSkill / 200.0;
            double staminaFactorChance = TakeTurn.clinchController.stamina / (double) TakeTurn.clinchController.cardio * 0.05;
            double opponentFactor = (defender.submissionSkill / 200.0) + (defender.stamina / (double) defender.cardio * 0.05);

            double submissionChance = baseChance + skillFactor + staminaFactorChance - opponentFactor;

            // clamp between 5% and 30%
            submissionChance = Math.max(0.05, Math.min(0.3, submissionChance));

            if (RandomNumber.randomDouble() <= submissionChance) {
                // Fighter goes for submission
                output.accept(attacker.name + " goes for a clinch submission attempt!");
                SubmissionEngine.chooseSubmission(attacker, defender);
                endTurn = true;
                return;
            }
        }

        // compute relative clinch for both retention and positional work
        double relativeClinch = attacker.clinchSkill - defender.clinchSkill;
        if (TakeTurn.clinchController == attacker) relativeClinch = attacker.clinchSkill - defender.clinchSkill;
        else if (TakeTurn.clinchController == defender) relativeClinch = defender.clinchSkill - attacker.clinchSkill;


        // Stamina drain for controlling / being controlled
        int clinchStaminaLossAttacker = Math.max(2, (int) ((10.0 / attacker.clinchSkill + 5.0 / attacker.cardio)));
        int clinchStaminaLossDefender = Math.max(2, (int) ((10.0 / defender.clinchSkill + 5.0 / defender.cardio)));

        double dominantReduction = 1.0;
        double disadvantagedIncrease = 1.0;

        if (TakeTurn.clinchController == attacker) {
            switch (TakeTurn.clinchPosition) {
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
        Fighter disadvantaged = (TakeTurn.clinchController == attacker) ? defender :
                (TakeTurn.clinchController == defender) ? attacker : null;

        if (disadvantaged != null) {
            double cardioMultiplier = 1.0;
            double damageMultiplier = 1.0;

            switch (TakeTurn.clinchPosition) {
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
        if (TakeTurn.clinchController != null && !endTurn) {
            relativeClinch =
                    (TakeTurn.clinchController == attacker)
                            ? attacker.clinchSkill - defender.clinchSkill
                            : (TakeTurn.clinchController == defender)
                            ? defender.clinchSkill - attacker.clinchSkill
                            : attacker.clinchSkill - defender.clinchSkill;

            double positionModifier = 0;
            if (TakeTurn.clinchController == attacker) {
                switch (TakeTurn.clinchPosition) {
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
            } else if (TakeTurn.clinchController == defender) {
                switch (TakeTurn.clinchPosition) {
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

            double baseRetention = switch (TakeTurn.clinchPosition) {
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
            switch (TakeTurn.clinchPosition) {
                case UNDERHOOKS -> stayProb = Math.pow(stayProb, 1.1);
                case CAGE_CONTROL -> stayProb = Math.pow(stayProb, 1.3);
                case BACK_CONTROL -> stayProb = Math.pow(stayProb, 1.7);
            }

            boolean controllerStays;
            if (TakeTurn.clinchController == attacker) controllerStays = escapeRoll <= stayProb;
            else if (TakeTurn.clinchController == defender) controllerStays = escapeRoll > stayProb;
            else controllerStays = escapeRoll <= 0.5;

            double minFailureChance = switch (TakeTurn.clinchPosition) {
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
                    TakeTurn.isClinch = false;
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
        if (!endTurn && TakeTurn.isClinch) {

            boolean clinchStrike = RandomNumber.randomInt(100) <= attacker.aggressionTendency;
            if (TakeTurn.clinchPosition == ClinchPosition.BACK_CONTROL) {
                clinchStrike = true;
            }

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

                // --- Arm health modifier: reduces strength/defense slightly if arm is damaged ---
                double attackerArmFactor = 0.85 + 0.15 * ((double) attacker.armHealth / 250); // assumes maxArmHealth = 250
                double defenderArmFactor = 0.85 + 0.15 * ((double) defender.armHealth / 250);
                double defenderBlock = (defender.clinchSkill * 0.6 + defender.defense * 0.4 * defenderArmFactor) * (0.8 + Math.random() * 0.4);
                double attackerPressure = (attacker.clinchSkill * 0.5 + attacker.strength * 0.3 * attackerArmFactor + attackSkill * 0.2) * (0.8 + Math.random() * 0.4);


                boolean blocked = defenderBlock > attackerPressure * 0.95;
                if (blocked) {
                    output.accept(defender.name + " blocks the clinch strike!");
                    Stamina.reduceStamina(attacker, 3, "for blocked clinch strike");
                    Stamina.reduceStamina(defender, 2, "for defending in the clinch");

                    // --- Arm damage for blocked clinch strikes ---
                    int armDamage = 4 + RandomNumber.randomInt(6); // small random damage 4-9
                    defender.armHealth -= armDamage;
                    output.accept(defender.name + " takes " + armDamage + " damage to the arm from the blocked clinch strike!");

                    boolean breakClinch = Counters.attemptCounterClinchBreak(defender, attacker, TakeTurn.clinchPosition);
                    if (breakClinch) {
                        output.accept(defender.name + " uses the opening to break the clinch!");
                        TakeTurn.isClinch = false;
                        endTurn = true;
                    } else {
                        Stamina.reduceStamina(defender, 2, "for failing to disengage from the clinch");
                    }
                    endTurn = true;
                } else {
                    int basePower = (int) ((attacker.strength * 0.7 + attackSkill * 0.3) * staminaModifier);
                    if (TakeTurn.clinchController != null && TakeTurn.clinchController != attacker)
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
                        Referee.recordActivity();
                    } else if (crit) damage = (int) (basePower * (0.3 + RandomNumber.randomInt(40) / 100.0));

                    if (targetHead) {
                        defender.health -= damage;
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
                            }
                        }
                    }
                    else if (isLegKick) defender.legHealth -= damage;
                    else defender.bodyHealth -= damage;

                    String actionText;
                    if (isPunch)
                        actionText = attacker.name + " lands a " + (heavy ? "heavy" : "short") + " " + (targetHead ? "head" : "body") + " punch in the clinch for " + damage + " damage!";
                    else
                        actionText = attacker.name + " drives a " + (heavy ? "brutal" : "short") + " knee to the " + (targetHead ? "head" : isLegKick ? "leg" : "body") + " for " + damage + " damage!";
                    output.accept(actionText);
                    Referee.recordActivity();

                    Stamina.reduceStamina(attacker, Math.max(3, damage / 3), "for clinch striking");
                    Stamina.reduceStamina(defender, Math.max(4, damage / 2), "from clinch strikes");

                    endTurn = true; // action completed
                }
            } else {
                // -----------------------------
                // POSITIONAL WORK (only if no strike was done)
                // -------
                double staminaFactor = 0.5 + (attacker.stamina / (double) attacker.cardio) * 0.5;
                double takedownScore = attacker.takedownSkill * staminaFactor;
                double clinchScore = attacker.clinchSkill * staminaFactor;

                if (takedownScore > clinchScore) {
                    // Attempt takedown from clinch
                    output.accept(attacker.name + " attempts a takedown from the clinch!");
                    GroundEngine.AttemptTakedown(attacker, defender, staminaFactor);
                } else {
                    // -----------------------------
                    // POSITIONAL WORK (only if no strike was done)
                    // -----------------------------
                    staminaFactor = attacker.stamina / (double) attacker.cardio;

                    // Determine intent
                    double breakIntent = 0.35 * staminaFactor + 0.35 * Math.max(0, -relativeClinch) / 50.0 + 0.30 * (TakeTurn.clinchPosition == ClinchPosition.BACK_CONTROL ? 1.0 : 0.0);
                    double improveIntent = 0.45 * attacker.grapplingSkill / 100.0 + 0.25 * attacker.clinchSkill / 100.0 + 0.20 * staminaFactor + 0.10 * (TakeTurn.clinchPosition == ClinchPosition.BACK_CONTROL ? 1.0 : 0.0);
                    double intentSum = breakIntent + improveIntent;
                    breakIntent /= intentSum;
                    improveIntent /= intentSum;

                    double intentRoll = RandomNumber.randomDouble();
                    if (intentRoll <= improveIntent) {
                        double attackerArmFactor = 0.85 + 0.15 * ((double) attacker.armHealth / 250);
                        double defenderArmFactor = 0.85 + 0.15 * ((double) defender.armHealth / 250);

                        double attackerPower = (attacker.clinchSkill * 0.4 + attacker.grapplingSkill * 0.4 + attacker.strength * 0.2 * attackerArmFactor) * (0.8 + Math.random() * 0.4);
                        double defenderResistance = (defender.clinchSkill * 0.5 + defender.grapplingSkill * 0.3 + defender.strength * 0.2 * defenderArmFactor) * (0.8 + Math.random() * 0.4);

                        if (attackerPower <= defenderResistance) {
                            output.accept(defender.name + " shuts down the positional advance.");
                            Stamina.reduceStamina(attacker, 2, "for failed clinch advance");
                            Stamina.reduceStamina(defender, 1, "for defending position");

                            boolean breakClinch = Counters.attemptCounterClinchBreak(defender, attacker, TakeTurn.clinchPosition);
                            if (breakClinch) {
                                output.accept(defender.name + " uses the opening to break the clinch!");
                                TakeTurn.isClinch = false;
                                endTurn = true;
                            } else {
                                Stamina.reduceStamina(defender, 2, "for failing to disengage from the clinch");
                            }
                        } else {
                            RankedClinchPosition current =
                                    getRankedPosition(attacker, defender);

                            // Only attempt skips if attacker wants to improve position
                            for (int r = current.rank + 2; r <= RankedClinchPosition.ADVANTAGED_BACK_CONTROL.rank; r++) {
                                RankedClinchPosition target = RankedClinchPosition.fromRank(r);
                                if (target == null) continue;

                                if (target.rank <= current.rank) continue;

                                if (attemptClinchSkip(attacker, defender, current, target)) {
                                    Referee.recordActivity();
                                    int skippedPositions = target.rank - current.rank;
                                    output.accept(attacker.name + " EXPLODES into a dominant clinch transition, skipping from " +
                                            current.name() + " to " + target.name());

                                    TakeTurn.clinchController = attacker;

                                    switch (target) {
                                        case ADVANTAGED_BACK_CONTROL ->
                                                TakeTurn.clinchPosition = ClinchPosition.BACK_CONTROL;
                                        case ADVANTAGED_CAGE_CONTROL ->
                                                TakeTurn.clinchPosition = ClinchPosition.CAGE_CONTROL;
                                        case ADVANTAGED_UNDERHOOKS ->
                                                TakeTurn.clinchPosition = ClinchPosition.UNDERHOOKS;
                                        case FIFTY_FIFTY ->
                                                TakeTurn.clinchPosition = ClinchPosition.FIFTY_FIFTY;
                                        case DISADVANTAGED_UNDERHOOKS ->
                                                TakeTurn.clinchPosition = ClinchPosition.UNDERHOOKS;
                                        case DISADVANTAGED_CAGE_CONTROL ->
                                                TakeTurn.clinchPosition = ClinchPosition.CAGE_CONTROL;
                                        case DISADVANTAGED_BACK_CONTROL ->
                                                TakeTurn.clinchPosition = ClinchPosition.BACK_CONTROL;
                                    }

                                    int baseStaminaCost = 8 + (skippedPositions * 3);
                                    Stamina.reduceStamina(attacker, baseStaminaCost + RandomNumber.randomInt(5),
                                            "for explosive clinch transition");

                                    Stamina.reduceStamina(defender, baseStaminaCost + RandomNumber.randomInt(6),
                                            "from being overpowered in the clinch");

                                    endTurn = true;
                                    return; // IMPORTANT: skip normal progression and exit
                                }
                            }
                            if (endTurn) {
                                return;
                            }

                            boolean attackerHasControl = (TakeTurn.clinchController == attacker);
                            boolean defenderHasControl = (TakeTurn.clinchController == defender);


                            // Success: upgrade position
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
                                    case BACK_CONTROL ->
                                            output.accept(attacker.name + " tightens control from the back.");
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

                        endTurn = true; // positional work counts as action
                    } else {
                        output.accept(attacker.name + " stalls in the clinch.");
                    }
                }
            }
        }
    }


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