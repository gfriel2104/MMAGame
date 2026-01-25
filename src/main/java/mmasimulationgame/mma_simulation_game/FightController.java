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
            // --- Top-heavy submission fighter ---
            fighterA = new Fighter(
                    "Ground Master",
                    10, 10, 40, 90, 90, 0, 90,  // punchSkill, kickSkill, clinchSkill, grapplingSkill, takedownSkill, takedownDefSkill, submissionSkill
                    50,                           // defense
                    500, 250, 250, 250,           // health, bodyHealth, legHealth, armHealth
                    500, 60, 70, 100,             // stamina, speed, strength, cardio
                    10, 5, 5, 5,                  // punchTendency, headPunchTendency, highKickTendency, bodyKickTendency
                    80, 80,                        // aggressionTendency, wrestleTendency
                    0.0                            // controlTime
            );

            // --- Bottom-specialist / escape artist ---
            fighterB = new Fighter(
                    "Escape Artist",
                    20, 20, 10, 40, 0, 0, 0,   // punchSkill, kickSkill, clinchSkill, grapplingSkill, takedownSkill, takedownDefSkill, submissionSkill
                    50,                            // defense
                    500, 250, 250, 250,            // health, bodyHealth, legHealth, armHealth
                    500, 55, 65, 100,              // stamina, speed, strength, cardio
                    10, 5, 5, 5,                   // punchTendency, headPunchTendency, highKickTendency, bodyKickTendency
                    40, 90,                         // aggressionTendency, wrestleTendency
                    0.0                             // controlTime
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
