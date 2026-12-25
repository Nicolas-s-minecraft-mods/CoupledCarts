package io.github.nicolasgoyon.coupledcarts.client;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.registry.ModEntities;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client entry point of Coupled Carts. The game loads this class only on the client.
 */
@Mod(value = CoupledCarts.MOD_ID, dist = Dist.CLIENT)
public final class CoupledCartsClient {
    public CoupledCartsClient(IEventBus modEventBus, ModContainer modContainer) {
        // Config screen in the mod list. Server values are editable only in a world.
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerEntityRenderer(ModEntities.FURNACE_LOCOMOTIVE.get(),
                    context -> new LocomotiveRenderer<>(context, LocomotiveRenderer.FURNACE_COLOR));
            event.registerEntityRenderer(ModEntities.HEAVY_LOCOMOTIVE.get(),
                    context -> new LocomotiveRenderer<>(context, LocomotiveRenderer.HEAVY_COLOR));
            event.registerEntityRenderer(ModEntities.DOUBLE_CHEST_MINECART.get(), DoubleChestMinecartRenderer::new);
            // The vanilla renderer draws the block of the display block state: the shulker box in its
            // color and the ender chest.
            event.registerEntityRenderer(ModEntities.SHULKER_BOX_MINECART.get(),
                    context -> new MinecartRenderer(context, ModelLayers.CHEST_MINECART));
            event.registerEntityRenderer(ModEntities.ENDER_CHEST_MINECART.get(),
                    context -> new MinecartRenderer(context, ModelLayers.CHEST_MINECART));
        });
        // The item definition of the shulker box minecart refers to this tint.
        modEventBus.addListener((RegisterColorHandlersEvent.ItemTintSources event) -> event.register(
                Identifier.fromNamespaceAndPath(CoupledCarts.MOD_ID, "shulker_box_minecart"),
                ShulkerMinecartTint.MAP_CODEC));
        NeoForge.EVENT_BUS.addListener(ChainRenderer::onSubmitGeometry);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> ClientCartLinks.clear());
    }
}
