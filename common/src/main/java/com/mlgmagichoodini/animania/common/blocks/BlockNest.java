package com.mlgmagichoodini.animania.common.blocks;

import com.mlgmagichoodini.animania.common.helper.AnimaniaHelper;
import com.mlgmagichoodini.animania.common.tileentities.TileEntityNest;
import com.mlgmagichoodini.animania.common.tileentities.TileEntityNest.NestContent;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BlockNest extends BaseEntityBlock {

    protected static final VoxelShape SHAPE = box(0.0D, 0.0D, 0.0D, 16.0D, 4.8D, 16.0D);

    public BlockNest(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(BlockNest::new);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityNest(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, TileEntityNest.TYPE,
                (lvl, pos, st, te) -> te.tick());
    }

    @Override
    public void randomTick(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, RandomSource rand) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileEntityNest te && te.getNestContent() != NestContent.EMPTY) {
            // TODO: restore once addon system is ported
            // AddonInjectionHandler.runInjection("farm", "nestHatchChickens", ...);
            // AddonInjectionHandler.runInjection("extra", "nestHatchPeafowl", ...);
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileEntityNest te && !player.isShiftKeyDown()) {
            ItemStack stack = te.itemHandler.removeItem(0, 1);
            if (!stack.isEmpty()) {
                AnimaniaHelper.addItem(player, stack);
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof TileEntityNest te) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), te.itemHandler.getItem(0));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}