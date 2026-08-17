package com.mlgmagichoodini.animania;

import com.mlgmagichoodini.animania.common.ModSoundEvents;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.neoforged.fml.config.ModConfig;

public class AnimaniaFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ModSoundEvents.init();
        AnimaniaCommon.init();
    }
}