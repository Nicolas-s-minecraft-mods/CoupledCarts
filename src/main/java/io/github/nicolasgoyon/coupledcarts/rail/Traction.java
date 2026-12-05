package io.github.nicolasgoyon.coupledcarts.rail;

/**
 * The effect of the powered rails on a train behind a locomotive. This class is pure Java: it has no game types.
 *
 * <p>Each tick, the speed of the locomotive changes by its acceleration (see {@link LocomotiveStats}) plus the mean
 * rail force of the minecarts of the train. Near the speed cap, the acceleration decreases: the speed change is at most
 * {@link #APPROACH} of the difference between the speed cap and the speed. Thus the minecarts behind the locomotive can
 * go faster than the locomotive for some ticks, and the chains get slack before the train is at its top speed. The number of minecarts, their mass and their cargo do not change the
 * acceleration or the top speed. A slope does not change the speed: the speed cap of the train on a slope keeps the
 * train on the rails (see {@link TrainSpeed}). The speed is never less than 0 and never more than the speed cap.
 *
 * @param poweredRailForce the push of a powered rail that has power, in blocks per tick each tick
 * @param brakeForce       the brake of a powered rail that has no power, in blocks per tick each tick
 * @param copperRailForce  the push of a copper powered rail that has power, in blocks per tick each tick
 */
public record Traction(double poweredRailForce, double brakeForce, double copperRailForce) {

    /** The largest part of the difference between the speed cap and the speed that the acceleration gives in a tick. */
    public static final double APPROACH = 0.1;

    /** The default values. The configuration uses them as its defaults. */
    public static final Traction DEFAULTS = new Traction(0.06, 0.5, 0.03);

    /** The effect of a powered rail. */
    public enum RailPower {
        /** Not a powered rail. */
        NONE,
        /** A powered rail with power: it pushes. */
        POWERED,
        /** A copper powered rail with power: it pushes less than a powered rail. */
        COPPER_POWERED,
        /** A powered rail or a copper powered rail with no power: it brakes. */
        UNPOWERED
    }

    /**
     * The force of the rail under a minecart.
     *
     * @param power the effect of a powered rail
     * @return the change of speed that the rail gives each tick. A positive value pushes the train, a negative value
     *     brakes it.
     */
    public double railForce(RailPower power) {
        return switch (power) {
            case NONE -> 0.0;
            case POWERED -> poweredRailForce;
            case COPPER_POWERED -> copperRailForce;
            case UNPOWERED -> -brakeForce;
        };
    }

    /**
     * The speed of the locomotive in the next tick.
     *
     * @param speed       the speed in this tick, in blocks per tick
     * @param speedChange the change of speed from the locomotive (see {@link LocomotiveStats#speedChange(boolean)}). A
     *                    positive value is at most {@link #APPROACH} of {@code maxSpeed - speed}
     * @param railForce   the mean {@link #railForce(RailPower)} of the minecarts of the train
     * @param maxSpeed    the speed cap of the train, in blocks per tick
     * @return the speed, from 0 to {@code maxSpeed}. A value that is not finite gives 0.
     */
    public static double nextSpeed(double speed, double speedChange, double railForce, double maxSpeed) {
        double change = speedChange > 0.0 ? Math.min(speedChange, (maxSpeed - speed) * APPROACH) : speedChange;
        double next = speed + change + railForce;
        return Double.isFinite(next) ? Math.clamp(next, 0.0, Math.max(0.0, maxSpeed)) : 0.0;
    }
}
