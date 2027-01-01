package com.skd.warhost.automation.worksite.farm;

import com.skd.warhost.automation.worksite.WorksiteBounded;
import com.skd.warhost.core.interfaces.IWorkSite;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** 1.12 WorkSiteCropFarm: harvests mature crops and replants them. */
public class WorksiteFarm extends WorksiteBounded {
    private int cursor;
    private byte[] targetMap = new byte[16 * 16];

    public WorksiteFarm(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public WorksiteFarm(BlockPos pos, BlockState state) {
        this(com.skd.warhost.automation.init.AWAutomationBlocks.CROP_FARM_BE.get(), pos, state);
    }

    public byte[] getTargetMap() {
        return targetMap;
    }

    public void setTargetBlocks(byte[] targetMap) {
        if (targetMap != null) {
            this.targetMap = targetMap;
            setChanged();
        }
    }

    @Override
    public boolean userAdjustableBlocks() {
        return true;
    }

    @Override
    public IWorkSite.WorkType getWorkType() {
        return IWorkSite.WorkType.FARMING;
    }

    @Override
    protected boolean processWork() {
        if (level == null || level.isClientSide()) {
            return false;
        }
        ensureDefaultBounds();
        List<BlockPos> blocks = getBlocksInBounds();
        boolean worked = false;
        for (int i = 0; i < blocks.size() && i < 8; i++) {
            BlockPos target = blocks.get(cursor++ % blocks.size());
            BlockState state = level.getBlockState(target);
            if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state)) {
                continue;
            }
            List<ItemStack> drops = net.minecraft.world.level.block.Block.getDrops(state, (ServerLevel) level, target, level.getBlockEntity(target));
            level.removeBlock(target, false);
            insertDrops(drops);
            BlockState replanted = replantState(drops, crop);
            level.setBlock(target, replanted, 3);
            worked = true;
        }
        return worked;
    }

    private BlockState replantState(List<ItemStack> drops, CropBlock crop) {
        for (ItemStack stack : drops) {
            if (stack.getItem() instanceof net.minecraft.world.item.BlockItem blockItem
                    && blockItem.getBlock() instanceof CropBlock replant) {
                return replant.defaultBlockState();
            }
        }
        return crop.defaultBlockState();
    }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putByteArray("targetMap", targetMap);
    }

    @Override
    protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        byte[] map = tag.getByteArray("targetMap");
        if (map.length == 16 * 16) {
            targetMap = map;
        }
    }
}
