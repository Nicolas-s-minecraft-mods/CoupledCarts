package io.github.nicolasgoyon.coupledcarts.registry;

import io.github.nicolasgoyon.coupledcarts.CoupledCarts;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The ids of saved worlds with other namespaces. A saved world can contain items, entities and data attachments with
 * an id {@code <namespace>:<path>}, with a namespace of {@link #SAVED_NAMESPACES}. The registries of the mod read each
 * of these ids as the id {@code coupledcarts:<path>}. Thus such a world opens with the mod and keeps its trains.
 *
 * <p>The aliases read the ids {@code railhold:*} of saved worlds of version 0.2.1 and older, and the ids
 * {@code folkhold_balance:*} of the worlds of Folkhold Balance.
 *
 * <p>An alias applies only when the registry has no entry with the id. When a mod with one of these namespaces is
 * also loaded, its entries keep their ids.
 */
public final class WorldAliases {
    /** The namespace of the ids of Folkhold Balance. */
    public static final String FOLKHOLD_BALANCE = "folkhold_balance";
    /** The namespace of the ids of saved worlds of version 0.2.1 and older. */
    public static final String RAILHOLD = "railhold";
    /** The namespaces that the registries read as {@link CoupledCarts#MOD_ID}. */
    public static final List<String> SAVED_NAMESPACES = List.of(RAILHOLD, FOLKHOLD_BALANCE);

    private WorldAliases() {
    }

    /**
     * Adds an alias {@code <namespace>:<path>} for each entry of a register and for each namespace of
     * {@link #SAVED_NAMESPACES}. Call this method before the registration of the register on the mod event bus.
     *
     * @param register the register
     */
    public static void add(DeferredRegister<?> register) {
        for (DeferredHolder<?, ?> entry : register.getEntries()) {
            for (String namespace : SAVED_NAMESPACES) {
                register.addAlias(ResourceLocation.fromNamespaceAndPath(namespace, entry.getId().getPath()),
                        entry.getId());
            }
        }
    }

    /**
     * The id of the mod for a saved id. Use this method for saved ids that do not come from a registry, for example the
     * ids of recipes.
     *
     * @param saved a saved id
     * @return {@code coupledcarts:<path>} when the namespace of the saved id is in {@link #SAVED_NAMESPACES}, else
     *         the saved id
     */
    public static ResourceLocation currentId(ResourceLocation saved) {
        return SAVED_NAMESPACES.contains(saved.getNamespace())
                ? ResourceLocation.fromNamespaceAndPath(CoupledCarts.MOD_ID, saved.getPath())
                : saved;
    }
}
