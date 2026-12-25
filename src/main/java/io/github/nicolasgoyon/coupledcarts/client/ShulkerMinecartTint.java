package io.github.nicolasgoyon.coupledcarts.client;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

/**
 * The color of the icon of the shulker box minecart: the color of the shulker box, half mixed with white. Thus a dark
 * color does not hide the minecart on the icon.
 */
public record ShulkerMinecartTint() implements ItemTintSource {
    public static final MapCodec<ShulkerMinecartTint> MAP_CODEC = MapCodec.unit(new ShulkerMinecartTint());
    /** The color of a shulker box with no dye, as RGB. */
    private static final int SHULKER_COLOR = 0x976997;

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        return iconColor(stack.get(DataComponents.BASE_COLOR));
    }

    @Override
    public MapCodec<ShulkerMinecartTint> type() {
        return MAP_CODEC;
    }

    static int iconColor(@Nullable DyeColor color) {
        int rgb = color == null ? SHULKER_COLOR : color.getTextureDiffuseColor();
        return ARGB.color(255, (ARGB.red(rgb) + 255) / 2,
                (ARGB.green(rgb) + 255) / 2, (ARGB.blue(rgb) + 255) / 2);
    }
}
