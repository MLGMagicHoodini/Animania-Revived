package com.mlgmagichoodini.animania.common.blocks;

import com.mlgmagichoodini.animania.api.interfaces.IFoodProviderBlock;
import com.mlgmagichoodini.animania.common.tileentities.TileEntityInvisiblock;
import com.mlgmagichoodini.animania.common.tileentities.TileEntityTrough;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class BlockInvisiblock extends AnimaniaContainer implements IFoodProviderBlock {

    protected static final VoxelShape SHAPE = Block.box(1.6D, 0.0D, 1.6D, 12.8D, 4.8D, 12.8D);

    public BlockInvisiblock() {
        super(BlockBehaviour.Properties.of()
                .strength(-1.0F, 3600000.0F) // unbreakable
                .noOcclusion()
                .noCollission()
                .noLootTable());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.empty();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityInvisiblock(pos, state);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
        if (!(entity instanceof ItemEntity)) return;

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(dir);
            BlockState neighborState = level.getBlockState(neighborPos);
            Block neighborBlock = neighborState.getBlock();

            // TODO: replace BlockHandler.blockTrough reference once ModBlocks is ported
            // if (neighborBlock == ModBlocks.TROUGH.get()) {
            //     Direction troughFacing = neighborState.getValue(AnimaniaRotateable.FACING);
            //     if (troughFacing.getOpposite() == dir) {
            //         level.updateNeighbourForOutputSignal(pos, neighborBlock);
            //         neighborBlock.entityInside(neighborState, level, neighborPos, entity);
            //     }
            // }
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(dir);
            BlockState neighborState = level.getBlockState(neighborPos);
            Block neighborBlock = neighborState.getBlock();

            // TODO: replace BlockHandler.blockTrough reference once ModBlocks is ported
            // if (neighborBlock == ModBlocks.TROUGH.get()) {
            //     Direction troughFacing = neighborState.getValue(AnimaniaRotateable.FACING);
            //     if (troughFacing.getOpposite() == dir) {
            //         level.updateNeighbourForOutputSignal(pos, neighborBlock);
            //         return neighborBlock.useWithoutItem(neighborState, level, neighborPos, player, hit);
            //     }
            // }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.is(newState.getBlock())) {
            super.onRemove(state, level, pos, newState, movedByPiston);
            return;
        }

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(dir);
            BlockEntity te = level.getBlockEntity(neighborPos);
            if (te instanceof TileEntityTrough trough && !level.isClientSide()) {
                // TODO: check trough rotation matches direction
                // level.removeBlock(neighborPos, false);
            }
        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        // TODO: implement comparator output once fluid/item signal logic is confirmed
        return 0;
    }
}