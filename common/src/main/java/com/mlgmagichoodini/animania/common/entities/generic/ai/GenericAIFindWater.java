package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.IFoodEating;
import com.mlgmagichoodini.animania.api.interfaces.IFoodProviderBlock;
import com.mlgmagichoodini.animania.api.interfaces.IFoodProviderTE;
import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class GenericAIFindWater<T extends PathfinderMob & IFoodEating & ISleeping> extends GenericAISearchBlock {

    private final T entity;
    private final boolean halfAmount;
    private final @Nullable Goal eatAI;
    private int waterFindTimer;

    public GenericAIFindWater(T entity, double speed, @Nullable Goal eatAI,
                              Class<?> parentClass, boolean halfAmount) {
        super(entity, speed, AnimaniaConfigDefaults.getAiBlockSearchRange(), true, Direction.UP);
        this.entity = entity;
        this.eatAI = eatAI;
        this.halfAmount = halfAmount;
        this.waterFindTimer = 0;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public GenericAIFindWater(T entity, double speed, @Nullable Goal eatAI, Class<?> parentClass) {
        this(entity, speed, eatAI, parentClass, false);
    }

    @Override
    public boolean canUse() {
        if (++waterFindTimer <= AnimaniaConfigDefaults.getTicksBetweenAIFirings())
            return false;

        if (entity.getWatered() || entity.isVehicle() || entity.getSleeping()
                || (AnimaniaConfigDefaults.isRequireAnimalInteractionForAI() && !entity.getInteracted())) {
            waterFindTimer = 0;
            return false;
        }

        if (entity.getRandom().nextInt(3) != 0)
            return false;

        waterFindTimer = 0;
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && !entity.getWatered();
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.isAtDestination()) return;

        Level level = entity.level();
        int drinkAmount = halfAmount ? 50 : 100;

        entity.getLookControl().setLookAt(
                seekingBlockPos.getX() + 0.5D,
                seekingBlockPos.getY(),
                seekingBlockPos.getZ() + 0.5D,
                10.0F, (float) entity.getMaxHeadXRot());

        Block block = level.getBlockState(seekingBlockPos).getBlock();

        // --- Trough ---
        if (block instanceof IFoodProviderBlock) {
            BlockEntity be = level.getBlockEntity(seekingBlockPos);
            if (be instanceof IFoodProviderTE trough && trough.canConsumeLiquid(drinkAmount)) {
                trough.consumeLiquid(drinkAmount);
                level.updateNeighbourForOutputSignal(seekingBlockPos, block);
                if (eatAI != null) eatAI.start();
                entity.setWatered(true);
                entity.setInteracted(true);
                waterFindTimer = 0;
                return;
            }
        }

        // --- Natural water source ---
        if (level.getFluidState(seekingBlockPos).isSourceOfType(Fluids.WATER)) {
            if (eatAI != null) eatAI.start();
            entity.setWatered(true);
            if (AnimaniaConfigDefaults.isWaterRemovedAfterDrinking() && !halfAmount)
                level.setBlock(seekingBlockPos, Blocks.AIR.defaultBlockState(), 3);
            waterFindTimer = 0;
        }
    }

    @Override
    protected boolean shouldMoveTo(Level level, BlockPos pos) {
        Block block = level.getBlockState(pos).getBlock();
        if (block instanceof IFoodProviderBlock) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof IFoodProviderTE trough)
                return trough.canConsumeLiquid(halfAmount ? 50 : 100);
        }
        return false;
    }

    @Override
    protected boolean shouldMoveToSecondary(Level level, BlockPos pos) {
        if (!level.getFluidState(pos).isSourceOfType(Fluids.WATER))
            return false;
        Holder<Biome> biome = level.getBiome(pos);
        return !biome.is(BiomeTags.IS_OCEAN) && !biome.is(BiomeTags.IS_BEACH);
    }
}