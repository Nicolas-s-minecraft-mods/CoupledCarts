package io.github.nicolasgoyon.coupledcarts.registry;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.rail.CopperPoweredRailBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Blocks of Coupled Carts. */
public final class ModBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CoupledCarts.MOD_ID);

    /** The copper powered rail: a powered rail with a lower push and a lower speed cap. */
    public static final DeferredBlock<CopperPoweredRailBlock> COPPER_POWERED_RAIL = BLOCKS.registerBlock(
            "copper_powered_rail", CopperPoweredRailBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.POWERED_RAIL));

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        WorldAliases.add(BLOCKS);
        BLOCKS.register(modEventBus);
    }
}
