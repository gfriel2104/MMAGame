package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

// ---------- Turn Logic ----------
public class TakeTurn {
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
                                Messages.RecoveredMessages recoveredMessages) throws InterruptedException {
        boolean cutReducedThisTurn = false;
        boolean fightEnding = false;

        // --- Original takeTurn logic as in your current code ---
        int accuracyCheck = RandomNumber.randomInt(100);
        int defenseCheck = RandomNumber.randomInt(100);
        int criticalCheck = RandomNumber.randomInt(100);
        int ultraCriticalCheck = RandomNumber.randomInt(100);

        boolean isPunch = RandomNumber.randomInt(100) <= attacker.punchTendency;
        boolean targetHead = true;
        boolean isLegKick = false;


        // Decide which technique is being thrown
        if (isPunch) targetHead = RandomNumber.randomInt(100) <= attacker.headPunchTendency;
        else {
            boolean highKick = RandomNumber.randomInt(100) <= attacker.highKickTendency;
            if (!highKick) {
                targetHead = false;
                isLegKick = RandomNumber.randomInt(100) > attacker.bodyKickTendency;
            }
        }

        // Affect stamina of attacker
        double staminaModifier = 1.0;
        if (attacker.stamina < attacker.cardio / 4) staminaModifier = 0.85;


        int attackSkill = (int) (isPunch ? attacker.punchSkill * staminaModifier : attacker.kickSkill * staminaModifier);
        int basePower = (int) ((attacker.strength) * staminaModifier + attackSkill);
        int modifiedDefense = (int) (defender.defense * (defender.stamina < defender.cardio / 4 ? 0.85 : 1.0));

        // Modifier for attacks based on if they are rocked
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
            // --- COUNTER STRIKE ---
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
    }
}

