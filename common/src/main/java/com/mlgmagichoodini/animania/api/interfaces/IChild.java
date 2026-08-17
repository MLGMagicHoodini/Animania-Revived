package com.mlgmagichoodini.animania.api.interfaces;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;

import java.util.Optional;
import java.util.UUID;

public interface IChild extends IAnimaniaAnimal {

    EntityDataAccessor<Optional<UUID>> getParentUniqueIdParam();
    EntityDataAccessor<Float> getEntityAgeParam();

    default UUID getParentUniqueId() {
        EntityDataAccessor<Optional<UUID>> param = getParentUniqueIdParam();
        if (param != null)
            return this.getUUIDFromData(param);
        return null;
    }

    default void setParentUniqueId(UUID id) {
        EntityDataAccessor<Optional<UUID>> param = getParentUniqueIdParam();
        if (param != null)
            ((Entity) this).getEntityData().set(param, Optional.ofNullable(id));
    }

    default float getEntityAge() {
        EntityDataAccessor<Float> param = getEntityAgeParam();
        if (param != null)
            return this.getFloatFromData(param);
        return 0;
    }

    default void setEntityAge(float age) {
        EntityDataAccessor<Float> param = getEntityAgeParam();
        if (param != null)
            ((Entity) this).getEntityData().set(param, age);
    }

    int getAgeTimer();
    void setAgeTimer(int i);
    float getSizeDividend();
}