package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.util.LootHelper;
import com.skd.warhost.structure.util.LootTableEquivalences;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileUrn extends BlockEntity implements ISpecialLootContainer, com.skd.warhost.structure.builder.TemplateDataReceiver {
    private LootSettings lootSettings = new LootSettings();

    public TileUrn(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileUrn(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.URN_BE.get(), pos, state);
    }

    @Override
    public void setLootSettings(LootSettings settings) {
        lootSettings = settings;
    }

    @Override
    public LootSettings getLootSettings() {
        return lootSettings;
    }

    public void onBlockBroken() {
        if (getLevel() != null && !getLevel().isClientSide()) {
            LootHelper.dropLoot(this, getLevel().getNearestPlayer(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, 100, false));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
        lootSettings = LootSettings.deserializeNBT(compound.getCompound("lootSettings"));
    }

    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
        compound.put("lootSettings", lootSettings.serializeNBT());
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.put("lootSettings", lootSettings.serializeNBT());
        return tag;
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        lootSettings = LootSettings.deserializeNBT(pkt.getTag().getCompound("lootSettings"));
    }

    @Override
    public void applyTemplateData(CompoundTag teData) {
        lootSettings = LootSettings.deserializeNBT(teData.getCompound("lootSettings"));
        // Only template application resolves the id; saved urns keep their table.
        lootSettings.getLootTableName()
                .ifPresent(id -> lootSettings.setLootTableName(LootTableEquivalences.resolve(id)));
        setChanged();
    }
}
