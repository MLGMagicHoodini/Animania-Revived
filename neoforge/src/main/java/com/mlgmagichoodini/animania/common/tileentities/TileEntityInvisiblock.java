package com.mlgmagichoodini.animania.common.tileentities;

import com.mlgmagichoodini.animania.api.interfaces.IFoodProviderTE;
import com.mlgmagichoodini.animania.common.blocks.ModBlocks;
import com.mlgmagichoodini.animania.common.helper.AnimaniaHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public class TileEntityInvisiblock extends BlockEntity implements IFoodProviderTE {

    public TileEntityInvisiblock(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INVISIBLOCK.get(), pos, state);
    }

    @Nullable
    private TileEntityTrough getPlacedTrough() {
        if (level == null) return null;

        BlockPos[] neighbours = {
                worldPosition.east(), worldPosition.west(),
                worldPosition.south(), worldPosition.north()
        };

        for (BlockPos neighbour : neighbours) {
            if (!level.getBlockState(neighbour).is(ModBlocks.BLOCK_TROUGH.get())) continue;
            if (!(level.getBlockEntity(neighbour) instanceof TileEntityTrough te)) continue;

            BlockPos expectedInvisi = com.mlgmagichoodini.animania.common.blocks.BlockTrough
                    .getInvisiblockPos(neighbour, level.getBlockState(neighbour)
                            .getValue(com.mlgmagichoodini.animania.common.blocks.BlockTrough.FACING));

            if (expectedInvisi.equals(worldPosition)) return te;
        }

        AnimaniaHelper.LOGGER.warn("Removing orphaned invisiblock at {} in {}",
                worldPosition, level.dimension().location());
        level.removeBlock(worldPosition, false);
        return null;
    }

    public @Nullable TileEntityTrough getTrough() {
        return getPlacedTrough();
    }

    @Override
    public void setChanged() {
        super.setChanged();
        TileEntityTrough trough = getPlacedTrough();
        if (trough != null) AnimaniaHelper.sendTileEntityUpdate(trough);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
    }

    @Override
    public boolean canConsumeSolid(@Nullable Set<ItemStack> foodItems) {
        TileEntityTrough trough = getTrough();
        return trough != null && trough.canConsumeSolid(foodItems);
    }

    @Override
    public boolean canConsumeLiquid(int amount) {
        TileEntityTrough trough = getTrough();
        return trough != null && trough.canConsumeLiquid(amount);
    }

    @Override
    public void consumeSolidOrLiquid(int liquidAmount, int itemAmount) {
        TileEntityTrough trough = getTrough();
        if (trough != null) trough.consumeSolidOrLiquid(liquidAmount, itemAmount);
    }

    @Override
    public void consumeSolid(int amount) {
        TileEntityTrough trough = getTrough();
        if (trough != null) trough.consumeSolid(amount);
    }

    @Override
    public void consumeLiquid(int amount) {
        TileEntityTrough trough = getTrough();
        if (trough != null) trough.consumeLiquid(amount);
    }
}