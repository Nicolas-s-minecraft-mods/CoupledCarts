package io.github.nicolasgoyon.coupledcarts.mixin;

import io.github.nicolasgoyon.coupledcarts.rail.CartLinks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The vanilla minecart. Two linked minecarts do not push each other: the chain controls their distance (see
 * {@link io.github.nicolasgoyon.coupledcarts.rail.Coupling}). The vanilla push gives the motion of a furnace
 * minecart to the minecart that it touches, and this motion is much more than the real speed of the furnace
 * minecart.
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
}
