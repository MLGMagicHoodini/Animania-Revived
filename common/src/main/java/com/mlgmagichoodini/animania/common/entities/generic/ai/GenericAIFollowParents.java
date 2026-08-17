package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.IChild;
import com.mlgmagichoodini.animania.api.interfaces.IMateable;
import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import com.mlgmagichoodini.animania.common.helper.AnimaniaHelper;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.List;

public class GenericAIFollowParents <
        T extends PathfinderMob & IChild & ISleeping,
        O extends PathfinderMob & IMateable>
        extends Goal {

    private final T childAnimal;
    private O parentAnimal;
    private final double moveSpeed;
    private final Class<O> motherClass;
    private int delayCounter;

    public GenericAIFollowParents(T animal, double speed, Class<O> motherClass) {
        this.childAnimal = animal;
        this.moveSpeed = speed;
        this.motherClass = motherClass;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        delayCounter++;
        if (delayCounter <= AnimaniaConfigDefaults.getTicksBetweenAIFirings())
            return false;

        if (!childAnimal.level().isDay() || childAnimal.getSleeping()) {
            delayCounter = 0;
            return false;
        }

        if (childAnimal.getParentUniqueId() == null)
            return false;

        List<O> entities = AnimaniaHelper.getEntitiesInRange(motherClass, 40, childAnimal.level(), childAnimal);
        for (O mother : entities) {
            if (!mother.getUUID().equals(childAnimal.getParentUniqueId())) continue;

            double x2 = Math.abs(mother.getX() - Mth.floor(childAnimal.getX()));
            double y2 = Math.abs(mother.getY() - Mth.floor(childAnimal.getY()));
            double z2 = Math.abs(mother.getZ() - Mth.floor(childAnimal.getZ()));

            if (x2 <= 20 && y2 <= 8 && z2 <= 20 && (x2 >= 3 || z2 >= 3)) {
                this.parentAnimal = mother;
                return true;
            }
            return false;
        }

        return false;
    }

    @Override
    public boolean canContinueToUse() {
        if (parentAnimal == null || !parentAnimal.isAlive()) return false;
        double distSq = childAnimal.distanceToSqr(parentAnimal);
        return distSq >= 9.0D && distSq <= 256.0D;
    }

    @Override
    public void start() {
        delayCounter = 0;
    }

    @Override
    public void stop() {
        parentAnimal = null;
    }

    @Override
    public void tick() {
        if (--delayCounter <= 0) {
            delayCounter = 40;
            childAnimal.getNavigation().moveTo(parentAnimal, moveSpeed);
        }
    }
}