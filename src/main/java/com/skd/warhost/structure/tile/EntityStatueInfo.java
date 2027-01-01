package com.skd.warhost.structure.tile;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class EntityStatueInfo {
    private static final String ENTITY_NAME_TAG = "entityName";
    private static final String STATUE_ENTITY_NAME_TAG = "statueEntityName";
    private static final String OVERALL_TRANSFORM_TAG = "overallTransform";
    private static final String PART_TRANSFORMS_TAG = "partTransforms";

    private RenderType renderType = RenderType.ENTITY;
    private Entity entity = null;
    private ResourceLocation entityName = null;
    private boolean entityOnFire = false;
    private String statueEntityName = "Zombie";
    private Transform overallTransform = new Transform();
    private Map<String, Transform> partTransforms = new HashMap<>();

    public Optional<Entity> getRenderEntity(Level world) {
        if (entity != null) {
            return Optional.of(entity);
        }
        if (entityName != null && world.isClientSide) {
            Optional<EntityType<?>> type = BuiltInRegistries.ENTITY_TYPE.getOptional(entityName);
            if (type.isEmpty()) {
                entityName = null;
                return Optional.empty();
            }
            entity = type.get().create(world);
            return Optional.ofNullable(entity);
        }
        return Optional.empty();
    }

    public boolean isEntityOnFire() {
        return entityOnFire;
    }

    public void setEntityOnFire(boolean entityOnFire) {
        this.entityOnFire = entityOnFire;
    }

    public void resetEntityName() {
        entityName = null;
        entity = null;
    }

    @Nullable
    public ResourceLocation getEntityName() {
        return entityName;
    }

    public void setEntityName(@Nullable ResourceLocation entityName) {
        this.entityName = entityName;
        entity = null;
    }

    public void deserializeNBT(CompoundTag tag) {
        renderType = RenderType.byName(tag.getString("renderType"));
        if (tag.contains(STATUE_ENTITY_NAME_TAG)) {
            statueEntityName = tag.getString(STATUE_ENTITY_NAME_TAG);
            if (tag.contains(OVERALL_TRANSFORM_TAG)) {
                overallTransform = new Transform();
                overallTransform.deserializeNBT(tag.getCompound(OVERALL_TRANSFORM_TAG));
            }
            if (tag.contains(PART_TRANSFORMS_TAG)) {
                partTransforms = new HashMap<>();
                ListTag list = tag.getList(PART_TRANSFORMS_TAG, Tag.TAG_COMPOUND);
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag partTag = list.getCompound(i);
                    Transform transform = new Transform();
                    transform.deserializeNBT(partTag.getCompound("transform"));
                    partTransforms.put(partTag.getString("name"), transform);
                }
            }
        } else if (tag.contains(ENTITY_NAME_TAG)) {
            setEntityName(ResourceLocation.tryParse(tag.getString(ENTITY_NAME_TAG)));
            setEntityOnFire(tag.getBoolean("entityOnFire"));
        } else {
            setEntityName(null);
        }
    }

    public CompoundTag serializeNBT(CompoundTag tag) {
        tag.putString("renderType", renderType.getName());
        if (renderType == RenderType.ENTITY) {
            if (getEntityName() != null) {
                tag.putString(ENTITY_NAME_TAG, getEntityName().toString());
                tag.putBoolean("entityOnFire", isEntityOnFire());
            }
        } else {
            tag.putString(STATUE_ENTITY_NAME_TAG, statueEntityName);
            tag.put(OVERALL_TRANSFORM_TAG, overallTransform.serializeNBT());
            ListTag list = new ListTag();
            for (Map.Entry<String, Transform> entry : partTransforms.entrySet()) {
                CompoundTag partTag = new CompoundTag();
                partTag.putString("name", entry.getKey());
                partTag.put("transform", entry.getValue().serializeNBT());
                list.add(partTag);
            }
            tag.put(PART_TRANSFORMS_TAG, list);
        }
        return tag;
    }

    public void setRenderType(RenderType renderType) {
        this.renderType = renderType;
    }

    public void setPartTransform(String partName, Transform partTransform) {
        partTransforms.put(partName, partTransform);
    }

    public RenderType getRenderType() {
        return renderType;
    }

    public String getStatueEntityName() {
        return statueEntityName;
    }

    public Map<String, Transform> getPartTransforms() {
        return partTransforms;
    }

    public Transform getOverallTransform() {
        return overallTransform;
    }

    public void setOverallTransform(Transform transform) {
        overallTransform = transform;
    }

    public void setStatueEntityName(String name) {
        statueEntityName = name;
    }

    public enum RenderType {
        ENTITY("entity"),
        MODEL("model");

        private static final Map<String, RenderType> NAME_TYPE = new HashMap<>();

        static {
            for (RenderType type : values()) {
                NAME_TYPE.put(type.getName(), type);
            }
        }

        private final String name;

        RenderType(String name) {
            this.name = name;
        }

        public static RenderType byName(String name) {
            return NAME_TYPE.getOrDefault(name, ENTITY);
        }

        public String getName() {
            return name;
        }
    }

    public static class Transform {
        private float offsetX = 0;
        private float offsetY = 0;
        private float offsetZ = 0;
        private float rotationX = 0;
        private float rotationY = 0;
        private float rotationZ = 0;
        private float scale = 1;

        public Transform() {
        }

        public float getOffsetX() {
            return offsetX;
        }

        public void setOffsetX(float offset) {
            offsetX = offset;
        }

        public float getOffsetY() {
            return offsetY;
        }

        public void setOffsetY(float offsetY) {
            this.offsetY = offsetY;
        }

        public float getOffsetZ() {
            return offsetZ;
        }

        public void setOffsetZ(float offsetZ) {
            this.offsetZ = offsetZ;
        }

        public float getRotationX() {
            return rotationX;
        }

        public void setRotationX(float rotationX) {
            this.rotationX = rotationX;
        }

        public float getRotationY() {
            return rotationY;
        }

        public void setRotationY(float rotationY) {
            this.rotationY = rotationY;
        }

        public float getRotationZ() {
            return rotationZ;
        }

        public void setRotationZ(float rotationZ) {
            this.rotationZ = rotationZ;
        }

        public float getScale() {
            return scale;
        }

        public void setScale(float scale) {
            this.scale = scale;
        }

        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            setNonDefaultValue(tag, "offsetX", offsetX, 0);
            setNonDefaultValue(tag, "offsetY", offsetY, 0);
            setNonDefaultValue(tag, "offsetZ", offsetZ, 0);
            setNonDefaultValue(tag, "rotationX", rotationX, 0);
            setNonDefaultValue(tag, "rotationY", rotationY, 0);
            setNonDefaultValue(tag, "rotationZ", rotationZ, 0);
            setNonDefaultValue(tag, "scale", scale, 1);
            return tag;
        }

        private void setNonDefaultValue(CompoundTag tag, String tagName, float value, float defaultValue) {
            if (Math.abs(value - defaultValue) > 0.00001f) {
                tag.putFloat(tagName, value);
            }
        }

        public void deserializeNBT(CompoundTag nbt) {
            offsetX = loadValue(nbt, "offsetX", 0f);
            offsetY = loadValue(nbt, "offsetY", 0f);
            offsetZ = loadValue(nbt, "offsetZ", 0f);
            rotationX = loadValue(nbt, "rotationX", 0f);
            rotationY = loadValue(nbt, "rotationY", 0f);
            rotationZ = loadValue(nbt, "rotationZ", 0f);
            scale = loadValue(nbt, "scale", 1f);
        }

        private float loadValue(CompoundTag nbt, String name, float defaultValue) {
            return nbt.contains(name) ? nbt.getFloat(name) : defaultValue;
        }
    }
}
