package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;


public class Stamina {
    private static final int MIN_STAMINA_LOSS = 2;

    static void reduceStamina(Fighter fighter, double baseStaminaLoss, String reason) throws
            InterruptedException {
        // Random variance: 80% to 120%
        double variance = 0.8 + (Math.random() * 0.4);

        // Adjust by cardio (higher cardio reduces loss)
        int calculatedLoss = (int) (baseStaminaLoss * (100.0 / fighter.cardio) * variance);

        // Ensure minimum stamina loss
        int finalLoss = Math.max(calculatedLoss, MIN_STAMINA_LOSS);

        // Apply loss
        fighter.stamina -= finalLoss;
        if (fighter.stamina < 0) fighter.stamina = 0;

        output.accept(fighter.name + " loses " + finalLoss + " stamina " + reason + ".");
    }
}
