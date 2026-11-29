package io.github.nicolasgoyon.coupledcarts.mixin;

import io.github.nicolasgoyon.coupledcarts.config.ConfigFiles;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The start of a server. Before the server reads the config files of its world, the mod copies a saved config file to
 * the name of its config file (see {@link ConfigFiles}).
 */
@Mixin(ServerLifecycleHooks.class)
// Mixin calls the injected method and gives it the callback info.
@SuppressWarnings({"UnusedMethod", "UnusedVariable"})
abstract class ServerLifecycleHooksMixin {
    @Inject(method = "handleServerAboutToStart", at = @At("HEAD"))
    private static void coupledcarts$copySavedConfig(MinecraftServer server, CallbackInfo info) {
        ConfigFiles.copySavedFile(server.getWorldPath(new LevelResource("serverconfig")));
    }
}
