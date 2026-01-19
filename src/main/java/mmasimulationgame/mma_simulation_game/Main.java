package mmasimulationgame.mma_simulation_game;

import java.util.Random;
import java.util.function.Consumer;

public class Main {
    public static Consumer<String> output;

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
                Messages.StartTurnMessages(fighterA, fighterB);

                // Decide who's turn it is (attacker Vs defender)
                Fighter attacker = decideTurn(fighterA, fighterB, totalSpeed);
                Fighter defender = attacker == fighterA ? fighterB : fighterA;

                if (attacker.rockedTurns > 0) {
                    output.accept(attacker.name + " " + rockedMessages.getRandomMessage());
                }
                try {
                    TakeTurn.takeTurn(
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
                Judging.calculateJudgeScores(fighterA, fighterB,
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
    static class FightStoppedException extends RuntimeException {
    }

    public static void main(String[] args) throws InterruptedException {
        runFight(System.out::println, null, null, null);
    }


}
