package mmasimulationgame.mma_simulation_game;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * Utility to reset and repopulate the fighter database.
 *
 * Run this to clear all fighters and add the 9 new fighters from FighterDatabase.
 *
 * @author MMA Simulation Game
 * @version 1.0
 */
public class DatabaseReset {

    private static final String DB_URL = "jdbc:sqlite:mma_fighters.db";

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║       MMA FIGHTER DATABASE RESET & POPULATION             ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");

        try {
            // Step 1: Clear the database
            clearDatabase();

            // Step 2: Force repopulation by calling populateDefaultFighters
            System.out.println("\n🔄 Repopulating database with new fighters...");
            FighterDatabase.initialize();  // This will call populateDefaultFighters since DB is now empty

            // Step 3: Display summary
            displayFighterSummary();

            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║  DATABASE RESET COMPLETE!                                  ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");

        } catch (Exception e) {
            System.err.println("ERROR: Failed to reset database");
            e.printStackTrace();
        }
    }

    /**
     * Clears all fighters from the database.
     */
    private static void clearDatabase() {
        System.out.println("🗑️  Clearing existing database...");

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("DELETE FROM fighters");
            System.out.println("✅ All fighters deleted successfully");

        } catch (Exception e) {
            System.err.println("❌ Failed to clear database: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * Displays summary of all fighters in database.
     */
    private static void displayFighterSummary() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                 FIGHTER ROSTER SUMMARY                     ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");

        var fighters = FighterDatabase.getFighterSummaries();

        System.out.println("\nTotal Fighters: " + fighters.size());
        System.out.println("\n" + "=".repeat(60));
        System.out.println(String.format("%-5s | %-30s", "ID", "Name"));
        System.out.println("=".repeat(60));

        for (var fighter : fighters) {
            System.out.printf("%-5d | %-30s%n", fighter.id, fighter.name);
        }

        System.out.println("=".repeat(60));
        System.out.println("\n✅ You can now select any of these fighters in the game!");
    }
}