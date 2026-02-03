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
                max_stamina INTEGER NOT NULL,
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
                dirty_fighter_tendency INTEGER NOT NULL DEFAULT 0,
                laceration_resistance INTEGER NOT NULL DEFAULT 100,
                fight_picture TEXT NOT NULL DEFAULT 'AverageMMAFighter.png',
                height_inches INTEGER NOT NULL DEFAULT 70,
                weight_lbs INTEGER NOT NULL DEFAULT 170,
                momentum INTEGER NOT NULL DEFAULT 0,
                is_hometown_fighter INTEGER NOT NULL DEFAULT 0,
                career_fights INTEGER NOT NULL DEFAULT 0,
                injury TEXT NOT NULL DEFAULT 'None',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            """;

        /*

                // Physical attributes
        this.health = health;
        this.bodyHealth = bodyHealth;
        this.legHealth = legHealth;
        this.armHealth = armHealth;
        this.stamina = stamina;
        this.speed = speed;
        this.strength = strength;
        this.cardio = cardio;

        // Store maximum values
        this.maxHealth = health;
        this.maxBodyHealth = bodyHealth;
        this.maxLegHealth = legHealth;
        this.maxArmHealth = armHealth;
        this.maxStamina = stamina;

        // AI tendencies
        this.punchTendency = punchTendency;
        this.headPunchTendency = headPunchTendency;
        this.highKickTendency = highKickTendency;
        this.bodyKickTendency = bodyKickTendency;
        this.aggressionTendency = aggressionTendency;
        this.wrestleTendency = wrestleTendency;*/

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
                "Karate Fighter",
                75, 85,           // punch, kick
                45, 50,         // clinch, grappling
                40, 65,         // takedown, takedown_def
                30,            // submission
                85,             // defense
                500, 250, 250, 250,  // health, body, leg, arm
                600,            // stamina
                85,             // speed
                60, 75,       // strength, cardio
                50, 60,         // head punch tendency, punch tendency
                60, 20,           // high kick tendency, body kick tendency
                25,             // aggression
                20,            // wrestle tendency
                5,             // dirty fighter tendency
                100,             // laceration resistance
                "KarateFighter.png",
                70, 170,
                0, false, 0,
                "None"
        ));



        // Ground Dummy - Submission specialist
        addFighter(new FighterData(
                "Boxer",
                95, 30,           // punch, kick
                60, 40,          // clinch, grappling
                35, 70,         // takedown, takedown_def
                25,            // submission
                80,             // defense
                500, 250, 250, 250,  // health, body, leg, arm
                600,            // stamina
                90,             // speed
                75, 85,       // strength, cardio
                95, 70,         // head punch tendency, punch tendency
                50, 30,           // high kick tendency, body kick tendency
                60,             // aggression
                15,             // wrestle tendency
                5,             // dirty fighter tendency
                100,             // laceration resistance
                "Boxing.png",
                70, 170,
                0, false, 0,
                "None"
        ));

        addFighter(new FighterData(
                "Street Fighter",
                90, 40,           // punch, kick
                65, 45,          // clinch, grappling
                45, 60,         // takedown, takedown_def
                30,            // submission
                60,             // defense
                500, 250, 250, 250,  // health, body, leg, arm
                600,            // stamina
                90,             // speed
                70, 70,       // strength, cardio
                80, 90,         // head punch tendency, punch tendency
                60, 30,           // high kick tendency, body kick tendency
                90,             // aggression
                25,             // wrestle tendency
                5,             // dirty fighter tendency (very dirty fighter - 10% chance)
                100,             // laceration resistance
                "StreetFighter.png",
                70, 170,
                0, false, 0,
                "None"
        ));

        addFighter(new FighterData(
                "Kickboxer",
                85, 90,           // punch, kick
                50, 40,          // clinch, grappling
                35, 75,         // takedown, takedown_def
                30,            // submission
                80,             // defense
                500, 250, 250, 250,  // health, body, leg, arm
                600,            // stamina
                80,             // speed
                70, 85,       // strength, cardio
                50, 50,         // head punch tendency, punch tendency
                40, 30,           // high kick tendency, body kick tendency
                55,             // aggression
                20,             // wrestle tendency
                5,             // dirty fighter tendency
                100,             // laceration resistance
                "Kickboxer.png",
                70, 170,
                0, false, 0,
                "None"
        ));

        addFighter(new FighterData(
                "Thai Boxer",
                85, 90,           // punch, kick
                95, 50,          // clinch, grappling
                45, 80,         // takedown, takedown_def
                35,            // submission
                75,             // defense
                500, 250, 250, 250,  // health, body, leg, arm
                600,            // stamina
                75,             // speed
                80, 85,       // strength, cardio
                45, 50,         // head punch tendency, punch tendency
                35, 30,           // high kick tendency, body kick tendency
                70,             // aggression
                30,             // wrestle tendency
                5,             // dirty fighter tendency
                100,             // laceration resistance
                "ThaiBoxer.png",
                70, 170,
                0, false, 0,
                "None"
        ));

        addFighter(new FighterData(
                "Wrestler",
                50, 40,           // punch, kick
                85, 90,          // clinch, grappling
                95, 90,         // takedown, takedown_def
                40,            // submission
                65,             // defense
                500, 250, 250, 250,  // health, body, leg, arm
                600,            // stamina
                65,             // speed
                90, 95,       // strength, cardio
                40, 70,         // head punch tendency, punch tendency
                40, 40,           // high kick tendency, body kick tendency
                55,             // aggression
                90,             // wrestle tendency
                5,             // dirty fighter tendency
                100,             // laceration resistance
                "Wrestler.png",
                70, 170,
                0, false, 0,
                "None"
        ));

        addFighter(new FighterData(
                "BJJ Player",
                45, 40,           // punch, kick
                70, 95,          // clinch, grappling
                75, 70,         // takedown, takedown_def
                95,            // submission
                70,             // defense
                500, 250, 250, 250,  // health, body, leg, arm
                600,            // stamina
                70,             // speed
                65, 85,       // strength, cardio
                40, 60,         // head punch tendency, punch tendency
                40, 35,           // high kick tendency, body kick tendency
                45,             // aggression
                85,             // wrestle tendency
                5,             // dirty fighter tendency
                100,             // laceration resistance
                "BJJPlayer.png",
                70, 170,
                0, false, 0,
                "None"
        ));

        addFighter(new FighterData(
                "Average MMA Fighter",
                70, 70,           // punch, kick
                70, 70,          // clinch, grappling
                70, 70,         // takedown, takedown_def
                70,            // submission
                70,             // defense
                500, 250, 250, 250,  // health, body, leg, arm
                600,            // stamina
                70,             // speed
                70, 70,       // strength, cardio
                50, 50,         // head punch tendency, punch tendency
                50, 50,           // high kick tendency, body kick tendency
                50,             // aggression
                50,             // wrestle tendency
                5,             // dirty fighter tendency
                100,             // laceration resistance
                "AverageMMAFighter.png",
                70, 170,
                0, false, 0,
                "None"
        ));

        addFighter(new FighterData(
                "Elite MMA Fighter",
                90, 90,           // punch, kick
                90, 90,          // clinch, grappling
                90, 90,         // takedown, takedown_def
                90,            // submission
                90,             // defense
                500, 250, 250, 250,  // health, body, leg, arm
                600,            // stamina
                90,             // speed
                90, 90,       // strength, cardio
                55, 55,         // head punch tendency, punch tendency
                50, 30,           // high kick tendency, body kick tendency
                55,             // aggression
                55,             // wrestle tendency
                5,             // dirty fighter tendency
                100,             // laceration resistance
                "EliteMMAFighter.png",
                70, 170,
                0, false, 0,
                "None"
        ));

        // Test Fighter 1 - Lightweight Short (5'6", 155 lbs)
        addFighter(new FighterData(
                "Test Lightweight",
                70, 70, 70, 70, 70, 70, 70, 70,  // all skills 70
                500, 250, 250, 250, 600,  // health stats
                70, 70, 70,  // speed, strength, cardio
                50, 50, 50, 50, 50, 50,  // tendencies
                5,  // dirty fighter tendency
                100, "AverageMMAFighter.png",
                66, 155,  // 5'6", 155 lbs
                0, false, 0,
                "None"
        ));

// Test Fighter 2 - Welterweight Average (5'10", 170 lbs)
        addFighter(new FighterData(
                "Test Welterweight",
                70, 70, 70, 70, 70, 70, 70, 70,
                500, 250, 250, 250, 600,
                70, 70, 70,
                50, 50, 50, 50, 50, 50,
                5,  // dirty fighter tendency
                100, "AverageMMAFighter.png",
                70, 170,// 5'10", 170 lbs
                0, false, 0,
                "None"
        ));

// Test Fighter 3 - Middleweight Tall (6'2", 185 lbs)
        addFighter(new FighterData(
                "Test Middleweight",
                70, 70, 70, 70, 70, 70, 70, 70,
                500, 250, 250, 250, 600,
                70, 70, 70,
                50, 50, 50, 50, 50, 50,
                5,  // dirty fighter tendency
                100, "AverageMMAFighter.png",
                74, 185,// 6'2", 185 lbs
                0, false, 0,
                "None"
        ));

// Test Fighter 4 - Heavyweight (6'4", 205 lbs)
        addFighter(new FighterData(
                "Test Heavyweight",
                70, 70, 70, 70, 70, 70, 70, 70,
                500, 250, 250, 250, 600,
                70, 70, 70,
                50, 50, 50, 50, 50, 50,
                5,  // dirty fighter tendency
                100, "AverageMMAFighter.png",
                76, 205,// 6'4", 205 lbs
                0, false, 0,
                "None"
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
                max_stamina, stamina, speed, strength, cardio,
                head_punch_tendency, punch_tendency, high_kick_tendency, body_kick_tendency,
                aggression_tendency, wrestle_tendency, dirty_fighter_tendency, laceration_resistance, fight_picture,
                height_inches, weight_lbs, momentum, is_hometown_fighter, career_fights, injury
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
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
            pstmt.setInt(18, data.stamina);  // max_stamina
            pstmt.setInt(19, data.stamina);
            pstmt.setInt(20, data.speed);
            pstmt.setInt(21, data.strength);
            pstmt.setInt(22, data.cardio);
            pstmt.setInt(23, data.headPunchTendency);
            pstmt.setInt(24, data.punchTendency);
            pstmt.setInt(25, data.highKickTendency);
            pstmt.setInt(26, data.bodyKickTendency);
            pstmt.setInt(27, data.aggressionTendency);
            pstmt.setInt(28, data.wrestleTendency);
            pstmt.setInt(29, data.dirtyFighterTendency);
            pstmt.setInt(30, data.lacerationResistance);
            pstmt.setString(31, data.fightPicture);
            pstmt.setInt(32, data.heightInches);
            pstmt.setInt(33, data.weightLbs);
            pstmt.setInt(34, data.momentum);
            pstmt.setInt(35, data.isHometownFighter ? 1 : 0);
            pstmt.setInt(36, data.careerFights);
            pstmt.setString(37, data.injury);

            pstmt.executeUpdate();
            
            // Get generated ID using SQLite's last_insert_rowid()
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
            if (rs.next()) {
                    return rs.getInt(1);
                }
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
                max_stamina = ?, stamina = ?, speed = ?, strength = ?, cardio = ?,
                head_punch_tendency = ?, punch_tendency = ?, high_kick_tendency = ?, body_kick_tendency = ?,
                aggression_tendency = ?, wrestle_tendency = ?, dirty_fighter_tendency = ?, laceration_resistance = ?, fight_picture = ?,
                height_inches = ?, weight_lbs = ?, momentum = ?, is_hometown_fighter = ?, career_fights = ?,
                injury = ?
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
            pstmt.setInt(18, data.stamina);  // max_stamina
            pstmt.setInt(19, data.stamina);
            pstmt.setInt(20, data.speed);
            pstmt.setInt(21, data.strength);
            pstmt.setInt(22, data.cardio);
            pstmt.setInt(23, data.headPunchTendency);
            pstmt.setInt(24, data.punchTendency);
            pstmt.setInt(25, data.highKickTendency);
            pstmt.setInt(26, data.bodyKickTendency);
            pstmt.setInt(27, data.aggressionTendency);
            pstmt.setInt(28, data.wrestleTendency);
            pstmt.setInt(29, data.dirtyFighterTendency);
            pstmt.setInt(30, data.lacerationResistance);
            pstmt.setString(31, data.fightPicture);
            pstmt.setInt(32, data.heightInches);
            pstmt.setInt(33, data.weightLbs);
            pstmt.setInt(34, data.momentum);
            pstmt.setInt(35, data.isHometownFighter ? 1 : 0);
            pstmt.setInt(36, data.careerFights);
            pstmt.setString(37, data.injury);
            pstmt.setInt(38, id);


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
                rs.getInt("dirty_fighter_tendency"),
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
                rs.getInt("dirty_fighter_tendency"),
                rs.getInt("laceration_resistance"),
                rs.getString("fight_picture"),
                rs.getInt("height_inches"),
                rs.getInt("weight_lbs"),
                rs.getInt("momentum"),
                rs.getInt("is_hometown_fighter") == 1,
                rs.getInt("career_fights"),
                rs.getString("injury")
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
                10, 10, 5, 5, 50, 100, 0, 0.0, 0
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
                10, 10, 5, 5, 50, 50, 0, 0.0, 0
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
        public int aggressionTendency, wrestleTendency, dirtyFighterTendency;
        public int lacerationResistance;
        public String fightPicture;
        public int heightInches, weightLbs;
        public int momentum;                 // -3 to +3
        public boolean isHometownFighter;    // Hometown advantage
        public int careerFights;
        public String injury;

        public FighterData(String name, int punchSkill, int kickSkill, int clinchSkill, int grapplingSkill,
                           int takedownSkill, int takedownDefSkill, int submissionSkill, int defense,
                           int health, int bodyHealth, int legHealth, int armHealth,
                           int stamina, int speed, int strength, int cardio,
                           int headPunchTendency, int punchTendency, int highKickTendency, int bodyKickTendency,
                           int aggressionTendency, int wrestleTendency, int dirtyFighterTendency, int lacerationResistance, String fightPicture,
                           int heightInches, int weightLbs,
                           int momentum, boolean isHometownFighter, int careerFights,
                           String injury) {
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
            this.dirtyFighterTendency = dirtyFighterTendency;
            this.lacerationResistance = lacerationResistance;
            this.fightPicture = fightPicture;
            this.heightInches = heightInches;
            this.weightLbs = weightLbs;
            this.momentum = momentum;
            this.isHometownFighter = isHometownFighter;
            this.careerFights = careerFights;
            this.injury = injury;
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