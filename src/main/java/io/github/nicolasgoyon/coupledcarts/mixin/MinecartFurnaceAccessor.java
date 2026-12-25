package io.github.nicolasgoyon.coupledcarts.mixin;

import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Gives the fuel of a vanilla furnace minecart. */
@Mixin(MinecartFurnace.class)
public interface MinecartFurnaceAccessor {
    /** The fuel of the furnace minecart, in ticks. */
    @Accessor("fuel")
    int coupledcarts$getFuel();
}
