package com.mlgmagichoodini.animania.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BlockSeeds extends Block {

    protected static final VoxelShape SEEDS_SHAPE = box(0.0D, 0.0D, 0.0D, 16.0D, 0.003D, 16.0D);

    public static final EnumProperty<SeedType> VARIANT = EnumProperty.create("variant", SeedType.class);

    public BlockSeeds(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(VARIANT, SeedType.WHEAT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SEEDS_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (level instanceof ServerLevel serverLevel) {
            for (int i = 0; i < 10; i++) {
                double d0 = pos.getX() + 0.25D;
                double d1 = pos.getY() + serverLevel.random.nextDouble() * 6.0D / 16.0D;
                double d2 = pos.getZ() + 0.25D;
                double d4 = serverLevel.random.nextDouble() * 0.6D - 0.3D;
                serverLevel.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, state),
                        d0, d1 + 0.75D, d2 + d4,
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return !level.isEmptyBlock(pos.below());
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!this.canSurvive(state, level, pos)) {
            dropResources(state, level, pos);
            level.removeBlock(pos, false);
        }
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state) {
        return switch (state.getValue(VARIANT)) {
            case PUMPKIN  -> new ItemStack(Items.PUMPKIN_SEEDS);
            case MELON    -> new ItemStack(Items.MELON_SEEDS);
            case BEETROOT -> new ItemStack(Items.BEETROOT_SEEDS);
            default       -> new ItemStack(Items.WHEAT_SEEDS);
        };
    }

    public enum SeedType implements StringRepresentable {
        WHEAT("wheat",       MapColor.PLANT),
        PUMPKIN("pumpkin",   MapColor.COLOR_YELLOW),
        MELON("melon",       MapColor.COLOR_BROWN),
        BEETROOT("beetroot", MapColor.COLOR_BROWN);

        private final String name;
        private final MapColor mapColor;

        SeedType(String name, MapColor mapColor) {
            this.name = name;
            this.mapColor = mapColor;
        }

        public MapColor getMapColor() { return mapColor; }

        @Override public String getSerializedName() { return this.name; }
        @Override public String toString()           { return this.name; }
    }
}