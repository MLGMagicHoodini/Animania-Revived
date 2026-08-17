package com.mlgmagichoodini.animania.api.interfaces;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.Random;

public interface AnimaniaType {

    Random RNG = new Random();

    LivingEntity getMale(Level level);

    LivingEntity getFemale(Level level);

    LivingEntity getChild(Level level);

    static AnimaniaType valueOf(String type) {
        // TODO: wire up to type registry once animal types are registered
        return null;
    }

    default AnimaniaType breed(AnimaniaType other) {
        return RNG.nextBoolean() ? this : other;
    }

    String getTypeName();
}