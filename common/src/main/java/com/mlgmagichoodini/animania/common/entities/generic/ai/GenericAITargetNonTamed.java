package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;

import java.util.function.Predicate;

public class GenericAITargetNonTamed<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {

    private final TamableAnimal entity;

    public GenericAITargetNonTamed(TamableAnimal entity, Class<T> targetClass,
                                   boolean checkSight, Predicate<LivingEntity> targetSelector) {
        super(entity, targetClass, 10, checkSight, false, targetSelector);
        this.entity = entity;
    }

    private boolean blocked() {
        return (entity instanceof ISleeping s && s.getSleeping())
                || entity.isTame()
                || entity.isOrderedToSit();
    }

    @Override
    public boolean canUse() {
        if (blocked()) return false;
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        if (blocked()) return false;
        return super.canContinueToUse();
    }
}