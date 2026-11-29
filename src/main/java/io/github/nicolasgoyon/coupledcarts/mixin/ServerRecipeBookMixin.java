package io.github.nicolasgoyon.coupledcarts.mixin;

import io.github.nicolasgoyon.coupledcarts.registry.WorldAliases;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The recipe book of a player. A saved recipe id with a namespace of {@link WorldAliases#SAVED_NAMESPACES} and no
 * recipe gives the recipe of the mod with the same path. Thus the player keeps these recipes in the book.
 */
@Mixin(ServerRecipeBook.class)
// Mixin calls the injected method.
@SuppressWarnings("UnusedMethod")
abstract class ServerRecipeBookMixin {
    @Redirect(method = "loadRecipes", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/"
            + "RecipeManager;byKey(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;"))
    private Optional<RecipeHolder<?>> coupledcarts$savedRecipe(RecipeManager recipes, ResourceLocation id) {
        Optional<RecipeHolder<?>> recipe = recipes.byKey(id);
        return recipe.isPresent() ? recipe : recipes.byKey(WorldAliases.currentId(id));
    }
}
