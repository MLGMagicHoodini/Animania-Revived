package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;

public class GenericAISit<T extends TamableAnimal & ISleeping> extends SitWhenOrderedToGoal {

    private final T entity;

    public GenericAISit(T entity) {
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