package mmasimulationgame.mma_simulation_game;

import java.util.Random;

public class RandomNumber {
    public static int randomInt(int max) {
        return new Random().nextInt(max) + 1;
    }

    public static double randomDouble() {
        return new Random().nextDouble(); // 0.0..1.0
    }
}