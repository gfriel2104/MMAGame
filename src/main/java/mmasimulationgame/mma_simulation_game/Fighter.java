package mmasimulationgame.mma_simulation_game;

import java.util.Random;

import static mmasimulationgame.mma_simulation_game.Main.output;

public class Fighter {
    String name;
    int punchSkill, kickSkill, clinchSkill, grapplingSkill, takedownSkill, takedownDefSkill, submissionSkill;
    int health, bodyHealth, legHealth, armHealth;
    int defense, cardio, stamina, speed, strength;
    int rockedTurns = 0;
    int knockdowns = 0;
    int eyePokeTurns = 0;

    int punchTendency;
    int headPunchTendency;
    int highKickTendency;
    int bodyKickTendency;
    int aggressionTendency;
    int wrestleTendency;
    int dirtyFighterTendency;
    int getTakedownDefSkill;
    int maxHealth, maxBodyHealth, maxLegHealth, maxStamina, maxArmHealth;

    double controlTime;

    double oxygenDepleted;

    // --- CUT MECHANIC ---
    int lacerationResistance = 70;
    double oxygen = 100;
    boolean isCut = false;
    int cuts = 100;

    Fighter(String name,
            int punchSkill, int kickSkill, int clinchSkill, int grapplingSkill, int takedownSkill, int takedownDefSkill, int submissionSkill,
            int defense,
            int health, int bodyHealth, int legHealth, int armHealth,
            int stamina, int speed, int strength, int cardio,
            int punchTendency, int headPunchTendency,
            int highKickTendency, int bodyKickTendency,
            int aggressionTendency,
            int wrestleTendency,
            int dirtyFighterTendency,
            double controlTime, double oxygenDepleted) {

        this.oxygenDepleted = oxygenDepleted;
        this.name = name;
        this.punchSkill = punchSkill;
        this.kickSkill = kickSkill;
        this.clinchSkill = clinchSkill;
        this.takedownSkill = takedownSkill;
        this.speed = speed;
        this.strength = strength;
        this.health = health;
        this.armHealth = armHealth;
        this.bodyHealth = bodyHealth;
        this.legHealth = legHealth;
        this.defense = defense;
        this.cardio = cardio;
        this.stamina = stamina;
        this.grapplingSkill = grapplingSkill;
        this.punchTendency = punchTendency;
        this.headPunchTendency = headPunchTendency;
        this.highKickTendency = highKickTendency;
        this.bodyKickTendency = bodyKickTendency;
        this.aggressionTendency = aggressionTendency;
        this.wrestleTendency = wrestleTendency;
        this.dirtyFighterTendency = dirtyFighterTendency;
        this.takedownDefSkill = takedownDefSkill;
        this.submissionSkill = submissionSkill;

        this.maxHealth = health;
        this.maxBodyHealth = bodyHealth;
        this.maxLegHealth = legHealth;
        this.maxStamina = stamina;
        this.maxArmHealth = armHealth;

        this.controlTime = controlTime;
    }

    void recover() {
        Random rand = new Random();

        int staminaRec = (int) ((maxStamina - stamina) * (0.05 + rand.nextDouble() * 0.07));
        int healthRec = (int) ((maxHealth - health) * (0.01 + rand.nextDouble() * 0.01));
        int bodyRec = (int) ((maxBodyHealth - bodyHealth) * (0.03 + rand.nextDouble() * 0.02));
        int legRec = (int) ((maxLegHealth - legHealth) * (0.03 + rand.nextDouble() * 0.02));
        int armRec = (int) ((maxArmHealth - armHealth) * (0.03 + rand.nextDouble() * 0.02));

        stamina += staminaRec;
        health += healthRec;
        bodyHealth += bodyRec;
        legHealth += legRec;
        armHealth += armRec;

        if (stamina > maxStamina) stamina = maxStamina;
        if (health > maxHealth) health = maxHealth;
        if (bodyHealth > maxBodyHealth) bodyHealth = maxBodyHealth;
        if (legHealth > maxLegHealth) legHealth = maxLegHealth;
        if (armHealth > maxArmHealth) armHealth = maxArmHealth;

        // --- Recover some cuts if the fighter is cut ---
        if (isCut) {
            int cutsRecovery = (int) ((100 - cuts) * (0.05 + rand.nextDouble() * 0.03));
            cuts += cutsRecovery;
            if (cuts > 100) cuts = 100;
        }

        output.accept(String.format("%s recovers %d stamina, %d health, %d body, %d arm %d leg",
                name, staminaRec, healthRec, bodyRec, armRec, legRec));
        if (isCut)
            output.accept(String.format(", and %d cuts", (int) ((100 - cuts) * (0.10 + rand.nextDouble() * 0.05))));
        //output.accept(".");
    }

}