package com.mlgmagichoodini.animania.common.loottables;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import com.mlgmagichoodini.animania.api.interfaces.IFoodEating;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public record EntityFedCondition(boolean isFed) implements LootItemCondition {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "entity_fed");

    public static final MapCodec<EntityFedCondition> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            com.mojang.serialization.Codec.BOOL.fieldOf("is_fed").forGetter(EntityFedCondition::isFed)
    ).apply(inst, EntityFedCondition::new));

    @Override
    public LootItemConditionType getType() {
        return ModLootConditions.ENTITY_FED.get();
    }

    @Override
    public boolean test(LootContext context) {
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (entity instanceof IFoodEating foodEating)
            return foodEating.getFed() == this.isFed;
        return false;
    }
}