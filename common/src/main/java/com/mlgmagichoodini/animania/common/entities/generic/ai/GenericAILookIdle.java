package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;

public class GenericAILookIdle<T extends Mob & ISleeping> extends RandomLookAroundGoal {

    private final T entity;

    public GenericAILookIdle(T entity) {
        super(entity);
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