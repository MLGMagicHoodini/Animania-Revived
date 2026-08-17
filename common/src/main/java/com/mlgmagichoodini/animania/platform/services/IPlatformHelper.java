package com.mlgmagichoodini.animania.platform.services;

import net.minecraft.world.level.block.Block;

public interface IPlatformHelper {

    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }

    Block getSeedsBlockWheat();
    Block getSeedsBlockPumpkin();
    Block getSeedsBlockMelon();
    Block getSeedsBlockBeetroot();
}
