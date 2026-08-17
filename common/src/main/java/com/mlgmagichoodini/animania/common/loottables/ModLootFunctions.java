package com.mlgmagichoodini.animania.common.loottables;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

import java.util.function.Supplier;

public class ModLootFunctions {

    public static Supplier<LootItemFunctionType<AddMoreFunction>> ADD_MORE;
    public static Supplier<LootItemFunctionType<WoolColorFunction>> WOOL_COLOR;

    public static void register() {
        ADD_MORE   = register("add_more",   new LootItemFunctionType<>(AddMoreFunction.CODEC));
        WOOL_COLOR = register("wool_color", new LootItemFunctionType<>(WoolColorFunction.CODEC));
    }

    private static <T extends net.minecraft.world.level.storage.loot.functions.LootItemFunction>
    Supplier<LootItemFunctionType<T>> register(String name, LootItemFunctionType<T> type) {
        LootItemFunctionType<T> registered = net.minecraft.core.Registry.register(
                BuiltInRegistries.LOOT_FUNCTION_TYPE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, name),
                type);
        return () -> registered;
    }
}