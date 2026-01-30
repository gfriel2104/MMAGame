package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

/**
 * Provides randomized flavor text messages for various fight events.
 *
 * Messages add variety and realism to fight commentary by randomly selecting
 * from message pools for different types of actions (strikes, blocks, recoveries, etc.).
 *
 * Each message category is implemented as a nested static class with a message pool
 * and a method to retrieve random messages.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public class Messages {

    // ========================================
    // CONSTANTS
    // ========================================

    /** Chance (%) for turn-start flavor messages to appear */
    private static final int TURN_MESSAGE_CHANCE = 20;

    /** Chance (%) for selecting each fighter for turn-start message */
    private static final int FIGHTER_SELECTION_CHANCE = 50;

    /** Stamina divisor for exhaustion threshold (stamina < cardio/4 = exhausted) */
    private static final int EXHAUSTION_STAMINA_DIVISOR = 4;

    /** Chance (%) for exhausted fighter to show exhaustion message */
    private static final int EXHAUSTION_MESSAGE_CHANCE = 20;

    // ========================================
    // PUBLIC METHODS
    // ========================================

    /**
     * Randomly displays a turn-start flavor message for one of the fighters.
     *
     * 20% chance to display a message. If triggered, randomly selects one fighter
     * and displays either an exhaustion message (if tired) or a generic message.
     *
     * @param fighterA First fighter
     * @param fighterB Second fighter
     */
    public static void StartTurnMessages(Fighter fighterA, Fighter fighterB) {
        // 20% chance for any message
        if (RandomNumber.randomInt(100) > TURN_MESSAGE_CHANCE) {
            return;
        }

        // Randomly select fighter
        Fighter selectedFighter = RandomNumber.randomInt(100) <= FIGHTER_SELECTION_CHANCE
                ? fighterA
                : fighterB;

        // Check if fighter is exhausted
        boolean isExhausted = selectedFighter.stamina < selectedFighter.cardio / EXHAUSTION_STAMINA_DIVISOR
                && RandomNumber.randomInt(100) <= EXHAUSTION_MESSAGE_CHANCE;

        // Get appropriate message
        String message = isExhausted
                ? new ExhaustedMessages().getRandomMessage()
                : new GenericMessages().getRandomMessage();

        // Output message
        output.accept(selectedFighter.name + message);
    }

    // ========================================
    // MESSAGE CLASSES
    // ========================================

    // --- General Messages ---

    /** Generic turn-start messages for focused fighters */
    static class GenericMessages {
        String[] messages = {"looks focused!"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Messages for exhausted/tired fighters */
    static class ExhaustedMessages {
        String[] messages = {"looks gassed!"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Messages for fighters who are still rocked */
    static class RockedMessages {
        String[] messages = {"is still rocked!"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Messages for fighters recovering from rocked status */
    static class RecoveredMessages {
        String[] messages = {"is no longer rocked!"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    // --- Punch Messages ---

    /** Light head punch landed */
    static class LightHeadPunchMessages {
        String[] messages = {"lands a light head punch "};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Heavy head punch landed */
    static class HeavyHeadPunchMessages {
        String[] messages = {"lands a heavy punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Light body punch landed */
    static class LightBodyPunchMessages {
        String[] messages = {"lands a light body punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Heavy body punch landed */
    static class HeavyBodyPunchMessages {
        String[] messages = {"lands a heavy body punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    // --- Kick Messages ---

    /** Light leg kick landed */
    static class LightLegKickMessages {
        String[] messages = {"lands a light leg kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Heavy leg kick landed */
    static class HeavyLegKickMessages {
        String[] messages = {"lands a heavy leg kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Light body kick landed */
    static class LightBodyKickMessages {
        String[] messages = {"lands a light body kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Heavy body kick landed */
    static class HeavyBodyKickMessages {
        String[] messages = {"lands a heavy body kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Light head kick landed */
    static class LightHeadKickMessages {
        String[] messages = {"lands a light head kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Heavy head kick landed */
    static class HeavyHeadKickMessages {
        String[] messages = {"lands a heavy head kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    // --- Missed Strike Messages ---

    /** Missed head punch */
    static class MissedHeadPunchMessages {
        String[] messages = {"misses a head punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Blocked head punch */
    static class BlockedHeadPunchMessages {
        String[] messages = {"blocks a head punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Missed body punch */
    static class MissedBodyPunchMessages {
        String[] messages = {"misses a body punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Blocked body punch */
    static class BlockedBodyPunchMessages {
        String[] messages = {"blocks a body punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Missed leg kick */
    static class MissedLegKickMessages {
        String[] messages = {"misses a leg kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Blocked/checked leg kick */
    static class BlockedLegKickMessages {
        String[] messages = {"checks a leg kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Missed body kick */
    static class MissedBodyKickMessages {
        String[] messages = {"misses a body kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Blocked body kick */
    static class BlockedBodyKickMessages {
        String[] messages = {"blocks a body kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Missed head kick */
    static class MissedHeadKickMessages {
        String[] messages = {"head kick misses"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Blocked head kick */
    static class BlockedHeadKickMessages {
        String[] messages = {"blocks a head kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    // --- Counter Strike Messages ---

    /** Counter light head punch */
    static class CounterLightHeadPunchMessages {
        String[] messages = {"lands a counter light head punch "};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Counter heavy head punch */
    static class CounterHeavyHeadPunchMessages {
        String[] messages = {"lands a counter heavy punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Counter light body punch */
    static class CounterLightBodyPunchMessages {
        String[] messages = {"lands a counter light body punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Counter heavy body punch */
    static class CounterHeavyBodyPunchMessages {
        String[] messages = {"lands a counter heavy body punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Counter light leg kick */
    static class CounterLightLegKickMessages {
        String[] messages = {"lands a counter light leg kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Counter heavy leg kick */
    static class CounterHeavyLegKickMessages {
        String[] messages = {"lands a counter heavy leg kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Counter light body kick */
    static class CounterLightBodyKickMessages {
        String[] messages = {"lands a counter light body kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Counter heavy body kick */
    static class CounterHeavyBodyKickMessages {
        String[] messages = {"lands a counter heavy body kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Counter light head kick */
    static class CounterLightHeadKickMessages {
        String[] messages = {"lands a counter light head kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Counter heavy head kick */
    static class CounterHeavyHeadKickMessages {
        String[] messages = {"lands a counter heavy head kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    // --- Fight-Ending Messages ---

    /** Fight-ending head punch KO */
    static class FightEndingHeadPunch {
        String[] messages = {"gets a KO with a head punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Fight-ending body punch KO */
    static class FightEndingBodyPunch {
        String[] messages = {"gets a KO with a body punch"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Fight-ending head kick KO */
    static class FightEndingHeadKick {
        String[] messages = {"gets a KO with a head kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Fight-ending body kick KO */
    static class FightEndingBodyKick {
        String[] messages = {"gets a KO with a body kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Fight-ending leg kick KO */
    static class FightEndingLegKick {
        String[] messages = {"gets a KO with a leg kick"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }

    /** Doctor's stoppage due to cuts */
    static class FightEndingCut {
        String[] messages = {"gets doctor's stoppage due to the cut"};
        String getRandomMessage() {
            return messages[RandomNumber.randomInt(messages.length) - 1];
        }
    }
}