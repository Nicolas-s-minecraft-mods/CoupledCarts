package io.github.nicolasgoyon.coupledcarts.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.nicolasgoyon.coupledcarts.rail.CopperPoweredRailBlock;
import io.github.nicolasgoyon.coupledcarts.rail.Locomotive;
import io.github.nicolasgoyon.coupledcarts.rail.TrainSpeed;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.OldMinecartBehavior;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The movement of a vanilla minecart on the rails.
 *
 * <ul>
 *   <li>A minecart in a train with a locomotive gets the speed cap of its train (see {@link TrainSpeed}). Other
 *       minecarts keep the vanilla cap.</li>
 *   <li>A copper powered rail with power gives its own push in place of the push of the powered rail (see
 *       {@link CopperPoweredRailBlock}).</li>
 *   <li>A locomotive sets its own speed (see {@link Locomotive}): the slopes and the powered rails do not change
 *       it.</li>
 * </ul>
 */
@Mixin(OldMinecartBehavior.class)
// Mixin calls the injected methods.
@SuppressWarnings("UnusedMethod")
abstract class OldMinecartBehaviorMixin extends MinecartBehavior {
    private OldMinecartBehaviorMixin(AbstractMinecart minecart) {
        super(minecart);
    }

    @ModifyExpressionValue(method = "moveAlongTrack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/vehicle/minecart/AbstractMinecart;getMaxSpeed("
                    + "Lnet/minecraft/server/level/ServerLevel;)D"))
    private double coupledcarts$trainSpeedCap(double vanilla) {
        return TrainSpeed.railSpeed(minecart, vanilla);
    }

    @ModifyExpressionValue(method = "moveAlongTrack", at = @At(value = "CONSTANT", args = "doubleValue=0.06"))
    private double coupledcarts$copperRailPush(double push, @Local(ordinal = 0) BlockState state) {
        return state.getBlock() instanceof CopperPoweredRailBlock ? CopperPoweredRailBlock.push() : push;
    }

    @ModifyExpressionValue(method = "moveAlongTrack", at = @At(value = "CONSTANT", args = "doubleValue=0.0078125"))
    private double coupledcarts$noSlopeForLocomotive(double slope) {
        return minecart instanceof Locomotive ? 0.0 : slope;
    }

    /** An activator rail does not push and does not brake a minecart. */
    @ModifyExpressionValue(method = "moveAlongTrack", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/PoweredRailBlock;isActivatorRail()Z"))
    private boolean coupledcarts$noPoweredRailForLocomotive(boolean activator) {
        return activator || minecart instanceof Locomotive;
    }
}
