package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

public class GroundEngine {
    static void AttemptTakedown(Fighter attacker, Fighter defender, double staminaFactor) throws InterruptedException {
        double attackPower = 0;

        if (TakeTurn.isClinch) {
            double clinchModifier = 1.0;
            switch (TakeTurn.clinchPosition) {
                case FIFTY_FIFTY -> clinchModifier = 0.65;       // neutral
                case UNDERHOOKS -> clinchModifier = 0.85;       // easier to takedown
                case CAGE_CONTROL -> clinchModifier = 1.15;     // harder due to cage
                case BACK_CONTROL -> clinchModifier = 1;     // very hard to takedown
                default -> clinchModifier = 1.0;
            }

            // --- TAKEDOWN ATTEMPT LOGIC ---
            // Attacker power: takedownSkill + strength, scaled by stamina
            attackPower = (attacker.takedownSkill * 0.7 + attacker.strength * 0.3) * staminaFactor;
            attackPower *= (0.95 + Math.random() * 0.1) * clinchModifier; // include clinch modifier
        } else {
            // --- TAKEDOWN ATTEMPT LOGIC ---
            // Attacker power: takedownSkill + strength, scaled by stamina
            attackPower = (attacker.takedownSkill * 0.7 + attacker.strength * 0.3) * staminaFactor;
            attackPower *= 0.95 + Math.random() * 0.1; // add randomness
        }

        // Defender block power: takedownDefSkill + strength, scaled by stamina
        double defenderStaminaFactor = Math.min(1.0, defender.stamina / 500.0);
        double defensePower = (defender.takedownDefSkill * 0.6 + defender.strength * 0.4) * defenderStaminaFactor;
        defensePower *= 0.95 + Math.random() * 0.1;

        // Roll outcome
        double successChance = attackPower / (attackPower + defensePower);  // ratio 0-1
        if (RandomNumber.randomDouble() <= successChance) {
            // Dirty fighter check for illegal cage grab (defender grabs cage to prevent takedown)
            // Only possible in clinch from CAGE_CONTROL or BACK_CONTROL positions
            // 0 = 0%, 1 = 2%, 2 = 4%, 3 = 6%, 4 = 8%, 5 = 10%
            if (TakeTurn.isClinch && (TakeTurn.clinchPosition == ClinchPosition.CAGE_CONTROL
                    || TakeTurn.clinchPosition == ClinchPosition.BACK_CONTROL)) {
                int illegalChance = defender.dirtyFighterTendency * 2;
                if (illegalChance > 0 && RandomNumber.randomInt(100) < illegalChance) {
                    // Cage grab negates the takedown — fighters remain in current clinch position
                    output.accept(defender.name + " grabs the cage to stuff the takedown by " + attacker.name + "! ILLEGAL MOVE!");
                    Referee.checkFoulVision(defender);
                    Stamina.reduceStamina(attacker, 15 + RandomNumber.randomInt(5), "for failed takedown");
                    Stamina.reduceStamina(defender, 6 + RandomNumber.randomInt(4), "for defending takedown");
                    return;
                }
            }

            // Successful takedown
            output.accept(attacker.name + " takes " + defender.name + " down successfully!");
            Referee.recordActivity();
            TakeTurn.isGround = true;
            TakeTurn.groundPosition = GroundPosition.FULL_GUARD; // always start from FULL GUARD
            TakeTurn.groundController = attacker; // attacker is dominant

            // Clear clinch state
            TakeTurn.isClinch = false;
            TakeTurn.clinchPosition = ClinchPosition.FIFTY_FIFTY;
            TakeTurn.clinchController = null;

            // Compute takedown "impact" damage
            int takedownDamage = (int) ((attackPower - defensePower) * 0.5 + RandomNumber.randomInt(15))/2;

            // Apply damage to bodyHealth (or legHealth if trip)
            defender.bodyHealth -= takedownDamage;

            // Output text based on damage threshold
            if (takedownDamage >= 100) {
                output.accept(attacker.name + " SLAMS " + defender.name + " to the mat for " + takedownDamage + " damage!");
            } else {
                output.accept(attacker.name + " takes " + defender.name + " down with a normal takedown for " + takedownDamage + " damage.");
            }


            // Stamina reduction
            Stamina.reduceStamina(attacker, 10 + RandomNumber.randomInt(5), "for successful takedown");
            Stamina.reduceStamina(defender, 10 + RandomNumber.randomInt(5), "for being taken down");
            return; // skip rest of takeTurn for this action
        } else {
            output.accept(defender.name + " blocks the takedown attempt by " + attacker.name + "!");

            if (!TakeTurn.isGround) {
                // Attempt to convert failed shot into clinch
                if (resolveFailedTakedownToClinch(attacker, defender)) {

                    output.accept(attacker.name + " keeps hold and forces a clinch!");

                    TakeTurn.isClinch = true;
                    TakeTurn.isGround = false;
                    TakeTurn.clinchPosition = ClinchPosition.FIFTY_FIFTY;

                    // Decide who controls the clinch
                    double attackerControl =
                            attacker.clinchSkill * (0.8 + Math.random() * 0.4);
                    double defenderControl =
                            defender.clinchSkill * (0.8 + Math.random() * 0.4);

                    TakeTurn.clinchController =
                            attackerControl > defenderControl ? attacker : defender;

                    // Scramble stamina tax
                    Stamina.reduceStamina(attacker, 6 + RandomNumber.randomInt(4), "for chaining into clinch");
                    Stamina.reduceStamina(defender, 6 + RandomNumber.randomInt(4), "for defending takedown scramble");

                    return;
                }
            }

            // Otherwise: clean defense → counter window
            Counters.attemptTakedownCounterStrike(defender, attacker);

            // Stamina reduction
            Stamina.reduceStamina(attacker, 15 + RandomNumber.randomInt(5), "for failed takedown");
            Stamina.reduceStamina(defender, 6 + RandomNumber.randomInt(4), "for defending takedown");

            return;
        }

    }

    static boolean attemptGroundSkip(Fighter attacker, Fighter defender, RankedGroundPosition current, RankedGroundPosition target) {
        int distance = target.rank - current.rank;
        if (distance <= 1) return false; // normal progression only

        // ---- Base difficulty by distance (INCREASED) ----
        double baseChance = switch (distance) {
            case 2 -> 0.20;  // 20% base for skipping 1 position (was 10%)
            case 3 -> 0.12;  // 12% base for skipping 2 positions (was 4%)
            case 4 -> 0.08;  // 8% base for skipping 3 positions (was 2%)
            case 5 -> 0.05;  // 5% base (was 1.5%)
            case 6 -> 0.03;  // 3% base (was 1%)
            case 7 -> 0.02;  // 2% base (was 0.8%)
            case 8 -> 0.015; // 1.5% base (was 0.6%)
            case 9 -> 0.01;  // 1% base miracle reversal (was 0.4%)
            default -> 0.0;
        };

        // ---- Skill modifiers ----
        double grapplingFactor = attacker.grapplingSkill / 100.0;
        double strengthFactor = attacker.strength / 100.0;
        double staminaFactor = attacker.stamina / 500.0;

        double defenseFactor =
                (defender.grapplingSkill / 120.0) +
                        (defender.strength / 140.0) +
                        (defender.stamina / 500.0 * 0.6);

        double finalChance =
                baseChance *
                        (0.6 + grapplingFactor * 0.6) *
                        (0.6 + strengthFactor * 0.5) *
                        (0.5 + staminaFactor * 0.7) /
                        (0.8 + defenseFactor);

        finalChance = Math.min(finalChance, 0.30); // absolute hard cap

        return RandomNumber.randomDouble() <= finalChance;
    }

    static void GroundTurn(Fighter attacker, Fighter defender, double staminaFactor) throws InterruptedException {
        TakeTurn.isClinch = false;
        boolean endTurn = false;

        Fighter advantaged = TakeTurn.groundController;
        Fighter disadvantaged = (TakeTurn.groundController == attacker) ? defender : attacker;

        // -----------------------------
        // GROUND STAMINA DRAIN (POSITIONAL)
        // -----------------------------
        double topBaseDrain;
        double bottomBaseDrain;

        switch (TakeTurn.groundPosition) {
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

        // CHECK FOR REFEREE STANDUP DUE TO INACTIVITY
        if (Referee.checkInactivity()) {
            return; // Referee stood fighters up, end turn
        }

        if (TakeTurn.inSubmission) {
            SubmissionEngine.submissionTurn(attacker, defender);
            return;
        }

        double topAdvanceMultiplier;
        double bottomDefenseMultiplier;

        switch (TakeTurn.groundPosition) {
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
            // DECIDE IF ATTEMPT SUBMISSION
            // -----------------------------
            if (!endTurn && !TakeTurn.inChokeSubmission && !TakeTurn.inLimbSubmission) {
                double baseChance = 0.05; // submissions are relatively rare
                double skillFactor = advantaged.submissionSkill / 200.0;
                double staminaFactorChance = advantaged.stamina / 500.0 * 0.05;
                double opponentFactor = (disadvantaged.submissionSkill / 200.0) + (disadvantaged.stamina / 500.0 * 0.05);

                double submissionChance = baseChance + skillFactor + staminaFactorChance - opponentFactor;

                // clamp between 5% and 30%
                submissionChance = Math.max(0.05, Math.min(0.3, submissionChance));

                if (RandomNumber.randomDouble() <= submissionChance) {
                    // Fighter goes for submission
                    output.accept(advantaged.name + " goes for a submission attempt!");
                    if (attacker == advantaged) {
                        SubmissionEngine.chooseSubmission(advantaged, disadvantaged);
                    }
                    else {
                        SubmissionEngine.chooseSubmission(disadvantaged, advantaged);
                    }
                    endTurn = true;
                    return;
                }
            }

            // -----------------------------
            // GROUND STRIKE DECISION
            // -----------------------------
            double strikeChance = 0.5 * (advantaged.punchSkill / 100.0)
                    + 0.3 * (advantaged.aggressionTendency / 100.0);
            boolean doStrike = RandomNumber.randomDouble() <= strikeChance;

            if (TakeTurn.groundPosition == GroundPosition.BACK_CONTROL)
            {
                doStrike = true;
            }

            if (doStrike) {
                boolean isPunch = RandomNumber.randomInt(100) <= advantaged.punchTendency;
                boolean targetHead = false;

                if (TakeTurn.groundPosition == GroundPosition.FULL_MOUNT
                        || TakeTurn.groundPosition == GroundPosition.BACK_CONTROL) {
                    targetHead = true;
                } else {
                    targetHead = RandomNumber.randomInt(100) <= advantaged.headPunchTendency;
                }

                double staminaModifier = (advantaged.stamina < 125) ? 0.85 : 1.0;

                // Defender block incorporates defense and grappling skill (top fighter is advantaged)
                double armFactorDef = 0.85 + 0.15 * ((double) defender.armHealth / defender.maxArmHealth);
                double defenderBlock = (defender.grapplingSkill * 0.3 + defender.defense * 0.4) * (0.8 + Math.random() * 0.4) * armFactorDef;
                double armFactor = 0.85 + 0.15 * ((double) advantaged.armHealth / advantaged.maxArmHealth);
                double attackerPower = (advantaged.strength * 0.7 + advantaged.punchSkill * 0.3) * staminaModifier * armFactor;

                boolean blocked = defenderBlock > attackerPower * 0.95;
                if (blocked) {
                    output.accept(defender.name + " blocks the ground strike!");
                    Stamina.reduceStamina(advantaged, 3, "for blocked ground strike");
                    Stamina.reduceStamina(defender, 2, "for defending ground strike");

                    // --- Arm damage for blocked ground strikes ---
                    int armDamage = 4 + RandomNumber.randomInt(6); // small random damage 4-9
                    defender.armHealth -= armDamage;
                    if (defender.armHealth < 1) defender.armHealth = 1;
                    output.accept(defender.name + " takes " + armDamage + " damage to the arm from the blocked ground strike!");

                    boolean standup = Counters.attemptCounterGroundStandup(defender, attacker, TakeTurn.groundPosition);
                    if (standup) {
                        output.accept(defender.name + " uses the opening to stand up!");
                        TakeTurn.isGround = false;
                        endTurn = true;
                    } else {
                        Stamina.reduceStamina(defender, 2, "for failing to stand up");
                    }
                } else {
                    int damage = (int) (attackerPower * (0.15 + RandomNumber.randomInt(15) / 100.0));
                    boolean crit = RandomNumber.randomInt(100) <= advantaged.punchSkill / 10;
                    if (crit) damage *= 1.5;

                    // Dirty fighter check for illegal strikes from back control
                    // 0 = 0%, 1 = 2%, 2 = 4%, 3 = 6%, 4 = 8%, 5 = 10%
                    boolean illegalStrike = false;
                    if (TakeTurn.groundPosition == GroundPosition.BACK_CONTROL) {
                        int illegalChance = advantaged.dirtyFighterTendency * 2;
                        if (illegalChance > 0 && RandomNumber.randomInt(100) < illegalChance) {
                            illegalStrike = true;
                            damage = (int) (damage * 1.5);
                        }
                    }

                    if (targetHead) {
                        defender.health -= damage;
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
                    }
                    else {
                        defender.bodyHealth -= damage;
                        if (defender.bodyHealth < 1) defender.bodyHealth = 1;
                    }

                    if (illegalStrike) {
                        output.accept(advantaged.name + " lands punches to the back of " + defender.name + "'s head for " + damage + " damage! ILLEGAL STRIKE!");
                        Referee.checkFoulVision(advantaged);
                    } else {
                        output.accept(advantaged.name + " hits " +
                                defender.name + (targetHead ? " with a head punch for " + damage + " damage" : " with a body punch for " + damage + " damage"));
                    }

                    Stamina.reduceStamina(advantaged, Math.max(3, damage / 3), "for ground striking");
                    Stamina.reduceStamina(defender, Math.max(4, damage / 2), "from ground strikes");

                    Referee.recordActivity();
                }

                endTurn = true; // only one action per turn
            } else {
                // -----------------------------
                // GROUND ADVANCE / STALL DECISION
                // -----------------------------
                if (attacker == advantaged && !endTurn) {
                    staminaFactor = advantaged.stamina / 500.0;

                    // Relative grappling skill (advantaged vs disadvantaged)
                    double relativeSkill = advantaged.grapplingSkill - disadvantaged.grapplingSkill;

                    // Position modifier for dominant top positions
                    double positionModifier = 0.0;
                    switch (TakeTurn.groundPosition) {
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

                    if (TakeTurn.groundPosition == GroundPosition.BACK_CONTROL) {
                        attemptAdvance = false;
                    }

                    if (attemptAdvance) {
                        RankedGroundPosition current =
                                getRankedPosition(attacker, defender);

                        // Only attempt skips if attacker wants to improve position
                        for (int r = current.rank + 2; r <= RankedGroundPosition.ADVANTAGED_BACK_CONTROL.rank; r++) {
                            RankedGroundPosition target = RankedGroundPosition.fromRank(r);

                            if (target == null) continue;
                            if (target.rank <= current.rank) continue;

                            if (attemptGroundSkip(attacker, defender, current, target)) {

                                int skippedPositions = target.rank - current.rank;
                                output.accept(attacker.name + " EXPLODES into a dominant ground transition, moving from " + current.name() + " to " + target.name());

                                TakeTurn.groundController = attacker;

                                switch (target) {
                                    case ADVANTAGED_FULL_GUARD ->
                                            TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
                                    case ADVANTAGED_HALF_GUARD ->
                                            TakeTurn.groundPosition = GroundPosition.HALF_GUARD;
                                    case ADVANTAGED_SIDE_CONTROL ->
                                            TakeTurn.groundPosition = GroundPosition.SIDE_CONTROL;
                                    case ADVANTAGED_FULL_MOUNT ->
                                            TakeTurn.groundPosition = GroundPosition.FULL_MOUNT;
                                    case ADVANTAGED_BACK_CONTROL ->
                                            TakeTurn.groundPosition = GroundPosition.BACK_CONTROL;
                                }

                                int baseStaminaCost = 8 + (skippedPositions * 3);
                                Stamina.reduceStamina(attacker, baseStaminaCost + RandomNumber.randomInt(5),
                                        "for explosive ground transition");

                                Stamina.reduceStamina(defender, baseStaminaCost + RandomNumber.randomInt(6),
                                        "from being overpowered on the ground");

                                Referee.recordActivity();
                                endTurn = true;
                                return; // IMPORTANT: skip normal progression and exit
                            }
                        }
                        if (endTurn) {
                            return;
                        }
                        // --- ATTEMPT TO ADVANCE POSITION ---
                        switch (TakeTurn.groundPosition) {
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
                            Referee.recordActivity();
                            // Successful advance
                            switch (TakeTurn.groundPosition) {
                                case FULL_GUARD -> {
                                    TakeTurn.groundPosition = GroundPosition.HALF_GUARD;
                                    output.accept(advantaged.name + " moves to HALF GUARD!");
                                }
                                case HALF_GUARD -> {
                                    TakeTurn.groundPosition = GroundPosition.SIDE_CONTROL;
                                    output.accept(advantaged.name + " advances to SIDE CONTROL!");
                                }
                                case SIDE_CONTROL -> {
                                    TakeTurn.groundPosition = GroundPosition.FULL_MOUNT;
                                    output.accept(advantaged.name + " moves to FULL MOUNT!");
                                }
                                case FULL_MOUNT -> {
                                    TakeTurn.groundPosition = GroundPosition.BACK_CONTROL;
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

                            boolean standup = Counters.attemptCounterGroundStandup(defender, attacker, TakeTurn.groundPosition);
                            if (standup) {
                                output.accept(defender.name + " uses the opening to stand up!");
                                TakeTurn.isGround = false;
                                endTurn = true;
                            } else {
                                Stamina.reduceStamina(defender, 2, "for failing to stand up");
                            }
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
            if (!endTurn && !TakeTurn.inChokeSubmission && !TakeTurn.inLimbSubmission) {
                double baseChance = 0.03; // slightly less likely from bottom
                double skillFactor = disadvantaged.submissionSkill / 200.0;
                double staminaFactorChance = disadvantaged.stamina / 500.0 * 0.05;
                double opponentFactor = (advantaged.submissionSkill / 200.0) + (advantaged.stamina / 500.0 * 0.05);

                double submissionChance = baseChance + skillFactor + staminaFactorChance - opponentFactor;
                submissionChance = Math.max(0.05, Math.min(0.25, submissionChance));

                if (RandomNumber.randomDouble() <= submissionChance) {
                    Referee.recordActivity();
                    output.accept(disadvantaged.name + " attempts a submission from the bottom!");
                    TakeTurn.submissionAttacker = disadvantaged;
                    SubmissionEngine.chooseSubmission(attacker, defender);
                    TakeTurn.inChokeSubmission = TakeTurn.submissionType instanceof ChokeSubmission;
                    TakeTurn.inLimbSubmission = TakeTurn.submissionType instanceof LimbSubmission;
                    endTurn = true;
                }

                double escapeBase = 0.2; // 20% base chance
                double escapeModifier = 0.0;
                switch (TakeTurn.groundPosition) {
                    case FULL_GUARD -> escapeModifier = 0.1; // easiest to stand
                    case HALF_GUARD -> escapeModifier = 0.05;
                    case SIDE_CONTROL -> escapeModifier = 0.0;
                    case FULL_MOUNT -> escapeModifier = -0.05;
                    case BACK_CONTROL -> escapeModifier = -0.1; // hardest to escape
                }
                double escapeChance = escapeBase + escapeModifier + (disadvantaged.grapplingSkill - advantaged.grapplingSkill) / 200.0;
                escapeChance = Math.min(0.8, Math.max(0.05, escapeChance));

                if (RandomNumber.randomDouble() <= escapeChance) {
                    Referee.recordActivity();
                    // Move backward or stand up
                    switch (TakeTurn.groundPosition) {
                        case HALF_GUARD -> {
                            TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
                            output.accept(disadvantaged.name + " regresses to FULL GUARD!");
                        }
                        case SIDE_CONTROL -> {
                            TakeTurn.groundPosition = GroundPosition.HALF_GUARD;
                            output.accept(disadvantaged.name + " escapes to HALF GUARD!");
                        }
                        case FULL_MOUNT -> {
                            TakeTurn.groundPosition = GroundPosition.SIDE_CONTROL;
                            output.accept(disadvantaged.name + " drops back to SIDE CONTROL!");
                        }
                        case BACK_CONTROL -> {
                            TakeTurn.groundPosition = GroundPosition.FULL_MOUNT;
                            output.accept(disadvantaged.name + " slips from BACK CONTROL to FULL MOUNT!");
                        }
                        case FULL_GUARD -> {
                            // Attempt to stand up
                            TakeTurn.isGround = false;
                            TakeTurn.groundController = null;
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
                    staminaFactor = disadvantaged.stamina / 500.0;

                    // Relative grappling skill (bottom vs top)
                    double relativeSkill = disadvantaged.grapplingSkill - advantaged.grapplingSkill;

                    // Position modifier (more difficult positions reduce escape likelihood)
                    double positionModifier = 0.0;
                    switch (TakeTurn.groundPosition) {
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
                        switch (TakeTurn.groundPosition) {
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
                            Referee.recordActivity();
                            // Successful escape / regression
                            switch (TakeTurn.groundPosition) {
                                case HALF_GUARD -> {
                                    TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
                                    output.accept(disadvantaged.name + " regresses to FULL GUARD!");
                                }
                                case SIDE_CONTROL -> {
                                    TakeTurn.groundPosition = GroundPosition.HALF_GUARD;
                                    output.accept(disadvantaged.name + " escapes to HALF GUARD!");
                                }
                                case FULL_MOUNT -> {
                                    TakeTurn.groundPosition = GroundPosition.SIDE_CONTROL;
                                    output.accept(disadvantaged.name + " drops back to SIDE CONTROL!");
                                }
                                case BACK_CONTROL -> {
                                    TakeTurn.groundPosition = GroundPosition.FULL_MOUNT;
                                    output.accept(disadvantaged.name + " slips from BACK CONTROL to FULL MOUNT!");
                                }
                                case FULL_GUARD -> {
                                    TakeTurn.isGround = false;
                                    TakeTurn.groundController = null;
                                    output.accept(disadvantaged.name + " stands up from the ground!");
                                }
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
        double atkStamina = attacker.stamina / 500.0;
        double defStamina = defender.stamina / 500.0;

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


    static boolean decideCounterTakedown(Fighter attacker, Fighter defender) {
        // Stamina factor (tired fighters less likely to attempt takedown)
        double staminaFactor = Math.min(1.0, attacker.stamina / 500.0);

        // Base attack power (skill + strength)
        double armFactor = 0.85 + 0.15 * ((double) attacker.armHealth / attacker.maxArmHealth);
        double attackPower = (attacker.takedownSkill * 0.7 + attacker.strength * 0.3) * staminaFactor * armFactor;
        attackPower *= staminaFactor;
        attackPower *= 0.95 + Math.random() * 0.1;

        // Defender block power
        double defenderStaminaFactor = Math.min(1.0, defender.stamina / 500.0);
        double defensePower = defender.takedownDefSkill * 0.6 + defender.strength * 0.4;
        defensePower *= defenderStaminaFactor;
        defensePower *= 0.95 + Math.random() * 0.1;

        // Chance of success
        double successChance = attackPower / (attackPower + defensePower);

        // Add a slight bias: counters should be slightly harder than normal takedowns
        successChance *= 0.8;

        return RandomNumber.randomDouble() <= successChance;
    }

    static RankedGroundPosition getRankedPosition(Fighter attacker, Fighter defender) {

        if (TakeTurn.groundController == attacker) {
            return switch (TakeTurn.groundPosition) {
                case FULL_GUARD -> RankedGroundPosition.ADVANTAGED_FULL_GUARD;
                case HALF_GUARD -> RankedGroundPosition.ADVANTAGED_HALF_GUARD;
                case SIDE_CONTROL -> RankedGroundPosition.ADVANTAGED_SIDE_CONTROL;
                case FULL_MOUNT -> RankedGroundPosition.ADVANTAGED_FULL_MOUNT;
                case BACK_CONTROL -> RankedGroundPosition.ADVANTAGED_BACK_CONTROL;
            };
        }

        if (TakeTurn.groundController == defender) {
            return switch (TakeTurn.groundPosition) {
                case FULL_GUARD -> RankedGroundPosition.DISADVANTAGED_FULL_GUARD;
                case HALF_GUARD -> RankedGroundPosition.DISADVANTAGED_HALF_GUARD;
                case SIDE_CONTROL -> RankedGroundPosition.DISADVANTAGED_SIDE_CONTROL;
                case FULL_MOUNT -> RankedGroundPosition.DISADVANTAGED_FULL_MOUNT;
                case BACK_CONTROL -> RankedGroundPosition.DISADVANTAGED_BACK_CONTROL;
            };
        }

        return RankedGroundPosition.ADVANTAGED_FULL_MOUNT;
    }
}