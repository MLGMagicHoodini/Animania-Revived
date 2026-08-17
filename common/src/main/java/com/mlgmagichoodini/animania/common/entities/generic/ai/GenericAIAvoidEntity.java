package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import java.util.function.Predicate;

public class GenericAIAvoidEntity<T extends LivingEntity> extends AvoidEntityGoal<T> {
    public GenericAIAvoidEntity(PathfinderMob entity, Class<T> classToAvoid,
                                float avoidDistance, double farSpeed, double nearSpeed) {
        super(entity, classToAvoid, avoidDistance, farSpeed, nearSpeed);
    }
    public GenericAIAvoidEntity(PathfinderMob entity, Class<T> classToAvoid,
                                Predicate<LivingEntity> predicate,
                                float avoidDistance, double farSpeed, double nearSpeed) {
        super(entity, classToAvoid, predicate, avoidDistance, farSpeed, nearSpeed, e -> true);
    }
    @Override
    public boolean canUse() {
        if (mob instanceof ISleeping sleeping && sleeping.getSleeping())
            return false;
        return super.canUse();
    }
}