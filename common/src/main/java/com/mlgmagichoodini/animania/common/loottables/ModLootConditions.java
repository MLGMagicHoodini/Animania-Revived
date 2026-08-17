package com.mlgmagichoodini.animania.common.loottables;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.function.Supplier;

public class ModLootConditions {

    public static Supplier<LootItemConditionType> ENTITY_FED;
    public static Supplier<LootItemConditionType> ENTITY_WATERED;
    public static Supplier<LootItemConditionType> ENTITY_GENDER;

    public static void register() {
        ENTITY_FED     = register("entity_fed",     new LootItemConditionType(EntityFedCondition.CODEC));
        ENTITY_WATERED = register("entity_watered", new LootItemConditionType(EntityWateredCondition.CODEC));
        ENTITY_GENDER  = register("entity_gender",  new LootItemConditionType(EntityGenderCondition.CODEC));
    }

    private static Supplier<LootItemConditionType> register(String name, LootItemConditionType type) {
        LootItemConditionType registered = net.minecraft.core.Registry.register(
                BuiltInRegistries.LOOT_CONDITION_TYPE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, name),
                type);
        return () -> registered;
    }
}