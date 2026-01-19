package mmasimulationgame.mma_simulation_game;

import java.util.Random;

import static mmasimulationgame.mma_simulation_game.Main.output;

public class Fighter {
    String name;
    int punchSkill, kickSkill, speed, strength;
    int health, bodyHealth, legHealth;
    int defense, cardio, stamina;
    int rockedTurns = 0;

    int punchTendency;
    int headPunchTendency;
    int highKickTendency;
    int bodyKickTendency;
    int aggressionTendency;

    int maxHealth, maxBodyHealth, maxLegHealth, maxStamina;

    // --- CUT MECHANIC ---
    int lacerationResistance = 10;
    boolean isCut = false;
    int cuts = 1;

    Fighter(String name, int punchSkill, int kickSkill, int speed, int strength, int cardio,
            int health, int bodyHealth, int legHealth, int stamina,
            int defense, int punchSkill2, int kickSkill2,
            int punchTendency, int headPunchTendency,
            int highKickTendency, int bodyKickTendency,
            int aggressionTendency) {

        this.name = name;
        this.punchSkill = punchSkill2;
        this.kickSkill = kickSkill2;
        this.speed = speed;
        this.strength = strength;
        this.health = health;
        this.bodyHealth = bodyHealth;
        this.legHealth = legHealth;
        this.defense = defense;
        this.cardio = cardio;
        this.stamina = stamina;

        this.punchTendency = punchTendency;
        this.headPunchTendency = headPunchTendency;
        this.highKickTendency = highKickTendency;
        this.bodyKickTendency = bodyKickTendency;
        this.aggressionTendency = aggressionTendency;

        this.maxHealth = health;
        this.maxBodyHealth = bodyHealth;
        this.maxLegHealth = legHealth;
        this.maxStamina = stamina;
    }

    void recover() {
        Random rand = new Random();

        int staminaRec = (int) ((maxStamina - stamina) * (0.15 + rand.nextDouble() * 0.1));
        int healthRec = (int) ((maxHealth - health) * (0.03 + rand.nextDouble() * 0.02));
        int bodyRec = (int) ((maxBodyHealth - bodyHealth) * (0.07 + rand.nextDouble() * 0.03));
        int legRec = (int) ((maxLegHealth - legHealth) * (0.07 + rand.nextDouble() * 0.03));

        stamina += staminaRec;
        health += healthRec;
        bodyHealth += bodyRec;
        legHealth += legRec;

        if (stamina > maxStamina) stamina = maxStamina;
        if (health > maxHealth) health = maxHealth;
        if (bodyHealth > maxBodyHealth) bodyHealth = maxBodyHealth;
        if (legHealth > maxLegHealth) legHealth = maxLegHealth;

        // --- Recover some cuts if the fighter is cut ---
        if (isCut) {
            int cutsRecovery = (int) ((100 - cuts) * (0.10 + rand.nextDouble() * 0.05)); // Recover 10-15% of missing cuts
            cuts += cutsRecovery;
            if (cuts > 100) cuts = 100;
        }

        output.accept(String.format("%s recovers %d stamina, %d health, %d body, %d leg",
                name, staminaRec, healthRec, bodyRec, legRec));
        if (isCut)
            output.accept(String.format(", and %d cuts", (int) ((100 - cuts) * (0.10 + rand.nextDouble() * 0.05))));
        //output.accept(".");
    }

}
