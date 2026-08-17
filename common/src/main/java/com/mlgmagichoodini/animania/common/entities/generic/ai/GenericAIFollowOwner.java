package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;

public class GenericAIFollowOwner<T extends TamableAnimal & ISleeping> extends FollowOwnerGoal {

    private final T tameable;

    public GenericAIFollowOwner(T tameable, double followSpeed, float minDist, float maxDist) {
        super(tameable, followSpeed, minDist, maxDist);
        this.tameable = tameable;
    }

    @Override
    public boolean canUse() {
        if (tameable.getSleeping()) return false;
        if (!AnimaniaConfigDefaults.isTamedAnimalsTeleport()) return false;
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        if (tameable.getSleeping()) return false;
        return super.canContinueToUse();
    }
}