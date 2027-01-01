package com.skd.warhost.structure.template;

import com.skd.warhost.structure.api.TemplateRuleEntityBase;
import com.skd.warhost.structure.converter.BlockStateConverter;
import com.skd.warhost.structure.registry.StructureBlockRegistry;
import com.skd.warhost.structure.validation.StructureValidator;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StructureTemplate {
    public final String name;
    public final int sizeX, sizeY, sizeZ;
    public final int offsetX, offsetY, offsetZ;
    private short[] templateData;
    private Map<Integer, String> blockRules = new HashMap<>();
    private Map<Integer, String> blockRuleData = new HashMap<>();
    private Map<String, String> validationData = new HashMap<>();
    private List<TemplateRuleEntityBase> entityRules = new ArrayList<>();
    private StructureValidator validationSettings;
    private List<BuildResource> resourceList;

    public StructureTemplate(String name, int sizeX, int sizeY, int sizeZ, int offsetX, int offsetY, int offsetZ) {
        this.name = name;
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
    }

    public short[] getTemplateData() {
        return templateData;
    }

    public void setTemplateData(short[] data) {
        this.templateData = data;
    }

    public Map<Integer, String> getBlockRules() {
        return blockRules;
    }

    public void setBlockRules(Map<Integer, String> rules) {
        this.blockRules = rules;
    }

    public Map<Integer, String> getBlockRuleData() {
        return blockRuleData;
    }

    public void setBlockRuleData(Map<Integer, String> data) {
        this.blockRuleData = data;
    }

    public Map<String, String> getValidationData() {
        return validationData;
    }

    public void setValidationData(Map<String, String> data) {
        this.validationData = data;
        this.validationSettings = null;
    }

    public List<TemplateRuleEntityBase> getEntityRules() {
        return entityRules;
    }

    public void setEntityRules(List<TemplateRuleEntityBase> rules) {
        this.entityRules = rules;
    }

    public Vec3i getSize() {
        return new Vec3i(sizeX, sizeY, sizeZ);
    }

    public Vec3i getOffset() {
        return new Vec3i(offsetX, offsetY, offsetZ);
    }

    public StructureValidator getValidationSettings() {
        if (validationSettings == null) {
            validationSettings = StructureValidator.parseValidator(validationData);
        }
        return validationSettings;
    }

    public List<BuildResource> getResourceList() {
        if (resourceList == null) {
            Map<String, BuildResource> compacted = new java.util.LinkedHashMap<>();
            if (templateData != null) {
                for (short ruleId : templateData) {
                    if (ruleId == 0) {
                        continue;
                    }
                    String blockName = blockRules.get((int) ruleId);
                    if (blockName == null) {
                        continue;
                    }
                    String rawRuleData = blockRuleData.get((int) ruleId);
                    BlockState state = rawRuleData != null
                            ? BlockStateConverter.convertFromRuleData(rawRuleData)
                            : BlockStateConverter.convert(blockName, 0);
                    if (state.isAir()) {
                        continue;
                    }
                    StructureBlockRegistry.getItemStackFrom(state).ifPresent(stack -> {
                        stack.setCount(1);
                        String key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()) + "|"
                                + stack.getComponents();
                        BuildResource resource = compacted.get(key);
                        if (resource == null) {
                            compacted.put(key, new BuildResource(stack, StructureBlockRegistry.getRemainingStackFrom(state)));
                        } else {
                            resource.stackRequired.grow(1);
                            resource.requiredOriginalCount++;
                        }
                    });
                }
            }
            resourceList = new ArrayList<>(compacted.values());
        }
        return resourceList;
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("name", name);
        tag.putInt("sizeX", sizeX);
        tag.putInt("sizeY", sizeY);
        tag.putInt("sizeZ", sizeZ);
        tag.putInt("offsetX", offsetX);
        tag.putInt("offsetY", offsetY);
        tag.putInt("offsetZ", offsetZ);
        if (templateData != null) {
            int[] arr = new int[templateData.length];
            for (int i = 0; i < templateData.length; i++) {
                arr[i] = templateData[i];
            }
            tag.putIntArray("templateData", arr);
        }
        return tag;
    }

    public static StructureTemplate deserializeNBT(CompoundTag tag) {
        StructureTemplate t = new StructureTemplate(
                tag.getString("name"),
                tag.getInt("sizeX"), tag.getInt("sizeY"), tag.getInt("sizeZ"),
                tag.getInt("offsetX"), tag.getInt("offsetY"), tag.getInt("offsetZ")
        );
        if (tag.contains("templateData")) {
            int[] arr = tag.getIntArray("templateData");
            short[] data = new short[arr.length];
            for (int i = 0; i < arr.length; i++) {
                data[i] = (short) arr[i];
            }
            t.setTemplateData(data);
        }
        return t;
    }

    /** A stack required by the survival build process (1.12 StructureTemplate.BuildResource). */
    public static class BuildResource {
        private static final String STACK_TO_RETURN_TAG = "stackToReturn";
        private ItemStack stackRequired;
        private ItemStack stackToReturn = ItemStack.EMPTY;
        private int requiredOriginalCount = 0;

        public BuildResource(ItemStack stackRequired, ItemStack stackToReturn) {
            this.stackRequired = stackRequired;
            this.stackToReturn = stackToReturn;
            this.requiredOriginalCount = Math.max(1, stackRequired.getCount());
        }

        public BuildResource() {
            this.stackRequired = ItemStack.EMPTY;
        }

        public ItemStack getStackRequired() {
            return stackRequired;
        }

        public BuildResource copy() {
            BuildResource copy = new BuildResource(stackRequired.copy(), stackToReturn.copy());
            copy.requiredOriginalCount = requiredOriginalCount;
            return copy;
        }

        public ItemStack shrinkStackRequiredAndGetRemaining() {
            stackRequired.shrink(1);
            if (!stackToReturn.isEmpty() && requiredOriginalCount > 0 && stackRequired.getCount() % requiredOriginalCount == 0) {
                return stackToReturn.copy();
            }
            return ItemStack.EMPTY;
        }

        public boolean isEmpty() {
            return stackRequired.isEmpty();
        }

        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            tag.put("stackRequired", writeStack(stackRequired));
            if (!stackToReturn.isEmpty()) {
                tag.put(STACK_TO_RETURN_TAG, writeStack(stackToReturn));
                tag.putInt("requiredOriginalCount", requiredOriginalCount);
            }
            return tag;
        }

        public void deserializeNBT(CompoundTag tag) {
            stackRequired = readStack(tag.getCompound("stackRequired"));
            if (tag.contains(STACK_TO_RETURN_TAG)) {
                stackToReturn = readStack(tag.getCompound(STACK_TO_RETURN_TAG));
                requiredOriginalCount = tag.getInt("requiredOriginalCount");
            }
        }

        private static CompoundTag writeStack(ItemStack stack) {
            CompoundTag tag = new CompoundTag();
            tag.putString("item", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            tag.putInt("count", stack.getCount());
            CompoundTag data = com.skd.warhost.structure.util.ItemData.tag(stack);
            if (!data.isEmpty()) {
                tag.put("data", data);
            }
            return tag;
        }

        private static ItemStack readStack(CompoundTag tag) {
            net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(tag.getString("item"));
            if (id == null || !net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id)) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id), Math.max(1, tag.getInt("count")));
            if (tag.contains("data")) {
                com.skd.warhost.structure.util.ItemData.setTag(stack, tag.getCompound("data"));
            }
            return stack;
        }
    }
}
