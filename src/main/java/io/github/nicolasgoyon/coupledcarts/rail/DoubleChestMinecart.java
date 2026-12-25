package io.github.nicolasgoyon.coupledcarts.rail;

import io.github.nicolasgoyon.coupledcarts.registry.ModItems;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A minecart with a double chest: 54 slots. See {@link StorageMinecart} for the rules of all the storage minecarts.
 */
public class DoubleChestMinecart extends StorageMinecart {
    /** The number of slots: 6 rows of 9 slots. */
    public static final int SIZE = 54;

    public DoubleChestMinecart(EntityType<? extends DoubleChestMinecart> type, Level level) {
        super(type, level);
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.DOUBLE_CHEST_MINECART.get();
    }

    @Override
    public BlockState getDefaultDisplayBlockState() {
        return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return ChestMenu.sixRows(id, inventory, this);
    }

}
