package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.IFoodEating;
import com.mlgmagichoodini.animania.api.interfaces.IFoodProviderBlock;
import com.mlgmagichoodini.animania.api.interfaces.IFoodProviderTE;
import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class GenericAIFindFood<T extends PathfinderMob & IFoodEating & ISleeping> extends GenericAISearchBlock {

    private final T entity;
    private int foodDelay;
    private final @Nullable Goal eatAI;
    private final boolean eatBlocks;

    public GenericAIFindFood(T entity, double speed, @Nullable Goal eatAI, boolean eatBlocks) {
        super(entity, speed, AnimaniaConfigDefaults.getAiBlockSearchRange(), eatBlocks,
                Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new));
        this.entity = entity;
        this.eatAI = eatAI;
        this.eatBlocks = eatBlocks;
        this.foodDelay = 0;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    // --- Lifecycle ---

    @Override
    public boolean canUse() {
        if (++foodDelay <= AnimaniaConfigDefaults.getTicksBetweenAIFirings())
            return false;

        if (entity.getFed() || entity.isVehicle() || entity.getSleeping()
                || (AnimaniaConfigDefaults.isRequireAnimalInteractionForAI() && !entity.getInteracted())) {
            foodDelay = 0;
            return false;
        }

        if (entity.getRandom().nextInt(3) != 0)
            return false;

        foodDelay = 0;
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && !entity.getFed();
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.isAtDestination()) return;

        this.entity.getLookControl().setLookAt(
                seekingBlockPos.getX() + 0.5D,
                seekingBlockPos.getY(),
                seekingBlockPos.getZ() + 0.5D,
                10.0F, (float) this.entity.getMaxHeadXRot());

        Level level = entity.level();
        BlockState state = level.getBlockState(seekingBlockPos);
        Block block = state.getBlock();

        // --- Trough / food provider block ---
        if (block instanceof IFoodProviderBlock) {
            BlockEntity be = level.getBlockEntity(seekingBlockPos);
            if (be instanceof IFoodProviderTE trough
                    && trough.canConsume(entity.getFoodItems(), entity.getFoodFluids())) {

                trough.consumeSolidOrLiquid(100, 1);
                if (eatAI != null) eatAI.start();

                entity.setLiquidFed(true);
                entity.setFed(true);
                entity.setHandFed(true);
                entity.setInteracted(true);

                level.updateNeighbourForOutputSignal(seekingBlockPos, block);
                foodDelay = 0;
                return;
            }
        }

        // --- Block food (e.g. crops) ---
        if (isBlockFood(block)) {
            if (eatAI != null) eatAI.start();
            entity.setFed(true);
            if (AnimaniaConfigDefaults.isPlantsRemovedAfterEating())
                level.destroyBlock(seekingBlockPos, false);
            foodDelay = 0;
            return;
        }

        // --- Fluid food (slop in world) ---
        if (isFluidFood(level, seekingBlockPos)) {
            if (eatAI != null) eatAI.start();
            entity.setFed(true);
            entity.setLiquidFed(true);
            level.destroyBlock(seekingBlockPos, false);
            foodDelay = 0;
        }
    }

    // --- Search predicates ---

    @Override
    protected boolean shouldMoveTo(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();

        if (block instanceof IFoodProviderBlock) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof IFoodProviderTE trough)
                return trough.canConsume(entity.getFoodItems(), entity.getFoodFluids());
        }

        return false;
    }

    @Override
    protected boolean shouldMoveToSecondary(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();

        if (isFluidFood(level, pos))
            return true;

        if (eatBlocks && isBlockFood(block))
            return true;

        return false;
    }

    // --- Helpers ---

    public boolean isBlockFood(Block block) {
        Class<?>[] foodBlocks = entity.getFoodBlocks();
        if (foodBlocks == null) return false;
        for (Class<?> c : foodBlocks) {
            if (c.isInstance(block)) return true;
        }
        return false;
    }

    private boolean isFluidFood(Level level, BlockPos pos) {
        net.minecraft.world.level.material.FluidState fluidState = level.getFluidState(pos);
        if (fluidState.isEmpty() || !fluidState.isSource()) return false;

        net.minecraft.world.level.material.Fluid[] foodFluids = entity.getFoodFluids();
        if (foodFluids == null || foodFluids.length == 0) return false;

        for (net.minecraft.world.level.material.Fluid f : foodFluids) {
            if (fluidState.getType() == f) return true;
        }
        return false;
    }
}