package io.github.nicolasgoyon.coupledcarts.registry;

import com.mojang.serialization.Codec;
import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import io.github.nicolasgoyon.coupledcarts.rail.CartLink;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Data attachments of Coupled Carts. */
public final class ModAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CoupledCarts.MOD_ID);

    /**
     * The chain links of a minecart. The minecart saves them with its other data. The client does not get them: the
     * server sends the links in its own payload.
     */
    public static final Supplier<AttachmentType<CartLink>> CART_LINK = ATTACHMENT_TYPES.register("cart_link",
            () -> AttachmentType.builder(() -> CartLink.NONE)
                    .serialize(CartLink.MAP_CODEC, link -> !link.isEmpty())
                    .build());

    /**
     * True when a player stops a vanilla furnace minecart (see {@link io.github.nicolasgoyon.coupledcarts.rail.TrainStop}).
     * The minecart saves the value only when it is true.
     */
    public static final Supplier<AttachmentType<Boolean>> FURNACE_STOPPED = ATTACHMENT_TYPES.register(
            "furnace_stopped", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL.fieldOf("value"), stopped -> stopped)
                    .build());

    private ModAttachments() {
    }

    /**
     * Tells if saved attachments have the stop of a furnace minecart as a value that is not in a compound tag, with an
     * id of the mod or of {@link WorldAliases#SAVED_NAMESPACES}.
     *
     * @param attachments the saved attachments of the furnace minecart
     */
    public static boolean isSavedStop(ValueInput attachments) {
        return Stream.concat(Stream.of(CoupledCarts.MOD_ID), WorldAliases.SAVED_NAMESPACES.stream())
                .anyMatch(namespace -> attachments.getBooleanOr(namespace + ":furnace_stopped", false));
    }

    public static void register(IEventBus modEventBus) {
        WorldAliases.add(ATTACHMENT_TYPES);
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
