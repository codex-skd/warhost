package com.skd.warhost.core.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

public class NBTHelper {
    private NBTHelper() {
    }

    public static BlockState getBlockState(CompoundTag blockStateTag) {
        String name = blockStateTag.getString("blockName");
        ResourceLocation key = ResourceLocation.tryParse(name);
        Block block = key == null ? net.minecraft.world.level.block.Blocks.AIR : BuiltInRegistries.BLOCK.get(key);
        BlockState state = block.defaultBlockState();
        CompoundTag propertiesTag = blockStateTag.getCompound("properties");
        for (String propName : propertiesTag.getAllKeys()) {
            if (propertiesTag.contains(propName, Tag.TAG_STRING)) {
                state = applyProperty(state, propName, propertiesTag.getString(propName));
            }
        }
        return state;
    }

    @SuppressWarnings("rawtypes")
    private static BlockState applyProperty(BlockState state, String name, String value) {
        Property property = state.getBlock().getStateDefinition().getProperty(name);
        if (property == null) {
            return state;
        }
        Optional<?> optional = property.getValue(value);
        return optional.isEmpty() ? state : setPropertyUnchecked(state, property, (Comparable<?>) optional.get());
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> BlockState setPropertyUnchecked(BlockState state, Property<?> property, Comparable<?> value) {
        return state.setValue((Property<T>) property, (T) value);
    }

    public static CompoundTag getBlockStateTag(BlockState state) {
        CompoundTag ret = new CompoundTag();
        ret.putString("blockName", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
        if (!state.getValues().isEmpty()) {
            CompoundTag propertiesTag = new CompoundTag();
            for (Map.Entry<Property<?>, Comparable<?>> property : state.getValues().entrySet()) {
                propertiesTag.putString(property.getKey().getName(), serializeValue(property.getKey(), property.getValue()));
            }
            ret.put("properties", propertiesTag);
        }
        return ret;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static String serializeValue(Property property, Comparable<?> value) {
        return property.getName(value);
    }

    public static <T> Set<T> getSet(ListTag tagList, Function<Tag, T> getElement) {
        Set<T> ret = new HashSet<>();
        for (Tag tag : tagList) {
            ret.add(getElement.apply(tag));
        }
        return ret;
    }

    public static <T> List<T> getList(ListTag tagList, Function<Tag, T> getElement) {
        ArrayList<T> ret = new ArrayList<>();
        for (Tag tag : tagList) {
            ret.add(getElement.apply(tag));
        }
        return ret;
    }

    public static Set<String> getStringSet(ListTag tagList) {
        return getSet(tagList, tag -> tag instanceof StringTag stringTag ? stringTag.getAsString() : "");
    }

    public static <T> ListTag getTagList(Collection<T> collection, Function<T, Tag> serializeElement) {
        ListTag ret = new ListTag();
        collection.forEach(element -> ret.add(serializeElement.apply(element)));
        return ret;
    }

    public static ListTag getNBTStringList(Collection<String> strings) {
        ListTag ret = new ListTag();
        strings.forEach(str -> ret.add(StringTag.valueOf(str)));
        return ret;
    }

    public static ListTag getNBTUniqueIdList(Collection<UUID> uuids) {
        ListTag ret = new ListTag();
        uuids.forEach(uuid -> ret.add(new NBTBuilder().setUniqueId("uuid", uuid).build()));
        return ret;
    }

    public static Set<UUID> getUniqueIdSet(Tag tag) {
        return getSet(getTagList(tag, Tag.TAG_COMPOUND), element -> ((CompoundTag) element).getUUID("uuid"));
    }

    private static ListTag getTagList(Tag tag, int type) {
        if (tag instanceof ListTag listTag) {
            if (!listTag.isEmpty() && listTag.getElementType() != type) {
                return new ListTag();
            }
            return listTag;
        }
        return new ListTag();
    }

    public static final Collector<Tag, ListTag, ListTag> NBTLIST_COLLECTOR =
            Collector.of(ListTag::new, ListTag::add, (l1, l2) -> {
                l2.forEach(l1::add);
                return l1;
            });

    public static CompoundTag writeBlockPosToNBT(CompoundTag tag, BlockPos pos) {
        tag.putInt("x", pos.getX());
        tag.putInt("y", pos.getY());
        tag.putInt("z", pos.getZ());
        return tag;
    }

    public static BlockPos readBlockPosFromNBT(CompoundTag tag) {
        return new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
    }

    public static <K, V> Map<K, V> getMap(ListTag list, Function<CompoundTag, K> getKey, Function<CompoundTag, V> getValue) {
        Map<K, V> ret = new HashMap<>();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            ret.put(getKey.apply(tag), getValue.apply(tag));
        }
        return ret;
    }

    public static <K, V> ListTag mapToCompoundList(Map<K, V> map, BiConsumer<CompoundTag, K> setKeyTag, BiConsumer<CompoundTag, V> setValueTag) {
        ListTag list = new ListTag();
        for (Map.Entry<K, V> entry : map.entrySet()) {
            CompoundTag nbtEntry = new CompoundTag();
            setKeyTag.accept(nbtEntry, entry.getKey());
            setValueTag.accept(nbtEntry, entry.getValue());
            list.add(nbtEntry);
        }
        return list;
    }

    public static void writeSerializablesTo(CompoundTag tag, String key, List<? extends INBTSerializable<CompoundTag>> elements, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (INBTSerializable<CompoundTag> serializable : elements) {
            list.add(serializable.serializeNBT(provider));
        }
        tag.put(key, list);
    }

    public static <T extends INBTSerializable<CompoundTag>> List<T> deserializeListFrom(CompoundTag tag, String key, Supplier<T> supplier, HolderLookup.Provider provider) {
        ListTag tags = tag.getList(key, Tag.TAG_COMPOUND);
        ArrayList<T> list = new ArrayList<>();
        for (int i = 0; i < tags.size(); i++) {
            T element = supplier.get();
            element.deserializeNBT(provider, tags.getCompound(i));
            list.add(element);
        }
        return list;
    }
}
