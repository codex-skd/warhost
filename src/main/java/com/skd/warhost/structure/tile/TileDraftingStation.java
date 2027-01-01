package com.skd.warhost.structure.tile;

import com.skd.warhost.core.Registration;
import com.skd.warhost.core.util.InventoryTools;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.util.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.skd.warhost.core.inventory.compat.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Drafting station storage and survival resource bill (1.12 TileDraftingStation). */
public class TileDraftingStation extends BlockEntity {
    private static final String STRUCTURE_NAME_TAG = "structureName";
    private String structureName;
    private boolean isStarted;
    private boolean isFinished;
    private int remainingTime;
    private int totalTime;
    private List<StructureTemplate.BuildResource> buildResources = new ArrayList<>();

    public final ItemStackHandler inputSlots = new ItemStackHandler(27) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public final ItemStackHandler outputSlot = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public TileDraftingStation(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public TileDraftingStation(BlockPos pos, BlockState state) {
        this(com.skd.warhost.core.Registration.DRAFTING_STATION_BE.get(), pos, state);
    }

    public static void tick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, TileDraftingStation te) {
        if (level.isClientSide()) {
            return;
        }
        if (te.structureName != null && StructureTemplateManager.get(te.structureName) == null) {
            te.stopCurrentWork();
        }
        if (te.structureName == null || !te.isStarted) {
            return;
        }
        if (!te.isFinished && te.tryRemoveResource()) {
            te.isFinished = true;
        }
        if (te.isFinished && te.tryFinish()) {
            te.stopCurrentWork();
        }
    }

    private boolean tryRemoveResource() {
        for (int slot = 0; slot < inputSlots.getSlots(); slot++) {
            ItemStack inventoryStack = inputSlots.getStackInSlot(slot);
            if (!inventoryStack.isEmpty() && removeBuildResource(inventoryStack)) {
                inventoryStack.shrink(1);
                if (inventoryStack.isEmpty()) {
                    inputSlots.setStackInSlot(slot, ItemStack.EMPTY);
                }
                break;
            }
        }
        return buildResources.isEmpty();
    }

    private boolean removeBuildResource(ItemStack inventoryStack) {
        for (int i = 0; i < buildResources.size(); i++) {
            StructureTemplate.BuildResource buildResource = buildResources.get(i);
            if (InventoryTools.doItemStacksMatchRelaxed(buildResource.getStackRequired(), inventoryStack)) {
                ItemStack returnStack = buildResource.shrinkStackRequiredAndGetRemaining();
                if (!returnStack.isEmpty()) {
                    InventoryTools.insertOrDropItem(inputSlots, returnStack, getLevel(), worldPosition.above());
                }
                if (buildResource.isEmpty()) {
                    buildResources.remove(i);
                }
                setChanged();
                return true;
            }
        }
        return false;
    }

    public void tryStart() {
        if (structureName != null && StructureTemplateManager.get(structureName) != null) {
            this.isStarted = true;
            setChanged();
        }
    }

    private boolean tryFinish() {
        if (outputSlot.getStackInSlot(0).isEmpty() && structureName != null) {
            ItemStack item = new ItemStack(Registration.STRUCTURE_BUILDER_ITEM.get());
            ItemData.putString(item, STRUCTURE_NAME_TAG, structureName);
            outputSlot.setStackInSlot(0, item);
            return true;
        }
        return false;
    }

    public String getCurrentTemplateName() {
        return structureName;
    }

    public boolean isStarted() {
        return isStarted;
    }

    public boolean isFinished() {
        return isFinished;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public int getTotalTime() {
        return totalTime;
    }

    public List<ItemStack> getNeededResources() {
        return buildResources.stream().map(StructureTemplate.BuildResource::getStackRequired).collect(Collectors.toList());
    }

    public void stopCurrentWork() {
        this.structureName = null;
        this.buildResources.clear();
        this.remainingTime = 0;
        this.isFinished = false;
        this.isStarted = false;
        setChanged();
    }

    public void setTemplate(String templateName) {
        if (isStarted) {
            return;
        }
        this.structureName = null;
        this.buildResources.clear();
        this.remainingTime = 0;
        StructureTemplate template = StructureTemplateManager.get(templateName);
        if (template != null && template.getValidationSettings().isSurvival()) {
            this.structureName = templateName;
        }
        if (template != null) {
            for (StructureTemplate.BuildResource resource : template.getResourceList()) {
                buildResources.add(resource.copy());
            }
        }
        calcTime();
        setChanged();
    }

    private void calcTime() {
        int count = 0;
        for (StructureTemplate.BuildResource resource : buildResources) {
            count += resource.getStackRequired().getCount();
        }
        this.totalTime = this.remainingTime = count;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inputSlots.deserializeNBT(registries, tag.getCompound("inputInventory"));
        outputSlot.deserializeNBT(registries, tag.getCompound("outputInventory"));
        structureName = tag.contains(STRUCTURE_NAME_TAG) ? tag.getString(STRUCTURE_NAME_TAG) : null;
        isStarted = tag.getBoolean("isStarted");
        isFinished = tag.getBoolean("isFinished");
        remainingTime = tag.getInt("remainingTime");
        totalTime = tag.getInt("totalTime");
        buildResources.clear();
        net.minecraft.nbt.ListTag list = tag.getList("buildResources", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            StructureTemplate.BuildResource resource = new StructureTemplate.BuildResource();
            resource.deserializeNBT(list.getCompound(i));
            buildResources.add(resource);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inputInventory", inputSlots.serializeNBT(registries));
        tag.put("outputInventory", outputSlot.serializeNBT(registries));
        if (structureName != null) {
            tag.putString(STRUCTURE_NAME_TAG, structureName);
        }
        tag.putBoolean("isStarted", isStarted);
        tag.putBoolean("isFinished", isFinished);
        tag.putInt("remainingTime", remainingTime);
        tag.putInt("totalTime", totalTime);
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (StructureTemplate.BuildResource resource : buildResources) {
            list.add(resource.serializeNBT());
        }
        tag.put("buildResources", list);
    }

    public void onBlockBroken() {
        if (getLevel() != null && !getLevel().isClientSide()) {
            for (int i = 0; i < inputSlots.getSlots(); i++) {
                ItemStack stack = inputSlots.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    net.minecraft.world.Containers.dropItemStack(getLevel(), worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
                }
            }
            ItemStack out = outputSlot.getStackInSlot(0);
            if (!out.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(getLevel(), worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), out);
            }
        }
    }
}
