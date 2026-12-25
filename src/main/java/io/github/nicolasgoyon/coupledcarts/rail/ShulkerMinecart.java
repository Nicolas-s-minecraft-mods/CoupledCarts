package io.github.nicolasgoyon.coupledcarts.rail;

import io.github.nicolasgoyon.coupledcarts.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * A minecart with a shulker box: 27 slots, with no color or with one of the 16 dye colors.
 *
 * <p>The minecart keeps its items as a shulker box does. When it is removed (broken, destroyed, killed), it drops one
 * item with its items ({@link DataComponents#CONTAINER}), its color ({@link DataComponents#BASE_COLOR}) and its name.
 * Its stacks never drop one by one. An empty minecart drops its item only when it is broken and the game rule
 * {@code entity_drops} is true, as the other minecarts. A shulker box or a shulker box minecart cannot go into it.
 *
 * <p>It has no loot table (see {@link StorageMinecart}).
 */
public class ShulkerMinecart extends StorageMinecart {
    /** The number of slots: 3 rows of 9 slots, as a shulker box. */
    public static final int SIZE = 27;

    /** The id of the dye color, or -1 for no color. */
    private static final EntityDataAccessor<Integer> DATA_COLOR =
            SynchedEntityData.defineId(ShulkerMinecart.class, EntityDataSerializers.INT);
    private static final String COLOR_TAG = "Color";

    /** True when damage destroys the minecart, false for a removal with no damage (for example {@code /kill}). */
    private boolean broken;

    public ShulkerMinecart(EntityType<? extends ShulkerMinecart> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COLOR, -1);
    }

    /** The color of the shulker box, or null for no color. */
    @Nullable
    public DyeColor getColor() {
        int id = entityData.get(DATA_COLOR);
        return id < 0 ? null : DyeColor.byId(id);
    }

    public void setColor(@Nullable DyeColor color) {
        entityData.set(DATA_COLOR, color == null ? -1 : color.getId());
    }

    /** Gives the minecart the color and the items of its item. The item and the dispenser call this on placement. */
    public void loadFromItem(ItemStack stack) {
        setColor(stack.get(DataComponents.BASE_COLOR));
        stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(getItemStacks());
    }

    /** The item of this minecart, with its color, its items and its name. */
    public ItemStack toItem() {
        ItemStack stack = new ItemStack(getDropItem());
        stack.set(DataComponents.BASE_COLOR, getColor());
        if (!isEmpty()) {
            stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItemStacks()));
        }
        stack.set(DataComponents.CUSTOM_NAME, getCustomName());
        return stack;
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    /** The same rule as the shulker box: no shulker box and no shulker box minecart. */
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.canFitInsideContainerItems();
    }

    @Override
    protected Item getDropItem() {
        return ModItems.SHULKER_BOX_MINECART.get();
    }

    @Override
    public ItemStack getPickResult() {
        ItemStack stack = new ItemStack(getDropItem());
        stack.set(DataComponents.BASE_COLOR, getColor());
        return stack;
    }

    @Override
    public BlockState getDefaultDisplayBlockState() {
        return shulkerBox(getColor()).defaultBlockState();
    }

    /** The vanilla shulker box of a color, or the shulker box with no dye for null. */
    private static Block shulkerBox(@Nullable DyeColor color) {
        return color == null ? Blocks.SHULKER_BOX
                : BuiltInRegistries.BLOCK.getValue(
                        Identifier.withDefaultNamespace(color.getSerializedName() + "_shulker_box"));
    }

    /** Damage destroys the minecart: it drops only its item, with its items (see {@link #remove}). */
    @Override
    public void destroy(ServerLevel level, DamageSource source) {
        broken = true;
        kill(level);
        if (source.getDirectEntity() instanceof Player player) {
            PiglinAi.angerNearbyPiglins(level, player, true);
        }
    }

    /**
     * Drops the item with the items before the removal, then clears the slots. Thus the parent class drops no stack.
     * A creative player, an explosion, lava, {@code /kill} and the other removals all come here.
     */
    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel level && reason.shouldDestroy() && !isRemoved()) {
            boolean drops = level.getGameRules().get(GameRules.ENTITY_DROPS);
            if (!isEmpty() || (broken && drops)) {
                spawnAtLocation(level, toItem());
            }
            clearContent();
        }
        super.remove(reason);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        DyeColor color = getColor();
        if (color != null) {
            output.putByte(COLOR_TAG, (byte) color.getId());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        byte color = input.getByteOr(COLOR_TAG, (byte) -1);
        setColor(color < 0 ? null : DyeColor.byId(color));
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new ShulkerBoxMenu(id, inventory, this);
    }

}
