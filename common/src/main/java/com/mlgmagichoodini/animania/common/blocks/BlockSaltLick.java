package com.mlgmagichoodini.animania.common.blocks;

import com.mlgmagichoodini.animania.common.tileentities.TileEntitySaltLick;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BlockSaltLick extends BaseEntityBlock {

    private static final VoxelShape DEFAULT_SHAPE = box(3.0D, 0.0D, 3.0D, 13.0D, 4.0D, 13.0D);

    public BlockSaltLick(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(BlockSaltLick::new);
    }

    private VoxelShape getShapeForTE(BlockGetter level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileEntitySaltLick te) {
            double ratio = (double) te.usesLeft / (double) AnimaniaConfigDefaults.getSaltLickMaxUses();
            double height = 10.0D * ratio;
            if (height > 0.0D)
                return box(3.0D, 0.0D, 3.0D, 13.0D, height, 13.0D);
        }
        return DEFAULT_SHAPE;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShapeForTE(level, pos);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShapeForTE(level, pos);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntitySaltLick(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileEntitySaltLick te) {
            int damage = stack.getDamageValue();
            te.usesLeft = AnimaniaConfigDefaults.getSaltLickMaxUses() - damage;
            te.setChanged();
        }
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity be, ItemStack tool) {
        if (!level.isClientSide() && be instanceof TileEntitySaltLick te) {
            int damage = AnimaniaConfigDefaults.getSaltLickMaxUses() - te.usesLeft;
            ItemStack drop = new ItemStack(this);
            drop.setDamageValue(damage);
            popResource(level, pos, drop);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    public void useSaltLick(Level level, BlockPos pos, @Nullable LivingEntity entity) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileEntitySaltLick te) {
            te.useSaltLick();
            if (entity != null) {
                entity.heal(2.0F);
                te.setChanged();
            }
        }
    }
}