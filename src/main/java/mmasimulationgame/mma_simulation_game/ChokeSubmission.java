package mmasimulationgame.mma_simulation_game;

/**
 * Represents the different types of choke submissions available in MMA.
 *
 * Choke submissions target the opponent's oxygen supply by compressing the
 * neck/throat or restricting blood flow. All chokes deplete the opponent's
 * oxygen meter and can lead to unconsciousness.
 *
 * @author MMA Simulation Game
 * @version 2.0
 */
public enum ChokeSubmission {

    /** Triangle choke - Legs wrapped around neck, typically from guard */
    TRIANGLE,

    /** D'arce choke - Arm-in front headlock choke */
    DARCE,

    /** Ezekiel choke - Gi-style choke using own sleeve/wrist */
    EZEKIEL,

    /** Arm triangle - Arm trapped against neck, compressing carotid */
    ARM_TRIANGLE,

    /** North-south choke - Applied from north-south position */
    NORTH_SOUTH,

    /** Gogoplata - Shin across throat choke, typically from guard */
    GOGOPLATA,

    /** Rear-naked choke - Classic choke from back control */
    REAR_NAKED,

    /** Guillotine choke - Front headlock choke */
    GUILLOTINE,

    /** Flying triangle - Triangle choke applied while jumping */
    FLYING_TRIANGLE,

    /** Standing guillotine - Guillotine applied while standing in clinch */
    STANDING_GUILLOTINE
}