package io.github.nicolasgoyon.coupledcarts.mixin;

import io.github.nicolasgoyon.coupledcarts.rail.TrainStop;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The vanilla furnace minecart. A stopped furnace minecart (see {@link TrainStop}) has no push, and its fuel does not
 * burn. During the tick, the fuel is 0: the vanilla tick then removes the push and shows an unlit furnace. At the end
 * of the tick, the fuel comes back.
 */
@Mixin(MinecartFurnace.class)
// Mixin calls the injected methods and gives them the callback info.
@SuppressWarnings({"UnusedMethod", "UnusedVariable"})
abstract class MinecartFurnaceMixin {
    @Shadow
    private int fuel;
    @Shadow
    public double xPush;
    @Shadow
    public double zPush;
    /** The fuel during the tick of a stopped furnace minecart, or -1. */
    @Unique
    private int coupledcarts$keptFuel = -1;

    @Inject(method = "tick", at = @At("HEAD"))
    private void coupledcarts$stopBeforeTick(CallbackInfo info) {
        MinecartFurnace furnace = (MinecartFurnace) (Object) this;
        if (!furnace.level().isClientSide() && TrainStop.isStopped(furnace)) {
            coupledcarts$keptFuel = fuel;
            fuel = 0;
            xPush = 0.0;
            zPush = 0.0;
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void coupledcarts$keepFuelAfterTick(CallbackInfo info) {
        if (coupledcarts$keptFuel >= 0) {
            fuel = coupledcarts$keptFuel;
            coupledcarts$keptFuel = -1;
        }
    }
}
