package mmasimulationgame.mma_simulation_game;

// ---------- Turn Logic ----------
public class TakeTurn {
    static boolean isClinch = false;
    static ClinchPosition clinchPosition = ClinchPosition.FIFTY_FIFTY; // default starting position
    static Fighter clinchController = null;
    static boolean isGround = false;
    static GroundPosition groundPosition = GroundPosition.FULL_GUARD; // default starting position
    static Fighter groundController = null; // fighter in dominant ground position
    static boolean inLimbSubmission = false;
    static LimbSubmission limbSubmissionPosition = null;
    static boolean inChokeSubmission = false;
    static ChokeSubmission chokeSubmissionPosition = null;
    static Fighter submissionAttacker = null;
    public static Object submissionType;
    public static boolean inSubmission = false;
    public static Fighter submissionDefender = null;
    public static double currentFightTime = 0.0;

    public static void takeTurn(Fighter attacker, Fighter defender, double deltaTime) throws InterruptedException {

        // FIGHTER BLEEDING
        fighterBleeding(attacker, defender);

        double staminaRatio = attacker.stamina / (double) attacker.cardio;
        double staminaFactor = 1 + Math.pow(1 - staminaRatio, 2); //

        if (staminaRatio < 0.5) {
            staminaFactor += 0.5 * (0.5 - staminaRatio) / 0.5;
        }
        int modifiedWrestleTendency = (int) Math.min(100, attacker.wrestleTendency * staminaFactor);

        // At the start of attacker turn
        if (!isClinch && !isGround) {
            //DECIDE IF CLINCH OR TAKEDOWN
            int wrestleRoll = RandomNumber.randomInt(100);
            if (wrestleRoll <= modifiedWrestleTendency) {
                // Determine stamina factor modifier
                staminaFactor = 0.5 + (attacker.stamina / (double) attacker.cardio) * 0.5; // scales 0.5-1.0

                // Effective skill scores
                double effectiveTakedown = attacker.takedownSkill * staminaFactor;
                double effectiveClinch = attacker.clinchSkill * staminaFactor;

                if (effectiveTakedown > effectiveClinch) {
                    GroundEngine.AttemptTakedown(attacker, defender, staminaFactor);
                } else {
                    ClinchEngine.AttemptClinch(attacker, defender);
                }
            } else {
                StrikingEngine.strikingEngine(attacker, defender);
            }
        } else if (isClinch) {
            ClinchEngine.ClinchTurn(attacker, defender);
        }
        else if (isGround) {
            GroundEngine.GroundTurn(attacker, defender, staminaFactor);
        }
    }

    static void fighterBleeding (Fighter attacker, Fighter defender) {
        if (attacker.isCut) {
            attacker.cuts--;
        } else if (defender.isCut) {
            defender.cuts--;
        }
    }
}