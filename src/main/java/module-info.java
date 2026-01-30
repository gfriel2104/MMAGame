module mmasimulationgame.mma_simulation_game {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;


    opens mmasimulationgame.mma_simulation_game to javafx.fxml;
    exports mmasimulationgame.mma_simulation_game;
}