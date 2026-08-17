package com.mlgmagichoodini.animania;

import com.mlgmagichoodini.animania.common.loottables.ModLootConditions;
import com.mlgmagichoodini.animania.common.loottables.ModLootFunctions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AnimaniaCommon {
    public static final String MOD_ID = "animania_revived";
    public static final String MOD_NAME = "Animania Revived";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);

    public static void init() {
        LOG.info("Animania Revived initializing...");
    }

    public static final java.util.Random RANDOM = new java.util.Random();
}