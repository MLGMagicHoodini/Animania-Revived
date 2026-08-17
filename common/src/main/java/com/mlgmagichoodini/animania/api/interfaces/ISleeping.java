package com.mlgmagichoodini.animania.api.interfaces;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;

public interface ISleeping extends IAnimaniaAnimal {

    EntityDataAccessor<Boolean> getSleepingParam();
    EntityDataAccessor<Float> getSleepTimerParam();

    default void setSleeping(boolean sleeping) {
        EntityDataAccessor<Boolean> param = getSleepingParam();
        if (param != null)
            ((Entity) this).getEntityData().set(param, sleeping);
    }

    default boolean getSleeping() {
        EntityDataAccessor<Boolean> param = getSleepingParam();
        if (param != null)
            return this.getBoolFromData(param);
        return false;
    }

    // Renamed to avoid clash with LivingEntity#getSleepingPos() -> Optional<BlockPos>
    void setAnimaniaSleepingPos(BlockPos pos);
    BlockPos getAnimaniaSleepingPos();

    default float getSleepTimer() {
        EntityDataAccessor<Float> param = getSleepTimerParam();
        if (param != null)
            return this.getFloatFromData(param);
        return 0f;
    }

    default void setSleepTimer(float timer) {
        EntityDataAccessor<Float> param = getSleepTimerParam();
        if (param != null)
            ((Entity) this).getEntityData().set(param, timer);
    }
}