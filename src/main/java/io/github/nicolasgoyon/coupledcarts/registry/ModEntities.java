package io.github.nicolasgoyon.coupledcarts.registry;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.rail.DoubleChestMinecart;
import io.github.nicolasgoyon.coupledcarts.rail.EnderChestMinecart;
import io.github.nicolasgoyon.coupledcarts.rail.FurnaceLocomotive;
import io.github.nicolasgoyon.coupledcarts.rail.HeavyLocomotive;
import io.github.nicolasgoyon.coupledcarts.rail.ShulkerMinecart;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

/** Entity types of Coupled Carts. */
public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, CoupledCarts.MOD_ID);

    /** The furnace locomotive. Same size as a vanilla minecart. */
    public static final DeferredHolder<EntityType<?>, EntityType<FurnaceLocomotive>> FURNACE_LOCOMOTIVE =
            ENTITY_TYPES.register("furnace_locomotive", () -> EntityType.Builder
                    .<FurnaceLocomotive>of(FurnaceLocomotive::new, MobCategory.MISC)
                    .sized(0.98F, 0.7F)
                    .passengerAttachments(0.1875F)
                    .clientTrackingRange(8)
                    .build(key("furnace_locomotive")));

    /** The heavy locomotive. Same size as a vanilla minecart. */
    public static final DeferredHolder<EntityType<?>, EntityType<HeavyLocomotive>> HEAVY_LOCOMOTIVE =
            ENTITY_TYPES.register("heavy_locomotive", () -> EntityType.Builder
                    .<HeavyLocomotive>of(HeavyLocomotive::new, MobCategory.MISC)
                    .sized(0.98F, 0.7F)
                    .passengerAttachments(0.1875F)
                    .clientTrackingRange(8)
                    .build(key("heavy_locomotive")));

    /** The double chest minecart. Same size as a vanilla minecart. */
    public static final DeferredHolder<EntityType<?>, EntityType<DoubleChestMinecart>> DOUBLE_CHEST_MINECART =
            ENTITY_TYPES.register("double_chest_minecart", () -> EntityType.Builder
                    .<DoubleChestMinecart>of(DoubleChestMinecart::new, MobCategory.MISC)
                    .sized(0.98F, 0.7F)
                    .passengerAttachments(0.1875F)
                    .clientTrackingRange(8)
                    .build(key("double_chest_minecart")));
    /** The shulker box minecart. Same size as a vanilla minecart. */
    public static final DeferredHolder<EntityType<?>, EntityType<ShulkerMinecart>> SHULKER_BOX_MINECART =
            ENTITY_TYPES.register("shulker_box_minecart", () -> EntityType.Builder
                    .<ShulkerMinecart>of(ShulkerMinecart::new, MobCategory.MISC)
                    .sized(0.98F, 0.7F)
                    .passengerAttachments(0.1875F)
                    .clientTrackingRange(8)
                    .build(key("shulker_box_minecart")));
    /** The ender chest minecart. Same size as a vanilla minecart. It has no item handler: hoppers have no access. */
    public static final DeferredHolder<EntityType<?>, EntityType<EnderChestMinecart>> ENDER_CHEST_MINECART =
            ENTITY_TYPES.register("ender_chest_minecart", () -> EntityType.Builder
                    .<EnderChestMinecart>of(EnderChestMinecart::new, MobCategory.MISC)
                    .sized(0.98F, 0.7F)
                    .passengerAttachments(0.1875F)
                    .clientTrackingRange(8)
                    .build(key("ender_chest_minecart")));

    private ModEntities() {
    }

    private static ResourceKey<EntityType<?>> key(String path) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(CoupledCarts.MOD_ID, path));
    }

    public static void register(IEventBus modEventBus) {
        WorldAliases.add(ENTITY_TYPES);
        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(ModEntities::onRegisterCapabilities);
    }

    /** The item handlers of the minecarts with a container, as NeoForge gives them to the vanilla chest minecart. */
    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        for (EntityType<? extends AbstractMinecartContainer> type
                : List.of(DOUBLE_CHEST_MINECART.get(), SHULKER_BOX_MINECART.get())) {
            event.registerEntity(Capabilities.Item.ENTITY, type, (cart, context) -> VanillaContainerWrapper.of(cart));
            event.registerEntity(Capabilities.Item.ENTITY_AUTOMATION, type, (cart, side) -> VanillaContainerWrapper.of(cart));
        }
    }
}
