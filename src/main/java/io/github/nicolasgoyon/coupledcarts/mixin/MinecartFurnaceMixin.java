package io.github.nicolasgoyon.coupledcarts.mixin;

import io.github.nicolasgoyon.coupledcarts.config.CoupledCartsConfig;
import io.github.nicolasgoyon.coupledcarts.rail.FurnaceMinecarts;
import io.github.nicolasgoyon.coupledcarts.rail.TrainStop;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The vanilla furnace minecart.
 *
 * <ul>
 *   <li>A stopped furnace minecart (see {@link TrainStop}) has no push, and its fuel does not burn. During the tick,
 *       the fuel is 0: the vanilla tick then removes the push and shows an unlit furnace. At the end of the tick, the
 *       fuel comes back.</li>
 *   <li>On the server, the speed cap of the minecart on the rails increases by its acceleration each tick, up to its
 *       maximum speed (see {@link FurnaceMinecarts}).</li>
 * </ul>
 */
@Mixin(MinecartFurnace.class)
// Mixin calls the injected methods and gives them the callback info.
@SuppressWarnings({"UnusedMethod", "UnusedVariable"})
abstract class MinecartFurnaceMixin extends AbstractMinecart {
    @Shadow
    private int fuel;
    @Shadow
    public double xPush;
    @Shadow
    public double zPush;
    /** The fuel during the tick of a stopped furnace minecart, or -1. */
    @Unique
    private int coupledcarts$keptFuel = -1;
    /** The speed cap on the rails in this tick, on the server, in blocks per tick. */
    @Unique
    private double coupledcarts$cap;
    /** The position at the start of the last tick, on the server, or NaN. */
    @Unique
    private double coupledcarts$lastX = Double.NaN;
    @Unique
    private double coupledcarts$lastZ = Double.NaN;

    private MinecartFurnaceMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void coupledcarts$stopBeforeTick(CallbackInfo info) {
        MinecartFurnace furnace = (MinecartFurnace) (Object) this;
        if (furnace.level().isClientSide()) {
            return;
        }
        if (TrainStop.isStopped(furnace)) {
            coupledcarts$keptFuel = fuel;
            fuel = 0;
            xPush = 0.0;
            zPush = 0.0;
        }
        // The movement of the last tick, with the corrections of the train.
        double dx = furnace.getX() - coupledcarts$lastX;
        double dz = furnace.getZ() - coupledcarts$lastZ;
        coupledcarts$lastX = furnace.getX();
        coupledcarts$lastZ = furnace.getZ();
        coupledcarts$cap = FurnaceMinecarts.nextCap(coupledcarts$cap, FurnaceMinecarts.isPushed(furnace),
                dx * dx + dz * dz, CoupledCartsConfig.furnaceMinecart());
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void coupledcarts$keepFuelAfterTick(CallbackInfo info) {
        if (coupledcarts$keptFuel >= 0) {
            fuel = coupledcarts$keptFuel;
            coupledcarts$keptFuel = -1;
        }
    }

    /**
     * The speed cap on the rails. On the server, the cap of the acceleration. On the client, {@code maxSpeed} of the
     * section {@code furnaceMinecart}.
     */
    @Override
    public float getCurrentCartSpeedCapOnRail() {
        double max = CoupledCartsConfig.furnaceMinecart().maxSpeed();
        return (float) (level().isClientSide() ? max : Math.min(max, coupledcarts$cap));
    }
}
