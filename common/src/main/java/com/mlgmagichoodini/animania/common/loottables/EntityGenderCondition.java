package com.mlgmagichoodini.animania.common.loottables;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import com.mlgmagichoodini.animania.api.data.EntityGender;
import com.mlgmagichoodini.animania.api.interfaces.IGendered;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public record EntityGenderCondition(boolean isMale) implements LootItemCondition {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "entity_gender");

    public static final MapCodec<EntityGenderCondition> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            com.mojang.serialization.Codec.BOOL.fieldOf("is_male").forGetter(EntityGenderCondition::isMale)
    ).apply(inst, EntityGenderCondition::new));

    @Override
    public LootItemConditionType getType() {
        return ModLootConditions.ENTITY_GENDER.get();
    }

    @Override
    public boolean test(LootContext context) {
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (entity instanceof IGendered gendered)
            return (gendered.getEntityGender() == EntityGender.MALE) == this.isMale;
        return false;
    }
}