package com.mlgmagichoodini.animania.api.data;

import com.mlgmagichoodini.animania.api.interfaces.AnimaniaType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.Random;

public enum EntityGender {

    MALE, FEMALE, CHILD, RANDOM, NONE;

    private static final Random RNG = new Random();

    public static LivingEntity getEntity(AnimaniaType type, EntityGender gender, Level level) {
        return switch (gender) {
            case MALE -> type.getMale(level);
            case FEMALE -> type.getFemale(level);
            case CHILD -> type.getChild(level);
            case RANDOM -> switch (RNG.nextInt(3)) {
                case 0 -> type.getMale(level);
                case 1 -> type.getFemale(level);
                default -> type.getChild(level);
            };
            case NONE -> type.getMale(level);
        };
    }
}