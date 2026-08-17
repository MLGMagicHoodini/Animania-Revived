package com.mlgmagichoodini.animania.common.advancements.criterion;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import com.mlgmagichoodini.animania.api.interfaces.IFoodEating;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.Set;

public class FeedAnimalTrigger extends SimpleCriterionTrigger<FeedAnimalTrigger.TriggerInstance> {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "feed_animal");

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, ItemStack item, Entity entity) {
        this.trigger(player, instance -> instance.test(item, entity));
    }

    public record TriggerInstance(
            Optional<ContextAwarePredicate> player,
            ResourceLocation entityType,
            Optional<ResourceLocation> requiredItem,
            boolean optional
    ) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                ResourceLocation.CODEC.fieldOf("entity").forGetter(TriggerInstance::entityType),
                ResourceLocation.CODEC.optionalFieldOf("item").forGetter(TriggerInstance::requiredItem),
                Codec.BOOL.optionalFieldOf("optional", false).forGetter(TriggerInstance::optional)
        ).apply(inst, TriggerInstance::new));

        @Override
        public Optional<ContextAwarePredicate> player() {
            return player;
        }

        public boolean test(ItemStack usedItem, Entity entity) {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(entityType);
            if (entity.getType() != type) return false;

            if (optional) return false;

            if (requiredItem.isEmpty()) {
                // Match any food the entity accepts
                if (entity instanceof IFoodEating foodEating) {
                    Set<ItemStack> foods = foodEating.getFoodItems();
                    for (ItemStack food : foods) {
                        if (ItemStack.isSameItem(food, usedItem)) return true;
                    }
                }
                return false;
            }

            // Match specific item by registry name
            ResourceLocation usedId = BuiltInRegistries.ITEM.getKey(usedItem.getItem());
            return requiredItem.get().equals(usedId);
        }
    }
}