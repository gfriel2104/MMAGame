package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

public class KnockdownSystem {

    /**
     * Check if a rocked fighter gets knocked down
     * Higher damage and worse condition = more likely to fall
     *
     * @param defender the fighter who might get knocked down
     * @param damage the damage from the strike that rocked them
     * @return true if fighter is knocked down
     */
    public static boolean checkKnockdown(Fighter defender, int damage) {
        // Base knockdown chance when rocked
        double baseChance = 0.30; // 30% base when rocked

        // Factors that increase knockdown chance
        double damageModifier = Math.min(1.5, damage / 400.0); // Heavy damage increases chance
        double healthModifier = 1.0 + (1.0 - (defender.health / (double) defender.maxHealth)); // Low health = more knockdowns
        double staminaModifier = 1.0 + (1.0 - (defender.stamina / 500.0)) * 0.5; // Tired fighters fall easier

        // Calculate final chance
        double knockdownChance = baseChance * damageModifier * healthModifier * staminaModifier;
        knockdownChance = Math.min(0.85, knockdownChance); // Cap at 85%

        return RandomNumber.randomDouble() <= knockdownChance;
    }

    /**
     * Decide if the standing fighter should follow to the ground or let opponent stand
     *
     * Decision based on:
     * - Relative grappling skill
     * - Relative striking skill
     * - Current stamina levels
     * - Ground vs striking advantage
     *
     * @param standing the fighter still standing
     * @param knocked the fighter who was knocked down
     * @return true if standing fighter follows to ground, false if lets them stand
     */
    public static boolean shouldFollowToGround(Fighter standing, Fighter knocked) {
        // Calculate advantages

        // 1. Grappling advantage (ground game)
        double grapplingAdvantage =
                (standing.grapplingSkill + standing.submissionSkill) -
                        (knocked.grapplingSkill + knocked.submissionSkill);
        grapplingAdvantage /= 200.0; // Normalize to -1.0 to 1.0 range

        // 2. Striking advantage (standing game)
        double strikingAdvantage =
                (standing.punchSkill + standing.kickSkill) -
                        (knocked.punchSkill + knocked.kickSkill);
        strikingAdvantage /= 200.0; // Normalize to -1.0 to 1.0 range

        // 3. Stamina comparison (tired fighters prefer their strength)
        double staminaRatio = standing.stamina / 500.0;

        // 4. Opponent's current condition
        double opponentHealthRatio = knocked.health / (double) knocked.maxHealth;
        double opponentStaminaRatio = knocked.stamina / 500.0;

        // Decision logic:
        // - If you're much better at grappling, follow to ground
        // - If you're much better at striking, let them stand (finish them standing)
        // - If opponent is badly hurt, prefer your strength to finish
        // - If you're tired, prefer your best skillset

        double followScore = 0.0;

        // Grappling advantage strongly favors going to ground
        followScore += grapplingAdvantage * 2.0;

        // Striking advantage favors staying standing
        followScore -= strikingAdvantage * 1.5;

        // If opponent is badly hurt and you're good at striking, finish standing
        if (opponentHealthRatio < 0.4 && strikingAdvantage > 0.3) {
            followScore -= 1.0; // Strong preference to finish standing
        }

        // If opponent is badly hurt and you're good at grappling, finish on ground
        if (opponentHealthRatio < 0.4 && grapplingAdvantage > 0.3) {
            followScore += 1.0; // Strong preference to finish on ground
        }

        // If you're tired, lean toward your strength
        if (staminaRatio < 0.4) {
            if (grapplingAdvantage > strikingAdvantage) {
                followScore += 0.5; // Tired but good grappler? Ground is safer
            } else {
                followScore -= 0.5; // Tired but good striker? Finish standing
            }
        }

        // If opponent is very tired, grapplers want to capitalize on ground
        if (opponentStaminaRatio < 0.3 && grapplingAdvantage > 0) {
            followScore += 0.8;
        }

        // Wrestler mentality: fighters with high takedown skill tend to follow
        double wrestlerBias = (standing.takedownSkill / 100.0) * 0.3;
        followScore += wrestlerBias;

        // Add some randomness for unpredictability
        followScore += (RandomNumber.randomDouble() - 0.5) * 0.4;

        // Final decision: positive score = follow, negative = let stand
        return followScore > 0;
    }

    /**
     * Execute knockdown sequence
     * 1. Check if knocked down
     * 2. If yes, decide whether to follow to ground
     * 3. Set appropriate game state
     *
     * @param attacker the fighter who landed the strike
     * @param defender the rocked fighter
     * @param damage the damage from the rocking strike
     * @throws InterruptedException
     */
    public static void handleKnockdown(Fighter attacker, Fighter defender, int damage) throws InterruptedException {
        // Check if fighter gets knocked down
        if (!checkKnockdown(defender, damage)) {
            return; // No knockdown, continue normally
        }

        // Fighter is knocked down!
        output.accept(defender.name + " is KNOCKED DOWN!");

        // Track knockdown for judging
        defender.knockdowns++;

        // Decide if attacker follows to ground
        boolean followToGround = shouldFollowToGround(attacker, defender);

        if (followToGround) {
            // Attacker follows to ground, takes full guard
            output.accept(attacker.name + " follows " + defender.name + " to the ground!");

            TakeTurn.isGround = true;
            TakeTurn.isClinch = false;
            TakeTurn.groundPosition = GroundPosition.FULL_GUARD;
            TakeTurn.groundController = attacker;

            // Record referee activity
            Referee.recordActivity();

            // Small stamina cost for following to ground
            Stamina.reduceStamina(attacker, 5, "for following to the ground");
            Stamina.reduceStamina(defender, 8, "for being knocked down");

        } else {
            // Attacker lets them stand back up
            output.accept(attacker.name + " lets " + defender.name + " stand back up!");

            // Defender takes time to get up (stamina cost)
            Stamina.reduceStamina(defender, 12, "for getting knocked down and standing up");

            // No state change - fight remains standing
        }
    }

    /**
     * Get explanation for decision (for debugging/display)
     *
     * @param standing the standing fighter
     * @param knocked the knocked down fighter
     * @return explanation string
     */
    public static String getDecisionExplanation(Fighter standing, Fighter knocked) {
        double grapplingAdvantage =
                (standing.grapplingSkill + standing.submissionSkill) -
                        (knocked.grapplingSkill + knocked.submissionSkill);

        double strikingAdvantage =
                (standing.punchSkill + standing.kickSkill) -
                        (knocked.punchSkill + knocked.kickSkill);

        boolean followToGround = shouldFollowToGround(standing, knocked);

        if (followToGround) {
            if (grapplingAdvantage > 30) {
                return standing.name + " has a significant grappling advantage";
            } else if (knocked.health < knocked.maxHealth * 0.4) {
                return standing.name + " wants to finish on the ground";
            } else {
                return standing.name + " prefers the ground game";
            }
        } else {
            if (strikingAdvantage > 30) {
                return standing.name + " has a significant striking advantage";
            } else if (knocked.health < knocked.maxHealth * 0.4) {
                return standing.name + " wants to finish standing";
            } else {
                return standing.name + " prefers to keep it standing";
            }
        }
    }
}