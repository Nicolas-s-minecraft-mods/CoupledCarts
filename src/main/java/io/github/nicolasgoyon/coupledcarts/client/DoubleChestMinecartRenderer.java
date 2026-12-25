package io.github.nicolasgoyon.coupledcarts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.phys.AABB;

/**
 * Draws the double chest minecart as the vanilla chest minecart with a second chest on the first chest. Two vanilla
 * chests show the double capacity with no new model or texture. A larger chest is easy to mix up with the vanilla
 * chest minecart. The item has the icon of the vanilla chest minecart in a darker color.
 */
public final class DoubleChestMinecartRenderer extends MinecartRenderer {
    public DoubleChestMinecartRenderer(EntityRendererProvider.Context context) {
        super(context, ModelLayers.CHEST_MINECART);
    }

    @Override
    protected void submitMinecartContents(MinecartRenderState state, BlockModelRenderState blockModel,
                                          PoseStack poseStack, SubmitNodeCollector collector, int lightCoords) {
        super.submitMinecartContents(state, blockModel, poseStack, collector, lightCoords);
        poseStack.pushPose();
        // The chest model is 14 pixels high.
        poseStack.translate(0.0F, 14.0F / 16.0F, 0.0F);
        super.submitMinecartContents(state, blockModel, poseStack, collector, lightCoords);
        poseStack.popPose();
    }

    /** The second chest is above the bounding box: the culling box is 1 block taller. */
    @Override
    protected AABB getBoundingBoxForCulling(AbstractMinecart cart) {
        return super.getBoundingBoxForCulling(cart).expandTowards(0.0, 1.0, 0.0);
    }
}
