package com.mlgmagichoodini.animania.config;


import net.neoforged.neoforge.common.ModConfigSpec;

public class AnimaniaCommonConfig {

    public static final ModConfigSpec SPEC;

    // Game Rules
    public static final ModConfigSpec.BooleanValue FOODS_GIVE_BONUS_EFFECTS;
    public static final ModConfigSpec.BooleanValue SHOW_MOD_UPDATE_NOTIFICATION;
    public static final ModConfigSpec.BooleanValue SHOW_PARTS;
    public static final ModConfigSpec.BooleanValue SHOW_UNHAPPY_PARTICLES;
    public static final ModConfigSpec.BooleanValue ALLOW_SEED_DISPENSER_PLACEMENT;
    public static final ModConfigSpec.BooleanValue SHIFT_SEED_PLACEMENT;
    public static final ModConfigSpec.BooleanValue ANIMALS_STARVE;
    public static final ModConfigSpec.BooleanValue ALLOW_MOB_RIDING;
    public static final ModConfigSpec.BooleanValue ALLOW_TROUGH_AUTOMATION;
    public static final ModConfigSpec.DoubleValue FALL_DAMAGE_REDUCE_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue WATER_REMOVED_AFTER_DRINKING;
    public static final ModConfigSpec.BooleanValue PLANTS_REMOVED_AFTER_EATING;
    public static final ModConfigSpec.BooleanValue AMBIANCE_MODE;
    public static final ModConfigSpec.BooleanValue ANIMALS_SLEEP;
    public static final ModConfigSpec.BooleanValue ANIMALS_CAN_ATTACK_OTHERS;
    public static final ModConfigSpec.IntValue TICKS_BETWEEN_AI_FIRINGS;
    public static final ModConfigSpec.BooleanValue TAMED_ANIMALS_TELEPORT;
    public static final ModConfigSpec.BooleanValue FANCY_EGGS;
    public static final ModConfigSpec.BooleanValue FANCY_EGGS_ROTATE;
    public static final ModConfigSpec.BooleanValue EAT_FOOD_ANYTIME;
    public static final ModConfigSpec.BooleanValue BIRDS_DROP_FEATHERS;
    public static final ModConfigSpec.IntValue AI_BLOCK_SEARCH_RANGE;
    public static final ModConfigSpec.IntValue ANIMAL_CAP_SEARCH_RANGE;
    public static final ModConfigSpec.BooleanValue REQUIRE_ANIMAL_INTERACTION_FOR_AI;
    public static final ModConfigSpec.BooleanValue SPAWN_FRESH_WATER_SQUIDS;

    // Care and Feeding
    public static final ModConfigSpec.IntValue CHILD_GROWTH_TICK;
    public static final ModConfigSpec.IntValue FEED_TIMER;
    public static final ModConfigSpec.IntValue WATER_TIMER;
    public static final ModConfigSpec.IntValue PLAY_TIMER;
    public static final ModConfigSpec.IntValue LAID_TIMER;
    public static final ModConfigSpec.IntValue FEATHER_TIMER;
    public static final ModConfigSpec.IntValue GESTATION_TIMER;
    public static final ModConfigSpec.BooleanValue FEED_TO_BREED;
    public static final ModConfigSpec.IntValue WOOL_REGROWTH_TIMER;
    public static final ModConfigSpec.IntValue STARVATION_TIMER;
    public static final ModConfigSpec.IntValue EGG_HATCH_CHANCE;
    public static final ModConfigSpec.IntValue SALT_LICK_TICK;
    public static final ModConfigSpec.IntValue SALT_LICK_MAX_USES;
    public static final ModConfigSpec.IntValue ENTITY_BREEDING_LIMIT;
    public static final ModConfigSpec.BooleanValue MALES_MATE_MULTIPLE_FEMALES;
    public static final ModConfigSpec.DoubleValue BIRTH_MULTIPLE_CHANCE;
    public static final ModConfigSpec.DoubleValue ANIMAL_LOSS_CHANCE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Game Rules").push("game_rules");
        FOODS_GIVE_BONUS_EFFECTS         = builder.comment("Foods give bonus effects").define("foodsGiveBonusEffects", true);
        SHOW_MOD_UPDATE_NOTIFICATION     = builder.comment("Show mod update notification at startup").define("showModUpdateNotification", true);
        SHOW_PARTS                       = builder.comment("Show male parts (modesty flag)").define("showParts", false);
        SHOW_UNHAPPY_PARTICLES           = builder.comment("Show particles when animals are hungry or thirsty").define("showUnhappyParticles", true);
        ALLOW_SEED_DISPENSER_PLACEMENT   = builder.comment("Allow dispensers to place seeds").define("allowSeedDispenserPlacement", true);
        SHIFT_SEED_PLACEMENT             = builder.comment("Shift-Right-Click for Seed Placement").define("shiftSeedPlacement", false);
        ANIMALS_STARVE                   = builder.comment("Animals starve to death when not fed and watered").define("animalsStarve", false);
        ALLOW_MOB_RIDING                 = builder.comment("Allow random mobs to spawn on Animania animals").define("allowMobRiding", true);
        ALLOW_TROUGH_AUTOMATION          = builder.comment("Allow the trough to be automated with hoppers/pipes").define("allowTroughAutomation", true);
        FALL_DAMAGE_REDUCE_MULTIPLIER    = builder.comment("Multiplier for reducing fall damage when animals are leashed").defineInRange("fallDamageReduceMultiplier", 0.45, 0.0, 1.0);
        WATER_REMOVED_AFTER_DRINKING     = builder.comment("Water blocks removed after large animals drink").define("waterRemovedAfterDrinking", true);
        PLANTS_REMOVED_AFTER_EATING      = builder.comment("Plant blocks removed after animal eats").define("plantsRemovedAfterEating", true);
        AMBIANCE_MODE                    = builder.comment("Animals do not have to eat or drink").define("ambianceMode", false);
        ANIMALS_SLEEP                    = builder.comment("Animals sleep").define("animalsSleep", true);
        ANIMALS_CAN_ATTACK_OTHERS        = builder.comment("Animals can attack others").define("animalsCanAttackOthers", true);
        TICKS_BETWEEN_AI_FIRINGS         = builder.comment("AI Tick Countdown Timer (increase for higher performance)").defineInRange("ticksBetweenAIFirings", 100, 1, 10000);
        TAMED_ANIMALS_TELEPORT           = builder.comment("Tamed animals teleport to player").define("tamedAnimalsTeleport", true);
        FANCY_EGGS                       = builder.comment("Fancy entity spawn eggs (requires restart)").define("fancyEggs", false);
        FANCY_EGGS_ROTATE                = builder.comment("If fancy entity eggs rotate or not").define("fancyEggsRotate", false);
        EAT_FOOD_ANYTIME                 = builder.comment("Eat animania food anytime (requires restart)").define("eatFoodAnytime", true);
        BIRDS_DROP_FEATHERS              = builder.comment("If chickens and other birds shed their feathers naturally").define("birdsDropFeathers", true);
        AI_BLOCK_SEARCH_RANGE            = builder.comment("Range that animals search blocks (like troughs or food blocks) in").defineInRange("aiBlockSearchRange", 16, 1, 64);
        ANIMAL_CAP_SEARCH_RANGE          = builder.comment("Range that the animal cap applies for around each animal").defineInRange("animalCapSearchRange", 80, 1, 256);
        REQUIRE_ANIMAL_INTERACTION_FOR_AI = builder.comment("Animals that have never been interacted with will not eat or breed").define("requireAnimalInteractionForAI", true);
        SPAWN_FRESH_WATER_SQUIDS         = builder.comment("Allow Squids to Spawn in Fresh Water").define("spawnFreshWaterSquids", true);
        builder.pop();

        builder.comment("Care and Feeding").push("care_and_feeding");
        CHILD_GROWTH_TICK       = builder.comment("Ticks before next incremental growth").defineInRange("childGrowthTick", 200, 1, Integer.MAX_VALUE);
        FEED_TIMER              = builder.comment("Ticks between feedings").defineInRange("feedTimer", 12000, 1, Integer.MAX_VALUE);
        WATER_TIMER             = builder.comment("Ticks between drinking water").defineInRange("waterTimer", 12000, 1, Integer.MAX_VALUE);
        PLAY_TIMER              = builder.comment("Ticks between playing").defineInRange("playTimer", 12000, 1, Integer.MAX_VALUE);
        LAID_TIMER              = builder.comment("Ticks between laying eggs for chickens and peafowl").defineInRange("laidTimer", 2000, 1, Integer.MAX_VALUE);
        FEATHER_TIMER           = builder.comment("Ticks between dropping feathers for chickens and peafowl").defineInRange("featherTimer", 12000, 1, Integer.MAX_VALUE);
        GESTATION_TIMER         = builder.comment("Ticks between birthings").defineInRange("gestationTimer", 20000, 1, Integer.MAX_VALUE);
        FEED_TO_BREED           = builder.comment("Mammals mate only after hand-feeding").define("feedToBreed", true);
        WOOL_REGROWTH_TIMER     = builder.comment("Ticks before wool regrowth after shearing").defineInRange("woolRegrowthTimer", 8000, 1, Integer.MAX_VALUE);
        STARVATION_TIMER        = builder.comment("Ticks between animals taking starvation damage").defineInRange("starvationTimer", 400, 1, Integer.MAX_VALUE);
        EGG_HATCH_CHANCE        = builder.comment("Egg hatch chance (1/x)").defineInRange("eggHatchChance", 2, 1, Integer.MAX_VALUE);
        SALT_LICK_TICK          = builder.comment("Ticks between using Salt Lick").defineInRange("saltLickTick", 8000, 1, Integer.MAX_VALUE);
        SALT_LICK_MAX_USES      = builder.comment("Maximum uses of the salt lick").defineInRange("saltLickMaxUses", 200, 1, Integer.MAX_VALUE);
        ENTITY_BREEDING_LIMIT   = builder.comment("Won't breed if more than this many animals of their type are in a 30 block range").defineInRange("entityBreedingLimit", 15, 1, Integer.MAX_VALUE);
        MALES_MATE_MULTIPLE_FEMALES = builder.comment("If male animals can have multiple mates").define("malesMateMultipleFemales", false);
        BIRTH_MULTIPLE_CHANCE   = builder.comment("Chance that multiple animals will be born. Set to 0 to disable.").defineInRange("birthMultipleChance", 0.1, 0.0, 1.0);
        ANIMAL_LOSS_CHANCE      = builder.comment("Chance a hungry/thirsty female loses her baby. Set to 0 to disable.").defineInRange("animalLossChance", 0.0, 0.0, 1.0);
        builder.pop();

        SPEC = builder.build();
    }
}