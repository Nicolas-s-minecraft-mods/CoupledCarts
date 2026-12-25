package io.github.nicolasgoyon.coupledcarts.rail;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;

/**
 * The result of a right click of a player on a minecart. One table applies to all the minecarts:
 *
 * <table>
 *   <caption>Right click on a minecart</caption>
 *   <tr><th>Item in the hand</th><th>Furnace minecart or locomotive</th><th>Other minecart</th></tr>
 *   <tr><td>Chain</td><td>Link</td><td>Link</td></tr>
 *   <tr><td>Shears</td><td>Remove a link</td><td>Remove a link</td></tr>
 *   <tr><td>Fuel of the minecart</td><td>Add fuel and start</td><td>Vanilla action</td></tr>
 *   <tr><td>Empty main hand</td><td>Stop or start</td><td>Vanilla action (ride, open)</td></tr>
 *   <tr><td>Empty main hand and sneak</td><td>Stop or start</td><td>Remove a link</td></tr>
 *   <tr><td>Other item</td><td>Vanilla action</td><td>Vanilla action</td></tr>
 * </table>
 *
 * <ul>
 *   <li>"Remove a link" with no link gives the vanilla action.</li>
 *   <li>The rule is the same while the player rides a minecart. Sneak while the player rides dismounts the player
 *       (vanilla) and sends no click.</li>
 * </ul>
 */
public final class CartInteraction {
    /** The kind of minecart that the player clicks. */
    public enum Target {
        /** A vanilla furnace minecart or a locomotive. */
        TRACTION,
        /** A minecart that does not pull: a wagon. */
        WAGON
    }

    /** The item in the hand of the click. */
    public enum Held {
        EMPTY_MAIN_HAND,
        CHAIN,
        SHEARS,
        /** A fuel of the clicked minecart. */
        FUEL,
        /** Another item, or an empty off hand. */
        OTHER
    }

    /** The result of the click. */
    public enum Action {
        LINK,
        UNLINK,
        ADD_FUEL,
        STOP_OR_START,
        /** The mod does nothing: the vanilla interaction applies. */
        VANILLA
    }

    private CartInteraction() {
    }

    /**
     * The action of a click.
     *
     * @param target   the kind of the clicked minecart
     * @param held     the item in the hand of the click
     * @param sneaking true when the player sneaks
     * @param linked   true when the clicked minecart has a link
     * @return the action
     */
    public static Action action(Target target, Held held, boolean sneaking, boolean linked) {
        return switch (held) {
            case CHAIN -> Action.LINK;
            case SHEARS -> linked ? Action.UNLINK : Action.VANILLA;
            case FUEL -> target == Target.TRACTION ? Action.ADD_FUEL : Action.VANILLA;
            case EMPTY_MAIN_HAND -> {
                if (target == Target.TRACTION) {
                    yield Action.STOP_OR_START;
                }
                yield sneaking && linked ? Action.UNLINK : Action.VANILLA;
            }
            case OTHER -> Action.VANILLA;
        };
    }

    /** The action of a click of a player on a minecart, on the server or on the client. */
    public static Action action(Player player, AbstractMinecart cart, ItemStack stack, InteractionHand hand) {
        return action(target(cart), held(cart, stack, hand), player.isSecondaryUseActive(),
                !CartLinks.get(cart).isEmpty());
    }

    /** The kind of a minecart. */
    public static Target target(AbstractMinecart cart) {
        return cart instanceof Locomotive || cart instanceof MinecartFurnace ? Target.TRACTION : Target.WAGON;
    }

    /** The kind of the item in the hand of a click on a minecart. */
    public static Held held(AbstractMinecart cart, ItemStack stack, InteractionHand hand) {
        if (stack.isEmpty()) {
            return hand == InteractionHand.MAIN_HAND ? Held.EMPTY_MAIN_HAND : Held.OTHER;
        }
        if (stack.is(Items.IRON_CHAIN)) {
            return Held.CHAIN;
        }
        if (stack.is(Tags.Items.TOOLS_SHEAR)) {
            return Held.SHEARS;
        }
        if ((cart instanceof Locomotive locomotive && locomotive.isFuel(stack))
                || (cart instanceof MinecartFurnace && TrainStop.isFurnaceMinecartFuel(stack))) {
            return Held.FUEL;
        }
        return Held.OTHER;
    }
}
