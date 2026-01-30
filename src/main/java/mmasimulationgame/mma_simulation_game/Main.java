package mmasimulationgame.mma_simulation_game;

import java.util.function.Consumer;

public class Main {
    public static Consumer<String> output;
    static double previousRoundTime = 0.0;

    public static void runFight(Consumer<String> out, Consumer<Fighter[]> fighterConsumer, Consumer<String> roundConsumer, Fighter fighterA,
                                Fighter fighterB) throws InterruptedException {
        output = out;

        // Pass fighters to the controller so labels can be updated dynamically
        if (fighterConsumer != null) {
            fighterConsumer.accept(new Fighter[]{fighterA, fighterB});
        }

        // --- RESET FIGHT STATE HERE ---
        TakeTurn.isClinch = false;
        TakeTurn.isGround = false;// ensure fight starts unclenched
        previousRoundTime = 0.0; // reset turn timer


        int totalSpeed = fighterA.speed + fighterB.speed;
        int turn = 1;
        int round = 1;
        double roundTime = 0.0; // seconds
        boolean fightStopped = false;

        // --- Initialize judge score tracking at start of fight ---
        int[] fighterAScores = new int[3];
        int[] fighterBScores = new int[3];

        // Initialize referee
        Referee.initialize(50, 50);  // breakSensitivity, cutSensitivity
        TakeTurn.currentFightTime = 0.0;

        // Loop for each round
        while ((fighterA.health > 0 && fighterA.bodyHealth > 0 && fighterA.armHealth > 0 && fighterA.legHealth > 0 && !Referee.shouldStopForCuts(fighterA) && fighterA.oxygen > 0) &&
                (fighterB.health > 0 && fighterB.bodyHealth > 0 && fighterB.armHealth > 0 && fighterB.legHealth > 0 && !Referee.shouldStopForCuts(fighterB) && fighterB.oxygen > 0) &&
                round <= 3) {
            // Reset round timer
            roundTime = 4.0 + (Math.random() * 11.0);
            previousRoundTime = roundTime;

            // Reset per-round clinch control
            fighterA.controlTime = 0.0;
            fighterB.controlTime = 0.0;

            // Track start-of-round stats
            int fighterAStartHealth = fighterA.health;
            int fighterAStartBody = fighterA.bodyHealth;
            int fighterAStartLeg = fighterA.legHealth;
            int fighterAStartArm = fighterA.armHealth;
            int fighterAStartCuts = fighterA.cuts;

            int fighterBStartHealth = fighterB.health;
            int fighterBStartBody = fighterB.bodyHealth;
            int fighterBStartLeg = fighterB.legHealth;
            int fighterBStartArm = fighterB.armHealth;
            int fighterBStartCuts = fighterB.cuts;

            double fighterAOxygenDealtStart = fighterA.oxygenDepleted;
            double fighterBOxygenDealtStart = fighterB.oxygenDepleted;

            TakeTurn.inSubmission = false;
            TakeTurn.submissionAttacker = null;
            TakeTurn.submissionDefender = null;
            TakeTurn.submissionType = null;

            output.accept(String.format("\n=== Round %d Begins ===\n", round));

            // Loop for each turn in the round
            while (roundTime < 300.0 &&
                    fighterA.health > 0 && fighterA.bodyHealth > 0 && fighterA.armHealth > 0 && fighterA.legHealth > 0 && !Referee.shouldStopForCuts(fighterA) && fighterA.oxygen > 0 &&
                    fighterB.health > 0 && fighterB.bodyHealth > 0 && fighterB.armHealth > 0 && fighterB.legHealth > 0 && !Referee.shouldStopForCuts(fighterB) && fighterB.oxygen > 0) {

                output.accept(String.format("\nTurn %d | Round %d | Time %02d:%02d\n", turn, round,
                        (int) (roundTime / 60), (int) (roundTime % 60)));
                turn++;

                Messages.StartTurnMessages(fighterA, fighterB);

                Fighter attacker = TakeTurn.isClinch
                        ? decideClinchTurn(fighterA, fighterB)
                        : decideStrikingTurn(fighterA, fighterB, totalSpeed);
                Fighter defender = attacker == fighterA ? fighterB : fighterA;

                if (attacker.rockedTurns > 0) {
                    output.accept(attacker.name + " is rocked");
                }
                try {
                    double deltaTime = roundTime - previousRoundTime;

                    // Execute the turn (SINGLE CALL - BUG FIX #1)
                    TakeTurn.takeTurn(attacker, defender, deltaTime);

                    // Update fight time immediately after turn execution
                    TakeTurn.currentFightTime += deltaTime;

                    previousRoundTime = roundTime;

                    // --- Update round time based on aggression ---
                    double avgAggression = (fighterA.aggressionTendency + fighterB.aggressionTendency) / 2.0;
                    double secondsPerTurn = 20 - (avgAggression * 0.15);
                    double variation = (Math.random() * 2.0) - 1.0; // ±1 sec
                    roundTime += Math.max(0.5, secondsPerTurn + variation);


                    output.accept("--------------------");
                    // Fighter A stats
                    String fighterAStats = fighterA.name + " Health: " + fighterA.health +
                            " | Body: " + fighterA.bodyHealth +
                            " | Arm: " + fighterA.armHealth +
                            " | Leg: " + fighterA.legHealth +
                            " | Stamina: " + fighterA.stamina +
                            (fighterA.isCut ? " | Cuts: " + fighterA.cuts : "");

                    // Only show Oxygen if a choke submission is active and this fighter is being choked
                    if (TakeTurn.inChokeSubmission && TakeTurn.submissionDefender == fighterA) {
                        fighterAStats += " | Oxygen: " + (int) fighterA.oxygen + "/100";
                    }
                    output.accept(fighterAStats);

                    // Fighter B stats
                    String fighterBStats = fighterB.name + " Health: " + fighterB.health +
                            " | Body: " + fighterB.bodyHealth +
                            " | Arm: " + fighterB.armHealth +
                            " | Leg: " + fighterB.legHealth +
                            " | Stamina: " + fighterB.stamina +
                            (fighterB.isCut ? " | Cuts: " + fighterB.cuts : "");

                    // Only show Oxygen if a choke submission is active and this fighter is being choked
                    if (TakeTurn.inChokeSubmission && TakeTurn.submissionDefender == fighterB) {
                        fighterBStats += " | Oxygen: " + (int) fighterB.oxygen + "/100";
                    }
                    output.accept(fighterBStats);

                    // REMOVED: Duplicate TakeTurn.takeTurn() call (BUG FIX #1)
                    // REMOVED: Duplicate TakeTurn.currentFightTime update (BUG FIX #1)

                    // Update fighter stats live
                    if (fighterConsumer != null) {
                        fighterConsumer.accept(new Fighter[]{fighterA, fighterB});
                    }
                } catch (FightStoppedException e) {
                    fightStopped = true;
                    return;
                }
            }

            // Check for stoppage
            if (fighterA.health <= 0 || fighterA.bodyHealth <= 0 || fighterA.armHealth <= 0 || fighterA.legHealth <= 0 || Referee.shouldStopForCuts(fighterA) || fighterA.oxygen <= 0 ||
                    fighterB.health <= 0 || fighterB.bodyHealth <= 0 || fighterB.armHealth <= 0 || fighterB.legHealth <= 0 || Referee.shouldStopForCuts(fighterB) || fighterB.oxygen <= 0) {
                fightStopped = true;
                break;
            }

            // --- End of round: recover and judge ---
            if (!fightStopped) {
                output.accept("--------------------");
                fighterA.recover();
                fighterB.recover();

                // Pass the accumulated control time per fighter
                Judging.calculateJudgeScores(fighterA, fighterB,
                        fighterAStartHealth, fighterAStartBody, fighterAStartLeg, fighterAStartCuts,
                        fighterBStartHealth, fighterBStartBody, fighterBStartLeg, fighterBStartCuts,
                        fighterAScores, fighterBScores,
                        fighterA.controlTime, fighterB.controlTime,
                        fighterAOxygenDealtStart, fighterBOxygenDealtStart);
            } else {
                output.accept("\n=== Fight ended by stoppage! ===");
            }

            round++;
            int displayRound = round-1;
            if (roundConsumer != null) {
                roundConsumer.accept("Round: " + displayRound);
            }
            TakeTurn.isClinch = false;
            TakeTurn.clinchPosition = ClinchPosition.FIFTY_FIFTY; // default starting position
            TakeTurn.clinchController = null;
            TakeTurn.isGround = false;
            TakeTurn.groundPosition = GroundPosition.FULL_GUARD; // default starting position
            TakeTurn.groundController = null; // fighter in dominant ground position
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
            if (fighterAWins > fighterBWins) output.accept(fighterA.name + " wins! ===");
            else if (fighterBWins > fighterAWins) output.accept(fighterB.name + " wins! ===");
            else output.accept("Draw! ===");
        } else if (TakeTurn.inSubmission && (fighterA.oxygen <= 0 || fighterA.armHealth <= 0 || fighterA.legHealth <= 0)) {
            // Fighter A submitted (choke or limb)
            output.accept(fighterB.name + " wins by submission! ===");
        } else if (TakeTurn.inSubmission && (fighterB.oxygen <= 0 || fighterB.armHealth <= 0 || fighterB.legHealth <= 0)) {
            // Fighter B submitted (choke or limb)
            output.accept(fighterA.name + " wins by submission! ===");
        } else if (fighterA.health <= 0 || fighterA.bodyHealth <= 0 || fighterA.armHealth <= 0 || fighterA.legHealth <= 0 || fighterA.oxygen <= 0) {
            output.accept(fighterB.name + " wins by KO/TKO! ===");
        } else if (fighterB.health <= 0 || fighterB.bodyHealth <= 0 || fighterB.armHealth <= 0 || fighterB.legHealth <= 0 || fighterB.oxygen <= 0) {
            output.accept(fighterA.name + " wins by KO/TKO! ===");
        } else if (Referee.shouldStopForCuts(fighterA)) {
            output.accept(fighterB.name + " wins by Doctor's Stoppage! ===");
        } else if (Referee.shouldStopForCuts(fighterB)) {
            output.accept(fighterA.name + " wins by Doctor's Stoppage! ===");
        }

    }


    // ---------- Utility ----------
    private static Fighter decideStrikingTurn(Fighter fighterA, Fighter fighterB, int totalSpeed) {
        return RandomNumber.randomInt(totalSpeed) <= fighterA.speed ? fighterA : fighterB;
    }

    private static Fighter decideClinchTurn(Fighter fighterA, Fighter fighterB) {
        int totalStrength = fighterA.strength + fighterB.strength;
        return RandomNumber.randomInt(totalStrength) <= fighterA.strength ? fighterA : fighterB;
    }

    static class FightStoppedException extends RuntimeException {
    }

    public static void main(String[] args) throws InterruptedException {
        runFight(System.out::println, null, null, null, null);
    }
}