package io.github.nicolasgoyon.coupledcarts.gametest;

import static io.github.nicolasgoyon.coupledcarts.gametest.TrainGameTests.CART_Y;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.config.CoupledCartsConfig;
import io.github.nicolasgoyon.coupledcarts.rail.CopperPoweredRailBlock;
import io.github.nicolasgoyon.coupledcarts.rail.Locomotive;
import io.github.nicolasgoyon.coupledcarts.registry.ModBlocks;
import io.github.nicolasgoyon.coupledcarts.registry.ModEntities;
import io.github.nicolasgoyon.coupledcarts.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * In-game tests for the copper powered rail ({@link CopperPoweredRailBlock}).
 *
 * <p>Template {@code coupledcarts:express}: 48 × 5 × 48 blocks of air. Each test builds its rails at y = 1 on a
 * floor at y = 0. A floor of redstone blocks gives power to the rails on it.
 */
@GameTestHolder(CoupledCarts.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CopperPoweredRailGameTests {
    private static final int LENGTH = 44;
    private static final int COPPER_Z = 2;
    private static final int GOLD_Z = 6;
    private static final double START_SPEED = 0.02;
    private static final double EPSILON = 1.0E-3;

    private CopperPoweredRailGameTests() {
    }

    /** The copper powered rail is in the tags of the rails, and its item places it. */
    @GameTest(template = "express", batch = "coupledcarts_copper_rail")
    public static void copperRailIsARail(GameTestHelper helper) {
        BlockState state = ModBlocks.COPPER_POWERED_RAIL.get().defaultBlockState();
        helper.assertTrue(state.is(BlockTags.RAILS), "The block is not in the tag minecraft:rails");
        helper.assertTrue(new ItemStack(ModItems.COPPER_POWERED_RAIL.get()).is(ItemTags.RAILS),
                "The item is not in the tag minecraft:rails");
        helper.assertTrue(state.is(BlockTags.MINEABLE_WITH_PICKAXE), "A pickaxe does not mine the block");
        helper.assertTrue(ModItems.COPPER_POWERED_RAIL.get().getBlock() == ModBlocks.COPPER_POWERED_RAIL.get(),
                "The item does not place the block");
        helper.succeed();
    }

    /** Recipe 1 (the shape of the powered rail with copper ingots) gives 6 rails. Recipe 2 gives 1 rail. */
    @GameTest(template = "express", batch = "coupledcarts_copper_rail")
    public static void recipesGiveCopperRails(GameTestHelper helper) {
        Item copper = Items.COPPER_INGOT;
        CraftingInput shaped = CraftingInput.of(3, 3, List.of(
                new ItemStack(copper), ItemStack.EMPTY, new ItemStack(copper),
                new ItemStack(copper), new ItemStack(Items.STICK), new ItemStack(copper),
                new ItemStack(copper), new ItemStack(Items.REDSTONE), new ItemStack(copper)));
        assertCraft(helper, shaped, 6);
        CraftingInput shapeless = CraftingInput.of(2, 1, List.of(new ItemStack(Items.RAIL), new ItemStack(copper)));
        assertCraft(helper, shapeless, 1);
        helper.succeed();
    }

    private static void assertCraft(GameTestHelper helper, CraftingInput input, int count) {
        Optional<RecipeHolder<CraftingRecipe>> recipe = helper.getLevel().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
        helper.assertTrue(recipe.isPresent(), "No recipe for " + input.items());
        ItemStack result = recipe.get().value().assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(ModItems.COPPER_POWERED_RAIL.get()) && result.getCount() == count,
                "The recipe " + recipe.get().id() + " gives " + result + ", not " + count + " copper powered rails");
    }

    /** A broken copper powered rail drops one copper powered rail. */
    @GameTest(template = "express", batch = "coupledcarts_copper_rail")
    public static void copperRailDropsItself(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos.below(), Blocks.STONE);
        helper.setBlock(pos, ModBlocks.COPPER_POWERED_RAIL.get());
        List<ItemStack> drops = Block.getDrops(helper.getBlockState(pos), helper.getLevel(), helper.absolutePos(pos),
                null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(ModItems.COPPER_POWERED_RAIL.get())
                && drops.get(0).getCount() == 1, "The rail drops " + drops);
        helper.succeed();
    }

    /**
     * Redstone powers a line of copper powered rails. A minecart on copper powered rails gets a lower push and a lower
     * top speed than a minecart on powered rails.
     */
    @GameTest(template = "express", timeoutTicks = 100, batch = "coupledcarts_copper_rail")
    public static void minecartIsSlowerOnCopperRails(GameTestHelper helper) {
        line(helper, COPPER_Z, ModBlocks.COPPER_POWERED_RAIL.get(), Blocks.REDSTONE_BLOCK);
        line(helper, GOLD_Z, Blocks.POWERED_RAIL, Blocks.REDSTONE_BLOCK);
        BlockPos last = new BlockPos(LENGTH - 1, 1, COPPER_Z);
        helper.assertTrue(helper.getBlockState(last).getValue(PoweredRailBlock.POWERED),
                "The copper powered rail at the end of the line has no power");
        Minecart copper = cart(helper, COPPER_Z);
        Minecart gold = cart(helper, GOLD_Z);
        AtomicReference<Double> copperFastest = fastest(helper, copper);
        AtomicReference<Double> goldFastest = fastest(helper, gold);
        helper.runAtTickTime(4, () -> {
            double copperSpeed = copper.getDeltaMovement().horizontalDistance();
            double goldSpeed = gold.getDeltaMovement().horizontalDistance();
            helper.assertTrue(copperSpeed > START_SPEED, "The copper powered rail does not push: " + copperSpeed);
            helper.assertTrue(copperSpeed < goldSpeed,
                    "The push of the copper powered rail (" + copperSpeed + ") is not less than " + goldSpeed);
        });
        helper.runAtTickTime(40, () -> {
            double cap = CoupledCartsConfig.COPPER_RAIL_MAX_SPEED.get();
            helper.assertTrue(copperFastest.get() <= cap + EPSILON,
                    "The minecart moves " + copperFastest.get() + " blocks per tick on copper powered rails");
            helper.assertTrue(copperFastest.get() >= cap - EPSILON,
                    "The minecart does not get to the cap " + cap + ": " + copperFastest.get());
            helper.assertTrue(goldFastest.get() > copperFastest.get() + 0.1,
                    "On powered rails the minecart moves only " + goldFastest.get() + " blocks per tick");
            copper.discard();
            gold.discard();
            helper.succeed();
        });
    }

    /** A copper powered rail with no power brakes a minecart until it stops. */
    @GameTest(template = "express", timeoutTicks = 100, batch = "coupledcarts_copper_rail")
    public static void unpoweredCopperRailBrakes(GameTestHelper helper) {
        line(helper, COPPER_Z, ModBlocks.COPPER_POWERED_RAIL.get(), Blocks.STONE);
        Minecart cart = helper.spawn(EntityType.MINECART, new Vec3(2.5, CART_Y, COPPER_Z + 0.5));
        cart.setDeltaMovement(0.3, 0.0, 0.0);
        helper.runAtTickTime(40, () -> {
            helper.assertTrue(cart.getDeltaMovement().horizontalDistance() < EPSILON,
                    "The minecart does not stop: " + cart.getDeltaMovement());
            helper.assertTrue(helper.relativeVec(cart.position()).x < 10.0,
                    "The minecart goes to " + helper.relativeVec(cart.position()));
            cart.discard();
            helper.succeed();
        });
    }

    /**
     * A heavy locomotive on copper powered rails with power runs at the cap of the copper powered rail, not at its own
     * maximum speed.
     */
    @GameTest(template = "express", timeoutTicks = 200, batch = "coupledcarts_copper_rail")
    public static void locomotiveKeepsTheCapOfCopperRails(GameTestHelper helper) {
        line(helper, COPPER_Z, ModBlocks.COPPER_POWERED_RAIL.get(), Blocks.REDSTONE_BLOCK);
        List<AbstractMinecart> train = LocomotiveGameTests.train(helper, ModEntities.HEAVY_LOCOMOTIVE.get(), 2.5,
                COPPER_Z, 0, false);
        Locomotive locomotive = (Locomotive) train.get(0);
        AtomicReference<Double> fastest = fastest(helper, locomotive);
        LocomotiveGameTests.start(helper, locomotive);
        helper.runAtTickTime(60, () -> {
            double cap = CoupledCartsConfig.COPPER_RAIL_MAX_SPEED.get();
            helper.assertTrue(locomotive.stats().maxSpeed() > cap + 0.1, "The test needs a faster locomotive");
            helper.assertTrue(fastest.get() <= cap + EPSILON,
                    "The locomotive moves " + fastest.get() + " blocks per tick on copper powered rails");
            helper.assertTrue(fastest.get() >= 0.9 * cap, "The locomotive moves only " + fastest.get());
            LocomotiveGameTests.clear(helper, train);
            helper.succeed();
        });
    }

    /** Places a straight line of rails from west to east at y = 1, on a floor of a block at y = 0. */
    private static void line(GameTestHelper helper, int z, Block rail, Block floor) {
        for (int x = 1; x <= LENGTH; x++) {
            helper.setBlock(new BlockPos(x, 0, z), floor);
        }
        for (int x = 1; x <= LENGTH; x++) {
            helper.setBlock(new BlockPos(x, 1, z),
                    rail.defaultBlockState().setValue(PoweredRailBlock.SHAPE, RailShape.EAST_WEST));
        }
    }

    /** A minecart at the west end of a line, with a small speed to the east. */
    private static Minecart cart(GameTestHelper helper, int z) {
        Minecart cart = helper.spawn(EntityType.MINECART, new Vec3(2.5, CART_Y, z + 0.5));
        cart.setDeltaMovement(START_SPEED, 0.0, 0.0);
        return cart;
    }

    /** The largest distance that a minecart moves in one tick. */
    private static AtomicReference<Double> fastest(GameTestHelper helper, AbstractMinecart cart) {
        AtomicReference<Double> fastest = new AtomicReference<>(0.0);
        List<Vec3> last = new ArrayList<>(List.of(cart.position()));
        helper.onEachTick(() -> {
            Vec3 position = cart.position();
            fastest.set(Math.max(fastest.get(), position.subtract(last.get(0)).horizontalDistance()));
            last.set(0, position);
        });
        return fastest;
    }
}
