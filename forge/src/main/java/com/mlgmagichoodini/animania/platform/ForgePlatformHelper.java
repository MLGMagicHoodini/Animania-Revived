package com.mlgmagichoodini.animania.platform;

import com.mlgmagichoodini.animania.platform.services.IPlatformHelper;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.isProduction();
    }

    @Override
    public Block getSeedsBlockWheat() { throw new UnsupportedOperationException("Forge ModBlocks not yet implemented"); }

    @Override
    public Block getSeedsBlockPumpkin() { throw new UnsupportedOperationException("Forge ModBlocks not yet implemented"); }

    @Override
    public Block getSeedsBlockMelon() { throw new UnsupportedOperationException("Forge ModBlocks not yet implemented"); }

    @Override
    public Block getSeedsBlockBeetroot() { throw new UnsupportedOperationException("Forge ModBlocks not yet implemented"); }
}
