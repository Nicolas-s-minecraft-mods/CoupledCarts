package io.github.nicolasgoyon.coupledcarts.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.nicolasgoyon.coupledcarts.config.CoupledCartsConfig;
import io.github.nicolasgoyon.coupledcarts.rail.FurnaceMinecarts;
import io.github.nicolasgoyon.coupledcarts.rail.TrainStop;
import io.github.nicolasgoyon.coupledcarts.registry.ModAttachments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentHolder;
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
    public Vec3 push;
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
            push = Vec3.ZERO;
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
     * The speed cap on the rails: the cap of the acceleration, up to {@code maxSpeed} of the section
     * {@code furnaceMinecart}. It is never more than the cap of the vanilla rails. In water, it is 75 % of this value,
     * as for the vanilla furnace minecart.
     */
    @ModifyReturnValue(method = "getMaxSpeed", at = @At("RETURN"))
    private double coupledcarts$acceleratedCap(double vanilla, ServerLevel level) {
        if (!isOnRails()) {
            return vanilla;
        }
        double cap = Math.min(CoupledCartsConfig.furnaceMinecart().maxSpeed(), coupledcarts$cap);
        return Math.min(getBehavior().getMaxSpeed(level), isInWater() ? cap * 0.75 : cap);
    }

    /**
     * Reads the stop of a saved furnace minecart. A saved world can have the attachment as a value that is not in a
     * compound tag, and NeoForge does not read such a value.
     */
    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void coupledcarts$readSavedStop(ValueInput input, CallbackInfo info) {
        if (ModAttachments.isSavedStop(input.childOrEmpty(AttachmentHolder.ATTACHMENTS_NBT_KEY))) {
            setData(ModAttachments.FURNACE_STOPPED, true);
        }
    }
}
