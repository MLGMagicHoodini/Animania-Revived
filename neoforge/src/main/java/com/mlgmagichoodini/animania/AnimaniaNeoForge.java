package com.mlgmagichoodini.animania;

import com.mlgmagichoodini.animania.common.ModSoundEvents;
import com.mlgmagichoodini.animania.common.blocks.ModBlocks;
import com.mlgmagichoodini.animania.common.creativeTab.ModCreativeTabs;
import com.mlgmagichoodini.animania.common.items.ModItems;
import com.mlgmagichoodini.animania.common.loottables.*;
import com.mlgmagichoodini.animania.common.tileentities.ModBlockEntities;
import com.mlgmagichoodini.animania.config.AnimaniaCommonConfig;
import com.mlgmagichoodini.animania.config.AnimaniaConfigDefaults;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Consumer;

@Mod(AnimaniaCommon.MOD_ID)
public class AnimaniaNeoForge {

    // In AnimaniaNeoForge, add this field:
    private static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, AnimaniaCommon.MOD_ID);

    static {
        SOUND_EVENTS.register("zap", () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "zap")));
        SOUND_EVENTS.register("combo", () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "combo")));
    }

    private static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(BuiltInRegistries.FLUID, AnimaniaCommon.MOD_ID);

    private static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, AnimaniaCommon.MOD_ID);

    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(BuiltInRegistries.BLOCK, AnimaniaCommon.MOD_ID);

    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(BuiltInRegistries.ITEM, AnimaniaCommon.MOD_ID);

    // In AnimaniaNeoForge, alongside other DeferredRegisters:
    private static final DeferredRegister<LootItemConditionType> LOOT_CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, Constants.MOD_ID);

    private static final DeferredRegister<LootItemFunctionType<?>> LOOT_FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, Constants.MOD_ID);

    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> ENTITY_FED =
            LOOT_CONDITIONS.register("entity_fed", () -> new LootItemConditionType(EntityFedCondition.CODEC));

    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> ENTITY_WATERED =
            LOOT_CONDITIONS.register("entity_watered", () -> new LootItemConditionType(EntityWateredCondition.CODEC));

    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> ENTITY_GENDER =
            LOOT_CONDITIONS.register("entity_gender", () -> new LootItemConditionType(EntityGenderCondition.CODEC));

    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<AddMoreFunction>> ADD_MORE =
            LOOT_FUNCTIONS.register("add_more", () -> new LootItemFunctionType<>(AddMoreFunction.CODEC));

    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<WoolColorFunction>> WOOL_COLOR =
            LOOT_FUNCTIONS.register("wool_color", () -> new LootItemFunctionType<>(WoolColorFunction.CODEC));

    public static final DeferredHolder<FluidType, FluidType> SLOP_TYPE =
            FLUID_TYPES.register("slop", () -> new FluidType(FluidType.Properties.create()) {
                @Override
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        private static final ResourceLocation
                                STILL = ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "block/slop_still"),
                                FLOWING = ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "block/slop_flowing"),
                                OVERLAY = ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "block/slop_overlay");

                        @Override
                        public ResourceLocation getStillTexture() {
                            return STILL;
                        }

                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return FLOWING;
                        }

                        @Override
                        public ResourceLocation getOverlayTexture() {
                            return OVERLAY;
                        }

                        @Override
                        public int getTintColor() {
                            return 0xFF8B5E3C;
                        }
                    });
                }
            });

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> SLOP_STILL =
            FLUIDS.register("slop", () -> new BaseFlowingFluid.Source(slopProperties()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> SLOP_FLOWING =
            FLUIDS.register("slop_flowing", () -> new BaseFlowingFluid.Flowing(slopProperties()));

    public static final DeferredHolder<Block, LiquidBlock> SLOP_BLOCK =
            BLOCKS.register("slop_fluid_block", () ->
                    new LiquidBlock(SLOP_STILL.get(), BlockBehaviour.Properties.of()
                            .noCollission()
                            .strength(100.0F)
                            .noLootTable()
                            .liquid()
                            .replaceable()
                            .pushReaction(PushReaction.DESTROY)) {
                        @Override
                        public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
                            super.entityInside(state, level, pos, entity);
                            entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
                        }
                    });

    public static final DeferredHolder<Item, BucketItem> SLOP_BUCKET =
            ITEMS.register("slop_bucket", () ->
                    new BucketItem(SLOP_STILL.get(), new Item.Properties()
                            .craftRemainder(Items.BUCKET)
                            .stacksTo(1)));

    private static BaseFlowingFluid.Properties slopProperties() {
        return new BaseFlowingFluid.Properties(SLOP_TYPE, SLOP_STILL, SLOP_FLOWING)
                .block(SLOP_BLOCK)
                .bucket(SLOP_BUCKET)
                .levelDecreasePerBlock(2)
                .tickRate(20)
                .explosionResistance(100.0F);
    }

    public AnimaniaNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, AnimaniaCommonConfig.SPEC);

        FLUIDS.register(modEventBus);
        FLUID_TYPES.register(modEventBus);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        SOUND_EVENTS.register(modEventBus);

        LOOT_CONDITIONS.register(modEventBus);
        LOOT_FUNCTIONS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        AnimaniaCommon.init();

        modEventBus.addListener((FMLCommonSetupEvent e) -> {
            ModSoundEvents.init();

            AnimaniaConfigDefaults.setFoodsGiveBonusEffects(AnimaniaCommonConfig.FOODS_GIVE_BONUS_EFFECTS.get());
            AnimaniaConfigDefaults.setShowUnhappyParticles(AnimaniaCommonConfig.SHOW_UNHAPPY_PARTICLES.get());
            AnimaniaConfigDefaults.setAnimalsStarve(AnimaniaCommonConfig.ANIMALS_STARVE.get());
            AnimaniaConfigDefaults.setPlantsRemovedAfterEating(AnimaniaCommonConfig.PLANTS_REMOVED_AFTER_EATING.get());
            AnimaniaConfigDefaults.setWaterRemovedAfterDrinking(AnimaniaCommonConfig.WATER_REMOVED_AFTER_DRINKING.get());
            AnimaniaConfigDefaults.setAmbianceMode(AnimaniaCommonConfig.AMBIANCE_MODE.get());
            AnimaniaConfigDefaults.setRequireAnimalInteractionForAI(AnimaniaCommonConfig.REQUIRE_ANIMAL_INTERACTION_FOR_AI.get());
            AnimaniaConfigDefaults.setTicksBetweenAIFirings(AnimaniaCommonConfig.TICKS_BETWEEN_AI_FIRINGS.get());
            AnimaniaConfigDefaults.setAiBlockSearchRange(AnimaniaCommonConfig.AI_BLOCK_SEARCH_RANGE.get());
            AnimaniaConfigDefaults.setAnimalCapSearchRange(AnimaniaCommonConfig.ANIMAL_CAP_SEARCH_RANGE.get());
            AnimaniaConfigDefaults.setFancyEggs(AnimaniaCommonConfig.FANCY_EGGS.get());
            AnimaniaConfigDefaults.setEatFoodAnytime(AnimaniaCommonConfig.EAT_FOOD_ANYTIME.get());
            AnimaniaConfigDefaults.setTamedAnimalsTeleport(AnimaniaCommonConfig.TAMED_ANIMALS_TELEPORT.get());
            AnimaniaConfigDefaults.setFeedTimer(AnimaniaCommonConfig.FEED_TIMER.get());
            AnimaniaConfigDefaults.setWaterTimer(AnimaniaCommonConfig.WATER_TIMER.get());
            AnimaniaConfigDefaults.setChildGrowthTick(AnimaniaCommonConfig.CHILD_GROWTH_TICK.get());
            AnimaniaConfigDefaults.setGestationTimer(AnimaniaCommonConfig.GESTATION_TIMER.get());
            AnimaniaConfigDefaults.setStarvationTimer(AnimaniaCommonConfig.STARVATION_TIMER.get());
            AnimaniaConfigDefaults.setSaltLickMaxUses(AnimaniaCommonConfig.SALT_LICK_MAX_USES.get());
            AnimaniaConfigDefaults.setSaltLickTick(AnimaniaCommonConfig.SALT_LICK_TICK.get());
            AnimaniaConfigDefaults.setAnimalLossChance(AnimaniaCommonConfig.ANIMAL_LOSS_CHANCE.get());
            AnimaniaConfigDefaults.setBirthMultipleChance(AnimaniaCommonConfig.BIRTH_MULTIPLE_CHANCE.get());
            AnimaniaConfigDefaults.setFeedToBreed(AnimaniaCommonConfig.FEED_TO_BREED.get());
            AnimaniaConfigDefaults.setEntityBreedingLimit(AnimaniaCommonConfig.ENTITY_BREEDING_LIMIT.get());
            AnimaniaConfigDefaults.setMalesMateMultipleFemales(AnimaniaCommonConfig.MALES_MATE_MULTIPLE_FEMALES.get());
        });
    }
}