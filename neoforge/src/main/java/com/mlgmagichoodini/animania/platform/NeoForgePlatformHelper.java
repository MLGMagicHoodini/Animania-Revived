package com.mlgmagichoodini.animania.platform;

import com.mlgmagichoodini.animania.common.blocks.ModBlocks;
import com.mlgmagichoodini.animania.platform.services.IPlatformHelper;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;

public class NeoForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.isProduction();
    }

    @Override public Block getSeedsBlockWheat()    { return ModBlocks.BLOCK_SEEDS_WHEAT.get(); }
    @Override public Block getSeedsBlockPumpkin()  { return ModBlocks.BLOCK_SEEDS_PUMPKIN.get(); }
    @Override public Block getSeedsBlockMelon()    { return ModBlocks.BLOCK_SEEDS_MELON.get(); }
    @Override public Block getSeedsBlockBeetroot() { return ModBlocks.BLOCK_SEEDS_BEETROOT.get(); }
}
