package io.github.nicolasgoyon.coupledcarts.gametest;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.ModList;

/** In-game tests for the start of the mod. */
public final class StartupGameTests {
    private StartupGameTests() {
    }

    /** The server loads the mod. */
    @GameTest(template = "empty", timeoutTicks = 20)
    public static void modIsLoaded(GameTestHelper helper) {
        helper.assertTrue(ModList.get().isLoaded(CoupledCarts.MOD_ID), "The mod must be loaded");
        helper.succeed();
    }
}
