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
        // Create fighters dynamically
        fighterA = new Fighter(
                "Ground Master",
                10, 10, 80, 90, 50, 60, 50,
                500, 250, 250, 250, 500, 60, 70, 100,
                10, 5, 5, 5, 50, 80, 0.0
        );

        fighterB = new Fighter(
                "Escape Artist",
                20, 20, 10, 50, 30, 80, 60,
                500, 250, 250, 250, 500, 55, 65, 100,
                10, 5, 5, 5, 40, 40, 0.0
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
