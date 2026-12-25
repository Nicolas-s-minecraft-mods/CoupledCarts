package io.github.nicolasgoyon.coupledcarts.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Gives the speed cap of a minecart. */
@Mixin(AbstractMinecart.class)
public interface AbstractMinecartAccessor {
    /** The vanilla speed cap of the type of minecart, in blocks per tick. */
    @Invoker("getMaxSpeed")
    double coupledcarts$getMaxSpeed(ServerLevel level);
}
