package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;

public class GenericAIPanic<T extends PathfinderMob & ISleeping> extends PanicGoal {

    private final T creature;

    public GenericAIPanic(T creature, double speed) {
        super(creature, speed);
        this.creature = creature;
    }

    @Override
    public boolean canUse() {
        if (creature.isOnFire() && creature.getSleeping())
            creature.setSleeping(false);
        return super.canUse();
    }
}