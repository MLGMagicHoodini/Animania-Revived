package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.IFoodEating;
import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class GenericAIEatGrass<T extends PathfinderMob & ISleeping & IFoodEating> extends GenericAISearchBlock {

    protected final T grassEaterEntity;
    public int eatingGrassTimer;
    public boolean eatsGrass;
    private int timer;
    private boolean isEating = false;

    public GenericAIEatGrass(T entity, boolean eatsGrass) {
        super(entity, 1.0D, 8, net.minecraft.core.Direction.UP);
        this.grassEaterEntity = entity;
        this.eatsGrass = eatsGrass;
        this.setFlags(java.util.EnumSet.of(
                net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE,
                net.minecraft.world.entity.ai.goal.Goal.Flag.LOOK,
                net.minecraft.world.entity.ai.goal.Goal.Flag.JUMP));
    }

    public GenericAIEatGrass(T entity) {
        this(entity, true);
    }

    // --- Goal lifecycle ---

    @Override
    public boolean canUse() {
        if (++timer <= AnimaniaConfigDefaults.getTicksBetweenAIFirings())
            return false;
        if (grassEaterEntity.getSleeping() || grassEaterEntity.getFed()) {
            timer = 0;
            return false;
        }
        if (grassEaterEntity.getRandom().nextInt(120) == 0) {
            timer = 0;
            return super.canUse();
        }
        return false;
    }

    @Override
    public void start() {
        if (!this.destinationBlock.equals(this.NO_POS) && eatsGrass) {
            super.start();
        } else {
            this.eatingGrassTimer = 160;
            this.grassEaterEntity.level().broadcastEntityEvent(this.grassEaterEntity, (byte) 10);
            this.grassEaterEntity.getNavigation().stop();
        }
    }

    public int getEatingGrassTimer() {
        return this.eatingGrassTimer;
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() || this.eatingGrassTimer > 0;
    }

    @Override
    public void stop() {
        super.stop();
        this.eatingGrassTimer = 0;
        this.isEating = false;
    }

    @Override
    public void tick() {
        super.tick();

        timer = 0;
        this.eatingGrassTimer = Math.max(0, this.eatingGrassTimer - 1);

        if (this.isAtDestination() && shouldMoveTo(grassEaterEntity.level(), seekingBlockPos)) {
            BlockState state = grassEaterEntity.level().getBlockState(seekingBlockPos);
            Block block = state.getBlock();

            if (!isEating) {
                this.eatingGrassTimer = 160;
                this.grassEaterEntity.level().broadcastEntityEvent(this.grassEaterEntity, (byte) 10);
                this.grassEaterEntity.getNavigation().stop();
                this.isEating = true;
            }

            if (eatsGrass && this.eatingGrassTimer == 4) {
                if (grassEaterEntity.level() instanceof ServerLevel serverLevel) {
                    serverLevel.levelEvent(2001, this.seekingBlockPos, Block.getId(state));

                    if (AnimaniaConfigDefaults.isPlantsRemovedAfterEating()) {
                        // DesirePaths compat is dropped — mod is not active for 1.21
                        serverLevel.setBlock(this.seekingBlockPos, Blocks.DIRT.defaultBlockState(), 2);
                    }
                }

                grassEaterEntity.setFed(true);
                this.start();
            }
        }
    }

    // --- Block predicate ---

    @Override
    protected boolean shouldMoveTo(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();

        // Grass block or short grass on top counts
        if (state.is(BlockTags.DIRT) && level.getBlockState(pos.above()).is(Blocks.SHORT_GRASS))
            return true;
        if (state.is(Blocks.GRASS_BLOCK))
            return true;

        // Mooshroom / custom addon hook
        // TODO: AddonInjectionHandler.runInjection("farm", "isMooshroom", ...) — restore once addon system is ported
        // if (AddonInjectionHandler.runInjection("farm", "isMooshroom", Boolean.class, grassEaterEntity, block))
        //     return true;

        return false;
    }
}