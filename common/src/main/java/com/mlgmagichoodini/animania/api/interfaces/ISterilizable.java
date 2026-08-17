package com.mlgmagichoodini.animania.api.interfaces;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;

public interface ISterilizable extends IAnimaniaAnimal {

    EntityDataAccessor<Boolean> getSterilizedParam();

    default boolean getSterilized() {
        EntityDataAccessor<Boolean> param = getSterilizedParam();
        if (param != null)
            return this.getBoolFromData(param);
        return false;
    }

    default void setSterilized(boolean sterilized) {
        EntityDataAccessor<Boolean> param = getSterilizedParam();
        if (param != null)
            ((Entity) this).getEntityData().set(param, sterilized);
    }

    void sterilize();
}