package mmasimulationgame.mma_simulation_game;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX Application class for the MMA Simulation Game.
 *
 * This class initializes and displays the main application window
 * with the fight interface loaded from FXML.
 *
 * Window dimensions: 1000x750 pixels
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class MMA_Simulation_Game extends Application {

    // ========================================
    // CONSTANTS
    // ========================================

    /** FXML file for the fighter selection screen UI */
    private static final String FXML_FILE = "fighter-selection.fxml";

    /** Default window width in pixels */
    private static final int WINDOW_WIDTH = 1000;

    /** Default window height in pixels */
    private static final int WINDOW_HEIGHT = 750;

    /** Window title (empty by default) */
    private static final String WINDOW_TITLE = "";

    // ========================================
    // APPLICATION STARTUP
    // ========================================

    /**
     * Starts the JavaFX application.
     *
     * Loads the fighter selection screen FXML first, allowing users to choose
     * fighters before proceeding to the fight screen.
     *
     * @param stage Primary stage provided by JavaFX
     * @throws IOException If FXML file cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        // Load FXML layout
        FXMLLoader fxmlLoader = new FXMLLoader(
                MMA_Simulation_Game.class.getResource(FXML_FILE)
        );

        // Create scene with loaded layout
        Scene scene = new Scene(fxmlLoader.load(), WINDOW_WIDTH, WINDOW_HEIGHT);

        // Configure and show stage
        stage.setTitle(WINDOW_TITLE);
        stage.setScene(scene);
        stage.show();
    }
}