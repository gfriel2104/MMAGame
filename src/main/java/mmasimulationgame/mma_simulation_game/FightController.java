package mmasimulationgame.mma_simulation_game;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

public class FightController {
    @FXML
    private Label fighterAName, fighterBName;

    @FXML
    private TextArea fightText;

    private Fighter fighterA, fighterB;

    @FXML
    public void initialize() {
        // Create fighters dynamically here
        fighterA = new Fighter(
                "Ground Master",
                10, 10, 10,      // punchSkill, kickSkill, clinchSkill (low)
                90, 90, 60,       // grapplingSkill, takedownSkill, takedownDefSkill (high)
                50,               // defense
                500, 250, 250,    // health, bodyHealth, legHealth
                500, 60, 70, 100, // stamina, speed, strength, cardio
                10, 5, 5, 5,      // punchTendency, headPunchTendency, highKickTendency, bodyKickTendency (very low)
                50,               // aggressionTendency (moderate)
                80,               // wrestleTendency (high, wants takedowns)
                0.0               // controlTime (not relevant for test)
        );



        fighterB = new Fighter(
                "Escape Artist",
                20, 20, 10,      // punchSkill, kickSkill, clinchSkill (low-moderate)
                50, 30, 80,       // grapplingSkill, takedownSkill, takedownDefSkill (moderate grappling, high defense)
                60,               // defense
                500, 250, 250,    // health, bodyHealth, legHealth
                500, 55, 65, 100, // stamina, speed, strength, cardio
                10, 5, 5, 5,      // punchTendency, headPunchTendency, highKickTendency, bodyKickTendency (very low)
                40,               // aggressionTendency (moderate)
                40,               // wrestleTendency (moderate)
                0.0               // controlTime
        );




        // Update labels immediately
        fighterAName.setText(fighterA.name);
        fighterBName.setText(fighterB.name);
    }

    @FXML
    protected void onFightButtonClick() {
        fightText.clear();

        Thread fightThread = new Thread(() -> {
            try {
                Main.runFight(
                        message -> {
                            try { Thread.sleep(10); } catch (InterruptedException ignored) {}
                            javafx.application.Platform.runLater(() ->
                                    fightText.appendText(message + "\n")
                            );
                        },
                        fighters -> {}, // optional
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
}