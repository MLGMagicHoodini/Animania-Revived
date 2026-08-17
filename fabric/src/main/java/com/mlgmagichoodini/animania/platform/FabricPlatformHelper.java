package com.mlgmagichoodini.animania.platform;

import com.mlgmagichoodini.animania.platform.services.IPlatformHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.block.Block;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public Block getSeedsBlockWheat() { throw new UnsupportedOperationException("Fabric ModBlocks not yet implemented"); }

    @Override
    public Block getSeedsBlockPumpkin() { throw new UnsupportedOperationException("Fabric ModBlocks not yet implemented"); }

    @Override
    public Block getSeedsBlockMelon() { throw new UnsupportedOperationException("Fabric ModBlocks not yet implemented"); }

    @Override
    public Block getSeedsBlockBeetroot() { throw new UnsupportedOperationException("Fabric ModBlocks not yet implemented"); }
}
