package com.mlgmagichoodini.animania.common.entities;

import com.mlgmagichoodini.animania.Constants;
import com.mlgmagichoodini.animania.api.interfaces.AnimaniaType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RandomAnimalType implements AnimaniaType {

    private static final Set<Class<? extends AnimaniaType>> types = new HashSet<>();
    private static final RandomSource RANDOM = RandomSource.create();

    public static void addType(Class<? extends AnimaniaType> type) {
        types.add(type);
    }

    @Override
    public LivingEntity getMale(Level level) {
        return getRandomEntity(level, AnimaniaType::getMale);
    }

    @Override
    public LivingEntity getFemale(Level level) {
        return getRandomEntity(level, AnimaniaType::getFemale);
    }

    @Override
    public LivingEntity getChild(Level level) {
        return getRandomEntity(level, AnimaniaType::getChild);
    }

    @Override
    public String getTypeName() {
        return Constants.MOD_ID + ":random";
    }

    @FunctionalInterface
    private interface EntityFactory {
        LivingEntity create(AnimaniaType type, Level level);
    }

    private LivingEntity getRandomEntity(Level level, EntityFactory factory) {
        if (types.isEmpty()) return null;

        List<Class<? extends AnimaniaType>> typeList = new ArrayList<>(types);

        LivingEntity entity = null;
        int maxAttempts = types.size() * 10;
        int attempts = 0;

        while (entity == null && attempts++ < maxAttempts) {
            Class<? extends AnimaniaType> type = typeList.get(RANDOM.nextInt(typeList.size()));
            AnimaniaType[] breeds = type.getEnumConstants();
            if (breeds == null || breeds.length == 0) continue;
            entity = factory.create(breeds[RANDOM.nextInt(breeds.length)], level);
        }

        return entity;
    }
}