package io.github.nicolasgoyon.coupledcarts.gametest;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * In-game tests for the place of the items of the mod in the creative inventory. The test builds the contents of the
 * vanilla tabs with the same event as the client.
 */
@GameTestHolder(CoupledCarts.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CreativeTabGameTests {
    private CreativeTabGameTests() {
    }

    /** The tab Redstone Blocks shows the rail items of the mod next to the vanilla rail items. */
    @GameTest(template = "empty", timeoutTicks = 20)
    public static void redstoneBlocksTabHasTheRailItems(GameTestHelper helper) {
        assertRailOrder(helper, CreativeModeTabs.REDSTONE_BLOCKS);
        helper.succeed();
    }

    /** The tab Tools and Utilities shows the rail items of the mod next to the vanilla rail items. */
    @GameTest(template = "empty", timeoutTicks = 20)
    public static void toolsAndUtilitiesTabHasTheRailItems(GameTestHelper helper) {
        assertRailOrder(helper, CreativeModeTabs.TOOLS_AND_UTILITIES);
        helper.succeed();
    }

    private static void assertRailOrder(GameTestHelper helper, ResourceKey<CreativeModeTab> key) {
        CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getOrThrow(key);
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(
                helper.getLevel().enabledFeatures(), true, helper.getLevel().registryAccess()));
        List<ItemStack> items = new ArrayList<>(tab.getDisplayItems());

        List<ItemStack> expected = new ArrayList<>();
        expected.add(new ItemStack(Items.RAIL));
        expected.add(new ItemStack(Items.POWERED_RAIL));
        expected.add(new ItemStack(ModItems.COPPER_POWERED_RAIL.get()));
        expected.add(new ItemStack(Items.DETECTOR_RAIL));
        expected.add(new ItemStack(Items.ACTIVATOR_RAIL));
        expected.add(new ItemStack(Items.MINECART));
        expected.add(new ItemStack(Items.HOPPER_MINECART));
        expected.add(new ItemStack(Items.CHEST_MINECART));
        expected.add(new ItemStack(ModItems.DOUBLE_CHEST_MINECART.get()));
        expected.add(new ItemStack(ModItems.SHULKER_BOX_MINECART.get()));
        for (DyeColor color : DyeColor.values()) {
            ItemStack stack = new ItemStack(ModItems.SHULKER_BOX_MINECART.get());
            stack.set(DataComponents.BASE_COLOR, color);
            expected.add(stack);
        }
        expected.add(new ItemStack(ModItems.ENDER_CHEST_MINECART.get()));
        expected.add(new ItemStack(Items.FURNACE_MINECART));
        expected.add(new ItemStack(ModItems.FURNACE_LOCOMOTIVE.get()));
        expected.add(new ItemStack(ModItems.HEAVY_LOCOMOTIVE.get()));
        expected.add(new ItemStack(Items.TNT_MINECART));

        int start = indexOf(items, expected.get(0));
        helper.assertTrue(start >= 0, "The tab " + key.location() + " must contain the rail");
        helper.assertTrue(start + expected.size() <= items.size(),
                "The tab " + key.location() + " must contain all the rail items after the rail");
        for (int i = 0; i < expected.size(); i++) {
            ItemStack actual = items.get(start + i);
            helper.assertTrue(ItemStack.isSameItemSameComponents(actual, expected.get(i)),
                    "Position " + i + " after the rail in " + key.location() + " must be "
                            + describe(expected.get(i)) + ", not " + describe(actual));
        }
        for (Item item : List.of(ModItems.FURNACE_LOCOMOTIVE.get(), ModItems.HEAVY_LOCOMOTIVE.get(),
                ModItems.COPPER_POWERED_RAIL.get())) {
            long count = items.stream().filter(stack -> stack.is(item) && stack.getComponentsPatch().isEmpty()).count();
            helper.assertTrue(count == 1, "The tab " + key.location() + " must show " + item + " one time, not " + count);
        }
    }

    private static int indexOf(List<ItemStack> items, ItemStack target) {
        for (int i = 0; i < items.size(); i++) {
            if (ItemStack.isSameItemSameComponents(items.get(i), target)) {
                return i;
            }
        }
        return -1;
    }

    private static String describe(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()) + " " + stack.getComponentsPatch();
    }
}
