package mmasimulationgame.mma_simulation_game;

import java.util.List;
import java.util.Scanner;

/**
 * Command-line utility for managing fighters in the database.
 *
 * This class provides a simple text-based interface for:
 * - Viewing all fighters
 * - Adding new fighters
 * - Editing existing fighters
 * - Deleting fighters
 *
 * Run this class directly to manage your fighter roster before you
 * build the full UI for fighter selection.
 *
 * @author MMA Simulation Game
 * @version 1.0
 */
public class FighterManager {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        FighterDatabase.initialize();

        System.out.println("=================================");
        System.out.println("  MMA Fighter Database Manager");
        System.out.println("=================================\n");

        boolean running = true;
        while (running) {
            displayMenu();
            int choice = getIntInput("Enter choice: ");
            System.out.println();

            switch (choice) {
                case 1 -> listAllFighters();
                case 2 -> viewFighterDetails();
                case 3 -> addNewFighter();
                case 4 -> editFighter();
                case 5 -> deleteFighter();
                case 6 -> addPresetFighters();
                case 0 -> running = false;
                default -> System.out.println("Invalid choice. Please try again.\n");
            }
        }

        System.out.println("\nGoodbye!");
        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("1. List all fighters");
        System.out.println("2. View fighter details");
        System.out.println("3. Add new fighter");
        System.out.println("4. Edit fighter");
        System.out.println("5. Delete fighter");
        System.out.println("6. Add preset fighters");
        System.out.println("0. Exit");
        System.out.println();
    }

    private static void listAllFighters() {
        System.out.println("=== ALL FIGHTERS ===\n");
        List<FighterDatabase.FighterSummary> fighters = FighterDatabase.getFighterSummaries();

        if (fighters.isEmpty()) {
            System.out.println("No fighters in database.\n");
            return;
        }

        System.out.printf("%-5s %-30s%n", "ID", "Name");
        System.out.println("─".repeat(40));
        for (FighterDatabase.FighterSummary f : fighters) {
            System.out.printf("%-5d %-30s%n", f.id, f.name);
        }
        System.out.println();
    }

    private static void viewFighterDetails() {
        listAllFighters();
        int id = getIntInput("Enter fighter ID to view: ");

        Fighter fighter = FighterDatabase.getFighterById(id);
        if (fighter == null) {
            System.out.println("Fighter not found.\n");
            return;
        }

        System.out.println("\n=== " + fighter.name.toUpperCase() + " ===");
        System.out.println("\nCombat Skills:");
        System.out.printf("  Punch: %d | Kick: %d | Defense: %d%n",
                fighter.punchSkill, fighter.kickSkill, fighter.defense);
        System.out.printf("  Clinch: %d | Grappling: %d%n",
                fighter.clinchSkill, fighter.grapplingSkill);
        System.out.printf("  Takedown: %d | TD Defense: %d%n",
                fighter.takedownSkill, fighter.takedownDefSkill);
        System.out.printf("  Submission: %d%n", fighter.submissionSkill);

        System.out.println("\nPhysical Attributes:");
        System.out.printf("  Health: %d | Body: %d | Leg: %d | Arm: %d%n",
                fighter.health, fighter.bodyHealth, fighter.legHealth, fighter.armHealth);
        System.out.printf("  Stamina: %d | Speed: %d%n", fighter.stamina, fighter.speed);
        System.out.printf("  Strength: %d | Cardio: %d%n", fighter.strength, fighter.cardio);

        System.out.println("\nFighting Style:");
        System.out.printf("  Head Punch: %d%% | Punch: %d%%%n",
                fighter.headPunchTendency, fighter.punchTendency);
        System.out.printf("  High Kick: %d%% | Body Kick: %d%%%n",
                fighter.highKickTendency, fighter.bodyKickTendency);
        System.out.printf("  Aggression: %d%% | Wrestle: %d%%%n",
                fighter.aggressionTendency, fighter.wrestleTendency);
        System.out.println();
    }

    private static void addNewFighter() {
        System.out.println("=== ADD NEW FIGHTER ===\n");

        String name = getStringInput("Fighter name: ");

        System.out.println("\nCombat Skills (0-100):");
        int punchSkill = getIntInput("Punch skill: ");
        int kickSkill = getIntInput("Kick skill: ");
        int clinchSkill = getIntInput("Clinch skill: ");
        int grapplingSkill = getIntInput("Grappling skill: ");
        int takedownSkill = getIntInput("Takedown skill: ");
        int takedownDefSkill = getIntInput("Takedown defense: ");
        int submissionSkill = getIntInput("Submission skill: ");
        int defense = getIntInput("Defense: ");

        System.out.println("\nPhysical Attributes:");
        int health = getIntInput("Health (default 500): ", 500);
        int bodyHealth = getIntInput("Body health (default 250): ", 250);
        int legHealth = getIntInput("Leg health (default 250): ", 250);
        int armHealth = getIntInput("Arm health (default 250): ", 250);
        int stamina = getIntInput("Stamina (default 600): ", 600);
        int speed = getIntInput("Speed (default 60): ", 60);
        int strength = getIntInput("Strength (default 100): ", 100);
        int cardio = getIntInput("Cardio (default 100): ", 100);

        System.out.println("\nFighting Style (0-100%):");
        int headPunchTendency = getIntInput("Head punch tendency (default 50): ", 50);
        int punchTendency = getIntInput("Punch tendency (default 50): ", 50);
        int highKickTendency = getIntInput("High kick tendency (default 50): ", 50);
        int bodyKickTendency = getIntInput("Body kick tendency (default 50): ", 50);
        int aggressionTendency = getIntInput("Aggression (default 50): ", 50);
        int wrestleTendency = getIntInput("Wrestle tendency (default 50): ", 50);

        FighterDatabase.FighterData data = new FighterDatabase.FighterData(
                name, punchSkill, kickSkill, clinchSkill, grapplingSkill,
                takedownSkill, takedownDefSkill, submissionSkill, defense,
                health, bodyHealth, legHealth, armHealth,
                stamina, speed, strength, cardio,
                headPunchTendency, punchTendency, highKickTendency, bodyKickTendency,
                aggressionTendency, wrestleTendency, 100
        );

        int id = FighterDatabase.addFighter(data);
        if (id > 0) {
            System.out.println("\n✓ Fighter added successfully! (ID: " + id + ")\n");
        } else {
            System.out.println("\n✗ Error adding fighter.\n");
        }
    }

    private static void editFighter() {
        listAllFighters();
        int id = getIntInput("Enter fighter ID to edit: ");

        Fighter fighter = FighterDatabase.getFighterById(id);
        if (fighter == null) {
            System.out.println("Fighter not found.\n");
            return;
        }

        System.out.println("\nEditing: " + fighter.name);
        System.out.println("(Press Enter to keep current value)\n");

        // For simplicity, only editing key stats
        // You can expand this to edit all fields
        String newName = getStringInput("New name [" + fighter.name + "]: ", fighter.name);
        int punchSkill = getIntInput("Punch skill [" + fighter.punchSkill + "]: ", fighter.punchSkill);
        int kickSkill = getIntInput("Kick skill [" + fighter.kickSkill + "]: ", fighter.kickSkill);
        int grapplingSkill = getIntInput("Grappling skill [" + fighter.grapplingSkill + "]: ", fighter.grapplingSkill);
        int submissionSkill = getIntInput("Submission skill [" + fighter.submissionSkill + "]: ", fighter.submissionSkill);

        // Create updated data (keeping other values the same)
        FighterDatabase.FighterData data = new FighterDatabase.FighterData(
                newName, punchSkill, kickSkill, fighter.clinchSkill, grapplingSkill,
                fighter.takedownSkill, fighter.takedownDefSkill, submissionSkill, fighter.defense,
                fighter.health, fighter.bodyHealth, fighter.legHealth, fighter.armHealth,
                fighter.stamina, fighter.speed, fighter.strength, fighter.cardio,
                fighter.headPunchTendency, fighter.punchTendency, fighter.highKickTendency,
                fighter.bodyKickTendency, fighter.aggressionTendency, fighter.wrestleTendency, 100
        );

        if (FighterDatabase.updateFighter(id, data)) {
            System.out.println("\n✓ Fighter updated successfully!\n");
        } else {
            System.out.println("\n✗ Error updating fighter.\n");
        }
    }

    private static void deleteFighter() {
        listAllFighters();
        int id = getIntInput("Enter fighter ID to delete: ");

        Fighter fighter = FighterDatabase.getFighterById(id);
        if (fighter == null) {
            System.out.println("Fighter not found.\n");
            return;
        }

        String confirm = getStringInput("Delete " + fighter.name + "? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            if (FighterDatabase.deleteFighter(id)) {
                System.out.println("\n✓ Fighter deleted successfully!\n");
            } else {
                System.out.println("\n✗ Error deleting fighter.\n");
            }
        } else {
            System.out.println("\nCancelled.\n");
        }
    }

    private static void addPresetFighters() {
        System.out.println("=== ADD PRESET FIGHTERS ===\n");
        System.out.println("1. Well-Rounded Fighter");
        System.out.println("2. Knockout Artist (Striker)");
        System.out.println("3. Submission Specialist");
        System.out.println("4. Wrestler");
        System.out.println("0. Cancel");

        int choice = getIntInput("\nSelect preset: ");
        FighterDatabase.FighterData data = null;

        switch (choice) {
            case 1 -> data = createWellRounded();
            case 2 -> data = createKnockoutArtist();
            case 3 -> data = createSubmissionSpecialist();
            case 4 -> data = createWrestler();
            case 0 -> {
                System.out.println("Cancelled.\n");
                return;
            }
            default -> {
                System.out.println("Invalid choice.\n");
                return;
            }
        }

        String name = getStringInput("Fighter name: ");
        data.name = name;

        int id = FighterDatabase.addFighter(data);
        if (id > 0) {
            System.out.println("\n✓ Fighter added successfully! (ID: " + id + ")\n");
        } else {
            System.out.println("\n✗ Error adding fighter.\n");
        }
    }

    // Preset fighter templates
    private static FighterDatabase.FighterData createWellRounded() {
        return new FighterDatabase.FighterData(
                "Well-Rounded Fighter", 70, 70, 70, 70, 70, 70, 70, 70,
                500, 250, 250, 250, 600, 60, 100, 100,
                50, 50, 50, 50, 60, 50, 100
        );
    }

    private static FighterDatabase.FighterData createKnockoutArtist() {
        return new FighterDatabase.FighterData(
                "Knockout Artist", 95, 90, 40, 40, 40, 40, 30, 60,
                500, 250, 250, 250, 600, 70, 110, 100,
                70, 80, 60, 50, 80, 20, 100
        );
    }

    private static FighterDatabase.FighterData createSubmissionSpecialist() {
        return new FighterDatabase.FighterData(
                "Submission Specialist", 40, 40, 60, 90, 80, 70, 95, 60,
                500, 250, 250, 250, 600, 55, 90, 110,
                40, 40, 30, 30, 50, 80, 100
        );
    }

    private static FighterDatabase.FighterData createWrestler() {
        return new FighterDatabase.FighterData(
                "Wrestler", 60, 50, 70, 85, 95, 90, 70, 70,
                500, 250, 250, 250, 650, 60, 105, 110,
                50, 60, 40, 40, 60, 90, 100
        );
    }

    // Input helpers
    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print("Please enter a number: ");
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // consume newline
        return value;
    }

    private static int getIntInput(String prompt, int defaultValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static String getStringInput(String prompt, String defaultValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }
}