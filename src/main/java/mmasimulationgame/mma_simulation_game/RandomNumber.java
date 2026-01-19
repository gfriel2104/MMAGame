package mmasimulationgame.mma_simulation_game;

import java.util.Random;

public class RandomNumber {
    public static int randomInt(int max) {
        return new Random().nextInt(max) + 1;
    }
}