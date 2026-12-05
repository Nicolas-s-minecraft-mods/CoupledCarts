package io.github.nicolasgoyon.coupledcarts.rail;

/**
 * The stats of a type of locomotive. The configuration gives them. This class is pure Java: it has no game types.
 *
 * <p>The types of locomotive are different only in their speed, their acceleration and their fuel. The length and the
 * cargo of the train do not change the speed of a locomotive.
 *
 * @param maxSpeed     the largest speed on straight and flat rails, in blocks per tick
 * @param acceleration the speed that the locomotive gets each tick until it is at the speed cap of the train, in
 *                     blocks per tick. A locomotive that does not pull brakes with the same value
 * @param fuelCapacity the largest quantity of fuel, in ticks of furnace fuel (1 coal = 1600)
 * @param fuelPerBlock the fuel that the locomotive burns for each block that it moves while it runs
 */
public record LocomotiveStats(double maxSpeed, double acceleration, int fuelCapacity, double fuelPerBlock) {

    /** The default values of the furnace locomotive: about 1 coal for 200 blocks. */
    public static final LocomotiveStats FURNACE_DEFAULTS = new LocomotiveStats(0.4, 0.02, 32000, 8.0);

    /** The default values of the heavy locomotive: about 1000 blocks for 1 block of coal. */
    public static final LocomotiveStats HEAVY_DEFAULTS = new LocomotiveStats(0.6, 0.04, 160000, 16.0);

    /**
     * The change of speed in one tick, before the effect of the rails.
     *
     * @param pulling true when the locomotive runs and has fuel
     * @return {@link #acceleration()} when the locomotive pulls, else the negative value: the locomotive brakes
     */
    public double speedChange(boolean pulling) {
        return pulling ? acceleration : -acceleration;
    }
}
