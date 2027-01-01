package com.skd.warhost.structure.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public abstract class TileFlag extends BlockEntity implements com.skd.warhost.structure.builder.TemplateDataReceiver {
    private static final String NAME_TAG = "name";
    private String name = "";

    protected TileFlag(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public String getName() {
        return name;
    }


    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        readNBT(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        writeNBT(tag);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        writeNBT(tag);
        return tag;
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        readNBT(pkt.getTag());
    }

    protected void readNBT(CompoundTag tag) {
        name = tag.getString(NAME_TAG);
    }

    protected CompoundTag writeNBT(CompoundTag tag) {
        tag.putString(NAME_TAG, name);
        return tag;
    }

    public void setFromStack(ItemStack stack) {
        readNBT(com.skd.warhost.structure.util.ItemData.tag(stack));
    }

    public abstract ItemStack getItemStack();

    @Override
    public void applyTemplateData(CompoundTag teData) {
        readNBT(teData);
        setChanged();
    }
}
