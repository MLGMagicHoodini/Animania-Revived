package com.mlgmagichoodini.animania.api.interfaces;

import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;

import java.util.Random;

public interface IImpregnable extends IAnimaniaAnimal {

    Random RNG = new Random();

    EntityDataAccessor<Integer> getGestationParam();
    EntityDataAccessor<Boolean> getPregnantParam();
    EntityDataAccessor<Boolean> getFertileParam();
    EntityDataAccessor<Boolean> getHasKidsParam();

    default boolean getFertile() {
        EntityDataAccessor<Boolean> param = getFertileParam();
        if (param != null)
            return this.getBoolFromData(param);
        return false;
    }

    default void setFertile(boolean fertile) {
        EntityDataAccessor<Boolean> param = getFertileParam();
        if (param != null)
            ((Entity) this).getEntityData().set(param, fertile);
    }

    default boolean getPregnant() {
        EntityDataAccessor<Boolean> param = getPregnantParam();
        if (param != null)
            return this.getBoolFromData(param);
        return false;
    }

    default void setPregnant(boolean pregnant) {
        EntityDataAccessor<Boolean> param = getPregnantParam();
        if (param != null) {
            if (pregnant)
                this.setGestation(AnimaniaConfigDefaults.getGestationTimer() + RNG.nextInt(200));
            ((Entity) this).getEntityData().set(param, pregnant);
        }
    }

    default void setHasKids(boolean hasKids) {
        EntityDataAccessor<Boolean> param = getHasKidsParam();
        if (param != null)
            ((Entity) this).getEntityData().set(param, hasKids);
    }

    default boolean getHasKids() {
        EntityDataAccessor<Boolean> param = getHasKidsParam();
        if (param != null)
            return this.getBoolFromData(param);
        return false;
    }

    default void setGestation(int gestation) {
        EntityDataAccessor<Integer> param = getGestationParam();
        if (param != null)
            ((Entity) this).getEntityData().set(param, gestation);
    }

    default int getGestation() {
        EntityDataAccessor<Integer> param = getGestationParam();
        if (param != null)
            return this.getIntFromData(param);
        return 0;
    }

    int getDryTimer();
    void setDryTimer(int i);
}