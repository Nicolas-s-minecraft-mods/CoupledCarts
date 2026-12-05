package io.github.nicolasgoyon.coupledcarts.rail;

import net.minecraft.world.entity.vehicle.MinecartFurnace;

/**
 * The movement of the vanilla furnace minecart: tier 1 of the train speeds. The furnace locomotive is tier 2 and the
 * heavy locomotive is tier 3 (see {@link LocomotiveStats}). The tiers are different only in their acceleration and
 * their maximum speed.
 *
 * <p>The vanilla push moves a furnace minecart with fuel. The speed cap of the minecart on the rails sets its speed.
 * Each tick that the minecart moves with a push, its cap increases by its acceleration, up to its maximum speed. A
 * minecart with no push, a stopped minecart (see {@link TrainStop}) or a minecart that does not move starts again
 * from a cap of 0. The number of minecarts in its train, their mass and their cargo do not change its speed.
 */
public final class FurnaceMinecarts {
    /** The default values: the vanilla speed of 0.2 blocks per tick, and 20 ticks to get it. */
    public static final Stats DEFAULTS = new Stats(0.2, 0.01);
    /** A push of this squared length or less is no push (vanilla value). */
    private static final double MIN_PUSH_SQR = 1.0E-7;
    /** A movement of this squared length or less in a tick is no movement. */
    private static final double MIN_MOVE_SQR = 1.0E-8;

    /**
     * The movement values of the vanilla furnace minecart.
     *
     * @param maxSpeed     the largest speed, in blocks per tick
     * @param acceleration the speed that the minecart gets each tick until it is at its maximum speed, in blocks per
     *                     tick
     */
    public record Stats(double maxSpeed, double acceleration) {
    }

    private FurnaceMinecarts() {
    }

    /** Tells if a furnace minecart has a push: it has fuel and moves by itself. */
    public static boolean isPushed(MinecartFurnace furnace) {
        return furnace.xPush * furnace.xPush + furnace.zPush * furnace.zPush > MIN_PUSH_SQR;
    }

    /**
     * The speed cap of a furnace minecart in the next tick.
     *
     * @param cap    the speed cap in this tick, in blocks per tick
     * @param pushed true when the minecart has a push
     * @param moved  the squared length of the horizontal movement of the minecart in this tick
     * @param stats  the movement values
     * @return 0 with no push. Else the cap plus the acceleration, or only the acceleration when the minecart did not
     *     move with a cap above 0. The result is never more than the maximum speed.
     */
    public static double nextCap(double cap, boolean pushed, double moved, Stats stats) {
        if (!pushed) {
            return 0.0;
        }
        double base = cap > 0.0 && moved <= MIN_MOVE_SQR ? 0.0 : cap;
        return Math.min(stats.maxSpeed(), Math.max(0.0, base) + stats.acceleration());
    }
}
