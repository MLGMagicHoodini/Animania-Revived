package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;

public class GenericAIWanderAvoidWater<T extends PathfinderMob & ISleeping> extends WaterAvoidingRandomStrollGoal {

    private final T entity;

    public GenericAIWanderAvoidWater(T entity, double speed) {
        super(entity, speed, 0.001F);
        this.entity = entity;
    }

    @Override
    public boolean canUse() {
        if (entity.getSleeping()) return false;
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        if (entity.getSleeping()) return false;
        return super.canContinueToUse();
    }
}