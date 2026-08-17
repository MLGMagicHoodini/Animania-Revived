package com.mlgmagichoodini.animania.common.tileentities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityWaterBottle extends BlockEntity {

    public static BlockEntityType<TileEntityWaterBottle> TYPE;

    public int rotation;

    public TileEntityWaterBottle(BlockPos pos, BlockState state) {
        super(TYPE, pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("BlockRotation", this.rotation);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.rotation = tag.getInt("BlockRotation");
    }
}