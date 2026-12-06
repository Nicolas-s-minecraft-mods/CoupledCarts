package io.github.nicolasgoyon.coupledcarts.gametest;

import static io.github.nicolasgoyon.coupledcarts.gametest.TrainGameTests.CART_Y;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.config.CoupledCartsConfig;
import io.github.nicolasgoyon.coupledcarts.rail.CartEnds;
import io.github.nicolasgoyon.coupledcarts.rail.CartLinks;
import io.github.nicolasgoyon.coupledcarts.rail.Locomotive;
import io.github.nicolasgoyon.coupledcarts.registry.ModEntities;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * In-game tests for a train with a player in a wagon. A minecart with a passenger moves only 75 % of its motion on a
 * rail. The chains must still keep the wagon near the minecart in front of it.
 *
 * <p>Each test builds the loop of {@link TrainGameTests#loop} in the template {@code coupledcarts:track}. A traction
 * minecart pulls 2 minecarts. A mock player rides the first minecart. The train travels 200 blocks: through the 4
 * curves and the slopes up and down, more than one time.
 */
@GameTestHolder(CoupledCarts.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RiderGameTests {
    /** The X of the traction minecart at the start, on the north side of the loop. */
    private static final double START_X = 9.5;
    /** The Z of the north side of the loop. */
    private static final double LINE_Z = 1.5;
    /** The distance that the train travels in each test, in blocks. */
    private static final double DISTANCE = 200.0;

    private RiderGameTests() {
    }

    /** A furnace locomotive pulls 2 minecarts with a player in the first minecart. */
    @GameTest(template = "track", timeoutTicks = 2400, batch = "coupledcarts_rider")
    public static void furnaceLocomotiveKeepsARiddenWagon(GameTestHelper helper) {
        locomotiveTrain(helper, ModEntities.FURNACE_LOCOMOTIVE.get());
    }

    /** A heavy locomotive pulls 2 minecarts with a player in the first minecart. */
    @GameTest(template = "track", timeoutTicks = 2400, batch = "coupledcarts_rider")
    public static void heavyLocomotiveKeepsARiddenWagon(GameTestHelper helper) {
        locomotiveTrain(helper, ModEntities.HEAVY_LOCOMOTIVE.get());
    }

    /** A vanilla furnace minecart (tier 1) pulls 2 minecarts with a player in the first minecart. */
    @GameTest(template = "track", timeoutTicks = 3600, batch = "coupledcarts_rider")
    public static void furnaceMinecartKeepsARiddenWagon(GameTestHelper helper) {
        TrainGameTests.loop(helper);
        MinecartFurnace furnace = helper.spawn(EntityType.FURNACE_MINECART, new Vec3(START_X, CART_Y, LINE_Z));
        List<AbstractMinecart> train = wagons(helper, furnace);
        TrainGameTests.fuel(helper, furnace, new Vec3(START_X - 1.0, CART_Y, LINE_Z));
        run(helper, train);
    }

    private static void locomotiveTrain(GameTestHelper helper, EntityType<? extends Locomotive> type) {
        TrainGameTests.loop(helper);
        Locomotive locomotive = helper.spawn(type, new Vec3(START_X, CART_Y, LINE_Z));
        locomotive.setFuel(2.0 * DISTANCE * locomotive.stats().fuelPerBlock());
        List<AbstractMinecart> train = wagons(helper, locomotive);
        LocomotiveGameTests.start(helper, locomotive);
        run(helper, train);
    }

    /**
     * Links 2 minecarts behind a traction minecart, to the west, and puts a mock player in the first minecart.
     *
     * @return the traction minecart, then the 2 minecarts
     */
    private static List<AbstractMinecart> wagons(GameTestHelper helper, AbstractMinecart front) {
        double spacing = CoupledCartsConfig.coupling().restGap() + 2.0 * CartEnds.HALF_LENGTH;
        AbstractMinecart first = helper.spawn(EntityType.MINECART, new Vec3(START_X - spacing, CART_Y, LINE_Z));
        AbstractMinecart second = helper.spawn(EntityType.MINECART,
                new Vec3(START_X - 2.0 * spacing, CART_Y, LINE_Z));
        TrainGameTests.assertLinked(helper, front, first);
        TrainGameTests.assertLinked(helper, first, second);
        ServerPlayer player = TrainGameTests.survivalPlayer(helper, helper.relativeVec(first.position()));
        helper.assertTrue(player.startRiding(first, true), "The player cannot ride the minecart");
        return List.of(front, first, second);
    }

    /**
     * The train travels {@link #DISTANCE} blocks. The test fails if a link breaks, a minecart leaves the rails, a
     * chain goes far above its maximum gap or the player is not in the minecart.
     */
    private static void run(GameTestHelper helper, List<AbstractMinecart> train) {
        AbstractMinecart front = train.get(0);
        AbstractMinecart ridden = train.get(1);
        AtomicReference<Vec3> last = new AtomicReference<>(front.position());
        AtomicReference<Double> travel = new AtomicReference<>(0.0);
        AtomicReference<Double> largest = new AtomicReference<>(0.0);
        AtomicReference<Boolean> derailed = new AtomicReference<>(false);
        helper.onEachTick(() -> {
            travel.set(travel.get() + front.position().subtract(last.get()).horizontalDistance());
            last.set(front.position());
            for (int i = 0; i + 1 < train.size(); i++) {
                largest.set(Math.max(largest.get(), CartEnds.gap(train.get(i), train.get(i + 1))));
            }
            if (train.stream().anyMatch(cart -> !cart.isOnRails() && cart.tickCount > 2)) {
                derailed.set(true);
            }
        });
        double maxGap = CoupledCartsConfig.coupling().maxGap();
        helper.succeedWhen(() -> {
            for (int i = 0; i + 1 < train.size(); i++) {
                helper.assertTrue(CartLinks.get(train.get(i)).back().equals(Optional.of(train.get(i + 1).getUUID())),
                        "The link " + i + " of the train is broken");
            }
            helper.assertTrue(!derailed.get(), "A minecart of the train leaves the rails");
            helper.assertTrue(largest.get() <= maxGap + 0.5,
                    "The largest gap between two minecarts is " + largest.get());
            helper.assertTrue(ridden.isVehicle(), "The player is not in the minecart");
            helper.assertTrue(travel.get() >= DISTANCE, "The train travels " + travel.get() + " blocks");
            ridden.ejectPassengers();
            LocomotiveGameTests.clear(helper, train);
        });
    }
}
