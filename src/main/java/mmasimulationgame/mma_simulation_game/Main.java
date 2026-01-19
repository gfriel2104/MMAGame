package mmasimulationgame.mma_simulation_game;

import java.util.Random;
import java.util.function.Consumer;

public class Main {
    private static Consumer<String> output;

    public static void runFight(Consumer<String> out, Consumer<Fighter[]> fighterConsumer, Fighter fighterA,
                                Fighter fighterB) throws InterruptedException {
        output = out;

        // Pass fighters to the controller so labels can be updated dynamically
        if (fighterConsumer != null) {
            fighterConsumer.accept(new Fighter[]{fighterA, fighterB});
        }

        // Messages
        Messages.HeavyHeadPunchMessages heavyHeadPunchMessages = new Messages.HeavyHeadPunchMessages();
        Messages.LightHeadPunchMessages lightHeadPunchMessages = new Messages.LightHeadPunchMessages();
        Messages.LightBodyPunchMessages lightBodyPunchMessages = new Messages.LightBodyPunchMessages();
        Messages.HeavyBodyPunchMessages heavyBodyPunchMessages = new Messages.HeavyBodyPunchMessages();
        Messages.LightLegKickMessages lightLegKickMessages = new Messages.LightLegKickMessages();
        Messages.HeavyLegKickMessages heavyLegKickMessages = new Messages.HeavyLegKickMessages();
        Messages.LightBodyKickMessages lightBodyKickMessages = new Messages.LightBodyKickMessages();
        Messages.HeavyBodyKickMessages heavyBodyKickMessages = new Messages.HeavyBodyKickMessages();
        Messages.LightHeadKickMessages lightHeadKickMessages = new Messages.LightHeadKickMessages();
        Messages.HeavyHeadKickMessages heavyHeadKickMessages = new Messages.HeavyHeadKickMessages();

        Messages.MissedHeadPunchMessages missedHeadPunchMessages = new Messages.MissedHeadPunchMessages();
        Messages.BlockedHeadPunchMessages blockedHeadPunchMessages = new Messages.BlockedHeadPunchMessages();
        Messages.MissedBodyPunchMessages missedBodyPunchMessages = new Messages.MissedBodyPunchMessages();
        Messages.BlockedBodyPunchMessages blockedBodyPunchMessages = new Messages.BlockedBodyPunchMessages();
        Messages.MissedLegKickMessages missedLegKickMessages = new Messages.MissedLegKickMessages();
        Messages.BlockedLegKickMessages blockedLegKickMessages = new Messages.BlockedLegKickMessages();
        Messages.MissedBodyKickMessages missedBodyKickMessages = new Messages.MissedBodyKickMessages();
        Messages.BlockedBodyKickMessages blockedBodyKickMessages = new Messages.BlockedBodyKickMessages();
        Messages.MissedHeadKickMessages missedHeadKickMessages = new Messages.MissedHeadKickMessages();
        Messages.BlockedHeadKickMessages blockedHeadKickMessages = new Messages.BlockedHeadKickMessages();

        Messages.RockedMessages rockedMessages = new Messages.RockedMessages();
        Messages.RecoveredMessages recoveredMessages = new Messages.RecoveredMessages();

        StartTurnMessages startTurnMessages = new StartTurnMessages();

        int totalSpeed = fighterA.speed + fighterB.speed;
        int turn = 1;
        int round = 1;
        double roundTime = 0.0; // seconds
        boolean fightStopped = false;

        // --- Initialize judge score tracking at start of fight ---
        int[] fighterAScores = new int[3]; // cumulative scores per judge
        int[] fighterBScores = new int[3]; // cumulative scores per judge

        // Loop for each round of the fight
        while ((fighterA.health > 0 && fighterA.bodyHealth > 0 && fighterA.legHealth > 0 && fighterA.cuts > 0) &&
                (fighterB.health > 0 && fighterB.bodyHealth > 0 && fighterB.legHealth > 0 && fighterB.cuts > 0) &&
                round <= 3)
        {
            // Reset round timer: start between 4 and 15 seconds
            roundTime = 4.0 + (Math.random() * 11.0); // 4 + [0,11) → 4–15 seconds

            // Track start-of-round stats for judge
            int fighterAStartHealth = fighterA.health;
            int fighterAStartBody = fighterA.bodyHealth;
            int fighterAStartLeg = fighterA.legHealth;
            int fighterAStartCuts = fighterA.cuts;

            int fighterBStartHealth = fighterB.health;
            int fighterBStartBody = fighterB.bodyHealth;
            int fighterBStartLeg = fighterB.legHealth;
            int fighterBStartCuts = fighterB.cuts;

            output.accept(String.format("\n=== Round %d Begins ===\n", round));

            // Look for each turn in the round
            while (roundTime < 300.0 &&
                    fighterA.health > 0 && fighterA.bodyHealth > 0 && fighterA.legHealth > 0 && fighterA.cuts > 0 &&
                    fighterB.health > 0 && fighterB.bodyHealth > 0 && fighterB.legHealth > 0 && fighterB.cuts > 0) {

                output.accept(String.format("\nTurn %d | Round %d | Time %02d:%02d\n", turn, round,
                        (int) (roundTime / 60), (int) (roundTime % 60)));
                turn++;

                // --- Random start-of-turn message ---
                startTurnMessages.printRandomMessage(fighterA, fighterB);

                // Decide who's turn it is (attacker Vs defender)
                Fighter attacker = decideTurn(fighterA, fighterB, totalSpeed);
                Fighter defender = attacker == fighterA ? fighterB : fighterA;

                if (attacker.rockedTurns > 0) {
                    output.accept(attacker.name + " " + rockedMessages.getRandomMessage());
                }
                try {
                    takeTurn(
                            attacker, defender,
                            missedHeadPunchMessages, blockedHeadPunchMessages,
                            missedBodyPunchMessages, blockedBodyPunchMessages,
                            missedLegKickMessages, blockedLegKickMessages,
                            missedBodyKickMessages, blockedBodyKickMessages,
                            missedHeadKickMessages, blockedHeadKickMessages,
                            lightBodyPunchMessages, heavyBodyPunchMessages,
                            lightHeadPunchMessages, heavyHeadPunchMessages,
                            lightLegKickMessages, heavyLegKickMessages,
                            lightBodyKickMessages, heavyBodyKickMessages,
                            lightHeadKickMessages, heavyHeadKickMessages,
                            recoveredMessages
                    );

                    // --- Update round time based on aggression ---
                    double avgAggression = (fighterA.aggressionTendency + fighterB.aggressionTendency) / 2.0;
                    double secondsPerTurn = 20 - (avgAggression * 0.15);
                    double variation = (Math.random() * 2.0) - 1.0; // ±1 sec
                    roundTime += Math.max(0.5, secondsPerTurn + variation); // minimum 0.5s per turn
                    output.accept("--------------------");
                    output.accept(fighterA.name + " Health: " + fighterA.health +
                            " | Body: " + fighterA.bodyHealth +
                            " | Leg: " + fighterA.legHealth +
                            " | Stamina: " + fighterA.stamina);
                    if (fighterA.isCut) output.accept(" | Cuts: " + fighterA.cuts);
                    //output.accept("");

                    output.accept(fighterB.name + " Health: " + fighterB.health +
                            " | Body: " + fighterB.bodyHealth +
                            " | Leg: " + fighterB.legHealth +
                            " | Stamina: " + fighterB.stamina);
                    if (fighterB.isCut) output.accept(" | Cuts: " + fighterB.cuts);
                    //output.accept("");
                } catch (FightStoppedException e) {
                    fightStopped = true;
                    return; // end fight immediately
                }
            }


            // check for stoppage after each turn
            if (fighterA.health <= 0 || fighterA.bodyHealth <= 0 || fighterA.legHealth <= 0 ||
                    fighterB.health <= 0 || fighterB.bodyHealth <= 0 || fighterB.legHealth <= 0) {
                fightStopped = true;
                break; // immediately exit the round loop
            }

            // --- End of round: recover stamina, health, body, leg, and cuts ---
            if (!fightStopped) {
                output.accept("--------------------");
                fighterA.recover();
                fighterB.recover();
                calculateJudgeScores(fighterA, fighterB,
                        fighterAStartHealth, fighterAStartBody, fighterAStartLeg, fighterAStartCuts,
                        fighterBStartHealth, fighterBStartBody, fighterBStartLeg, fighterBStartCuts,
                        fighterAScores, fighterBScores);
            } else {
                output.accept("\n=== Fight ended by stoppage! ===");
            }

            // --- Increment round ---
            round++;
        }

        // --- Fight over: announce final scores ---
        if (!fightStopped) {
            output.accept("\n=== Final Scores ===");
            for (int j = 0; j < 3; j++) {
                output.accept("Judge " + (j + 1) + ": " + fighterA.name + " " +
                        fighterAScores[j] + " - " + fighterBScores[j] + " " + fighterB.name);
            }

            int fighterAWins = 0;
            int fighterBWins = 0;
            for (int j = 0; j < 3; j++) {
                if (fighterAScores[j] > fighterBScores[j]) fighterAWins++;
                else if (fighterBScores[j] > fighterAScores[j]) fighterBWins++;
            }

            output.accept("\n=== Fight Result: ");
            if (fighterAWins > fighterBWins) {
                output.accept(fighterA.name + " wins! ===");
            } else if (fighterBWins > fighterAWins) {
                output.accept(fighterB.name + " wins! ===");
            } else {
                output.accept("Draw! ===");
            }
        } else if (fighterA.health <= 0 || fighterA.bodyHealth <= 0 || fighterA.legHealth <= 0) {
            output.accept(fighterB.name + " wins by KO/TKO! ===");
        } else if (fighterB.health <= 0 || fighterB.bodyHealth <= 0 || fighterB.legHealth <= 0) {
            output.accept(fighterA.name + " wins by KO/TKO! ===");
        }
    }

    // ---------- Utility ----------
    private static Fighter decideTurn(Fighter fighterA, Fighter fighterB, int totalSpeed) {
        return RandomNumber.randomInt(totalSpeed) <= fighterA.speed ? fighterA : fighterB;
    }

    // ---------- Turn Logic ----------
    private static void takeTurn(
            Fighter attacker, Fighter defender,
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
            Messages.RecoveredMessages recoveredMessages
    ) throws InterruptedException {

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
            reduceStamina(attacker, 5, "for missing");
            // --- COUNTER STRIKE ---
            attemptCounter(defender, attacker);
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
            reduceStamina(attacker, 3, "for blocked attack");
            reduceStamina(defender, 2, "for defending");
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

            if (crit) reduceStamina(attacker, 15, "for heavy strike");
            else reduceStamina(attacker, 7, "for attacking");
            reduceStamina(defender, 6 + (targetHead ? 0 : 3), "for being hit");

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

    private static void attemptCounter(Fighter counterAttacker, Fighter originalAttacker) throws
            InterruptedException {
        int relevantSkill = RandomNumber.randomInt(100) < counterAttacker.punchTendency ? counterAttacker.punchSkill : counterAttacker.kickSkill;
        double chance = (counterAttacker.speed + relevantSkill) / 300.0;
        if (Math.random() < chance) {
            boolean isPunch = RandomNumber.randomInt(100) <= counterAttacker.punchTendency;
            boolean targetHead = true;
            boolean isLegKick = false;

            if (isPunch) targetHead = RandomNumber.randomInt(100) <= counterAttacker.headPunchTendency;
            else {
                boolean highKick = RandomNumber.randomInt(100) <= counterAttacker.highKickTendency;
                if (!highKick) {
                    targetHead = false;
                    isLegKick = RandomNumber.randomInt(100) > counterAttacker.bodyKickTendency;
                }
            }

            performCounter(counterAttacker, originalAttacker, isPunch, targetHead, isLegKick);
        }
    }

    private static void performCounter(Fighter attacker, Fighter defender, boolean isPunch, boolean targetHead,
                                       boolean isLegKick) throws InterruptedException {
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

        reduceStamina(attacker, 7, "for the landing a counter");
        reduceStamina(defender, 6 + (targetHead ? 0 : 3), "from being being hit by a counter");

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
                    throw new FightStoppedException();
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


    private static void reduceStamina(Fighter fighter, double baseStaminaLoss, String reason) throws
            InterruptedException {
        double variance = (Math.random() * 0.2) + 0.9;
        int staminaLoss = (int) (baseStaminaLoss * (100.0 / fighter.cardio) * variance);
        fighter.stamina -= staminaLoss;
        if (fighter.stamina < 0) fighter.stamina = 0;
        output.accept(fighter.name + " loses " + staminaLoss + " stamina " + reason + ".");
    }

    static class Fighter {
        String name;
        int punchSkill, kickSkill, speed, strength;
        int health, bodyHealth, legHealth;
        int defense, cardio, stamina;
        int rockedTurns = 0;

        int punchTendency;
        int headPunchTendency;
        int highKickTendency;
        int bodyKickTendency;
        int aggressionTendency;

        int maxHealth, maxBodyHealth, maxLegHealth, maxStamina;

        // --- CUT MECHANIC ---
        int lacerationResistance = 10;
        boolean isCut = false;
        int cuts = 1;

        Fighter(String name, int punchSkill, int kickSkill, int speed, int strength, int cardio,
                int health, int bodyHealth, int legHealth, int stamina,
                int defense, int punchSkill2, int kickSkill2,
                int punchTendency, int headPunchTendency,
                int highKickTendency, int bodyKickTendency,
                int aggressionTendency) {

            this.name = name;
            this.punchSkill = punchSkill2;
            this.kickSkill = kickSkill2;
            this.speed = speed;
            this.strength = strength;
            this.health = health;
            this.bodyHealth = bodyHealth;
            this.legHealth = legHealth;
            this.defense = defense;
            this.cardio = cardio;
            this.stamina = stamina;

            this.punchTendency = punchTendency;
            this.headPunchTendency = headPunchTendency;
            this.highKickTendency = highKickTendency;
            this.bodyKickTendency = bodyKickTendency;
            this.aggressionTendency = aggressionTendency;

            this.maxHealth = health;
            this.maxBodyHealth = bodyHealth;
            this.maxLegHealth = legHealth;
            this.maxStamina = stamina;
        }

        void recover() {
            Random rand = new Random();

            int staminaRec = (int) ((maxStamina - stamina) * (0.15 + rand.nextDouble() * 0.1));
            int healthRec = (int) ((maxHealth - health) * (0.03 + rand.nextDouble() * 0.02));
            int bodyRec = (int) ((maxBodyHealth - bodyHealth) * (0.07 + rand.nextDouble() * 0.03));
            int legRec = (int) ((maxLegHealth - legHealth) * (0.07 + rand.nextDouble() * 0.03));

            stamina += staminaRec;
            health += healthRec;
            bodyHealth += bodyRec;
            legHealth += legRec;

            if (stamina > maxStamina) stamina = maxStamina;
            if (health > maxHealth) health = maxHealth;
            if (bodyHealth > maxBodyHealth) bodyHealth = maxBodyHealth;
            if (legHealth > maxLegHealth) legHealth = maxLegHealth;

            // --- Recover some cuts if the fighter is cut ---
            if (isCut) {
                int cutsRecovery = (int) ((100 - cuts) * (0.10 + rand.nextDouble() * 0.05)); // Recover 10-15% of missing cuts
                cuts += cutsRecovery;
                if (cuts > 100) cuts = 100;
            }

            output.accept(String.format("%s recovers %d stamina, %d health, %d body, %d leg",
                    name, staminaRec, healthRec, bodyRec, legRec));
            if (isCut)
                output.accept(String.format(", and %d cuts", (int) ((100 - cuts) * (0.10 + rand.nextDouble() * 0.05))));
            //output.accept(".");
        }

    }

    static class StartTurnMessages {
        String[] generalMessages = {" looks focused.", " shakes his arms out, waiting for his moment."};
        String[] exhaustedMessages = {" is exhausted.", " is breathing heavily."};

        void printRandomMessage(Fighter fighterA, Fighter fighterB) {
            if (RandomNumber.randomInt(100) > 20) return; // 20% chance
            Fighter f = RandomNumber.randomInt(100) <= 50 ? fighterA : fighterB;
            boolean exhausted = f.stamina < f.cardio / 4 && RandomNumber.randomInt(100) <= 20;
            String message = exhausted ? exhaustedMessages[RandomNumber.randomInt(exhaustedMessages.length) - 1]
                    : generalMessages[RandomNumber.randomInt(generalMessages.length) - 1];
            output.accept(f.name + message);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        runFight(System.out::println, null, null, null);
    }

    private static void calculateJudgeScores(Fighter fighterA, Fighter fighterB,
                                             int fighterAStartHealth, int fighterAStartBody, int fighterAStartLeg, int fighterAStartCuts,
                                             int fighterBStartHealth, int fighterBStartBody, int fighterBStartLeg, int fighterBStartCuts,
                                             int[] fighterAScores, int[] fighterBScores) {
        for (int judgeNumber = 0; judgeNumber < 3; judgeNumber++) {

            double decisiveness = 0.8 + Math.random() * 0.35;        // 0.8–1.15
            double dominanceSensitivity = 0.9 + Math.random() * 0.3; // 0.9–1.2
            double noiseFactor = 0.7 + Math.random() * 0.7;         // 0.7–1.4

            double baseCloseThreshold = 25;
            double baseDominantThreshold = 120;

            double diff =
                    ((fighterBStartHealth - fighterB.health) - (fighterAStartHealth - fighterA.health)) +
                            ((fighterBStartBody - fighterB.bodyHealth) - (fighterAStartBody - fighterA.bodyHealth)) +
                            ((fighterBStartLeg - fighterB.legHealth) - (fighterAStartLeg - fighterA.legHealth)) +
                            0.5 * ((fighterBStartCuts - fighterB.cuts) - (fighterAStartCuts - fighterA.cuts));

            double adjustedDiff = diff * noiseFactor * decisiveness;

            double effectiveCloseThreshold = baseCloseThreshold / decisiveness;
            double effectiveDominantThreshold = baseDominantThreshold * dominanceSensitivity * 1.3; // higher → rarer 10-8

            int fighterAScore = 10;
            int fighterBScore = 10;

            if (Math.abs(adjustedDiff) < effectiveCloseThreshold) {
                fighterAScore = 10;
                fighterBScore = 10; // very close round
            } else if (Math.abs(adjustedDiff) >= effectiveDominantThreshold) {
                if (adjustedDiff > 0) {
                    fighterAScore = 10;
                    fighterBScore = 8; // dominant round for A
                } else {
                    fighterAScore = 8;
                    fighterBScore = 10; // dominant round for B
                }
            } else {
                if (adjustedDiff > 0) {
                    fighterAScore = 10;
                    fighterBScore = 9; // standard round for A
                }
            }
            fighterAScores[judgeNumber] += fighterAScore;
            fighterBScores[judgeNumber] += fighterBScore;
        }
    }

    static class FightStoppedException extends RuntimeException {
    }
}
