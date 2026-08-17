package com.mlgmagichoodini.animania.common.events;

import com.mlgmagichoodini.animania.api.interfaces.IAnimaniaAnimal;
import com.mlgmagichoodini.animania.api.interfaces.ISleeping;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.level.Level;

public class EntityEventHandler {

    // LivingHurtEvent
    public static float onEntityTakeDamage(LivingEntity entity, DamageSource source, float amount) {
        if (entity instanceof Animal animal && animal.isLeashed()) {
            if (source.is(net.minecraft.tags.DamageTypeTags.IS_FALL)) {
                animal.fallDistance = 0;
                return amount * AnimaniaConfigDefaults.getFallDamageReduceMultiplier();
            }
        }
        return amount;
    }

    // LivingAttackEvent
    public static boolean onEntityHit(LivingEntity entity, DamageSource source) {
        if (entity instanceof IAnimaniaAnimal && entity.isPassenger())
            return true; // cancel

        if (entity instanceof ISleeping sleeping && sleeping.getSleeping()) {
            if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                return true; // cancel starvation damage while sleeping
            }
            sleeping.setSleeping(false);
        }

        if (entity instanceof TamableAnimal tamable && tamable.isInSittingPose())
            tamable.setInSittingPose(false);

        return false;
    }

    // LivingUpdateEvent
    public static void onLivingUpdate(LivingEntity entity) {
        if (entity instanceof ISleeping sleeping && entity instanceof Animal animal) {
            if (sleeping.getSleeping() && animal.isLeashed())
                sleeping.setSleeping(false);
        }
    }

    // CheckSpawn / MobSpawnEvent
    public static boolean shouldDenySquidSpawn(LivingEntity entity, Level level, BlockPos pos) {
        if (!AnimaniaConfigDefaults.isSpawnFreshWaterSquids()
                && entity.getType() == EntityType.SQUID
                && !level.isClientSide()
                && !entity.hasCustomName()) {
            boolean isOcean = level.getBiome(pos).is(BiomeTags.IS_OCEAN)
                    || level.getBiome(pos).is(BiomeTags.IS_DEEP_OCEAN);
            return !isOcean;
        }
        return false;
    }
}