package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

public class Stamina {
    static void reduceStamina(Fighter fighter, double baseStaminaLoss, String reason) throws
            InterruptedException {
        double variance = (Math.random() * 0.2) + 0.9;
        int staminaLoss = (int) (baseStaminaLoss * (100.0 / fighter.cardio) * variance);
        fighter.stamina -= staminaLoss;
        if (fighter.stamina < 0) fighter.stamina = 0;
        output.accept(fighter.name + " loses " + staminaLoss + " stamina " + reason + ".");
    }
}
