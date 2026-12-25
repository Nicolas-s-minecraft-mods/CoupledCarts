package io.github.nicolasgoyon.coupledcarts;

import com.mojang.logging.LogUtils;
import io.github.nicolasgoyon.coupledcarts.config.ConfigFiles;
import io.github.nicolasgoyon.coupledcarts.config.CoupledCartsConfig;
import io.github.nicolasgoyon.coupledcarts.network.CoupledCartsNetwork;
import io.github.nicolasgoyon.coupledcarts.rail.ChainUse;
import io.github.nicolasgoyon.coupledcarts.rail.TrainChunks;
import io.github.nicolasgoyon.coupledcarts.rail.TrainStop;
import io.github.nicolasgoyon.coupledcarts.rail.Trains;
import io.github.nicolasgoyon.coupledcarts.registry.ModAttachments;
import io.github.nicolasgoyon.coupledcarts.registry.ModBlocks;
import io.github.nicolasgoyon.coupledcarts.registry.ModEntities;
import io.github.nicolasgoyon.coupledcarts.registry.ModItems;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/** The Coupled Carts mod: trains of minecarts with chain links, locomotives and storage minecarts. */
@Mod(CoupledCarts.MOD_ID)
public final class CoupledCarts {
    /** The id of the mod. */
    public static final String MOD_ID = "coupledcarts";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CoupledCarts(IEventBus modEventBus, ModContainer container) {
        // A new world gets the file of the folder of the default configs. ServerLifecycleHooksMixin copies the file of
        // each world.
        ConfigFiles.copySavedFile(FMLPaths.GAMEDIR.get().resolve(FMLConfig.defaultConfigPath()));
        container.registerConfig(ModConfig.Type.SERVER, CoupledCartsConfig.SPEC, ConfigFiles.FILE_NAME);
        ModAttachments.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModEntities.register(modEventBus);
        ModItems.register(modEventBus);
        TrainChunks.register(modEventBus);
        modEventBus.addListener(CoupledCartsNetwork::register);
        // High priority: the stop action of a furnace minecart comes before the link actions.
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, TrainStop::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(ChainUse::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(ChainUse::onLoggedOut);
        NeoForge.EVENT_BUS.addListener(ChainUse::onServerStopped);
        NeoForge.EVENT_BUS.addListener(Trains::onLevelTick);
        NeoForge.EVENT_BUS.addListener(Trains::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(Trains::onEntityLeave);
        // Lowest priority: the links break only when no other listener cancels the travel.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Trains::onTravelToDimension);
        NeoForge.EVENT_BUS.addListener(Trains::onStartTracking);
        NeoForge.EVENT_BUS.addListener(Trains::onStopTracking);
        NeoForge.EVENT_BUS.addListener(Trains::onServerStopped);
        NeoForge.EVENT_BUS.addListener(TrainChunks::onServerStopped);
        LOGGER.debug("{} {} starts", MOD_ID, container.getModInfo().getVersion());
    }
}
