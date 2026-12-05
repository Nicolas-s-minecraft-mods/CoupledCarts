package io.github.nicolasgoyon.coupledcarts.rail;

import io.github.nicolasgoyon.coupledcarts.config.CoupledCartsConfig;
import net.minecraft.world.entity.vehicle.MinecartFurnace;

/**
 * The movement of the vanilla furnace minecart: tier 1 of the train speeds. The furnace locomotive is tier 2 and the
 * heavy locomotive is tier 3 (see {@link LocomotiveStats}). The tiers are different only in their acceleration and
 * their maximum speed.
 *
 * <p>A furnace minecart with a push sets its own speed at the end of its tick, with the same rule as a locomotive (see
 * {@link Traction#nextSpeed}): its speed increases by its acceleration, up to its maximum speed. The number of
 * minecarts in its train, their mass and their cargo do not change its speed. The vanilla slope does not change its
 * speed. A furnace minecart with no push, or a stopped furnace minecart (see {@link TrainStop}), keeps the vanilla
 * slowdown.
 */
public final class FurnaceMinecarts {
    /** The default values: the vanilla speed of 0.2 blocks per tick, and 20 ticks to get it. */
    public static final Stats DEFAULTS = new Stats(0.2, 0.01);
    /** A push of this squared length or less is no push (vanilla value). */
    private static final double MIN_PUSH_SQR = 1.0E-7;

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
     * Sets the motion of the next tick of a furnace minecart with a push, from its movement in this tick. The server
     * calls this method at the end of the tick of the minecart.
     */
    public static void drive(MinecartFurnace furnace) {
        if (!isPushed(furnace) || !furnace.isOnRails()) {
            return;
        }
        double length = Math.sqrt(furnace.xPush * furnace.xPush + furnace.zPush * furnace.zPush);
        double dirX = furnace.xPush / length;
        double dirZ = furnace.zPush / length;
        double dx = furnace.getX() - furnace.xo;
        double dz = furnace.getZ() - furnace.zo;
        double speed = dx * dirX + dz * dirZ > 0.0 ? Math.sqrt(dx * dx + dz * dz) : 0.0;
        Stats stats = CoupledCartsConfig.furnaceMinecart();
        double next = Traction.nextSpeed(speed, stats.acceleration(), 0.0, stats.maxSpeed());
        furnace.xPush = dirX;
        furnace.zPush = dirZ;
        furnace.setDeltaMovement(dirX * next, furnace.getDeltaMovement().y, dirZ * next);
    }
}
