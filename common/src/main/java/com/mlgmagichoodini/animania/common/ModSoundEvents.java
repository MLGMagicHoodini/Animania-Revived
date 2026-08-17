package com.mlgmagichoodini.animania.common;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class ModSoundEvents {
    public static SoundEvent ZAP;
    public static SoundEvent COMBO;

    public static void init() {
        // Called by platform after registration is complete
        ZAP = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("animania_revived", "zap"));
        COMBO = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath("animania_revived", "combo"));
    }
}