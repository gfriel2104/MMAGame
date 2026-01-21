package mmasimulationgame.mma_simulation_game;

public class Judging {

    static void calculateJudgeScores(Fighter fighterA, Fighter fighterB,
                                     int fighterAStartHealth, int fighterAStartBody, int fighterAStartLeg, int fighterAStartCuts,
                                     int fighterBStartHealth, int fighterBStartBody, int fighterBStartLeg, int fighterBStartCuts,
                                     int[] fighterAScores, int[] fighterBScores,
                                     double fighterAControlTime, double fighterBControlTime) {

        for (int judgeNumber = 0; judgeNumber < 3; judgeNumber++) {

            double decisiveness = 0.8 + Math.random() * 0.35;        // 0.8–1.15
            double dominanceSensitivity = 0.9 + Math.random() * 0.3; // 0.9–1.2
            double noiseFactor = 0.7 + Math.random() * 0.7;          // 0.7–1.4

            double baseCloseThreshold = 25;
            double baseDominantThreshold = 120;

            // --- Damage diff calculation ---
            double diff =
                    ((fighterBStartHealth - fighterB.health) - (fighterAStartHealth - fighterA.health)) +
                            ((fighterBStartBody - fighterB.bodyHealth) - (fighterAStartBody - fighterA.bodyHealth)) +
                            ((fighterBStartLeg - fighterB.legHealth) - (fighterAStartLeg - fighterA.legHealth)) +
                            0.5 * ((fighterBStartCuts - fighterB.cuts) - (fighterAStartCuts - fighterA.cuts));

            // --- Control time difference (already weighted per turn) ---
            double controlTimeDiff = fighterAControlTime - fighterBControlTime;

            // Weight control lightly relative to damage
            double adjustedDiff = diff * noiseFactor * decisiveness + controlTimeDiff * 0.5;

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
                } else {
                    fighterAScore = 9;
                    fighterBScore = 10; // standard round for B
                }
            }

            fighterAScores[judgeNumber] += fighterAScore;
            fighterBScores[judgeNumber] += fighterBScore;
        }
    }
}
