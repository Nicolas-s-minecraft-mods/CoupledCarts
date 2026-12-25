package io.github.nicolasgoyon.coupledcarts.gametest;

import static io.github.nicolasgoyon.coupledcarts.gametest.TrainGameTests.BENCH_Z;
import static io.github.nicolasgoyon.coupledcarts.gametest.TrainGameTests.CART_Y;

import io.github.nicolasgoyon.coupledcarts.config.CoupledCartsConfig;
import io.github.nicolasgoyon.coupledcarts.mixin.MinecartFurnaceAccessor;
import io.github.nicolasgoyon.coupledcarts.rail.CartEnds;
import io.github.nicolasgoyon.coupledcarts.rail.CartLinks;
import io.github.nicolasgoyon.coupledcarts.rail.Locomotive;
import io.github.nicolasgoyon.coupledcarts.rail.TrainStop;
import io.github.nicolasgoyon.coupledcarts.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * In-game tests for the stop of a train at its destination ({@link TrainStop}).
 *
 * <p>Template {@code coupledcarts:bench}: 24 × 4 × 8 blocks of air, for one straight track.
 */
public final class TrainStopGameTests {
    /** The largest movement of a stopped minecart in one tick, in blocks. */
    private static final double STILL = 1.0E-4;

    private TrainStopGameTests() {
    }

    /**
     * The stop action stops a running locomotive and keeps the links of its train. The train stops, does not move
     * after the stop, and the fuel does not burn. The same action starts the locomotive again.
     */
    @GameTest(template = "bench", timeoutTicks = 200, batch = "coupledcarts_stop")
    public static void stopActionStopsAndStartsALocomotive(GameTestHelper helper) {
        track(helper);
        List<AbstractMinecart> train = LocomotiveGameTests.train(helper, ModEntities.FURNACE_LOCOMOTIVE.get(), 6.5,
                BENCH_Z, 2, false);
        Locomotive locomotive = (Locomotive) train.get(0);
        LocomotiveGameTests.start(helper, locomotive);
        double[] fuel = new double[1];
        List<Vec3> stopped = new ArrayList<>();
        helper.startSequence()
                .thenIdle(10)
                .thenExecute(() -> {
                    helper.assertTrue(locomotive.getDeltaMovement().horizontalDistance() > 0.05,
                            "The locomotive does not run before the stop");
                    stopAction(helper, locomotive);
                    helper.assertTrue(!locomotive.isRunning(), "The stop action does not stop the locomotive");
                    assertLinked(helper, train);
                })
                .thenIdle(30)
                .thenExecute(() -> {
                    fuel[0] = locomotive.fuel();
                    train.forEach(cart -> stopped.add(cart.position()));
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    assertStill(helper, train, stopped);
                    helper.assertTrue(locomotive.fuel() == fuel[0], "The fuel burns while the locomotive is stopped");
                    helper.assertTrue(!locomotive.isBurning(), "The stopped locomotive shows a fire");
                    stopAction(helper, locomotive);
                    helper.assertTrue(locomotive.isRunning(), "The stop action does not start the locomotive");
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    helper.assertTrue(locomotive.position().distanceTo(stopped.get(0)) > 1.0,
                            "The locomotive does not move after the start");
                    assertLinked(helper, train);
                    LocomotiveGameTests.clear(helper, train);
                })
                .thenSucceed();
    }

    /** Fuel starts a stopped locomotive. */
    @GameTest(template = "bench", timeoutTicks = 100, batch = "coupledcarts_stop")
    public static void fuelStartsAStoppedLocomotive(GameTestHelper helper) {
        track(helper);
        List<AbstractMinecart> train = LocomotiveGameTests.train(helper, ModEntities.FURNACE_LOCOMOTIVE.get(), 6.5,
                BENCH_Z, 0, false);
        Locomotive locomotive = (Locomotive) train.get(0);
        double fuel = locomotive.fuel();
        helper.assertTrue(!locomotive.isRunning(), "The new locomotive runs");
        ServerPlayer player = TrainGameTests.survivalPlayer(helper, new Vec3(4.5, 1.0, BENCH_Z + 1.5));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COAL, 2));
        player.interactOn(locomotive, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.assertTrue(locomotive.isRunning(), "The coal does not start the locomotive");
        helper.assertTrue(locomotive.fuel() > fuel, "The coal does not add fuel");
        helper.runAtTickTime(20, () -> {
            helper.assertTrue(locomotive.position().x > helper.absoluteVec(new Vec3(7.5, 0.0, 0.0)).x,
                    "The locomotive does not move after the coal");
            LocomotiveGameTests.clear(helper, train);
            helper.succeed();
        });
    }

    /**
     * The stop action stops a running vanilla furnace minecart and the minecart that it pulls. The links stay, the
     * train does not move after the stop, the fuel does not burn, and the minecart keeps the stop after a save. The
     * same action starts the furnace minecart again, and coal also starts it again.
     */
    @GameTest(template = "bench", timeoutTicks = 300, batch = "coupledcarts_stop")
    public static void stopActionStopsAndStartsAFurnaceMinecart(GameTestHelper helper) {
        track(helper);
        double spacing = CoupledCartsConfig.coupling().restGap() + 2.0 * CartEnds.HALF_LENGTH;
        AbstractMinecart wagon = helper.spawn(EntityType.MINECART, new Vec3(3.5, CART_Y, BENCH_Z + 0.5));
        MinecartFurnace furnace = helper.spawn(EntityType.FURNACE_MINECART,
                new Vec3(3.5 + spacing, CART_Y, BENCH_Z + 0.5));
        TrainGameTests.assertLinked(helper, furnace, wagon);
        List<AbstractMinecart> train = List.of(furnace, wagon);
        // The furnace minecart moves away from the player: toward the east.
        TrainGameTests.fuel(helper, furnace, new Vec3(1.5, CART_Y, BENCH_Z + 0.5));
        int[] fuel = new int[1];
        List<Vec3> stopped = new ArrayList<>();
        helper.startSequence()
                .thenIdle(10)
                .thenExecute(() -> {
                    helper.assertTrue(furnace.getDeltaMovement().horizontalDistance() > 0.05,
                            "The furnace minecart does not run before the stop");
                    stopAction(helper, furnace);
                    helper.assertTrue(TrainStop.isStopped(furnace), "The stop action does not stop the minecart");
                    for (AbstractMinecart cart : train) {
                        helper.assertTrue(cart.getDeltaMovement().horizontalDistance() < STILL,
                                "The stop action does not stop " + cart);
                    }
                    assertLinked(helper, train);
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    fuel[0] = fuel(furnace);
                    train.forEach(cart -> stopped.add(cart.position()));
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    assertStill(helper, train, stopped);
                    helper.assertTrue(fuel(furnace) == fuel[0] && fuel[0] > 0,
                            "The fuel goes from " + fuel[0] + " to " + fuel(furnace) + " while the minecart is stopped");
                    assertSavedStop(helper, furnace);
                    stopAction(helper, furnace);
                    helper.assertTrue(!TrainStop.isStopped(furnace), "The stop action does not start the minecart");
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    helper.assertTrue(furnace.position().x > stopped.get(0).x + 0.5,
                            "The furnace minecart does not move after the start");
                    helper.assertTrue(fuel(furnace) < fuel[0], "The fuel does not burn after the start");
                    stopAction(helper, furnace);
                    helper.assertTrue(TrainStop.isStopped(furnace), "The second stop action does not stop");
                    ServerPlayer player = TrainGameTests.survivalPlayer(helper,
                            helper.relativeVec(furnace.position()).add(-1.0, 0.0, 0.0));
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COAL));
                    player.interactOn(furnace, InteractionHand.MAIN_HAND, Vec3.ZERO);
                    helper.getLevel().getServer().getPlayerList().remove(player);
                    helper.assertTrue(!TrainStop.isStopped(furnace), "The coal does not start the minecart");
                    stopped.set(0, furnace.position());
                })
                .thenIdle(10)
                .thenExecute(() -> {
                    helper.assertTrue(furnace.position().x > stopped.get(0).x + 0.3,
                            "The furnace minecart does not move after the coal");
                    assertLinked(helper, train);
                    TrainGameTests.clear(helper, train);
                })
                .thenSucceed();
    }

    /** A stopped furnace minecart with no fuel stays stopped after the stop action, and has no push. */
    @GameTest(template = "bench", timeoutTicks = 100, batch = "coupledcarts_stop")
    public static void furnaceMinecartWithNoFuelDoesNotStart(GameTestHelper helper) {
        track(helper);
        MinecartFurnace furnace = helper.spawn(EntityType.FURNACE_MINECART, new Vec3(6.5, CART_Y, BENCH_Z + 0.5));
        stopAction(helper, furnace);
        helper.assertTrue(TrainStop.isStopped(furnace), "The stop action does not stop the minecart");
        stopAction(helper, furnace);
        helper.assertTrue(!TrainStop.isStopped(furnace), "The stop action does not clear the stop");
        helper.assertTrue(furnace.push.equals(Vec3.ZERO), "The minecart with no fuel gets a push");
        furnace.discard();
        helper.succeed();
    }

    private static void track(GameTestHelper helper) {
        TrainGameTests.floor(helper, 24, 8);
        for (int x = 1; x < 23; x++) {
            TrainGameTests.rail(helper, x, BENCH_Z, RailShape.EAST_WEST);
        }
        TrainGameTests.fixRails(helper);
    }

    /** A right click with an empty main hand of a player who sneaks, from the west side of the minecart. */
    private static void stopAction(GameTestHelper helper, AbstractMinecart cart) {
        ServerPlayer player = TrainGameTests.survivalPlayer(helper,
                helper.relativeVec(cart.position()).add(-1.0, 0.0, 1.0));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setShiftKeyDown(true);
        player.interactOn(cart, InteractionHand.MAIN_HAND, Vec3.ZERO);
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    private static int fuel(MinecartFurnace furnace) {
        return ((MinecartFurnaceAccessor) furnace).coupledcarts$getFuel();
    }

    /** Each minecart of the train is linked to the next minecart. */
    private static void assertLinked(GameTestHelper helper, List<AbstractMinecart> train) {
        for (int i = 1; i < train.size(); i++) {
            helper.assertTrue(CartLinks.get(train.get(i)).front().equals(Optional.of(train.get(i - 1).getUUID())),
                    "The minecart " + i + " of the train loses its link");
        }
    }

    /** No minecart of the train moves from its position. */
    private static void assertStill(GameTestHelper helper, List<AbstractMinecart> train, List<Vec3> positions) {
        for (int i = 0; i < train.size(); i++) {
            double moved = train.get(i).position().distanceTo(positions.get(i));
            helper.assertTrue(moved < STILL, "The minecart " + i + " of the stopped train moves " + moved + " blocks");
            helper.assertTrue(train.get(i).getDeltaMovement().horizontalDistance() < STILL,
                    "The minecart " + i + " of the stopped train has a motion " + train.get(i).getDeltaMovement());
        }
    }

    /** A copy of the furnace minecart from its saved data is stopped and has the same fuel. */
    private static void assertSavedStop(GameTestHelper helper, MinecartFurnace furnace) {
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        helper.assertTrue(furnace.save(output), "The furnace minecart does not save");
        Optional<Entity> copy = EntityType.create(
                TagValueInput.create(ProblemReporter.DISCARDING, registries, output.buildResult()), helper.getLevel(),
                EntitySpawnReason.LOAD);
        helper.assertTrue(copy.isPresent() && copy.get() instanceof MinecartFurnace,
                "The saved furnace minecart does not load");
        MinecartFurnace loaded = (MinecartFurnace) copy.get();
        helper.assertTrue(TrainStop.isStopped(loaded), "The saved furnace minecart loses its stop");
        helper.assertTrue(fuel(loaded) == fuel(furnace), "The saved furnace minecart loses its fuel");
        loaded.discard();
    }
}
