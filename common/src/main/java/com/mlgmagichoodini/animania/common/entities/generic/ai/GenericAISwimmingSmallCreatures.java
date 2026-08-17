package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.common.blocks.BlockMud;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.phys.Vec3;

public class GenericAISwimmingSmallCreatures extends FloatGoal {

    private final Mob entity;

    public GenericAISwimmingSmallCreatures(Mob entity) {
        super(entity);
        this.entity = entity;
    }

    @Override
    public boolean canUse() {
        Vec3 delta = entity.getDeltaMovement();
        BlockPos ahead = BlockPos.containing(
                entity.getX() + delta.x / 1.5,
                entity.getY() + 0.1,
                entity.getZ() + delta.z / 1.5);

        if (entity.level().getBlockState(ahead).getBlock() instanceof BlockMud)
            return true;

        return super.canUse();
    }
}