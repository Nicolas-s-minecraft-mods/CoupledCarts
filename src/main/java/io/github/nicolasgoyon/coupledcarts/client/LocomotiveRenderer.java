package io.github.nicolasgoyon.coupledcarts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import io.github.nicolasgoyon.coupledcarts.rail.Locomotive;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.AbstractMinecartRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws a locomotive as the vanilla furnace minecart, with a color on the block in the minecart: copper for the
 * furnace locomotive, steel for the heavy locomotive. The item has the icon of the vanilla furnace minecart in the
 * same color (see the item definitions in {@code assets/coupledcarts/items}).
 */
public final class LocomotiveRenderer<T extends Locomotive>
        extends AbstractMinecartRenderer<T, LocomotiveRenderState> {
    /** The color of the furnace locomotive, as ARGB. */
    static final int FURNACE_COLOR = 0xFFD98C66;
    /** The color of the heavy locomotive, as ARGB. */
    static final int HEAVY_COLOR = 0xFF8C9AB3;
    /** The sides of the block, and null for the quads that are not on a side. */
    private static final Direction[] SIDES = {null, Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH,
        Direction.WEST, Direction.EAST};

    private final int color;

    public LocomotiveRenderer(EntityRendererProvider.Context context, int color) {
        super(context, ModelLayers.FURNACE_MINECART);
        this.color = color;
    }

    @Override
    public LocomotiveRenderState createRenderState() {
        return new LocomotiveRenderState();
    }

    @Override
    public void extractRenderState(T cart, LocomotiveRenderState state, float partialTicks) {
        super.extractRenderState(cart, state, partialTicks);
        state.blockParts.clear();
        BlockState block = cart.getDisplayBlockState();
        Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(block).collectParts(
                BlockAndTintGetter.EMPTY, BlockPos.ZERO, block, RandomSource.create(42L), state.blockParts);
    }

    @Override
    protected void submitMinecartContents(LocomotiveRenderState state, BlockModelRenderState blockModel,
                                          PoseStack poseStack, SubmitNodeCollector collector, int lightCoords) {
        // The collector keeps the geometry until the end of the frame. The state can change before.
        List<BlockStateModelPart> parts = List.copyOf(state.blockParts);
        collector.submitCustomGeometry(poseStack, Sheets.cutoutBlockSheet(), (pose, buffer) -> {
            QuadInstance instance = new QuadInstance();
            instance.setColor(color);
            instance.setLightCoords(lightCoords);
            instance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
            for (BlockStateModelPart part : parts) {
                for (Direction side : SIDES) {
                    for (BakedQuad quad : part.getQuads(side)) {
                        buffer.putBakedQuad(pose, quad, instance);
                    }
                }
            }
        });
        if (state.outlineColor != 0) {
            blockModel.submitOnlyOutline(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY,
                    state.outlineColor);
        }
    }
}
