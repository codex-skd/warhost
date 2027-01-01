package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Stores the dye/custom colour of altar cloths and candles (1.12 TileColored). */
public class TileColored extends BlockEntity implements com.skd.warhost.structure.builder.TemplateDataReceiver {
    private static final String DYE_COLOR_TAG = "dyeColor";
    private static final String COLOR_TAG = "color";
    private static final String UNLOCALIZED_NAME_PART_TAG = "unlocalizedNamePart";
    private static final String CUSTOM_DATA_TAG = "customData";

    private boolean customColor = false;
    private int dyeColor = -1;
    private int color = -1;
    private String customData;
    private String unlocalizedNamePart;

    public TileColored(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileColored(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.COLORED_BE.get(), pos, state);
    }

    public void setDyeColor(int dyeColor) {
        this.dyeColor = dyeColor;
        this.customColor = false;
    }

    public void setColor(int color) {
        this.color = color;
        this.customColor = true;
    }

    public int getColor() {
        if (customColor) {
            return color;
        }
        DyeColor dye = DyeColor.byId(dyeColor);
        return dye.getTextColor();
    }

    public ItemStack getPickBlock() {
        ItemStack item = new ItemStack(getBlockState().getBlock());
        CompoundTag tag = new CompoundTag();
        if (customColor) {
            tag.putInt(COLOR_TAG, color);
            if (customData != null) {
                tag.putString(CUSTOM_DATA_TAG, customData);
            }
            if (unlocalizedNamePart != null) {
                tag.putString(UNLOCALIZED_NAME_PART_TAG, unlocalizedNamePart);
            }
        } else {
            tag.putInt(DYE_COLOR_TAG, dyeColor);
        }
        ItemData.setTag(item, tag);
        return item;
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
        readNBT(compound);
    }

    protected void readNBT(CompoundTag compound) {
        customColor = compound.getBoolean("customColor");
        dyeColor = compound.getInt(DYE_COLOR_TAG);
        if (compound.contains(COLOR_TAG)) {
            color = compound.getInt(COLOR_TAG);
        }
        customData = compound.getString(CUSTOM_DATA_TAG);
        unlocalizedNamePart = compound.getString(UNLOCALIZED_NAME_PART_TAG);
    }

    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
        writeNBT(compound);
    }

    protected void writeNBT(CompoundTag compound) {
        compound.putBoolean("customColor", customColor);
        if (dyeColor != -1) {
            compound.putInt(DYE_COLOR_TAG, dyeColor);
        }
        if (color != -1) {
            compound.putInt(COLOR_TAG, color);
        }
        if (customData != null) {
            compound.putString(CUSTOM_DATA_TAG, customData);
        }
        if (unlocalizedNamePart != null) {
            compound.putString(UNLOCALIZED_NAME_PART_TAG, unlocalizedNamePart);
        }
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

    public void setCustomData(String customData) {
        this.customData = customData;
    }

    public void setFromStack(ItemStack stack) {
        CompoundTag tag = ItemData.tag(stack);
        if (tag.isEmpty()) {
            return;
        }
        if (tag.contains(DYE_COLOR_TAG)) {
            setDyeColor(tag.getInt(DYE_COLOR_TAG));
        } else if (tag.contains(COLOR_TAG)) {
            setColor(tag.getInt(COLOR_TAG));
            customData = tag.getString(CUSTOM_DATA_TAG);
            unlocalizedNamePart = tag.getString(UNLOCALIZED_NAME_PART_TAG);
        }
    }

    @Override
    public void applyTemplateData(CompoundTag teData) {
        readNBT(teData);
        setChanged();
    }
}
