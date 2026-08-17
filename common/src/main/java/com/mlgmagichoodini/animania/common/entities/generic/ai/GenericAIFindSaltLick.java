package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import com.mlgmagichoodini.animania.common.blocks.BlockSaltLick;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class GenericAIFindSaltLick<T extends PathfinderMob & ISleeping> extends GenericAISearchBlock {

    private final T entity;
    private final @Nullable Goal eatAI;
    private int delay;

    public GenericAIFindSaltLick(T entity, double speed, @Nullable Goal eatAI) {
        super(entity, speed, AnimaniaConfigDefaults.getAiBlockSearchRange(),
                Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new));
        this.entity = entity;
        this.eatAI = eatAI;
        this.delay = 0;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (++delay <= AnimaniaConfigDefaults.getSaltLickTick())
            return false;
        if (entity.getHealth() >= entity.getMaxHealth()
                || entity.isVehicle()
                || entity.getSleeping()) {
            delay = 0;
            return false;
        }
        if (entity.getRandom().nextInt(3) != 0)
            return false;
        delay = 0;
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return super.canContinueToUse() && entity.getHealth() < entity.getMaxHealth();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isAtDestination()) return;
        Block block = entity.level().getBlockState(seekingBlockPos).getBlock();
        if (block instanceof BlockSaltLick saltLick) {
            if (eatAI != null) eatAI.start();
            saltLick.useSaltLick(entity.level(), seekingBlockPos, entity);
            delay = 0;
        }
    }

    @Override
    protected boolean shouldMoveTo(Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof BlockSaltLick;
    }
}