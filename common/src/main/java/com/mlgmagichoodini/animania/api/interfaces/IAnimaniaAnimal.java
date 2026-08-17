package com.mlgmagichoodini.animania.api.interfaces;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.UUID;

public interface IAnimaniaAnimal {

    AnimaniaType getAnimalType();


    // ==================================================
    // Entity Data Helpers
    // ==================================================

    default boolean getBoolFromData(EntityDataAccessor<Boolean> key) {
        try {
            return ((Entity) this).getEntityData().get(key);
        } catch (Exception e) {
            return false;
        }
    }

    default byte getByteFromData(EntityDataAccessor<Byte> key) {
        try {
            return ((Entity) this).getEntityData().get(key);
        } catch (Exception e) {
            return 0;
        }
    }

    default int getIntFromData(EntityDataAccessor<Integer> key) {
        try {
            return ((Entity) this).getEntityData().get(key);
        } catch (Exception e) {
            return 0;
        }
    }

    default float getFloatFromData(EntityDataAccessor<Float> key) {
        try {
            return ((Entity) this).getEntityData().get(key);
        } catch (Exception e) {
            return 0;
        }
    }

    default String getStringFromData(EntityDataAccessor<String> key) {
        try {
            return ((Entity) this).getEntityData().get(key);
        } catch (Exception e) {
            return null;
        }
    }

    default UUID getUUIDFromData(EntityDataAccessor<Optional<UUID>> key) {
        try {
            return ((Entity) this).getEntityData().get(key).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    default ItemStack getItemStackFromData(EntityDataAccessor<ItemStack> key) {
        try {
            return ((Entity) this).getEntityData().get(key);
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    default BlockPos getBlockPosFromData(EntityDataAccessor<Optional<BlockPos>> key) {
        try {
            return ((Entity) this).getEntityData().get(key).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
}