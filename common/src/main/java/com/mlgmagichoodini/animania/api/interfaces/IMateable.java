package com.mlgmagichoodini.animania.api.interfaces;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;
import java.util.UUID;

public interface IMateable extends IAnimaniaAnimal {

    EntityDataAccessor<Optional<UUID>> getMateUniqueIdParam();

    default UUID getMateUniqueId() {
        EntityDataAccessor<Optional<UUID>> param = getMateUniqueIdParam();
        if (param != null)
            return this.getUUIDFromData(param);
        return null;
    }

    default void setMateUniqueId(UUID id) {
        EntityDataAccessor<Optional<UUID>> param = getMateUniqueIdParam();
        if (param != null)
            ((Entity) this).getEntityData().set(param, Optional.ofNullable(id));
    }

    default void setInLove(Player player) {
        // Implemented per animal when needed
    }
}