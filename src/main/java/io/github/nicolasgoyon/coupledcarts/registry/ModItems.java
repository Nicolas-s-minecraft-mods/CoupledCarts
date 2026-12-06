package io.github.nicolasgoyon.coupledcarts.registry;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.rail.CartItem;
import io.github.nicolasgoyon.coupledcarts.rail.ShulkerMinecartItem;
import io.github.nicolasgoyon.coupledcarts.rail.ShulkerMinecartRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Items of Coupled Carts. */
public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CoupledCarts.MOD_ID);

    public static final DeferredItem<CartItem> FURNACE_LOCOMOTIVE = ITEMS.register("furnace_locomotive",
            () -> new CartItem(ModEntities.FURNACE_LOCOMOTIVE, new Item.Properties().stacksTo(1)));
    public static final DeferredItem<CartItem> HEAVY_LOCOMOTIVE = ITEMS.register("heavy_locomotive",
            () -> new CartItem(ModEntities.HEAVY_LOCOMOTIVE, new Item.Properties().stacksTo(1)));
    public static final DeferredItem<CartItem> DOUBLE_CHEST_MINECART = ITEMS.register("double_chest_minecart",
            () -> new CartItem(ModEntities.DOUBLE_CHEST_MINECART, new Item.Properties().stacksTo(1)));
    public static final DeferredItem<CartItem> ENDER_CHEST_MINECART = ITEMS.register("ender_chest_minecart",
            () -> new CartItem(ModEntities.ENDER_CHEST_MINECART, new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> COPPER_POWERED_RAIL =
            ITEMS.registerSimpleBlockItem(ModBlocks.COPPER_POWERED_RAIL);
    public static final DeferredItem<ShulkerMinecartItem> SHULKER_BOX_MINECART = ITEMS.register("shulker_box_minecart",
            () -> new ShulkerMinecartItem(ModEntities.SHULKER_BOX_MINECART, new Item.Properties().stacksTo(1)));

    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, CoupledCarts.MOD_ID);

    /** The special recipe of the shulker box minecart: it keeps the items and the color of the shulker box. */
    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<ShulkerMinecartRecipe>>
            SHULKER_BOX_MINECART_RECIPE = RECIPE_SERIALIZERS.register("shulker_box_minecart",
                    () -> new SimpleCraftingRecipeSerializer<>(ShulkerMinecartRecipe::new));

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        WorldAliases.add(ITEMS);
        ITEMS.register(modEventBus);
        WorldAliases.add(RECIPE_SERIALIZERS);
        RECIPE_SERIALIZERS.register(modEventBus);
        modEventBus.addListener(ModItems::onBuildCreativeTab);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS
                || event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            addRailItems(event);
        }
    }

    /**
     * Puts the items of the mod next to the vanilla rail items. The copper powered rail goes after the powered rail. The
     * storage minecarts go after the chest minecart. The locomotives go after the furnace minecart. The order is the same
     * in the tabs Redstone Blocks and Tools and Utilities.
     */
    private static void addRailItems(BuildCreativeModeTabContentsEvent event) {
        addAfter(event, new ItemStack(Items.POWERED_RAIL), new ItemStack(COPPER_POWERED_RAIL.get()));
        List<ItemStack> storage = new ArrayList<>();
        storage.add(new ItemStack(DOUBLE_CHEST_MINECART.get()));
        storage.add(new ItemStack(SHULKER_BOX_MINECART.get()));
        for (DyeColor color : DyeColor.values()) {
            ItemStack stack = new ItemStack(SHULKER_BOX_MINECART.get());
            stack.set(DataComponents.BASE_COLOR, color);
            storage.add(stack);
        }
        storage.add(new ItemStack(ENDER_CHEST_MINECART.get()));
        addAllAfter(event, new ItemStack(Items.CHEST_MINECART), storage);
        addAllAfter(event, new ItemStack(Items.FURNACE_MINECART),
                List.of(new ItemStack(FURNACE_LOCOMOTIVE.get()), new ItemStack(HEAVY_LOCOMOTIVE.get())));
    }

    private static void addAllAfter(BuildCreativeModeTabContentsEvent event, ItemStack anchor, List<ItemStack> stacks) {
        ItemStack previous = anchor;
        for (ItemStack stack : stacks) {
            addAfter(event, previous, stack);
            previous = stack;
        }
    }

    /**
     * Puts the stack after the anchor. If another mod removes the anchor from the tab, the stack goes at the end of the
     * tab.
     */
    private static void addAfter(BuildCreativeModeTabContentsEvent event, ItemStack anchor, ItemStack stack) {
        if (event.getParentEntries().contains(anchor) && event.getSearchEntries().contains(anchor)) {
            event.insertAfter(anchor, stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        } else {
            event.accept(stack);
        }
    }
}
