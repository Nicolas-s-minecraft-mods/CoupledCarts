package io.github.nicolasgoyon.coupledcarts.gametest;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.rail.CartLinks;
import io.github.nicolasgoyon.coupledcarts.rail.FurnaceLocomotive;
import io.github.nicolasgoyon.coupledcarts.registry.ModEntities;
import io.github.nicolasgoyon.coupledcarts.registry.ModItems;
import io.github.nicolasgoyon.coupledcarts.registry.WorldAliases;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * In-game tests for the ids of saved worlds with other namespaces ({@link WorldAliases}). The tests read saved data
 * with each namespace of {@link WorldAliases#SAVED_NAMESPACES}. The tests use the template
 * {@code coupledcarts:bench}.
 */
@GameTestHolder(CoupledCarts.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WorldAliasGameTests {
    /** The registries that can contain entries of the mod. */
    private static final List<Registry<?>> REGISTRIES = List.of(BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK,
            BuiltInRegistries.ENTITY_TYPE, BuiltInRegistries.BLOCK_ENTITY_TYPE, BuiltInRegistries.MENU,
            BuiltInRegistries.RECIPE_SERIALIZER, BuiltInRegistries.RECIPE_TYPE, BuiltInRegistries.DATA_COMPONENT_TYPE,
            BuiltInRegistries.SOUND_EVENT, BuiltInRegistries.CREATIVE_MODE_TAB, NeoForgeRegistries.ATTACHMENT_TYPES);

    private WorldAliasGameTests() {
    }

    /**
     * Each entry of the mod in each registry has an alias for each saved namespace. The alias gives the same entry by
     * its id and by its key.
     */
    @GameTest(template = "bench", batch = "coupledcarts_aliases")
    public static void eachEntryHasAnAliasForEachSavedNamespace(GameTestHelper helper) {
        int entries = 0;
        for (Registry<?> registry : REGISTRIES) {
            entries += assertAliases(helper, registry);
        }
        // 5 items, 5 entity types, 1 recipe serializer and 1 data attachment at least.
        helper.assertTrue(entries >= 12, "The mod has only " + entries + " registry entries");
        helper.succeed();
    }

    private static <T> int assertAliases(GameTestHelper helper, Registry<T> registry) {
        int entries = 0;
        for (ResourceLocation id : registry.keySet()) {
            if (!id.getNamespace().equals(CoupledCarts.MOD_ID)) {
                continue;
            }
            T entry = registry.get(id);
            for (String namespace : WorldAliases.SAVED_NAMESPACES) {
                ResourceLocation saved = ResourceLocation.fromNamespaceAndPath(namespace, id.getPath());
                helper.assertTrue(registry.get(saved) == entry,
                        registry.key().location() + ": the saved id " + saved + " does not give " + id);
                helper.assertTrue(registry.getHolder(ResourceKey.create(registry.key(), saved))
                                .map(holder -> holder.value() == entry).orElse(false),
                        registry.key().location() + ": the saved key " + saved + " does not give " + id);
            }
            entries++;
        }
        return entries;
    }

    /** A saved item of each type with each saved namespace loads as the item of the mod. */
    @GameTest(template = "bench", batch = "coupledcarts_aliases")
    public static void savedItemIdsLoadAsModItems(GameTestHelper helper) {
        List<DeferredItem<? extends Item>> items = List.of(ModItems.FURNACE_LOCOMOTIVE, ModItems.HEAVY_LOCOMOTIVE,
                ModItems.DOUBLE_CHEST_MINECART, ModItems.SHULKER_BOX_MINECART, ModItems.ENDER_CHEST_MINECART);
        for (String namespace : WorldAliases.SAVED_NAMESPACES) {
            for (DeferredItem<? extends Item> item : items) {
                CompoundTag tag = new CompoundTag();
                tag.putString("id", namespace + ":" + item.getId().getPath());
                tag.putInt("count", 1);
                ItemStack stack = ItemStack.parseOptional(helper.getLevel().registryAccess(), tag);
                helper.assertTrue(stack.is(item.get()), "The saved item " + tag.getString("id") + " loads as " + stack);
            }
        }
        helper.succeed();
    }

    /**
     * A saved furnace locomotive with each saved namespace loads as the furnace locomotive of the mod, and keeps its
     * chain link.
     */
    @GameTest(template = "bench", batch = "coupledcarts_aliases")
    public static void savedLocomotiveLoadsWithItsLink(GameTestHelper helper) {
        for (String namespace : WorldAliases.SAVED_NAMESPACES) {
            UUID back = UUID.randomUUID();
            CompoundTag link = new CompoundTag();
            link.put("back", NbtUtils.createUUID(back));
            CompoundTag attachments = new CompoundTag();
            attachments.put(namespace + ":cart_link", link);
            CompoundTag tag = new CompoundTag();
            tag.putString("id", namespace + ":" + ModEntities.FURNACE_LOCOMOTIVE.getId().getPath());
            tag.put(AttachmentHolder.ATTACHMENTS_NBT_KEY, attachments);
            Optional<Entity> entity = EntityType.create(tag, helper.getLevel());
            helper.assertTrue(entity.isPresent(), "The saved locomotive of " + namespace + " does not load");
            helper.assertTrue(entity.get() instanceof FurnaceLocomotive,
                    "The saved locomotive of " + namespace + " loads as " + entity.get().getType());
            helper.assertTrue(CartLinks.get((AbstractMinecart) entity.get()).back().equals(Optional.of(back)),
                    "The saved locomotive of " + namespace + " loses its chain link");
            entity.get().discard();
        }
        helper.succeed();
    }

    /** A saved recipe book with the recipe ids {@code railhold:*} keeps these recipes. */
    @GameTest(template = "bench", batch = "coupledcarts_aliases")
    public static void savedRecipeBookKeepsTheRecipes(GameTestHelper helper) {
        List<String> paths = List.of("furnace_locomotive", "heavy_locomotive", "double_chest_minecart",
                "ender_chest_minecart");
        ListTag recipes = new ListTag();
        for (String path : paths) {
            recipes.add(StringTag.valueOf(WorldAliases.RAILHOLD + ":" + path));
        }
        CompoundTag tag = new CompoundTag();
        tag.put("recipes", recipes);
        tag.put("toBeDisplayed", new ListTag());
        ServerRecipeBook book = new ServerRecipeBook();
        book.fromNbt(tag, helper.getLevel().getServer().getRecipeManager());
        for (String path : paths) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(CoupledCarts.MOD_ID, path);
            helper.assertTrue(book.contains(id), "The recipe book loses the saved recipe " + path);
        }
        helper.succeed();
    }
}
