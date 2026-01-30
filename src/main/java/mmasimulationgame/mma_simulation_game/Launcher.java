package mmasimulationgame.mma_simulation_game;

import javafx.application.Application;

/**
 * Application entry point for the MMA Simulation Game.
 *
 * This class serves as the main entry point when running the application.
 * It launches the JavaFX application by delegating to MMA_Simulation_Game.
 *
 * Usage:
 * Run this class to start the application.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class Launcher {

    /**
     * Main method - application entry point.
     *
     * Launches the JavaFX application.
     *
     * @param args Command line arguments (passed to JavaFX)
     */
    public static void main(String[] args) {
        Application.launch(MMA_Simulation_Game.class, args);
    }
}