package com.mlgmagichoodini.animania.config;

/**
 * Default config values accessible from common code.
 * Platform entry points override these by calling the setters once
 * the real config spec has loaded.
 */
public class AnimaniaConfigDefaults {

    private static boolean feedToBreed = true;
    public static boolean isFeedToBreed() { return feedToBreed; }
    public static void setFeedToBreed(boolean v) { feedToBreed = v; }

    private static int animalCapSearchRange = 80;
    public static int getAnimalCapSearchRange() { return animalCapSearchRange; }
    public static void setAnimalCapSearchRange(int v) { animalCapSearchRange = v; }

    private static int entityBreedingLimit = 15;
    public static int getEntityBreedingLimit() { return entityBreedingLimit; }
    public static void setEntityBreedingLimit(int v) { entityBreedingLimit = v; }

    private static boolean malesMateMultipleFemales = false;
    public static boolean isMalesMateMultipleFemales() { return malesMateMultipleFemales; }
    public static void setMalesMateMultipleFemales(boolean v) { malesMateMultipleFemales = v; }

    private static boolean tamedAnimalsTeleport = true;

    public static boolean isTamedAnimalsTeleport() { return tamedAnimalsTeleport; }
    public static void setTamedAnimalsTeleport(boolean v) { tamedAnimalsTeleport = v; }

    private static boolean waterRemovedAfterDrinking = true;

    public static boolean isWaterRemovedAfterDrinking() { return waterRemovedAfterDrinking; }
    public static void setWaterRemovedAfterDrinking(boolean v) { waterRemovedAfterDrinking = v; }

    private static int saltLickTick = 8000;

    public static int getSaltLickTick() { return saltLickTick; }
    public static void setSaltLickTick(int v) { saltLickTick = v; }

    private static int aiBlockSearchRange = 16;

    public static int getAiBlockSearchRange() { return aiBlockSearchRange; }
    public static void setAiBlockSearchRange(int v) { aiBlockSearchRange = v; }

    private static boolean eatFoodAnytime = false;

    public static boolean isEatFoodAnytime() { return eatFoodAnytime; }
    public static void setEatFoodAnytime(boolean v) { eatFoodAnytime = v; }

    private static boolean foodsGiveBonusEffects = true;

    public static boolean isFoodsGiveBonusEffects() { return foodsGiveBonusEffects; }
    public static void setFoodsGiveBonusEffects(boolean v) { foodsGiveBonusEffects = v; }

    private static boolean fancyEggs = true;

    public static boolean isFancyEggs() { return fancyEggs; }
    public static void setFancyEggs(boolean v) { fancyEggs = v; }

    private static int feedTimer = 6000;
    private static int waterTimer = 6000;

    public static int getFeedTimer() { return feedTimer; }
    public static void setFeedTimer(int v) { feedTimer = v; }

    public static int getWaterTimer() { return waterTimer; }
    public static void setWaterTimer(int v) { waterTimer = v; }

    private static boolean plantsRemovedAfterEating = true;

    public static boolean isPlantsRemovedAfterEating() { return plantsRemovedAfterEating; }
    public static void setPlantsRemovedAfterEating(boolean v) { plantsRemovedAfterEating = v; }

    // Care & Feeding
    private static int saltLickMaxUses = 200;

    public static int getSaltLickMaxUses() { return saltLickMaxUses; }
    public static void setSaltLickMaxUses(int value) { saltLickMaxUses = value; }

    // Game Rules
    private static boolean ambianceMode = false;
    private static boolean requireAnimalInteractionForAI = false;
    private static boolean animalsStarve = true;
    private static boolean showUnhappyParticles = true;

    public static boolean isAmbianceMode() { return ambianceMode; }
    public static void setAmbianceMode(boolean v) { ambianceMode = v; }

    public static boolean isRequireAnimalInteractionForAI() { return requireAnimalInteractionForAI; }
    public static void setRequireAnimalInteractionForAI(boolean v) { requireAnimalInteractionForAI = v; }

    public static boolean isAnimalsStarve() { return animalsStarve; }
    public static void setAnimalsStarve(boolean v) { animalsStarve = v; }

    public static boolean isShowUnhappyParticles() { return showUnhappyParticles; }
    public static void setShowUnhappyParticles(boolean v) { showUnhappyParticles = v; }

    // Care & Feeding
    private static int starvationTimer = 24000;
    private static int childGrowthTick = 24000;
    private static int gestationTimer = 24000;
    private static double animalLossChance = 0.05;
    private static double birthMultipleChance = 0.1;

    public static int getStarvationTimer() { return starvationTimer; }
    public static void setStarvationTimer(int v) { starvationTimer = v; }

    public static int getChildGrowthTick() { return childGrowthTick; }
    public static void setChildGrowthTick(int v) { childGrowthTick = v; }

    public static int getGestationTimer() { return gestationTimer; }
    public static void setGestationTimer(int v) { gestationTimer = v; }

    public static double getAnimalLossChance() { return animalLossChance; }
    public static void setAnimalLossChance(double v) { animalLossChance = v; }

    public static double getBirthMultipleChance() { return birthMultipleChance; }
    public static void setBirthMultipleChance(double v) { birthMultipleChance = v; }
    private static int ticksBetweenAIFirings = 20;

    public static int getTicksBetweenAIFirings() { return ticksBetweenAIFirings; }
    public static void setTicksBetweenAIFirings(int value) { ticksBetweenAIFirings = value; }

    private AnimaniaConfigDefaults() {}

    private static String[] troughFood = new String[]{
            "minecraft:wheat", "minecraft:carrot", "minecraft:potato",
            "minecraft:beetroot", "minecraft:apple"
    };

    public static String[] getTroughFood() { return troughFood; }
    public static void setTroughFood(String[] value) { troughFood = value; }

    private static boolean shiftSeedPlacement = false;
    public static boolean isShiftSeedPlacement() { return shiftSeedPlacement; }
    public static void setShiftSeedPlacement(boolean v) { shiftSeedPlacement = v; }

    private static boolean spawnFreshWaterSquids = true;
    public static boolean isSpawnFreshWaterSquids() { return spawnFreshWaterSquids; }
    public static void setSpawnFreshWaterSquids(boolean v) { spawnFreshWaterSquids = v; }

    private static float fallDamageReduceMultiplier = 0.5f;
    public static float getFallDamageReduceMultiplier() { return fallDamageReduceMultiplier; }
    public static void setFallDamageReduceMultiplier(float v) { fallDamageReduceMultiplier = v; }
}