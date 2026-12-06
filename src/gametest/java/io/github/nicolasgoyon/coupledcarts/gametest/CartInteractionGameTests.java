package io.github.nicolasgoyon.coupledcarts.gametest;

import static io.github.nicolasgoyon.coupledcarts.gametest.TrainGameTests.BENCH_Z;
import static io.github.nicolasgoyon.coupledcarts.gametest.TrainGameTests.CART_Y;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.config.CoupledCartsConfig;
import io.github.nicolasgoyon.coupledcarts.mixin.MinecartFurnaceAccessor;
import io.github.nicolasgoyon.coupledcarts.rail.CartEnds;
import io.github.nicolasgoyon.coupledcarts.rail.CartInteraction;
import io.github.nicolasgoyon.coupledcarts.rail.CartLinks;
import io.github.nicolasgoyon.coupledcarts.rail.Locomotive;
import io.github.nicolasgoyon.coupledcarts.rail.TrainStop;
import io.github.nicolasgoyon.coupledcarts.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * In-game tests for the table of {@link CartInteraction}: one test or more for each row. Each click goes through the
 * network handler of the server, as in a real game. Tier 1 is the vanilla furnace minecart.
 *
 * <p>Template {@code coupledcarts:bench}: 24 × 4 × 8 blocks of air, for one straight track.
 */
@GameTestHolder(CoupledCarts.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CartInteractionGameTests {
    /** The largest movement of a stopped minecart in one tick, in blocks. */
    private static final double STILL = 1.0E-4;

    private CartInteractionGameTests() {
    }

    /**
     * Row "empty main hand" on tier 1: a right click with no sneak stops a moving vanilla furnace minecart. A second
     * right click starts it again.
     */
    @GameTest(template = "bench", timeoutTicks = 200, batch = "coupledcarts_interaction")
    public static void plainClickStopsAndStartsAMovingFurnaceMinecart(GameTestHelper helper) {
        track(helper);
        MinecartFurnace furnace = helper.spawn(EntityType.FURNACE_MINECART, new Vec3(4.5, CART_Y, BENCH_Z + 0.5));
        TrainGameTests.fuel(helper, furnace, new Vec3(2.5, CART_Y, BENCH_Z + 0.5));
        List<Vec3> stopped = new ArrayList<>();
        helper.startSequence()
                .thenIdle(10)
                .thenExecute(() -> {
                    helper.assertTrue(furnace.getDeltaMovement().horizontalDistance() > 0.05,
                            "The furnace minecart does not run before the click");
                    click(helper, furnace, ItemStack.EMPTY, false);
                    helper.assertTrue(TrainStop.isStopped(furnace), "A right click with no sneak does not stop it");
                    helper.assertTrue(furnace.getDeltaMovement().horizontalDistance() < STILL,
                            "The stopped furnace minecart moves");
                    stopped.add(furnace.position());
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    helper.assertTrue(furnace.position().distanceTo(stopped.get(0)) < 0.01,
                            "The stopped furnace minecart moves");
                    click(helper, furnace, ItemStack.EMPTY, false);
                    helper.assertTrue(!TrainStop.isStopped(furnace), "A second right click does not start it");
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    helper.assertTrue(furnace.position().x > stopped.get(0).x + 0.5,
                            "The furnace minecart does not move after the second click");
                    TrainGameTests.clear(helper, List.of(furnace));
                })
                .thenSucceed();
    }

    /** Row "empty main hand" on tier 2: the furnace locomotive stops and starts with and without sneak. */
    @GameTest(template = "bench", timeoutTicks = 100, batch = "coupledcarts_interaction")
    public static void emptyHandStopsAndStartsTheFurnaceLocomotive(GameTestHelper helper) {
        emptyHandStopsAndStartsALocomotive(helper, ModEntities.FURNACE_LOCOMOTIVE.get());
    }

    /** Row "empty main hand" on tier 3: the heavy locomotive stops and starts with and without sneak. */
    @GameTest(template = "bench", timeoutTicks = 100, batch = "coupledcarts_interaction")
    public static void emptyHandStopsAndStartsTheHeavyLocomotive(GameTestHelper helper) {
        emptyHandStopsAndStartsALocomotive(helper, ModEntities.HEAVY_LOCOMOTIVE.get());
    }

    private static void emptyHandStopsAndStartsALocomotive(GameTestHelper helper,
                                                           EntityType<? extends Locomotive> type) {
        track(helper);
        Locomotive locomotive = (Locomotive) LocomotiveGameTests.train(helper, type, 4.5, BENCH_Z, 0, false).get(0);
        click(helper, locomotive, ItemStack.EMPTY, false);
        helper.assertTrue(locomotive.isRunning(), "A right click with no sneak does not start the locomotive");
        helper.runAtTickTime(10, () -> {
            helper.assertTrue(locomotive.getDeltaMovement().horizontalDistance() > 0.05,
                    "The locomotive does not move after the start");
            click(helper, locomotive, ItemStack.EMPTY, false);
            helper.assertTrue(!locomotive.isRunning(), "A right click with no sneak does not stop the locomotive");
            click(helper, locomotive, ItemStack.EMPTY, true);
            helper.assertTrue(locomotive.isRunning(), "A right click with sneak does not start the locomotive");
            click(helper, locomotive, ItemStack.EMPTY, true);
            helper.assertTrue(!locomotive.isRunning(), "A right click with sneak does not stop the locomotive");
            TrainGameTests.clear(helper, List.of(locomotive));
            helper.succeed();
        });
    }

    /** Row "fuel" on tier 1: coal with sneak adds fuel to a stopped vanilla furnace minecart and starts it. */
    @GameTest(template = "bench", timeoutTicks = 100, batch = "coupledcarts_interaction")
    public static void coalWithSneakStartsAStoppedFurnaceMinecart(GameTestHelper helper) {
        track(helper);
        MinecartFurnace furnace = helper.spawn(EntityType.FURNACE_MINECART, new Vec3(4.5, CART_Y, BENCH_Z + 0.5));
        click(helper, furnace, ItemStack.EMPTY, false);
        helper.assertTrue(TrainStop.isStopped(furnace), "The empty hand does not stop the furnace minecart");
        click(helper, furnace, new ItemStack(Items.COAL), true);
        helper.assertTrue(!TrainStop.isStopped(furnace), "Coal with sneak does not start the furnace minecart");
        helper.assertTrue(fuel(furnace) > 0, "Coal with sneak does not add fuel");
        helper.runAtTickTime(20, () -> {
            helper.assertTrue(furnace.getX() > helper.absoluteVec(new Vec3(5.0, 0.0, 0.0)).x,
                    "The furnace minecart does not move after the coal");
            TrainGameTests.clear(helper, List.of(furnace));
            helper.succeed();
        });
    }

    /** Row "fuel" on tier 2: coal with sneak adds fuel to a stopped furnace locomotive and starts it. */
    @GameTest(template = "bench", timeoutTicks = 40, batch = "coupledcarts_interaction")
    public static void coalWithSneakStartsAFurnaceLocomotive(GameTestHelper helper) {
        fuelWithSneakStartsALocomotive(helper, ModEntities.FURNACE_LOCOMOTIVE.get(), new ItemStack(Items.COAL));
    }

    /** Row "fuel" on tier 3: a coal block with sneak adds fuel to a stopped heavy locomotive and starts it. */
    @GameTest(template = "bench", timeoutTicks = 40, batch = "coupledcarts_interaction")
    public static void coalBlockWithSneakStartsAHeavyLocomotive(GameTestHelper helper) {
        fuelWithSneakStartsALocomotive(helper, ModEntities.HEAVY_LOCOMOTIVE.get(), new ItemStack(Items.COAL_BLOCK));
    }

    private static void fuelWithSneakStartsALocomotive(GameTestHelper helper, EntityType<? extends Locomotive> type,
                                                       ItemStack fuelItem) {
        track(helper);
        Locomotive locomotive = helper.spawn(type, new Vec3(4.5, CART_Y, BENCH_Z + 0.5));
        helper.assertTrue(!locomotive.isRunning(), "The new locomotive runs");
        click(helper, locomotive, fuelItem, true);
        helper.assertTrue(locomotive.isRunning(), "The fuel with sneak does not start the locomotive");
        helper.assertTrue(locomotive.fuel() > 0.0, "The fuel with sneak does not add fuel");
        TrainGameTests.clear(helper, List.of(locomotive));
        helper.succeed();
    }

    /** Row "chain": a chain with sneak links a vanilla furnace minecart, and does not stop it. */
    @GameTest(template = "bench", timeoutTicks = 40, batch = "coupledcarts_interaction")
    public static void chainWithSneakLinksAFurnaceMinecart(GameTestHelper helper) {
        track(helper);
        AbstractMinecart wagon = helper.spawn(EntityType.MINECART, new Vec3(4.5, CART_Y, BENCH_Z + 0.5));
        MinecartFurnace furnace = helper.spawn(EntityType.FURNACE_MINECART,
                new Vec3(4.5 + spacing(), CART_Y, BENCH_Z + 0.5));
        ServerPlayer player = player(helper, furnace);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CHAIN, 4));
        send(player, furnace, true);
        send(player, wagon, true);
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.assertTrue(CartLinks.get(furnace).back().isPresent() || CartLinks.get(furnace).front().isPresent(),
                "The chain with sneak does not link the furnace minecart");
        helper.assertTrue(!TrainStop.isStopped(furnace), "The chain stops the furnace minecart");
        TrainGameTests.clear(helper, List.of(furnace, wagon));
        helper.succeed();
    }

    /** Row "shears": shears remove the link of a furnace minecart and of a locomotive, and do not stop them. */
    @GameTest(template = "bench", timeoutTicks = 40, batch = "coupledcarts_interaction")
    public static void shearsUnlinkATractionAndDoNotStopIt(GameTestHelper helper) {
        track(helper);
        AbstractMinecart wagon = helper.spawn(EntityType.MINECART, new Vec3(3.5, CART_Y, BENCH_Z + 0.5));
        MinecartFurnace furnace = helper.spawn(EntityType.FURNACE_MINECART,
                new Vec3(3.5 + spacing(), CART_Y, BENCH_Z + 0.5));
        TrainGameTests.assertLinked(helper, furnace, wagon);
        click(helper, furnace, new ItemStack(Items.SHEARS), false);
        helper.assertTrue(CartLinks.get(furnace).isEmpty() && CartLinks.get(wagon).isEmpty(),
                "The shears do not remove the link of the furnace minecart");
        helper.assertTrue(!TrainStop.isStopped(furnace), "The shears stop the furnace minecart");

        List<AbstractMinecart> train = LocomotiveGameTests.train(helper, ModEntities.FURNACE_LOCOMOTIVE.get(), 14.5,
                BENCH_Z, 1, false);
        Locomotive locomotive = (Locomotive) train.get(0);
        locomotive.setRunning(true, locomotive.position().add(-1.0, 0.0, 0.0));
        click(helper, locomotive, new ItemStack(Items.SHEARS), true);
        helper.assertTrue(CartLinks.get(locomotive).isEmpty(), "The shears do not remove the link of the locomotive");
        helper.assertTrue(locomotive.isRunning(), "The shears stop the locomotive");
        TrainGameTests.clear(helper, List.of(furnace, wagon));
        LocomotiveGameTests.clear(helper, train);
        helper.succeed();
    }

    /**
     * Rows "empty main hand" with sneak: on a furnace minecart in a train, the click stops the minecart and keeps the
     * link. On a wagon, the click removes the link.
     */
    @GameTest(template = "bench", timeoutTicks = 40, batch = "coupledcarts_interaction")
    public static void sneakEmptyHandStopsATractionAndUnlinksAWagon(GameTestHelper helper) {
        track(helper);
        AbstractMinecart wagon = helper.spawn(EntityType.MINECART, new Vec3(3.5, CART_Y, BENCH_Z + 0.5));
        MinecartFurnace furnace = helper.spawn(EntityType.FURNACE_MINECART,
                new Vec3(3.5 + spacing(), CART_Y, BENCH_Z + 0.5));
        TrainGameTests.assertLinked(helper, furnace, wagon);
        click(helper, furnace, ItemStack.EMPTY, true);
        helper.assertTrue(TrainStop.isStopped(furnace), "Sneak and an empty hand do not stop the furnace minecart");
        helper.assertTrue(!CartLinks.get(furnace).isEmpty(), "Sneak and an empty hand unlink the furnace minecart");
        click(helper, wagon, ItemStack.EMPTY, true);
        helper.assertTrue(CartLinks.get(furnace).isEmpty() && CartLinks.get(wagon).isEmpty(),
                "Sneak and an empty hand do not unlink the wagon");
        helper.assertTrue(TrainStop.isStopped(furnace), "The click on the wagon starts the furnace minecart");
        TrainGameTests.clear(helper, List.of(furnace, wagon));
        helper.succeed();
    }

    /**
     * Row "the player rides": a player in a minecart of the train stops and starts the vanilla furnace minecart with
     * an empty hand, and stays in the minecart.
     */
    @GameTest(template = "bench", timeoutTicks = 100, batch = "coupledcarts_interaction")
    public static void emptyHandFromASeatStopsAndStartsTheFurnaceMinecart(GameTestHelper helper) {
        track(helper);
        AbstractMinecart wagon = helper.spawn(EntityType.MINECART, new Vec3(3.5, CART_Y, BENCH_Z + 0.5));
        MinecartFurnace furnace = helper.spawn(EntityType.FURNACE_MINECART,
                new Vec3(3.5 + spacing(), CART_Y, BENCH_Z + 0.5));
        TrainGameTests.assertLinked(helper, furnace, wagon);
        TrainGameTests.fuel(helper, furnace, new Vec3(1.5, CART_Y, BENCH_Z + 0.5));
        ServerPlayer player = player(helper, wagon);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertTrue(player.startRiding(wagon, true), "The player cannot ride the wagon");
        helper.runAtTickTime(10, () -> {
            helper.assertTrue(furnace.getDeltaMovement().horizontalDistance() > 0.05,
                    "The furnace minecart does not run before the click");
            send(player, furnace, false);
            helper.assertTrue(TrainStop.isStopped(furnace), "A click from the seat does not stop the furnace minecart");
            helper.assertTrue(player.getVehicle() == wagon, "The click from the seat dismounts the player");
            helper.assertTrue(!CartLinks.get(wagon).isEmpty(), "The click from the seat removes the link");
            send(player, furnace, false);
            helper.assertTrue(!TrainStop.isStopped(furnace), "A click from the seat does not start the furnace minecart");
            player.stopRiding();
            helper.getLevel().getServer().getPlayerList().remove(player);
            TrainGameTests.clear(helper, List.of(furnace, wagon));
            helper.succeed();
        });
    }

    /**
     * Row "sneak while the player rides": the player dismounts (vanilla). The furnace minecart does not stop and the
     * link stays.
     */
    @GameTest(template = "bench", timeoutTicks = 100, batch = "coupledcarts_interaction")
    public static void sneakWhileRidingDismountsAndDoesNotStop(GameTestHelper helper) {
        track(helper);
        AbstractMinecart wagon = helper.spawn(EntityType.MINECART, new Vec3(3.5, CART_Y, BENCH_Z + 0.5));
        MinecartFurnace furnace = helper.spawn(EntityType.FURNACE_MINECART,
                new Vec3(3.5 + spacing(), CART_Y, BENCH_Z + 0.5));
        TrainGameTests.assertLinked(helper, furnace, wagon);
        TrainGameTests.fuel(helper, furnace, new Vec3(1.5, CART_Y, BENCH_Z + 0.5));
        ServerPlayer player = player(helper, wagon);
        helper.assertTrue(player.startRiding(wagon, true), "The player cannot ride the wagon");
        helper.runAtTickTime(10, () -> {
            player.connection.handlePlayerInput(new ServerboundPlayerInputPacket(0.0F, 0.0F, false, true));
            player.rideTick();
            helper.assertTrue(player.getVehicle() == null, "Sneak does not dismount the player");
            helper.assertTrue(!TrainStop.isStopped(furnace), "Sneak in the seat stops the furnace minecart");
            helper.assertTrue(!CartLinks.get(wagon).isEmpty(), "Sneak in the seat removes the link");
            helper.getLevel().getServer().getPlayerList().remove(player);
            TrainGameTests.clear(helper, List.of(furnace, wagon));
            helper.succeed();
        });
    }

    /** The distance between the centers of two linked minecarts at rest, from the config of the server. */
    private static double spacing() {
        return CoupledCartsConfig.coupling().restGap() + 2.0 * CartEnds.HALF_LENGTH;
    }

    private static void track(GameTestHelper helper) {
        TrainGameTests.floor(helper, 24, 8);
        for (int x = 1; x < 23; x++) {
            TrainGameTests.rail(helper, x, BENCH_Z, RailShape.EAST_WEST);
        }
        TrainGameTests.fixRails(helper);
    }

    /** A survival player one block to the west and one block to the south of a minecart. */
    private static ServerPlayer player(GameTestHelper helper, AbstractMinecart cart) {
        return TrainGameTests.survivalPlayer(helper, helper.relativeVec(cart.position()).add(-1.0, 0.0, 1.0));
    }

    /** A new player next to the minecart does a right click with an item, then leaves. */
    private static void click(GameTestHelper helper, AbstractMinecart cart, ItemStack stack, boolean sneaking) {
        ServerPlayer player = player(helper, cart);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        send(player, cart, sneaking);
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    /**
     * Sends the packets of a right click with the main hand: "interact at" first, then "interact", as the client does
     * when the first packet does not consume the click.
     */
    private static void send(ServerPlayer player, AbstractMinecart cart, boolean sneaking) {
        player.connection.handleInteract(ServerboundInteractPacket.createInteractionPacket(cart, sneaking,
                InteractionHand.MAIN_HAND, new Vec3(0.0, 0.35, 0.0)));
        player.connection.handleInteract(ServerboundInteractPacket.createInteractionPacket(cart, sneaking,
                InteractionHand.MAIN_HAND));
    }

    private static int fuel(MinecartFurnace furnace) {
        return ((MinecartFurnaceAccessor) furnace).coupledcarts$getFuel();
    }
}
