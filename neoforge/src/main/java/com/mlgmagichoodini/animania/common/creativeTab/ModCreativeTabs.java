package com.mlgmagichoodini.animania.common.creativeTab;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AnimaniaCommon.MOD_ID);

    // Main tab for animals/entities
    public static final Supplier<CreativeModeTab> ANIMANIA_TAB = CREATIVE_MODE_TABS.register("animania",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("tab.animania.label"))
                    .icon(() -> Items.EGG.getDefaultInstance()) // TODO: replace with animania spawn egg once items exist
                    .displayItems((params, output) -> {
                        // TODO: add items here once ModItems is ported
                        // output.accept(ModItems.SOME_ITEM.get());
                    })
                    .build());

    // Resources tab (salt, feed, slop bucket, etc.)
    public static final Supplier<CreativeModeTab> ANIMANIA_RESOURCES_TAB = CREATIVE_MODE_TABS.register("animania_resources",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("tab.animania_resources.label"))
                    .icon(() -> Items.BUCKET.getDefaultInstance()) // TODO: replace with slop bucket once fluid/items exist
                    .displayItems((params, output) -> {
                        // TODO: add resource items here once ModItems is ported
                        // output.accept(ModItems.SALT.get());
                        // output.accept(ModItems.SLOP_BUCKET.get());
                    })
                    .build());

    public static final Supplier<CreativeModeTab> ANIMANIA_ENTITIES_TAB = CREATIVE_MODE_TABS.register("animania_entities",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("tab.animania_entities.label"))
                    .icon(() -> Items.EGG.getDefaultInstance()) // TODO: replace with first entity egg once ModItems is ported
                    .displayItems((params, output) -> {
                        // TODO: add entity eggs here once ModItems is ported
                        // ItemHandler.entityEggList.forEach(item -> output.accept(item.getDefaultInstance()));
                    })
                    .build());
}