package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.util.LootHelper;
import com.skd.warhost.structure.util.LootTableEquivalences;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Advanced loot chest/basket block entity. Menus are part of S2; the inventory itself is ported. */
public class TileAdvancedLootChest extends BlockEntity implements ISpecialLootContainer, Container, com.skd.warhost.structure.builder.TemplateDataReceiver {
    private static final String LOOT_SETTINGS_TAG = "lootSettings";
    private final NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
    private LootSettings lootSettings = new LootSettings();

    public TileAdvancedLootChest(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileAdvancedLootChest(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.ADVANCED_LOOT_CHEST_BE.get(), pos, state);
    }

    public boolean fillWithLootAndCheckIfGoodToOpen(Player player) {
        return LootHelper.fillWithLootAndCheckIfGoodToOpen(this, player, stack -> {
            for (int i = 0; i < items.size(); i++) {
                ItemStack existing = items.get(i);
                if (existing.isEmpty()) {
                    items.set(i, stack);
                    return;
                }
                if (ItemStack.isSameItemSameComponents(existing, stack) && existing.getCount() < existing.getMaxStackSize()) {
                    int move = Math.min(stack.getCount(), existing.getMaxStackSize() - existing.getCount());
                    existing.grow(move);
                    stack.shrink(move);
                    if (stack.isEmpty()) {
                        return;
                    }
                }
            }
            if (getLevel() != null && !stack.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(getLevel(), worldPosition.getX(), worldPosition.getY() + 0.5, worldPosition.getZ(), stack);
            }
        });
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
        lootSettings = LootSettings.deserializeNBT(compound.getCompound(LOOT_SETTINGS_TAG));
        ContainerHelper.loadAllItems(compound, items, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
        compound.put(LOOT_SETTINGS_TAG, lootSettings.serializeNBT());
        ContainerHelper.saveAllItems(compound, items, registries);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.put(LOOT_SETTINGS_TAG, lootSettings.serializeNBT());
        return tag;
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        if (pkt.getTag().contains(LOOT_SETTINGS_TAG)) {
            lootSettings = LootSettings.deserializeNBT(pkt.getTag().getCompound(LOOT_SETTINGS_TAG));
        }
    }

    @Override
    public void setLootSettings(LootSettings settings) {
        this.lootSettings = settings;
    }

    @Override
    public LootSettings getLootSettings() {
        return lootSettings;
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return ContainerHelper.removeItem(items, slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    public void setChanged() {
        super.setChanged();
    }

    @Override
    public void applyTemplateData(CompoundTag teData) {
        if (teData.contains(LOOT_SETTINGS_TAG)) {
            lootSettings = LootSettings.deserializeNBT(teData.getCompound(LOOT_SETTINGS_TAG));
            // Only template application resolves the id; saved containers keep their table.
            lootSettings.getLootTableName()
                    .ifPresent(id -> lootSettings.setLootTableName(LootTableEquivalences.resolve(id)));
        }
        setChanged();
    }
}
