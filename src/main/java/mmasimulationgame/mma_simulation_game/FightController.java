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
                "Oscillator A",

                20, 20, 0, 80, 80, 20, 40,
                500,250,250,
                500, 60,  70, 100,
                10, 10,10,10,
                55,85,0
        );


        fighterB = new Fighter(
                "Oscillator B",
                80, 60, 70, 40, 0, 100,80,
                500,250,250,
                500, 58,  72, 100,
                70, 60,15,40,
                70,0,0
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