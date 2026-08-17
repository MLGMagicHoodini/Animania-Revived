package com.mlgmagichoodini.animania;

import com.mlgmagichoodini.animania.common.ModSoundEvents;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AnimaniaCommon.MOD_ID)
public class AnimaniaForge {
    public AnimaniaForge() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        modEventBus.addListener((FMLCommonSetupEvent e) -> ModSoundEvents.init());

        AnimaniaCommon.init();
    }
}