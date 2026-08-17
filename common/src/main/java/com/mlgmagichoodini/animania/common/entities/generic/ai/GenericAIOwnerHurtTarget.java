package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;

public class GenericAIOwnerHurtTarget extends OwnerHurtTargetGoal {

    private final TamableAnimal entity;

    public GenericAIOwnerHurtTarget(TamableAnimal entity) {
        super(entity);
        this.entity = entity;
    }

    @Override
    public boolean canUse() {
        if (entity instanceof ISleeping s && s.getSleeping()) return false;
        if (entity.isOrderedToSit()) return false;
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        if (entity instanceof ISleeping s && s.getSleeping()) return false;
        if (entity.isOrderedToSit()) return false;
        return super.canContinueToUse();
    }
}