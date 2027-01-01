package com.skd.warhost.core.util.parsing;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonWriter;
import com.mojang.logging.LogUtils;
import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.core.util.LegacyItemMapping;
import com.skd.warhost.core.util.RegistryTools;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.StreamSupport;

public class JsonHelper {
    private static final Logger LOG = LogUtils.getLogger();

    public static BlockState getBlockState(JsonObject parent, String elementName) {
        return getBlockState(parent, elementName, Block::defaultBlockState, BlockTools::updateProperty);
    }

    public static BlockState getBlockState(JsonElement json) {
        return BlockTools.getBlockState(getBlockNameAndProperties(json), Block::defaultBlockState, BlockTools::updateProperty);
    }

    public static BlockStateMatcher getBlockStateMatcher(JsonElement stateJson) {
        return BlockTools.getBlockState(getBlockNameAndProperties(stateJson), BlockStateMatcher::new, BlockStateMatcher::addProperty);
    }

    public static BlockStateMatcher getBlockStateMatcher(JsonObject stateJson) {
        return getBlockState(stateJson, BlockStateMatcher::new, BlockStateMatcher::addProperty);
    }

    public static BlockStateMatcher getBlockStateMatcher(JsonObject parent, String elementName) {
        return getBlockState(parent, elementName, BlockStateMatcher::new, BlockStateMatcher::addProperty);
    }

    public static ItemStack getItemStack(JsonElement json) {
        return getItemStack(json, (i, c, m, t, n, originalId, originalMeta) -> {
            ItemStack stack = new ItemStack(i, c);
            CompoundTag data = t == null ? new CompoundTag() : t.copy();
            if (m >= 0) {
                data.putInt(ItemStackMatcher.META_TAG, m);
            }
            CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
            LegacyItemMapping.applyComponents(stack, originalId, originalMeta);
            return stack;
        });
    }

    public static ItemStack getItemStack(JsonObject json, String elementName) {
        if (!GsonHelper.isValidNode(json, elementName)) {
            throw new JsonParseException(getMissingMemberErrorMessage(json, elementName));
        }
        return getItemStack(json.get(elementName));
    }

    private static String getMissingMemberErrorMessage(JsonObject json, String elementName) {
        return "Expected " + elementName + " member in " + json;
    }

    private static <T> T getItemStack(JsonElement element, ItemStackCreator<T> creator) {
        if (element.isJsonPrimitive()) {
            String originalId = element.getAsString();
            LegacyItemMapping.Result mapped = LegacyItemMapping.map(originalId, -1, null);
            return creator.instantiate(RegistryTools.getItem(mapped.id()), 1, mapped.meta(), mapped.tag(), false,
                    originalId, -1);
        }

        JsonObject obj = element.getAsJsonObject();
        String registryName = GsonHelper.getAsString(obj, "name");

        int count = GsonHelper.getAsInt(obj, "count", 1);
        int meta = GsonHelper.getAsInt(obj, "data", -1);
        CompoundTag tagCompound = null;
        if (GsonHelper.isValidNode(obj, "nbt")) {
            try {
                tagCompound = TagParser.parseTag(GsonHelper.getAsString(obj, "nbt"));
            } catch (Exception e) {
                LOG.error("Error reading item stack nbt {}", obj.get("nbt"));
            }
        }

        boolean ignoreNbt = GsonHelper.isValidNode(obj, "ignore_nbt") && GsonHelper.getAsBoolean(obj, "ignore_nbt");

        LegacyItemMapping.Result mapped = LegacyItemMapping.map(registryName, meta, tagCompound);
        Item item = RegistryTools.getItem(mapped.id());
        return creator.instantiate(item, count, mapped.meta(), mapped.tag(), ignoreNbt, registryName, meta);
    }

    public static ItemStackMatcher getItemStackMatcher(JsonElement element) {
        return getItemStack(element, (i, c, m, t, n, originalId, originalMeta) ->
                new ItemStackMatcher.Builder(i).setMeta(m).setTagCompound(t).setIgnoreNbt(n).build());
    }

    public static ItemStackMatcher getItemStackMatcher(JsonObject parent, String elementName) {
        if (!GsonHelper.isValidNode(parent, elementName)) {
            throw new JsonParseException(getMissingMemberErrorMessage(parent, elementName));
        }
        return getItemStackMatcher(parent.get(elementName));
    }

    private static <T> T getBlockState(JsonObject stateJson, Function<Block, T> init, BlockTools.AddPropertyFunction<T> addProperty) {
        return BlockTools.getBlockState(getBlockNameAndProperties(stateJson), init, addProperty);
    }

    private static <T> T getBlockState(JsonObject parent, String elementName, Function<Block, T> init, BlockTools.AddPropertyFunction<T> addProperty) {
        if (!GsonHelper.isValidNode(parent, elementName)) {
            throw new JsonParseException(getMissingMemberErrorMessage(parent, elementName));
        }
        return BlockTools.getBlockState(getBlockNameAndProperties(parent.get(elementName)), init, addProperty);
    }

    private static BlockTools.BlockAndProperties getBlockNameAndProperties(JsonObject stateJson) {
        Map<String, String> properties = new HashMap<>();
        if (GsonHelper.isValidNode(stateJson, "properties")) {
            GsonHelper.getAsJsonObject(stateJson, "properties").entrySet()
                    .forEach(p -> properties.put(p.getKey(), p.getValue().getAsString()));
        }
        return new BlockTools.BlockAndProperties(GsonHelper.getAsString(stateJson, "name"), properties);
    }

    private static BlockTools.BlockAndProperties getBlockNameAndProperties(JsonElement stateElement) {
        if (stateElement.isJsonPrimitive()) {
            return new BlockTools.BlockAndProperties(stateElement.getAsString(), new HashMap<>());
        }
        return getBlockNameAndProperties(stateElement.getAsJsonObject());
    }

    public static Predicate<BlockState> getBlockStateMatcher(JsonObject json, String arrayElement, String individualElement) {
        if (json.has(arrayElement)) {
            JsonArray stateMatchers = GsonHelper.getAsJsonArray(json, arrayElement);
            return new MultiBlockStateMatcher(StreamSupport.stream(stateMatchers.spliterator(), false)
                    .map(e -> getBlockStateMatcher(GsonHelper.convertToJsonObject(e, individualElement)))
                    .toArray(BlockStateMatcher[]::new));
        }
        return getBlockStateMatcher(json, individualElement);
    }

    public static PropertyState<?, ?> getPropertyState(BlockState state, JsonObject parent, String elementName) {
        JsonObject jsonProperty = GsonHelper.getAsJsonObject(parent, elementName);
        if (jsonProperty.entrySet().isEmpty()) {
            throw new JsonParseException("Expected at least one property defined for " + elementName + " in " + parent);
        }
        Map.Entry<String, JsonElement> propJson = jsonProperty.entrySet().iterator().next();
        String propName = propJson.getKey();
        String propValue = propJson.getValue().getAsString();
        return BlockTools.getPropertyState(state.getBlock(), propName, propValue);
    }

    public static PropertyStateMatcher getPropertyStateMatcher(BlockState state, JsonObject parent, String elementName) {
        return new PropertyStateMatcher(getPropertyState(state, parent, elementName));
    }

    public static <K, V> Map<K, V> mapFromJson(JsonObject json, String propertyName, Function<Map.Entry<String, JsonElement>, K> parseKey,
                                               Function<Map.Entry<String, JsonElement>, V> parseValue) {
        return mapFromObjectProperties(GsonHelper.getAsJsonObject(json, propertyName), new HashMap<>(), parseKey, parseValue);
    }

    public static <K, V> Map<K, V> mapFromJson(JsonElement json, Function<Map.Entry<String, JsonElement>, K> parseKey,
                                               Function<Map.Entry<String, JsonElement>, V> parseValue) {
        return mapFromJson(GsonHelper.convertToJsonObject(json, ""), parseKey, parseValue);
    }

    public static <K, V> Map<K, V> mapFromJson(JsonObject json, Function<Map.Entry<String, JsonElement>, K> parseKey,
                                               Function<Map.Entry<String, JsonElement>, V> parseValue) {
        return mapFromObjectProperties(json, new HashMap<>(), parseKey, parseValue);
    }

    public static <K, V> void mapFromJson(JsonObject json, String propertyName, Map<K, V> ret, Function<Map.Entry<String, JsonElement>, K> parseKey,
                                          Function<Map.Entry<String, JsonElement>, V> parseValue) {
        mapFromObjectProperties(GsonHelper.getAsJsonObject(json, propertyName), ret, parseKey, parseValue);
    }

    public static <K, V> Map<K, V> mapFromObjectArray(JsonArray jsonArray, String keyName, String valueName, Function<JsonElement, K> parseKey,
                                                      Function<JsonElement, V> parseValue) {
        Map<K, V> ret = new HashMap<>();
        for (JsonElement element : jsonArray) {
            JsonObject entry = GsonHelper.convertToJsonObject(element, "");
            ret.put(parseKey.apply(entry.get(keyName)), parseValue.apply(entry.get(valueName)));
        }
        return ret;
    }

    private static <K, V> Map<K, V> mapFromObjectProperties(JsonObject jsonObject, Map<K, V> ret, Function<Map.Entry<String, JsonElement>, K> parseKey,
                                                            Function<Map.Entry<String, JsonElement>, V> parseValue) {
        for (Map.Entry<String, JsonElement> pair : jsonObject.entrySet()) {
            ret.put(parseKey.apply(pair), parseValue.apply(pair));
        }
        return ret;
    }

    public static List<ItemStack> getItemStacks(JsonArray stacks) {
        List<ItemStack> ret = new ArrayList<>();
        for (JsonElement stackElement : stacks) {
            ret.add(getItemStack(GsonHelper.convertToJsonObject(stackElement, "itemstack")));
        }
        return ret;
    }

    public static <V> Set<V> setFromJson(JsonElement element, Function<JsonElement, V> getElement) {
        return setFromJson(GsonHelper.convertToJsonArray(element, ""), getElement);
    }

    private static <V> Set<V> setFromJson(JsonArray array, Function<JsonElement, V> getElement) {
        Set<V> ret = new HashSet<>();
        for (JsonElement element : array) {
            ret.add(getElement.apply(element));
        }
        return ret;
    }

    public static void saveJsonFile(JsonObject parent, File file) {
        if (file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
        try {
            File parentFile = file.getParentFile();
            if (parentFile != null && !parentFile.exists() && !parentFile.mkdirs()) {
                LOG.error("Unable to create folders for file : {}", file.getAbsolutePath());
            }
            if (!file.createNewFile()) {
                LOG.error("Unable to create new file : {}", file.getAbsolutePath());
            }
        } catch (IOException e) {
            LOG.error("Error creating file", e);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardOpenOption.WRITE, StandardOpenOption.CREATE);
             JsonWriter jsonWriter = new JsonWriter(writer)) {
            jsonWriter.setIndent("    ");
            Streams.write(parent, jsonWriter);
        } catch (IOException e) {
            LOG.error("Error saving Json file", e);
        }
    }

    private interface ItemStackCreator<R> {
        R instantiate(Item item, int count, int meta, @Nullable CompoundTag tagCompound, boolean ignoreNbt,
                      String originalId, int originalMeta);
    }

    private JsonHelper() {
    }
}
