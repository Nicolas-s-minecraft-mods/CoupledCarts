package io.github.nicolasgoyon.coupledcarts.rail;

import io.github.nicolasgoyon.coupledcarts.config.CoupledCartsConfig;
import io.github.nicolasgoyon.coupledcarts.mixin.MinecartFurnaceAccessor;
import io.github.nicolasgoyon.coupledcarts.registry.ModAttachments;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartFurnace;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * The player stops and starts a train at its destination, with no redstone circuit.
 *
 * <ul>
 *   <li>The stop action is a right click with an empty main hand while the player sneaks. On a running furnace minecart
 *       or locomotive, it stops the minecart. On a stopped one, it starts the minecart again.</li>
 *   <li>A locomotive does the action itself (see {@link Locomotive}): a stopped locomotive brakes to a stop and does
 *       not burn its fuel. Fuel also starts a stopped locomotive.</li>
 *   <li>A stopped vanilla furnace minecart keeps its fuel, has no push and shows an unlit furnace. The fuel does not
 *       burn. The minecarts of its train stop at once. Coal or charcoal also starts it again.</li>
 *   <li>A stopped train does not move, thus it makes no movement sound.</li>
 *   <li>The action bar tells the player the state.</li>
 * </ul>
 */
public final class TrainStop {
    private TrainStop() {
    }

    /**
     * Tells if an interaction is the stop action: a right click with an empty main hand while the player sneaks.
     *
     * @param player the player
     * @param stack  the item in the hand
     * @param hand   the hand
     * @return true for the stop action
     */
    public static boolean isStopAction(Player player, ItemStack stack, InteractionHand hand) {
        return stack.isEmpty() && hand == InteractionHand.MAIN_HAND && player.isSecondaryUseActive();
    }

    /** Tells if a player stopped a vanilla furnace minecart. */
    public static boolean isStopped(MinecartFurnace furnace) {
        return furnace.getData(ModAttachments.FURNACE_STOPPED);
    }

    /**
     * Stops or starts a vanilla furnace minecart. The game calls this listener before the link actions of
     * {@link ChainUse}.
     */
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof MinecartFurnace furnace)) {
            return;
        }
        Player player = event.getEntity();
        boolean server = !event.getLevel().isClientSide();
        if (isStopAction(player, event.getItemStack(), event.getHand())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(!server));
            if (server) {
                if (isStopped(furnace)) {
                    start(furnace, player);
                } else {
                    stop(furnace, player);
                }
            }
            return;
        }
        if (server && isStopped(furnace) && isFurnaceMinecartFuel(event.getItemStack())) {
            // The vanilla interaction then adds the fuel and gives the push.
            furnace.removeData(ModAttachments.FURNACE_STOPPED);
            player.displayClientMessage(Component.translatable("coupledcarts.furnace_minecart.running"), true);
        }
    }

    /** Tells if an item is a fuel of the vanilla furnace minecart. */
    private static boolean isFurnaceMinecartFuel(ItemStack stack) {
        return stack.is(Items.COAL) || stack.is(Items.CHARCOAL);
    }

    private static void stop(MinecartFurnace furnace, Player player) {
        furnace.setData(ModAttachments.FURNACE_STOPPED, true);
        furnace.xPush = 0.0;
        furnace.zPush = 0.0;
        if (furnace.level() instanceof ServerLevel level) {
            for (AbstractMinecart cart : train(level, furnace)) {
                cart.setDeltaMovement(Vec3.ZERO);
            }
        }
        player.displayClientMessage(Component.translatable("coupledcarts.furnace_minecart.stopped"), true);
    }

    private static void start(MinecartFurnace furnace, Player player) {
        furnace.removeData(ModAttachments.FURNACE_STOPPED);
        if (((MinecartFurnaceAccessor) furnace).coupledcarts$getFuel() <= 0) {
            player.displayClientMessage(Component.translatable("coupledcarts.furnace_minecart.no_fuel"), true);
            return;
        }
        // The push of a vanilla furnace minecart that gets fuel: away from the player.
        furnace.xPush = furnace.getX() - player.getX();
        furnace.zPush = furnace.getZ() - player.getZ();
        player.displayClientMessage(Component.translatable("coupledcarts.furnace_minecart.running"), true);
    }

    /** The minecarts of the train of a minecart, or only the minecart when a minecart of the train is not loaded. */
    private static List<AbstractMinecart> train(ServerLevel level, AbstractMinecart cart) {
        int limit = CoupledCartsConfig.TRAIN_MAX_CARTS.get();
        List<AbstractMinecart> front = CartLinks.walk(level, cart, true, limit).orElse(List.of(cart));
        List<AbstractMinecart> back = CartLinks.walk(level, cart, false, limit).orElse(List.of(cart));
        return Stream.concat(front.stream(), back.stream().skip(1)).toList();
    }
}
