package io.github.nicolasgoyon.coupledcarts.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;

/** The state of a locomotive for its renderer: the state of a minecart and the model of the block in it. */
public final class LocomotiveRenderState extends MinecartRenderState {
    /** The parts of the model of the block in the minecart. */
    final List<BlockStateModelPart> blockParts = new ArrayList<>();
}
