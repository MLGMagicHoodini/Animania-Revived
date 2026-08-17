package com.mlgmagichoodini.animania.common.tileentities;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import com.mlgmagichoodini.animania.api.interfaces.AnimaniaType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TileEntityNest extends BlockEntity {

    public static BlockEntityType<TileEntityNest> TYPE;

    private NestContent nestContent = NestContent.EMPTY;
    public @Nullable AnimaniaType birdType;

    // Vanilla SimpleContainer (1 slot, max stack size enforced in insertItem)
    // NeoForge capability exposure: register in AnimaniaNeoForge via RegisterCapabilitiesEvent
    //   event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.NEST.get(),
    //       (te, side) -> new InvWrapper(te.itemHandler));
    public final SimpleContainer itemHandler = new SimpleContainer(1);

    private int oldItemCount = 0;

    public TileEntityNest(BlockPos pos, BlockState state) {
        super(TYPE, pos, state);
        itemHandler.addListener(container -> {
            if (level != null && !level.isClientSide())
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        });
    }

    // --- Getters ---

    public NestContent getNestContent() { return this.nestContent; }
    public AnimaniaType getBirdType()   { return this.birdType; }

    // --- Ticking (register via BlockNest.getTicker) ---

    public void tick() {
        if (level == null || level.isClientSide()) return;

        ItemStack stack = this.itemHandler.getItem(0);

        if (!stack.isEmpty()) {
            int count = stack.getCount();
            if (count != oldItemCount) {
                setChanged();
                oldItemCount = count;
            }

            for (NestContent c : NestContent.values()) {
                if (c == NestContent.EMPTY) continue;
                if (stack.is(c.getItem()) && this.nestContent != c) {
                    this.nestContent = c;
                    setChanged();
                }
            }
        } else if (this.nestContent != NestContent.EMPTY) {
            this.nestContent = NestContent.EMPTY;
            this.birdType = null;
            setChanged();
        }
    }

    // --- Item interaction ---

    public boolean insertItem(ItemStack stack) {
        ItemStack existing = this.itemHandler.getItem(0);
        if (existing.isEmpty() || ItemStack.isSameItem(stack, existing)) {
            int count = existing.getCount();
            if (stack.getCount() + count <= 3) {
                ItemStack newStack = stack.copy();
                newStack.setCount(stack.getCount() + count);
                this.itemHandler.setItem(0, newStack);
                return true;
            }
        }
        return false;
    }

    public void removeItem() {
        ItemStack item = this.itemHandler.getItem(0);
        ItemStack copy = item.copy();
        copy.shrink(1);
        this.itemHandler.setItem(0, copy);
    }

    // --- Sync ---

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    // --- NBT ---

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.itemHandler.createTag(registries));
        if (this.birdType != null)
            tag.putString("birdType", this.birdType.toString());
        tag.putString("nestContent", this.nestContent.name());
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.itemHandler.fromTag(tag.getList("items", 10), registries);

        if (tag.contains("nestContent"))
            this.nestContent = NestContent.valueOf(tag.getString("nestContent"));

        String birdTypeStr = tag.getString("birdType");
        if (!birdTypeStr.isEmpty()) {
            // TODO: restore addon type lookup once AddonHandler + AnimalTypeHandler are ported
        }

        if (level != null && level.isClientSide())
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 1);
    }

    // --- NestContent enum ---

    public enum NestContent {
        EMPTY(Items.AIR),
        CHICKEN_WHITE(Items.EGG),
        CHICKEN_BROWN(null),
        PEACOCK_WHITE(null),
        PEACOCK_BLUE(null);

        private final Item defaultItem;
        private Item resolvedItem;

        NestContent(Item item) {
            this.defaultItem = item;
            this.resolvedItem = item;
        }

        public static void resolveItems() {
            CHICKEN_BROWN.resolvedItem = BuiltInRegistries.ITEM.get(
                    ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "brown_egg"));
            PEACOCK_WHITE.resolvedItem = BuiltInRegistries.ITEM.get(
                    ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "peacock_egg_white"));
            PEACOCK_BLUE.resolvedItem  = BuiltInRegistries.ITEM.get(
                    ResourceLocation.fromNamespaceAndPath(AnimaniaCommon.MOD_ID, "peacock_egg_blue"));
        }

        public Item getItem() {
            return resolvedItem != null ? resolvedItem : Items.AIR;
        }
    }
}