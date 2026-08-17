package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;

public class GenericAIWatchClosest extends LookAtPlayerGoal {

    private final Mob entity;

    public GenericAIWatchClosest(Mob entity, Class<? extends LivingEntity> watchClass, float maxDistance) {
        super(entity, watchClass, maxDistance);
        this.entity = entity;
    }

    public GenericAIWatchClosest(Mob entity, Class<? extends LivingEntity> watchClass,
                                 float maxDistance, float chance) {
        super(entity, watchClass, maxDistance, chance);
        this.entity = entity;
    }

    @Override
    public boolean canUse() {
        if (entity instanceof ISleeping s && s.getSleeping()) return false;
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        if (entity instanceof ISleeping s && s.getSleeping()) return false;
        return super.canContinueToUse();
    }
}