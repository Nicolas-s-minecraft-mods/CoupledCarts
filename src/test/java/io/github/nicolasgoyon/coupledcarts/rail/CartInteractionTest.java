package io.github.nicolasgoyon.coupledcarts.rail;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.nicolasgoyon.coupledcarts.rail.CartInteraction.Action;
import io.github.nicolasgoyon.coupledcarts.rail.CartInteraction.Held;
import io.github.nicolasgoyon.coupledcarts.rail.CartInteraction.Target;
import org.junit.jupiter.api.Test;

class CartInteractionTest {
    @Test
    void emptyMainHandStopsOrStartsEachTractionWithOrWithoutSneak() {
        for (boolean sneaking : new boolean[] {false, true}) {
            for (boolean linked : new boolean[] {false, true}) {
                assertEquals(Action.STOP_OR_START,
                        CartInteraction.action(Target.TRACTION, Held.EMPTY_MAIN_HAND, sneaking, linked));
            }
        }
    }

    @Test
    void fuelAddsFuelOnATractionWithOrWithoutSneak() {
        for (boolean sneaking : new boolean[] {false, true}) {
            for (boolean linked : new boolean[] {false, true}) {
                assertEquals(Action.ADD_FUEL, CartInteraction.action(Target.TRACTION, Held.FUEL, sneaking, linked));
                assertEquals(Action.VANILLA, CartInteraction.action(Target.WAGON, Held.FUEL, sneaking, linked));
            }
        }
    }

    @Test
    void chainLinksAndShearsUnlinkEachMinecart() {
        for (Target target : Target.values()) {
            for (boolean sneaking : new boolean[] {false, true}) {
                assertEquals(Action.LINK, CartInteraction.action(target, Held.CHAIN, sneaking, false));
                assertEquals(Action.LINK, CartInteraction.action(target, Held.CHAIN, sneaking, true));
                assertEquals(Action.UNLINK, CartInteraction.action(target, Held.SHEARS, sneaking, true));
                assertEquals(Action.VANILLA, CartInteraction.action(target, Held.SHEARS, sneaking, false));
            }
        }
    }

    @Test
    void emptyMainHandOnAWagonRidesOrUnlinksWithSneak() {
        assertEquals(Action.VANILLA, CartInteraction.action(Target.WAGON, Held.EMPTY_MAIN_HAND, false, true));
        assertEquals(Action.VANILLA, CartInteraction.action(Target.WAGON, Held.EMPTY_MAIN_HAND, false, false));
        assertEquals(Action.UNLINK, CartInteraction.action(Target.WAGON, Held.EMPTY_MAIN_HAND, true, true));
        assertEquals(Action.VANILLA, CartInteraction.action(Target.WAGON, Held.EMPTY_MAIN_HAND, true, false));
    }

    @Test
    void otherItemsGiveTheVanillaAction() {
        for (Target target : Target.values()) {
            for (boolean sneaking : new boolean[] {false, true}) {
                for (boolean linked : new boolean[] {false, true}) {
                    assertEquals(Action.VANILLA, CartInteraction.action(target, Held.OTHER, sneaking, linked));
                }
            }
        }
    }

    @Test
    void eachActionOfTheModHasAnInputOnItsTarget() {
        // A player can do each action on each target that it applies to: no action is lost.
        assertReachable(Target.TRACTION, Action.LINK);
        assertReachable(Target.TRACTION, Action.UNLINK);
        assertReachable(Target.TRACTION, Action.ADD_FUEL);
        assertReachable(Target.TRACTION, Action.STOP_OR_START);
        assertReachable(Target.WAGON, Action.LINK);
        assertReachable(Target.WAGON, Action.UNLINK);
        assertReachable(Target.WAGON, Action.VANILLA);
    }

    private static void assertReachable(Target target, Action action) {
        boolean found = false;
        for (Held held : Held.values()) {
            for (boolean sneaking : new boolean[] {false, true}) {
                found |= CartInteraction.action(target, held, sneaking, true) == action;
            }
        }
        assertEquals(true, found, action + " has no input on " + target);
    }
}
