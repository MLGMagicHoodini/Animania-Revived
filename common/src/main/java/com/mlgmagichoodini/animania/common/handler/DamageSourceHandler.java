package com.mlgmagichoodini.animania.common.handler;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

public class DamageSourceHandler {

    public static final ResourceKey<DamageType> PEPE = key("pepe");
    public static final ResourceKey<DamageType> BEE = key("animania_bee");
    public static final ResourceKey<DamageType> KILLER_RABBIT = key("killer_rabbit");

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, name));
    }

    public static DamageSource pepe(Level level) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(PEPE));
    }

    public static DamageSource bee(Level level) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BEE));
    }

    public static DamageSource killerRabbit(Level level) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(KILLER_RABBIT));
    }
}