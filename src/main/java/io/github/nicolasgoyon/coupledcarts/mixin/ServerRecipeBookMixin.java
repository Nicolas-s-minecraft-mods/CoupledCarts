package io.github.nicolasgoyon.coupledcarts.mixin;

import io.github.nicolasgoyon.coupledcarts.registry.WorldAliases;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * The recipe book of a player. A saved recipe id with a namespace of {@link WorldAliases#SAVED_NAMESPACES} and no
 * recipe gives the recipe of the mod with the same path. Thus the player keeps these recipes in the book.
 */
@Mixin(ServerRecipeBook.class)
// Mixin calls the injected method and gives it the parameters of the target method.
@SuppressWarnings({"UnusedMethod", "UnusedVariable"})
abstract class ServerRecipeBookMixin {
    @ModifyVariable(method = "loadRecipes", at = @At("HEAD"), argsOnly = true)
    private List<ResourceKey<Recipe<?>>> coupledcarts$savedRecipes(List<ResourceKey<Recipe<?>>> recipes,
            List<ResourceKey<Recipe<?>>> saved, Consumer<ResourceKey<Recipe<?>>> add,
            Predicate<ResourceKey<Recipe<?>>> exists) {
        return recipes.stream()
                .map(key -> exists.test(key) ? key
                        : ResourceKey.create(Registries.RECIPE, WorldAliases.currentId(key.identifier())))
                .toList();
    }
}
