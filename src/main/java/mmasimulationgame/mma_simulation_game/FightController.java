package mmasimulationgame.mma_simulation_game;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

public class FightController {

    @FXML private Label fighterAName, fighterBName;
    @FXML private TextArea fighterAStats;
    @FXML private TextArea fighterBStats;
    @FXML private TextArea fightText;

    @FXML private TextArea roundInfo;

    private Fighter fighterA;
    private Fighter fighterB;

    @FXML
    public void initialize() {
        fighterA = new Fighter(
                "Skip Master",
                1, 1, 1, 100, 50, 50, 100,  // Max grappling, high takedown
                50,
                500, 250, 250, 250,
                600, 60, 100, 100,            // High stamina, max strength/cardio
                10, 10, 5, 5,
                50, 100,                       // High aggression, very high wrestle tendency
                0.0, 0
        );

// Weak opponent - easy to dominate
        fighterB = new Fighter(
                "Ground Dummy",
                1, 1, 100, 1, 1, 10, 1,      // Minimal grappling
                30,
                500, 250, 250, 250,
                600, 50, 30, 100,              // Low stamina, weak, poor cardio
                10, 10, 5, 5,
                1, 100,
                0.0, 0
        );
    }



    @FXML
    protected void onFightButtonClick() {
        fightText.clear();

        Thread fightThread = new Thread(() -> {
            try {
                Main.runFight(
                        this::appendFightText,
                        fighters -> updateFighterStats(fighters[0], fighters[1]), // pass the correct controller
                        this::appendRoundInfo,
                        fighterA,
                        fighterB
                );
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        fightThread.setDaemon(true);
        fightThread.start();
    }

    // --- Update both fighters' stats ---
    public void updateFighterStats(Fighter fighterA, Fighter fighterB) {
        Platform.runLater(() -> {
            fighterAName.setText(fighterA.name);
            fighterBName.setText(fighterB.name);
            fighterAStats.clear();
            fighterAStats.appendText(
                    "Health: " + fighterA.health + "\n" +
                            "Body: " + fighterA.bodyHealth + "\n" +
                            "Leg: " + fighterA.legHealth + "\n" +
                            "Stamina: " + fighterA.stamina + "\n" +
                            "Cuts: " + fighterA.cuts);


                    fighterBStats.clear();
            fighterBStats.appendText(
                    "Health: " + fighterB.health + "\n" +
                            "Body: " + fighterB.bodyHealth + "\n" +
                            "Leg: " + fighterB.legHealth + "\n" +
                            "Stamina: " + fighterB.stamina + "\n" +
                            "Cuts: " + fighterB.cuts
            );
        });
    }

    // --- Append fight log messages ---
    public void appendFightText(String message) {
        Platform.runLater(() -> {
            fightText.appendText(message + "\n");
            fightText.setScrollTop(Double.MAX_VALUE); // auto-scroll
        });
    }

    // --- Append round info ---
    public void appendRoundInfo(String message) {
        Platform.runLater(() -> {
            roundInfo.appendText(message + "\n");
            roundInfo.setScrollTop(Double.MAX_VALUE); // auto-scroll
        });
    }
}
