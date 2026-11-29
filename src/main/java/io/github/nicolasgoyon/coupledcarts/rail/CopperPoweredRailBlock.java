package io.github.nicolasgoyon.coupledcarts.rail;

import io.github.nicolasgoyon.coupledcarts.config.CoupledCartsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The copper powered rail. Redstone powers it as a powered rail. Power goes along a line of copper powered rails and
 * powered rails.
 * With power, it pushes a minecart less than the powered rail ({@code copperRailForce}). With no power, it brakes as
 * the powered rail. A minecart on it has a lower speed cap ({@code copperRailMaxSpeed}).
 *
 * <p>The mixin of {@link AbstractMinecart} gives the push to the minecarts with no locomotive. A train with a
 * locomotive gets the push in its traction (see {@link Traction}).
 */
public class CopperPoweredRailBlock extends PoweredRailBlock {
    public CopperPoweredRailBlock(Properties properties) {
        super(properties, true);
    }

    /** The speed in blocks per tick that a minecart gets each tick on a copper powered rail with power. */
    public static double push() {
        return CoupledCartsConfig.SPEC.isLoaded() ? CoupledCartsConfig.COPPER_RAIL_FORCE.get()
                : Traction.DEFAULTS.copperRailForce();
    }

    /** The speed cap in blocks per tick of a minecart on a copper powered rail. */
    public static double maxSpeed() {
        return CoupledCartsConfig.SPEC.isLoaded() ? CoupledCartsConfig.COPPER_RAIL_MAX_SPEED.get()
                : CoupledCartsConfig.COPPER_RAIL_MAX_SPEED_DEFAULT;
    }

    @Override
    public float getRailMaxSpeed(BlockState state, Level level, BlockPos pos, AbstractMinecart cart) {
        return (float) Math.min(maxSpeed(), super.getRailMaxSpeed(state, level, pos, cart));
    }
}
