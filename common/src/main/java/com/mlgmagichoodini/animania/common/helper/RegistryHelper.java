package com.mlgmagichoodini.animania.common.helper;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import com.mlgmagichoodini.animania.api.data.AnimalContainer;
import com.mlgmagichoodini.animania.api.data.EntityGender;
import com.mlgmagichoodini.animania.api.interfaces.AnimaniaType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;

public class RegistryHelper {

    public static class Entities {

        /**
         * Registers an animal entity type and its spawn egg.
         * Entity types themselves are registered via DeferredRegister in ModEntities.
         * This method handles the additional Animania-specific registration
         * (egg items, type handlers, random type pool).
         */
        public static void registerAnimal(
                EntityType<?> entityType,
                String entityName,
                AnimaniaType type,
                EntityGender gender,
                boolean registerEgg,
                boolean fancyEgg) {

            // TODO: wire up once EntityEggHandler, ItemHandler, AnimalTypeHandler are ported
            // EntityEggHandler.ENTITY_MAP.put(new AnimalContainer(type, gender), entityType);
            // if (registerEgg) {
            //     if (fancyEgg)
            //         ItemHandler.entityEggList.add(new ItemEntityEggAnimated(entityName, type, gender));
            //     else
            //         ItemHandler.entityEggList.add(new ItemEntityEgg(entityName, type, gender));
            // }
            // RandomAnimalType.addType(type.getClass());
            // AnimalTypeHandler.register(type.getTypeName(), type.getClass());

            AnimaniaCommon.LOG.debug("Registered animal: {}", entityName);
        }

        public static void registerAnimal(
                EntityType<?> entityType,
                String entityName,
                AnimaniaType type,
                EntityGender gender,
                boolean registerEgg) {
            registerAnimal(entityType, entityName, type, gender, registerEgg, false);
        }

        public static void registerAnimal(
                EntityType<?> entityType,
                String entityName,
                AnimaniaType type,
                EntityGender gender) {
            registerAnimal(entityType, entityName, type, gender, true,
                    com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults.isFancyEggs());
        }

        /**
         * Returns a biome tag key for use in spawn registration.
         * Replaces BiomeDictionary.getBiomes(type).
         */
        public static TagKey<Biome> getBiomeTag(String tagPath) {
            return TagKey.create(Registries.BIOME,
                    ResourceLocation.parse(tagPath));
        }

        // addSpawn and copySpawns are handled via biome modifiers JSON in 1.21.
        // See: resources/data/animania_revived/neoforge/biome_modifiers/
    }
}