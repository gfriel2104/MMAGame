package mmasimulationgame.mma_simulation_game;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the fighter database using SQLite.
 *
 * Provides functionality for:
 * - Creating and initializing the database
 * - Adding, updating, and deleting fighters
 * - Retrieving fighters by ID or name
 * - Listing all available fighters
 *
 * The database is stored in the user's home directory as "mma_fighters.db"
 * and is automatically initialized with default fighters on first run.
 *
 * @author MMA Simulation Game
 * @version 1.0
 */
public class FighterDatabase {

    // ========================================
    // CONSTANTS
    // ========================================

    /** Database file location */
    private static final String DB_URL = "jdbc:sqlite:mma_fighters.db";

    /** Default fighter A ID */
    public static final int DEFAULT_FIGHTER_A_ID = 1;

    /** Default fighter B ID */
    public static final int DEFAULT_FIGHTER_B_ID = 2;

    // ========================================
    // DATABASE INITIALIZATION
    // ========================================

    /**
     * Initializes the database, creating tables if they don't exist.
     * Also populates with default fighters on first run.
     */
    public static void initialize() {
        createTables();
        if (getFighterCount() == 0) {
            populateDefaultFighters();
        }
    }

    /**
     * Creates the fighters table if it doesn't exist.
     */
    private static void createTables() {
        String sql = """
            CREATE TABLE IF NOT EXISTS fighters (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE,
                punch_skill INTEGER NOT NULL,
                kick_skill INTEGER NOT NULL,
                clinch_skill INTEGER NOT NULL,
                grappling_skill INTEGER NOT NULL,
                takedown_skill INTEGER NOT NULL,
                takedown_def_skill INTEGER NOT NULL,
                submission_skill INTEGER NOT NULL,
                defense INTEGER NOT NULL,
                health INTEGER NOT NULL,
                body_health INTEGER NOT NULL,
                leg_health INTEGER NOT NULL,
                arm_health INTEGER NOT NULL,
                max_health INTEGER NOT NULL,
                max_body_health INTEGER NOT NULL,
                max_leg_health INTEGER NOT NULL,
                max_arm_health INTEGER NOT NULL,
                stamina INTEGER NOT NULL,
                speed INTEGER NOT NULL,
                strength INTEGER NOT NULL,
                cardio INTEGER NOT NULL,
                head_punch_tendency INTEGER NOT NULL,
                punch_tendency INTEGER NOT NULL,
                high_kick_tendency INTEGER NOT NULL,
                body_kick_tendency INTEGER NOT NULL,
                aggression_tendency INTEGER NOT NULL,
                wrestle_tendency INTEGER NOT NULL,
                laceration_resistance INTEGER NOT NULL DEFAULT 100,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            """;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error creating tables: " + e.getMessage());
        }
    }

    /**
     * Populates the database with default fighters.
     */
    private static void populateDefaultFighters() {
        // Skip Master - Grappling specialist
        addFighter(new FighterData(
                "Skip Master",
                1, 1,           // punch, kick
                1, 100,         // clinch, grappling
                50, 50,         // takedown, takedown_def
                100,            // submission
                50,             // defense
                500, 250, 250, 250,  // health, body, leg, arm
                600,            // stamina
                60,             // speed
                100, 100,       // strength, cardio
                10, 10,         // head punch tendency, punch tendency
                5, 5,           // high kick tendency, body kick tendency
                50,             // aggression
                100,            // wrestle tendency
                100             // laceration resistance
        ));

        // Ground Dummy - Submission specialist
        addFighter(new FighterData(
                "Ground Dummy",
                1, 1,           // punch, kick
                1, 50,          // clinch, grappling
                50, 50,         // takedown, takedown_def
                100,            // submission
                50,             // defense
                500, 250, 250, 250,  // health, body, leg, arm
                600,            // stamina
                60,             // speed
                100, 100,       // strength, cardio
                10, 10,         // head punch tendency, punch tendency
                5, 5,           // high kick tendency, body kick tendency
                50,             // aggression
                50,             // wrestle tendency
                100             // laceration resistance
        ));

        System.out.println("Database initialized with default fighters.");
    }

    // ========================================
    // DATABASE CONNECTION
    // ========================================

    /**
     * Establishes a connection to the SQLite database.
     *
     * @return Connection object
     */
    private static Connection connect() {
        try {
            return DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.err.println("Error connecting to database: " + e.getMessage());
            return null;
        }
    }

    // ========================================
    // FIGHTER OPERATIONS
    // ========================================

    /**
     * Adds a new fighter to the database.
     *
     * @param data Fighter data to add
     * @return The ID of the newly created fighter, or -1 on error
     */
    public static int addFighter(FighterData data) {
        String sql = """
            INSERT INTO fighters (
                name, punch_skill, kick_skill, clinch_skill, grappling_skill,
                takedown_skill, takedown_def_skill, submission_skill, defense,
                health, body_health, leg_health, arm_health,
                max_health, max_body_health, max_leg_health, max_arm_health,
                stamina, speed, strength, cardio,
                head_punch_tendency, punch_tendency, high_kick_tendency, body_kick_tendency,
                aggression_tendency, wrestle_tendency, laceration_resistance
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, data.name);
            pstmt.setInt(2, data.punchSkill);
            pstmt.setInt(3, data.kickSkill);
            pstmt.setInt(4, data.clinchSkill);
            pstmt.setInt(5, data.grapplingSkill);
            pstmt.setInt(6, data.takedownSkill);
            pstmt.setInt(7, data.takedownDefSkill);
            pstmt.setInt(8, data.submissionSkill);
            pstmt.setInt(9, data.defense);
            pstmt.setInt(10, data.health);
            pstmt.setInt(11, data.bodyHealth);
            pstmt.setInt(12, data.legHealth);
            pstmt.setInt(13, data.armHealth);
            pstmt.setInt(14, data.health);  // max_health
            pstmt.setInt(15, data.bodyHealth);  // max_body_health
            pstmt.setInt(16, data.legHealth);  // max_leg_health
            pstmt.setInt(17, data.armHealth);  // max_arm_health
            pstmt.setInt(18, data.stamina);
            pstmt.setInt(19, data.speed);
            pstmt.setInt(20, data.strength);
            pstmt.setInt(21, data.cardio);
            pstmt.setInt(22, data.headPunchTendency);
            pstmt.setInt(23, data.punchTendency);
            pstmt.setInt(24, data.highKickTendency);
            pstmt.setInt(25, data.bodyKickTendency);
            pstmt.setInt(26, data.aggressionTendency);
            pstmt.setInt(27, data.wrestleTendency);
            pstmt.setInt(28, data.lacerationResistance);

            pstmt.executeUpdate();

            // Get generated ID
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error adding fighter: " + e.getMessage());
        }

        return -1;
    }

    /**
     * Retrieves a fighter by ID from the database.
     *
     * @param id Fighter ID
     * @return Fighter object, or null if not found
     */
    public static Fighter getFighterById(int id) {
        String sql = "SELECT * FROM fighters WHERE id = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return createFighterFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting fighter: " + e.getMessage());
        }

        return null;
    }

    /**
     * Retrieves a fighter by name from the database.
     *
     * @param name Fighter name
     * @return Fighter object, or null if not found
     */
    public static Fighter getFighterByName(String name) {
        String sql = "SELECT * FROM fighters WHERE name = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return createFighterFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting fighter: " + e.getMessage());
        }

        return null;
    }

    /**
     * Gets all fighters from the database.
     *
     * @return List of all fighters
     */
    public static List<FighterData> getAllFighters() {
        List<FighterData> fighters = new ArrayList<>();
        String sql = "SELECT * FROM fighters ORDER BY name";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                fighters.add(createFighterDataFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all fighters: " + e.getMessage());
        }

        return fighters;
    }

    /**
     * Gets a summary list of all fighters (ID and name only).
     *
     * @return List of fighter summaries
     */
    public static List<FighterSummary> getFighterSummaries() {
        List<FighterSummary> summaries = new ArrayList<>();
        String sql = "SELECT id, name FROM fighters ORDER BY name";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                summaries.add(new FighterSummary(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            System.err.println("Error getting fighter summaries: " + e.getMessage());
        }

        return summaries;
    }

    /**
     * Updates an existing fighter in the database.
     *
     * @param id Fighter ID to update
     * @param data New fighter data
     * @return true if successful
     */
    public static boolean updateFighter(int id, FighterData data) {
        String sql = """
            UPDATE fighters SET
                name = ?, punch_skill = ?, kick_skill = ?, clinch_skill = ?, grappling_skill = ?,
                takedown_skill = ?, takedown_def_skill = ?, submission_skill = ?, defense = ?,
                health = ?, body_health = ?, leg_health = ?, arm_health = ?,
                max_health = ?, max_body_health = ?, max_leg_health = ?, max_arm_health = ?,
                stamina = ?, speed = ?, strength = ?, cardio = ?,
                head_punch_tendency = ?, punch_tendency = ?, high_kick_tendency = ?, body_kick_tendency = ?,
                aggression_tendency = ?, wrestle_tendency = ?, laceration_resistance = ?
            WHERE id = ?
            """;

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, data.name);
            pstmt.setInt(2, data.punchSkill);
            pstmt.setInt(3, data.kickSkill);
            pstmt.setInt(4, data.clinchSkill);
            pstmt.setInt(5, data.grapplingSkill);
            pstmt.setInt(6, data.takedownSkill);
            pstmt.setInt(7, data.takedownDefSkill);
            pstmt.setInt(8, data.submissionSkill);
            pstmt.setInt(9, data.defense);
            pstmt.setInt(10, data.health);
            pstmt.setInt(11, data.bodyHealth);
            pstmt.setInt(12, data.legHealth);
            pstmt.setInt(13, data.armHealth);
            pstmt.setInt(14, data.health);  // max_health
            pstmt.setInt(15, data.bodyHealth);  // max_body_health
            pstmt.setInt(16, data.legHealth);  // max_leg_health
            pstmt.setInt(17, data.armHealth);  // max_arm_health
            pstmt.setInt(18, data.stamina);
            pstmt.setInt(19, data.speed);
            pstmt.setInt(20, data.strength);
            pstmt.setInt(21, data.cardio);
            pstmt.setInt(22, data.headPunchTendency);
            pstmt.setInt(23, data.punchTendency);
            pstmt.setInt(24, data.highKickTendency);
            pstmt.setInt(25, data.bodyKickTendency);
            pstmt.setInt(26, data.aggressionTendency);
            pstmt.setInt(27, data.wrestleTendency);
            pstmt.setInt(28, data.lacerationResistance);
            pstmt.setInt(29, id);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating fighter: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a fighter from the database.
     *
     * @param id Fighter ID to delete
     * @return true if successful
     */
    public static boolean deleteFighter(int id) {
        String sql = "DELETE FROM fighters WHERE id = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting fighter: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets the total count of fighters in the database.
     *
     * @return Number of fighters
     */
    public static int getFighterCount() {
        String sql = "SELECT COUNT(*) as count FROM fighters";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            System.err.println("Error getting fighter count: " + e.getMessage());
        }

        return 0;
    }

    /**
     * Loads the default fighters (for backwards compatibility).
     *
     * @return Array with [fighterA, fighterB]
     */
    public static Fighter[] getDefaultFighters() {
        Fighter fighterA = getFighterById(DEFAULT_FIGHTER_A_ID);
        Fighter fighterB = getFighterById(DEFAULT_FIGHTER_B_ID);

        // Fallback to hardcoded if database fails
        if (fighterA == null) {
            fighterA = createSkipMaster();
        }
        if (fighterB == null) {
            fighterB = createGroundDummy();
        }

        return new Fighter[]{fighterA, fighterB};
    }

    // ========================================
    // HELPER METHODS
    // ========================================

    /**
     * Creates a Fighter object from database result set.
     */
    private static Fighter createFighterFromResultSet(ResultSet rs) throws SQLException {
        return new Fighter(
                rs.getString("name"),
                rs.getInt("punch_skill"),
                rs.getInt("kick_skill"),
                rs.getInt("clinch_skill"),
                rs.getInt("grappling_skill"),
                rs.getInt("takedown_skill"),
                rs.getInt("takedown_def_skill"),
                rs.getInt("submission_skill"),
                rs.getInt("defense"),
                rs.getInt("health"),
                rs.getInt("body_health"),
                rs.getInt("leg_health"),
                rs.getInt("arm_health"),
                rs.getInt("stamina"),
                rs.getInt("speed"),
                rs.getInt("strength"),
                rs.getInt("cardio"),
                rs.getInt("head_punch_tendency"),
                rs.getInt("punch_tendency"),
                rs.getInt("high_kick_tendency"),
                rs.getInt("body_kick_tendency"),
                rs.getInt("aggression_tendency"),
                rs.getInt("wrestle_tendency"),
                0.0,  // controlTime - starts at 0
                0     // oxygenDepleted - starts at 0
        );
    }

    /**
     * Creates FighterData object from database result set.
     */
    private static FighterData createFighterDataFromResultSet(ResultSet rs) throws SQLException {
        FighterData data = new FighterData(
                rs.getString("name"),
                rs.getInt("punch_skill"),
                rs.getInt("kick_skill"),
                rs.getInt("clinch_skill"),
                rs.getInt("grappling_skill"),
                rs.getInt("takedown_skill"),
                rs.getInt("takedown_def_skill"),
                rs.getInt("submission_skill"),
                rs.getInt("defense"),
                rs.getInt("health"),
                rs.getInt("body_health"),
                rs.getInt("leg_health"),
                rs.getInt("arm_health"),
                rs.getInt("stamina"),
                rs.getInt("speed"),
                rs.getInt("strength"),
                rs.getInt("cardio"),
                rs.getInt("head_punch_tendency"),
                rs.getInt("punch_tendency"),
                rs.getInt("high_kick_tendency"),
                rs.getInt("body_kick_tendency"),
                rs.getInt("aggression_tendency"),
                rs.getInt("wrestle_tendency"),
                rs.getInt("laceration_resistance")
        );
        data.id = rs.getInt("id");
        return data;
    }

    /**
     * Creates hardcoded Skip Master fighter (fallback).
     */
    private static Fighter createSkipMaster() {
        return new Fighter(
                "Skip Master",
                1, 1, 1, 100, 50, 50, 100, 50,
                500, 250, 250, 250, 600, 60, 100, 100,
                10, 10, 5, 5, 50, 100, 0.0, 0
        );
    }

    /**
     * Creates hardcoded Ground Dummy fighter (fallback).
     */
    private static Fighter createGroundDummy() {
        return new Fighter(
                "Ground Dummy",
                1, 1, 1, 50, 50, 50, 100, 50,
                500, 250, 250, 250, 600, 60, 100, 100,
                10, 10, 5, 5, 50, 50, 0.0, 0
        );
    }

    // ========================================
    // NESTED CLASSES
    // ========================================

    /**
     * Data container for fighter information.
     */
    public static class FighterData {
        public int id;
        public String name;
        public int punchSkill, kickSkill, clinchSkill, grapplingSkill;
        public int takedownSkill, takedownDefSkill, submissionSkill, defense;
        public int health, bodyHealth, legHealth, armHealth;
        public int stamina, speed, strength, cardio;
        public int headPunchTendency, punchTendency, highKickTendency, bodyKickTendency;
        public int aggressionTendency, wrestleTendency;
        public int lacerationResistance;

        public FighterData(String name, int punchSkill, int kickSkill, int clinchSkill, int grapplingSkill,
                           int takedownSkill, int takedownDefSkill, int submissionSkill, int defense,
                           int health, int bodyHealth, int legHealth, int armHealth,
                           int stamina, int speed, int strength, int cardio,
                           int headPunchTendency, int punchTendency, int highKickTendency, int bodyKickTendency,
                           int aggressionTendency, int wrestleTendency, int lacerationResistance) {
            this.name = name;
            this.punchSkill = punchSkill;
            this.kickSkill = kickSkill;
            this.clinchSkill = clinchSkill;
            this.grapplingSkill = grapplingSkill;
            this.takedownSkill = takedownSkill;
            this.takedownDefSkill = takedownDefSkill;
            this.submissionSkill = submissionSkill;
            this.defense = defense;
            this.health = health;
            this.bodyHealth = bodyHealth;
            this.legHealth = legHealth;
            this.armHealth = armHealth;
            this.stamina = stamina;
            this.speed = speed;
            this.strength = strength;
            this.cardio = cardio;
            this.headPunchTendency = headPunchTendency;
            this.punchTendency = punchTendency;
            this.highKickTendency = highKickTendency;
            this.bodyKickTendency = bodyKickTendency;
            this.aggressionTendency = aggressionTendency;
            this.wrestleTendency = wrestleTendency;
            this.lacerationResistance = lacerationResistance;
        }
    }

    /**
     * Summary container for fighter list display.
     */
    public static class FighterSummary {
        public final int id;
        public final String name;

        public FighterSummary(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}