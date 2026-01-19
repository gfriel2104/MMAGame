package mmasimulationgame.mma_simulation_game;

import static mmasimulationgame.mma_simulation_game.Main.output;

public class Messages {
    public static void StartTurnMessages (Fighter fighterA, Fighter fighterB) {
        Messages.ExhaustedMessages exhaustedMessages = new Messages.ExhaustedMessages();
        Messages.GenericMessages genericMessages = new Messages.GenericMessages();

        if (RandomNumber.randomInt(100) > 20) return; // 20% chance
        Fighter f = RandomNumber.randomInt(100) <= 50 ? fighterA : fighterB;
        boolean exhausted = f.stamina < f.cardio / 4 && RandomNumber.randomInt(100) <= 20;
        String message = exhausted ? exhaustedMessages.getRandomMessage()
                : genericMessages.getRandomMessage();
        output.accept(f.name + message);
    }


    static class GenericMessages { String[] messages = {"looks focused!"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1]; } }

    static class ExhaustedMessages { String[] messages = {"looks gassed!"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1]; } }


    static class RockedMessages { String[] messages = {"is still rocked!"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1]; } }
    static class RecoveredMessages { String[] messages = {"is no longer rocked!"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1]; } }

    static class LightHeadPunchMessages { String[] messages = {"lands a light head punch "}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class HeavyHeadPunchMessages { String[] messages = {"lands a heavy punch"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class LightBodyPunchMessages { String[] messages = {"lands a light body punch"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class HeavyBodyPunchMessages { String[] messages = {"lands a heavy body punch"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class LightLegKickMessages { String[] messages = {"lands a light leg kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class HeavyLegKickMessages { String[] messages = {"lands a heavy leg kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class LightBodyKickMessages { String[] messages = {"lands a light body kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class HeavyBodyKickMessages { String[] messages = {"lands a heavy body kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class LightHeadKickMessages { String[] messages = {"lands a light head kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class HeavyHeadKickMessages { String[] messages = {"lands a heavy head kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}

    static class MissedHeadPunchMessages { String[] messages = {"misses a head punch"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class BlockedHeadPunchMessages { String[] messages = {"blocks a head punch"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class MissedBodyPunchMessages { String[] messages = {"misses a body punch"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class BlockedBodyPunchMessages { String[] messages = {"blocks a body punch"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class MissedLegKickMessages { String[] messages = {"misses a leg kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class BlockedLegKickMessages { String[] messages = {"checks a leg kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class MissedBodyKickMessages { String[] messages = {"misses a body kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class BlockedBodyKickMessages { String[] messages = {"blocks a body kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class MissedHeadKickMessages { String[] messages = {"head kick misses"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class BlockedHeadKickMessages { String[] messages = {"blocks a head kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}

    static class CounterLightHeadPunchMessages { String[] messages = {"lands a counter light head punch "}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class CounterHeavyHeadPunchMessages { String[] messages = {"lands a counter heavy punch"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class CounterLightBodyPunchMessages { String[] messages = {"lands a counter light body punch"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class CounterHeavyBodyPunchMessages { String[] messages = {"lands a counter heavy body punch"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class CounterLightLegKickMessages { String[] messages = {"lands a counter light leg kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class CounterHeavyLegKickMessages { String[] messages = {"lands a counter heavy leg kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class CounterLightBodyKickMessages { String[] messages = {"lands a counter light body kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class CounterHeavyBodyKickMessages { String[] messages = {"lands a counter heavy body kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class CounterLightHeadKickMessages { String[] messages = {"lands a counter light head kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}
    static class CounterHeavyHeadKickMessages { String[] messages = {"lands a counter heavy head kick"}; String getRandomMessage(){ return messages[RandomNumber.randomInt(messages.length)-1];}}

    static class FightEndingHeadPunch { String[] messages = {"gets a KO with a head punch"}; String getRandomMessage(){return messages[RandomNumber.randomInt(messages.length)-1];} }
    static class FightEndingBodyPunch { String[] messages = {"gets a KO with a body punch"}; String getRandomMessage(){return messages[RandomNumber.randomInt(messages.length)-1];} }
    static class FightEndingHeadKick { String[] messages = {"gets a KO with a head kick"}; String getRandomMessage(){return messages[RandomNumber.randomInt(messages.length)-1];} }
    static class FightEndingBodyKick { String[] messages = {"gets a KO with a body kick"}; String getRandomMessage(){return messages[RandomNumber.randomInt(messages.length)-1];} }
    static class FightEndingLegKick { String[] messages = {"gets a KO with a leg kick"}; String getRandomMessage(){return messages[RandomNumber.randomInt(messages.length)-1];} }
    static class FightEndingCut { String[] messages = {"gets doctor's stoppage due to the cut"}; String getRandomMessage(){return messages[RandomNumber.randomInt(messages.length)-1];} }
}
