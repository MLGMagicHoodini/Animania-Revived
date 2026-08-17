package com.mlgmagichoodini.animania.common.entities.generic;

import com.mlgmagichoodini.animania.api.interfaces.*;
import com.mlgmagichoodini.animania.common.entities.generic.ai.GenericAIEatGrass;
import com.mlgmagichoodini.animania.common.helper.AnimaniaHelper;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class GenericBehavior {

    // --- Common living update (all animals) ---

    public static <T extends Animal & IFoodEating & ISleeping & IAgeable & IBlinking>
    void livingUpdateCommon(T entity) {

        if (entity.level().isClientSide())
            entity.setEatTimer(Math.max(0, entity.getEatTimer() - 1));

        if (entity.isLeashed() && entity.getSleeping())
            entity.setSleeping(false);

        if (entity.isLeashed() && !entity.getInteracted())
            entity.setInteracted(true);

        if (entity.isVehicle() && entity.getSleeping())
            entity.setSleeping(false);

        if (entity.getAge() == 0)
            entity.setAge(1);

        if (AnimaniaConfigDefaults.isAmbianceMode()) {
            entity.setFed(true);
            entity.setWatered(true);
        } else {
            int fedTimer = entity.getFedTimer();
            if (fedTimer > -1 && (AnimaniaConfigDefaults.isRequireAnimalInteractionForAI() ? entity.getInteracted() : true)) {
                fedTimer--;
                entity.setFedTimer(fedTimer);
                if (fedTimer == 0) entity.setFed(false);
            }

            int wateredTimer = entity.getWaterTimer();
            if (wateredTimer > -1) {
                wateredTimer--;
                entity.setWaterTimer(wateredTimer);
                if (wateredTimer == 0 && (AnimaniaConfigDefaults.isRequireAnimalInteractionForAI() ? entity.getInteracted() : true))
                    entity.setWatered(false);
            }
        }

        boolean fed = entity.getFed();
        boolean watered = entity.getWatered();

        if (!fed && !watered) {
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 2, 1, false, false));
            if (AnimaniaConfigDefaults.isAnimalsStarve()) {
                int damageTimer = entity.getDamageTimer();
                if (damageTimer >= AnimaniaConfigDefaults.getStarvationTimer()) {
                    entity.hurt(entity.damageSources().starve(), 4f);
                    entity.setDamageTimer(0);
                }
                if (!entity.getSleeping()) {
                    entity.setDamageTimer(damageTimer + 1);
                }
            }
        } else if (!fed || !watered) {
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 2, 0, false, false));
        }

        int happyTimer = entity.getHappyTimer();
        if (happyTimer > -1) {
            happyTimer--;
            entity.setHappyTimer(happyTimer);
            if (happyTimer == 0) {
                entity.setHappyTimer(60);

                if (!fed && !watered && !entity.getSleeping()
                        && AnimaniaConfigDefaults.isShowUnhappyParticles()
                        && (AnimaniaConfigDefaults.isRequireAnimalInteractionForAI() ? entity.getInteracted() : true)
                        && entity.level() instanceof ServerLevel serverLevel) {

                    serverLevel.sendParticles(ParticleTypes.SMOKE,
                            entity.getX() + entity.level().random.nextFloat() * entity.getBbWidth() - entity.getBbWidth() / 2,
                            entity.getY() + 1.5D + entity.level().random.nextFloat() * entity.getBbHeight(),
                            entity.getZ() + entity.level().random.nextFloat() * entity.getBbWidth() - entity.getBbWidth() / 2,
                            1, 0.001D, 0.001D, 0.001D, 0.0D);
                }
            }
        }

        int blinkTimer = entity.getBlinkTimer();
        if (blinkTimer > -1) {
            blinkTimer--;
            entity.setBlinkTimer(blinkTimer);
            if (blinkTimer == 0)
                entity.setBlinkTimer(100 + entity.level().random.nextInt(100));
        }
    }

    // --- Child living update ---

    public static <T extends AgeableMob & IFoodEating & ISleeping & IChild>
    void livingUpdateChild(T entity, Class<? extends LivingEntity> motherClass) {

        if (!(entity.level() instanceof ServerLevel serverLevel)) return;

        entity.setAge((int) -((0.85 - entity.getEntityAge()) * 100 * AnimaniaConfigDefaults.getStarvationTimer()));

        int ageTimer = entity.getAgeTimer() + 1;
        entity.setAgeTimer(ageTimer);

        if (ageTimer >= AnimaniaConfigDefaults.getStarvationTimer()
                && entity.getFed() && entity.getWatered() && !entity.getSleeping()) {

            entity.setAgeTimer(0);
            float age = entity.getEntityAge() + 0.01F;
            entity.setEntityAge(age);

            if (age >= 0.85F) {
                entity.discard();

                Mob grownUp = (Mob) (serverLevel.random.nextInt(2) == 0
                        ? entity.getAnimalType().getFemale(serverLevel)
                        : entity.getAnimalType().getMale(serverLevel));

                if (IImpregnable.class.isAssignableFrom(motherClass)) {
                    @SuppressWarnings("unchecked")
                    List<LivingEntity> mothers = AnimaniaHelper.getEntitiesInRange(
                            (Class<LivingEntity>) motherClass, 15, serverLevel, entity);
                    for (LivingEntity potentialMother : mothers) {
                        if (potentialMother.getUUID().equals(entity.getParentUniqueId())) {
                            ((IImpregnable) potentialMother).setHasKids(false);
                            break;
                        }
                    }
                }

                if (grownUp != null) {
                    if (entity instanceof IVariant iv && grownUp instanceof IVariant igv)
                        igv.setVariant(iv.getVariant());

                    grownUp.moveTo(entity.getX(), entity.getY() + 0.5, entity.getZ());

                    String name = entity.getCustomName() != null ? entity.getCustomName().getString() : "";
                    if (!name.isEmpty())
                        grownUp.setCustomName(entity.getCustomName());

                    if (grownUp instanceof IAgeable ia) ia.setAge(1);
                    if (grownUp instanceof IFoodEating ife) ife.setInteracted(entity.getInteracted());

                    AnimaniaHelper.spawnEntity(serverLevel, grownUp);
                    grownUp.playAmbientSound();
                }
            }
        }
    }

    // --- Mateable update (shared by male + female) ---

    public static <T extends Animal & IFoodEating & ISleeping & IMateable>
    void livingUpdateMateable(T entity, Class<? extends LivingEntity> partnerClass) {

        if (entity.level().isClientSide()) return;

        if (entity.level().random.nextInt(200) == 0 && entity.getMateUniqueId() != null) {
            UUID mateUUID = entity.getMateUniqueId();
            boolean mateGone = AnimaniaHelper.getEntitiesInRange(partnerClass, 30, entity.level(), entity)
                    .stream().noneMatch(e -> e.getUUID().equals(mateUUID) && e.isAlive());
            if (mateGone) entity.setMateUniqueId(null);
        }
    }

    // --- Female living update (pregnancy, birth) ---

    public static <T extends Animal & IFoodEating & ISleeping & IMateable & IImpregnable>
    void livingUpdateFemale(T entity, Class<? extends LivingEntity> partnerClass) {

        livingUpdateMateable(entity, partnerClass);

        if (entity.level().isClientSide()) return;
        ServerLevel serverLevel = (ServerLevel) entity.level();

        int dryTimer = entity.getDryTimer();
        if (!entity.getFertile() && dryTimer > -1) {
            dryTimer--;
            entity.setDryTimer(dryTimer);
        } else {
            entity.setFertile(true);
            entity.setDryTimer((int)(AnimaniaConfigDefaults.getGestationTimer() / 9)
                    + serverLevel.random.nextInt(50));
        }

        int gestationTimer = entity.getGestation();
        if (gestationTimer > -1 && entity.getPregnant()) {
            gestationTimer--;
            entity.setGestation(gestationTimer);

            if (gestationTimer < 200 && entity.getSleeping())
                entity.setSleeping(false);

            if (gestationTimer == 0) {
                UUID mateId = entity.getMateUniqueId();
                Mob male = (Mob) AnimaniaHelper.getEntitiesInRange(partnerClass, 30, serverLevel, entity)
                        .stream()
                        .filter(e -> e.getUUID().equals(mateId))
                        .findFirst().orElse(null);

                if (!entity.getFed() && !entity.getWatered()) {
                    if (serverLevel.random.nextDouble() <= AnimaniaConfigDefaults.getAnimalLossChance()) {
                        entity.setPregnant(false);
                        entity.setFertile(false);
                        entity.setHasKids(false);
                        return;
                    }
                }

                double birthChance = 1.0;
                while (serverLevel.random.nextDouble() <= birthChance) {
                    birthChance *= AnimaniaConfigDefaults.getBirthMultipleChance();

                    entity.setInLove(null);
                    AnimaniaType maleType = male == null ? entity.getAnimalType() : ((IAnimaniaAnimal) male).getAnimalType();
                    AnimaniaType babyType = maleType.breed(entity.getAnimalType());

                    AgeableMob kid = (AgeableMob) babyType.getChild(serverLevel);
                    if (kid == null) break;

                    kid.moveTo(entity.getX(), entity.getY() + 0.2, entity.getZ());
                    ((IChild) kid).setParentUniqueId(entity.getUUID());
                    kid.playAmbientSound();

                    if (kid instanceof IFoodEating ife)
                        ife.setInteracted(entity.getInteracted());

                    AnimaniaHelper.spawnEntity(serverLevel, kid);

                    entity.setPregnant(false);
                    entity.setFertile(false);
                    entity.setHasKids(true);

                    // TODO: NeoForge.EVENT_BUS.post(new BabyEntitySpawnEvent(entity, male == null ? entity : male, kid));
                }
            }
        } else if (gestationTimer < 0) {
            entity.setGestation(1);
        }
    }

    // --- Player interaction (right-click) ---

    public static <T extends Animal & IFoodEating & ISleeping>
    boolean interactCommon(T entity, Player player, net.minecraft.world.InteractionHand hand,
                           @Nullable GenericAIEatGrass<T> eatAI) {

        if (!entity.getInteracted()) entity.setInteracted(true);

        ItemStack stack = player.getItemInHand(hand);

        if (!stack.isEmpty() && AnimaniaHelper.isWaterContainer(stack) && !entity.getSleeping()) {
            if (!player.isCreative()) {
                ItemStack emptied = AnimaniaHelper.emptyContainer(stack);
                stack.shrink(1);
                AnimaniaHelper.addItem(player, emptied);
            }
            entity.setEatTimer(40);
            if (eatAI != null) eatAI.start();
            entity.setWatered(true);
            entity.setInLove(player);
            return true;

        } else if (entity.isFood(stack)) {
            if (entity.getSleeping()) return true;
            if (!player.isCreative()) stack.shrink(1);

            entity.setFed(true);
            entity.setHandFed(true);
            if (eatAI != null) eatAI.start();
            entity.setEatTimer(80);

            if (entity instanceof OwnableEntity tame && entity instanceof Mob mob) {
                if (tame.getOwnerUUID() == null) {
                    ((net.minecraft.world.entity.TamableAnimal) entity).tame(player);
                }
            }

            entity.setInLove(player);
            return true;

        } else if (entity instanceof net.minecraft.world.entity.TamableAnimal tame) {
            if (stack.isEmpty() && tame.isTame() && !tame.isOrderedToSit() && !player.isShiftKeyDown() && !entity.getSleeping()) {
                tame.setOrderedToSit(true);
                tame.setJumping(false);
                tame.getNavigation().stop();
                return true;
            } else if (stack.isEmpty() && tame.isTame() && tame.isOrderedToSit() && !player.isShiftKeyDown() && !entity.getSleeping()) {
                tame.setOrderedToSit(false);
                tame.setJumping(false);
                tame.getNavigation().stop();
                return true;
            }
        }

        return false;
    }

    // --- Initial spawn companion spawning (females) ---

    public static <T extends Animal & IFoodEating & ISleeping & IImpregnable & IAnimaniaAnimal>
    void initialSpawnFemale(T entity, Class<? extends LivingEntity> baseClass) {

        if (entity.level().isClientSide()) return;
        ServerLevel serverLevel = (ServerLevel) entity.level();

        int chooser = serverLevel.random.nextInt(3);
        List<LivingEntity> others = AnimaniaHelper.getEntitiesInRange(baseClass, 64, serverLevel, entity.blockPosition());

        if (others.size() <= 8) {
            LivingEntity animal = null;

            if (chooser == 0) {
                animal = (LivingEntity) entity.getAnimalType().getMale(serverLevel);
                if (animal instanceof IMateable m) m.setMateUniqueId(entity.getUUID());
            } else if (chooser == 1) {
                animal = (LivingEntity) entity.getAnimalType().getChild(serverLevel);
                if (animal instanceof IChild c) c.setParentUniqueId(entity.getUUID());
                entity.setHasKids(true);
            }

            if (animal != null) {
                animal.moveTo(entity.getX(), entity.getY(), entity.getZ());
                AnimaniaHelper.spawnEntity(serverLevel, animal);
            }
        }
    }

    // --- NBT serialization ---

    public static <T extends Animal & IFoodEating & ISleeping & IAgeable>
    void writeCommonNBT(CompoundTag tag, T entity) {
        tag.putBoolean("Fed", entity.getFed());
        tag.putBoolean("Interacted", entity.getInteracted());
        tag.putBoolean("Handfed", entity.getHandFed());
        tag.putBoolean("Watered", entity.getWatered());
        tag.putInt("Age", entity.getAge());
        tag.putBoolean("Sleep", entity.getSleeping());
        tag.putFloat("SleepTimer", entity.getSleepTimer());

        if (entity instanceof IImpregnable preg) {
            tag.putBoolean("Pregnant", preg.getPregnant());
            tag.putBoolean("HasKids", preg.getHasKids());
            tag.putBoolean("Fertile", preg.getFertile());
            tag.putInt("Gestation", preg.getGestation());
        }

        if (entity instanceof IMateable mateable) {
            UUID mate = mateable.getMateUniqueId();
            if (mate != null) tag.putString("MateUUID", mate.toString());
        }

        if (entity instanceof ISterilizable s)
            tag.putBoolean("Sterilized", s.getSterilized());

        if (entity instanceof IChild child) {
            tag.putFloat("Age", child.getEntityAge());
            if (child.getParentUniqueId() != null)
                tag.putString("ParentUUID", child.getParentUniqueId().toString());
        }
    }

    public static <T extends Animal & IFoodEating & ISleeping & IAgeable>
    void readCommonNBT(CompoundTag tag, T entity) {
        entity.setFed(tag.getBoolean("Fed"));
        entity.setInteracted(tag.getBoolean("Interacted"));
        entity.setHandFed(tag.getBoolean("Handfed"));
        entity.setWatered(tag.getBoolean("Watered"));
        entity.setAge(tag.getInt("Age"));
        entity.setSleeping(tag.getBoolean("Sleep"));
        entity.setSleepTimer(tag.getFloat("SleepTimer"));

        if (entity instanceof IImpregnable preg) {
            preg.setPregnant(tag.getBoolean("Pregnant"));
            preg.setHasKids(tag.getBoolean("HasKids"));
            preg.setFertile(tag.getBoolean("Fertile"));
            preg.setGestation(tag.getInt("Gestation"));
        }

        if (entity instanceof IMateable mateable) {
            String s = tag.getString("MateUUID");
            if (!s.isEmpty()) mateable.setMateUniqueId(UUID.fromString(s));
        }

        if (entity instanceof ISterilizable s)
            s.setSterilized(tag.getBoolean("Sterilized"));

        if (entity instanceof IChild child) {
            String s = tag.getString("ParentUUID");
            if (!s.isEmpty()) child.setParentUniqueId(UUID.fromString(s));
            child.setEntityAge(tag.getFloat("Age"));
        }
    }

    // --- Sound helpers ---

    public static SoundEvent getRandomSound(SoundEvent... sounds) {
        if (sounds == null || sounds.length == 0) return null;
        return sounds[net.minecraft.util.RandomSource.create().nextInt(sounds.length)];
    }

    public static <T extends Animal & IFoodEating & ISleeping>
    SoundEvent getAmbientSound(T entity, SoundEvent... sounds) {
        if (sounds == null || sounds.length == 0) return null;

        int len = sounds.length * 8;
        int num = len;
        if (entity.getWatered()) num -= len / 3;
        if (entity.getFed())     num -= len / 3;
        if (entity.getSleeping()) return null;

        int index = entity.level().random.nextInt(num);
        return index > sounds.length - 1 ? null : sounds[index];
    }
}