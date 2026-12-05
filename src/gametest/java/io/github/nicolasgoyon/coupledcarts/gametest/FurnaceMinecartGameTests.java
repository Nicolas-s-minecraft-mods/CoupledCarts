package io.github.nicolasgoyon.coupledcarts.gametest;

import static io.github.nicolasgoyon.coupledcarts.gametest.TrainGameTests.CART_Y;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.config.CoupledCartsConfig;
import io.github.nicolasgoyon.coupledcarts.rail.CartLinks;
import io.github.nicolasgoyon.coupledcarts.rail.FurnaceMinecarts;
import io.github.nicolasgoyon.coupledcarts.rail.TrainStop;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * In-game tests for the vanilla furnace minecart ({@link FurnaceMinecarts}): tier 1 of the train speeds, and the stop
 * action through the network handler of the server.
 *
 * <p>Template {@code coupledcarts:express}: 48 × 5 × 48 blocks of air. Each test builds a floor of stone at y = 0
 * and a line of rails at y = 1 from x = 1 to x = 46.
 */
@GameTestHolder(CoupledCarts.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FurnaceMinecartGameTests {
    private static final int LINE_Z = 2;
    private static final double SPACING = 1.5;
    private static final double EPSILON = 1.0E-6;

    private FurnaceMinecartGameTests() {
    }

    /**
     * A vanilla furnace minecart with coal pulls the largest train of full chest minecarts on flat rails. Its speed
     * increases by its acceleration, it gets 97 % of its maximum speed in a limited time, and it never goes faster. The
     * train stays linked.
     */
    @GameTest(template = "express", timeoutTicks = 100, batch = "coupledcarts_furnace_minecart")
    public static void furnaceMinecartPullsTheLargestTrainAtItsMaximumSpeed(GameTestHelper helper) {
        line(helper);
        List<AbstractMinecart> train = train(helper, 24.5, CoupledCartsConfig.TRAIN_MAX_CARTS.get() - 1);
        MinecartFurnace furnace = (MinecartFurnace) train.get(0);
        FurnaceMinecarts.Stats stats = CoupledCartsConfig.furnaceMinecart();
        List<Double> speeds = new ArrayList<>();
        AtomicReference<Vec3> last = new AtomicReference<>(furnace.position());
        helper.onEachTick(() -> {
            speeds.add(furnace.position().subtract(last.get()).horizontalDistance());
            last.set(furnace.position());
        });
        // The push goes away from the player: to the east.
        TrainGameTests.fuel(helper, furnace, helper.relativeVec(furnace.position()).add(-1.0, 0.0, 0.0));
        double lastX = train.get(train.size() - 1).getX();
        helper.succeedWhen(() -> {
            double fastest = speeds.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
            helper.assertTrue(fastest <= stats.maxSpeed() + EPSILON, "The speed is " + fastest);
            helper.assertTrue(fastest >= 0.97 * stats.maxSpeed(),
                    "The largest speed is " + fastest + ", the maximum speed is " + stats.maxSpeed());
            // The acceleration: the speed does not jump to the maximum speed.
            helper.assertTrue(speeds.size() > 3 && speeds.get(3) <= 5.0 * stats.acceleration() + EPSILON,
                    "The speed after 4 ticks is " + (speeds.size() > 3 ? speeds.get(3) : "unknown"));
            helper.assertTrue(train.get(train.size() - 1).getX() > lastX + 2.0, "The last wagon does not move");
            for (int i = 1; i < train.size(); i++) {
                helper.assertTrue(CartLinks.get(train.get(i - 1)).back().equals(Optional.of(train.get(i).getUUID())),
                        "The link " + i + " of the train breaks");
            }
            clear(helper, train);
        });
    }

    /**
     * The stop action goes through the network handler of the server, as in a real game: the packet "interact at"
     * and then the packet "interact", both with the sneak flag. The vanilla furnace minecart and its wagon stop. The
     * same packets start the furnace minecart again.
     */
    @GameTest(template = "express", timeoutTicks = 200, batch = "coupledcarts_furnace_minecart")
    public static void stopActionFromTheNetworkStopsAFurnaceMinecart(GameTestHelper helper) {
        line(helper);
        List<AbstractMinecart> train = train(helper, 6.5, 1);
        MinecartFurnace furnace = (MinecartFurnace) train.get(0);
        TrainGameTests.fuel(helper, furnace, helper.relativeVec(furnace.position()).add(-1.0, 0.0, 0.0));
        List<Vec3> stopped = new ArrayList<>();
        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    helper.assertTrue(furnace.getDeltaMovement().horizontalDistance() > 0.05,
                            "The furnace minecart does not run before the stop");
                    sneakClick(helper, furnace);
                    helper.assertTrue(TrainStop.isStopped(furnace), "The stop action does not stop the minecart");
                })
                .thenIdle(20)
                .thenExecute(() -> train.forEach(cart -> stopped.add(cart.position())))
                .thenIdle(20)
                .thenExecute(() -> {
                    for (int i = 0; i < train.size(); i++) {
                        double moved = train.get(i).position().distanceTo(stopped.get(i));
                        helper.assertTrue(moved < 0.01, "The minecart " + i + " moves " + moved + " blocks after the stop");
                    }
                    sneakClick(helper, furnace);
                    helper.assertTrue(!TrainStop.isStopped(furnace), "The stop action does not start the minecart");
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    helper.assertTrue(furnace.position().x > stopped.get(0).x + 0.5,
                            "The furnace minecart does not move after the start");
                    clear(helper, train);
                })
                .thenSucceed();
    }

    /**
     * A player next to the minecart sends the packets of a right click with an empty hand while the player sneaks.
     * The client sends "interact at" first, and "interact" when the first packet does not consume the click.
     */
    private static void sneakClick(GameTestHelper helper, AbstractMinecart cart) {
        ServerPlayer player = TrainGameTests.survivalPlayer(helper,
                helper.relativeVec(cart.position()).add(-1.0, 0.0, 1.0));
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Vec3 hit = new Vec3(0.0, 0.35, 0.0);
        player.connection.handleInteract(ServerboundInteractPacket.createInteractionPacket(cart, true,
                InteractionHand.MAIN_HAND, hit));
        player.connection.handleInteract(ServerboundInteractPacket.createInteractionPacket(cart, true,
                InteractionHand.MAIN_HAND));
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    /** Places a floor and a straight line of rails from west to east. */
    private static void line(GameTestHelper helper) {
        TrainGameTests.floor(helper, 48, 5);
        for (int x = 1; x < 47; x++) {
            TrainGameTests.rail(helper, x, LINE_Z, RailShape.EAST_WEST);
        }
        TrainGameTests.fixRails(helper);
    }

    /**
     * A vanilla furnace minecart with no fuel and full chest minecarts linked behind it, to the west.
     *
     * @return the furnace minecart, then the wagons
     */
    private static List<AbstractMinecart> train(GameTestHelper helper, double x, int wagons) {
        MinecartFurnace furnace = helper.spawn(EntityType.FURNACE_MINECART, new Vec3(x, CART_Y, LINE_Z + 0.5));
        List<AbstractMinecart> train = new ArrayList<>(List.of(furnace));
        for (int i = 1; i <= wagons; i++) {
            MinecartChest wagon = helper.spawn(EntityType.CHEST_MINECART,
                    new Vec3(x - i * SPACING, CART_Y, LINE_Z + 0.5));
            for (int slot = 0; slot < wagon.getContainerSize(); slot++) {
                wagon.setItem(slot, new ItemStack(Items.COBBLESTONE, 64));
            }
            TrainGameTests.assertLinked(helper, train.get(i - 1), wagon);
            train.add(wagon);
        }
        return train;
    }

    private static void clear(GameTestHelper helper, List<AbstractMinecart> train) {
        LocomotiveGameTests.clear(helper, train);
    }
}
