package mmasimulationgame.mma_simulation_game;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

public class FightController {
    @FXML
    private Label fighterAName, fighterBName;

    @FXML
    private TextArea fightText;

    private Main.Fighter fighterA, fighterB;

    @FXML
    public void initialize() {
        // Create fighters dynamically here
        fighterA = new Main.Fighter("Jon Jones", 50, 50, 50, 50, 50,
                1000, 500, 500, 500,
                50, 50, 80,
                50, 50, 50, 50, 0);

        fighterB = new Main.Fighter("Anderson Silva", 50, 50, 50, 50, 50,
                1000, 500, 500, 500,
                50, 50, 80,
                50, 50, 50, 50, 50);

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