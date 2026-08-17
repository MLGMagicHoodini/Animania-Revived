package com.mlgmagichoodini.animania.common.entities.generic.ai;

import com.mlgmagichoodini.animania.api.interfaces.*;
import com.mlgmagichoodini.animania.common.helper.AnimaniaHelper;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class GenericAIMate <
        T extends PathfinderMob & IMateable & IFoodEating & ISleeping,
        O extends PathfinderMob & IMateable & IFoodEating & ISleeping & IImpregnable>
        extends Goal {

    private final T entity;
    private final double moveSpeed;
    private final Class<O> femaleClass;
    private final Class<?> childClass;
    private final Class<?> baseClass;

    private O targetMate;
    private int courtshipTimer = 200;
    private int delayCounter = 0;

    public GenericAIMate(T entity, double speed, Class<O> femaleClass,
            Class<?> childClass, Class<?> baseClass) {
        this.entity = entity;
        this.moveSpeed = speed;
        this.femaleClass = femaleClass;
        this.childClass = childClass;
        this.baseClass = baseClass;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        delayCounter++;
        if (delayCounter <= AnimaniaConfigDefaults.getTicksBetweenAIFirings())
            return false;

        delayCounter = 0;

        if (entity instanceof ISterilizable s && s.getSterilized()) return false;
        if (entity.getSleeping()) return false;
        if (childClass.isInstance(entity) || femaleClass.isInstance(entity) || entity.isInWater()) return false;
        if (AnimaniaConfigDefaults.isRequireAnimalInteractionForAI() && !entity.getInteracted()) return false;
        if (AnimaniaConfigDefaults.isFeedToBreed() && !entity.getHandFed()) return false;
        if (!entity.getFed() || !entity.getWatered()) return false;

        List<?> nearby = entity.level().getEntitiesOfClass(Entity.class, new AABB(
                entity.getX() - AnimaniaConfigDefaults.getAnimalCapSearchRange(),
                entity.getY() - AnimaniaConfigDefaults.getAnimalCapSearchRange(),
                entity.getZ() - AnimaniaConfigDefaults.getAnimalCapSearchRange(),
                entity.getX() + AnimaniaConfigDefaults.getAnimalCapSearchRange(),
                entity.getY() + AnimaniaConfigDefaults.getAnimalCapSearchRange(),
                entity.getZ() + AnimaniaConfigDefaults.getAnimalCapSearchRange()));        if (nearby.size() + 1 >= AnimaniaConfigDefaults.getEntityBreedingLimit()) return false;

        this.targetMate = getNearbyMate();

        if (targetMate != null && entity.getRandom().nextInt(20) == 0) {
            stop();
            return false;
        }

        return targetMate != null;
    }

    @Override
    public boolean canContinueToUse() {
        return targetMate != null && targetMate.isAlive();
    }

    @Override
    public void stop() {
        targetMate = null;
    }

    @Override
    public void tick() {
        if (targetMate == null) return;

        UUID targetMateUUID = targetMate.getMateUniqueId();
        boolean alreadyMated = targetMateUUID != null && !targetMateUUID.equals(entity.getUUID());

        if (alreadyMated || targetMate.getPregnant() || !targetMate.getFertile()) {
            abort();
            return;
        }

        courtshipTimer--;

        if (courtshipTimer >= 0) {
            if (courtshipTimer % 20 == 0) {
                entity.getLookControl().setLookAt(targetMate, 10.0F, entity.getMaxHeadXRot());
                entity.getNavigation().moveTo(targetMate, moveSpeed);
                targetMate.getLookControl().setLookAt(entity, 10.0F, targetMate.getMaxHeadXRot());
                targetMate.getNavigation().moveTo(entity, moveSpeed);
            }

            if (entity.distanceTo(targetMate) <= 1.8D) {
                entity.setInLove(null);
                entity.setMateUniqueId(targetMate.getUUID());

                targetMate.setInLove(null);
                targetMate.setPregnant(true);
                targetMate.setFertile(false);
                targetMate.setHandFed(false);
                targetMate.setInteracted(entity.getInteracted());
                targetMate.setMateUniqueId(entity.getUUID());
                targetMate.setGestation(AnimaniaConfigDefaults.getGestationTimer());

                abort();
            }
        } else {
            delayCounter = -2000;
            abort();
        }
    }

    private O getNearbyMate() {
        UUID mateId = AnimaniaConfigDefaults.isMalesMateMultipleFemales()
                ? null : entity.getMateUniqueId();

        int range = mateId != null ? 5 : 8;
        List<O> candidates = AnimaniaHelper.getEntitiesInRange(femaleClass, range, entity.level(), entity);

        for (O female : candidates) {
            if (female == null) continue;

            boolean allowBreeding = !AnimaniaConfigDefaults.isFeedToBreed() || female.getHandFed();
            if (!allowBreeding) continue;
            if (!female.getFertile() || female.getSleeping() || female.getPregnant()) continue;
            if (!female.getFed() || !female.getWatered()) continue;
            if (!female.hasLineOfSight(entity)) continue;

            boolean uuidMatch = mateId == null
                    ? (AnimaniaConfigDefaults.isMalesMateMultipleFemales()
                    ? (female.getMateUniqueId() == null || female.getMateUniqueId().equals(entity.getUUID()))
                    : female.getMateUniqueId() == null)
                    : female.getUUID().equals(mateId);

            if (uuidMatch) {
                courtshipTimer = 200;
                return female;
            }
        }

        delayCounter = 0;
        return null;
    }

    private void abort() {
        if (targetMate != null) targetMate.getNavigation().stop();
        entity.getNavigation().stop();
        courtshipTimer = 200;
        stop();
    }
}