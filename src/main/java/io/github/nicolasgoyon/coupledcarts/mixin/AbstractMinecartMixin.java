package io.github.nicolasgoyon.coupledcarts.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.nicolasgoyon.coupledcarts.rail.CartLinks;
import io.github.nicolasgoyon.coupledcarts.rail.CopperPoweredRailBlock;
import io.github.nicolasgoyon.coupledcarts.rail.TrainSpeed;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The vanilla minecart. Two linked minecarts do not push each other: the chain controls their distance (see
 * {@link io.github.nicolasgoyon.coupledcarts.rail.Coupling}). The vanilla push gives the motion of a furnace
 * minecart to the minecart that it touches, and this motion is much more than the real speed of the furnace
 * minecart.
 *
 * <p>A minecart in a train with a locomotive gets the speed cap of its train (see
 * {@link io.github.nicolasgoyon.coupledcarts.rail.TrainSpeed}). Other minecarts keep the vanilla cap.
 *
 * <p>A copper powered rail with power gives its own push in place of the push of the powered rail (see
 * {@link CopperPoweredRailBlock}).
 */
@Mixin(AbstractMinecart.class)
// Mixin calls the injected method.
@SuppressWarnings("UnusedMethod")
abstract class AbstractMinecartMixin {
    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void coupledcarts$noPushInTrain(Entity entity, CallbackInfo info) {
        if (entity instanceof AbstractMinecart other && CartLinks.areLinked((AbstractMinecart) (Object) this, other)) {
            info.cancel();
        }
    }

    @ModifyExpressionValue(method = "moveAlongTrack", at = @At(value = "CONSTANT", args = "doubleValue=0.06"))
    private double coupledcarts$copperRailPush(double push, @Local(argsOnly = true) BlockState state) {
        return state.getBlock() instanceof CopperPoweredRailBlock ? CopperPoweredRailBlock.push() : push;
    }

    @Inject(method = "getMaxSpeedWithRail()D", at = @At("RETURN"), cancellable = true)
    private void coupledcarts$trainSpeedCap(CallbackInfoReturnable<Double> info) {
        info.setReturnValue(TrainSpeed.railCap((AbstractMinecart) (Object) this, info.getReturnValueD()));
    }
}
