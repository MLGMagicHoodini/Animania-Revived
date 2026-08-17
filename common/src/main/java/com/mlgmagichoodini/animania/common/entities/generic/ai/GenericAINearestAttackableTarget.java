package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class GenericAINearestAttackableTarget<T extends LivingEntity>
        extends NearestAttackableTargetGoal<T> {

    public GenericAINearestAttackableTarget(PathfinderMob mob, Class<T> targetClass,
                                            boolean checkSight) {
        this(mob, targetClass, 10, checkSight, false, null);
    }

    public GenericAINearestAttackableTarget(PathfinderMob mob, Class<T> targetClass,
                                            boolean checkSight, boolean mustSee) {
        this(mob, targetClass, 10, checkSight, mustSee, null);
    }

    public GenericAINearestAttackableTarget(PathfinderMob mob, Class<T> targetClass,
                                            int chance, boolean checkSight, boolean mustSee,
                                            @Nullable Predicate<LivingEntity> targetSelector) {
        super(mob, targetClass, chance, checkSight, mustSee, targetSelector);
    }

    @Override
    public boolean canUse() {
        if (mob instanceof ISleeping sleeping && sleeping.getSleeping())
            return false;
        if (mob instanceof TamableAnimal tame && tame.isOrderedToSit())
            return false;
        return super.canUse();
    }
}