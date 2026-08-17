package com.mlgmagichoodini.animania.common.items;

import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

public class ItemSaltLick extends BlockItem {

    public ItemSaltLick(Block block) {
        super(block, new Properties()
                .stacksTo(1)
                .durability(AnimaniaConfigDefaults.getSaltLickMaxUses()));
    }
}