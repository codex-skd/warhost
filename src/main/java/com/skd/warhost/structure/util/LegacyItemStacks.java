package com.skd.warhost.structure.util;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import org.slf4j.Logger;

import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public final class LegacyItemStacks {
    private static final Logger LOGGER = LogUtils.getLogger();

    
    private static final int LEGACY_DATA_VERSION = 1343;

    private static final String ID = "id";
    private static final String COUNT = "Count";
    private static final String COUNT_CURRENT = "count";
    private static final String FLUID_AMOUNT_KEY = "amount";
    private static final String DAMAGE = "Damage";
    private static final String TAG = "tag";
    private static final String SPAWN_DATA = "spawnData";
    private static final String VEHICLE_TYPE = "vehType";
    private static final String BACKPACK_SIZE = "backpackSize";
    private static final String VEHICLE_SPAWNER_ID = "ancientwarfarevehicle:spawner";
    private static final String BACKPACK_ID = "ancientwarfare:backpack";

    
    private static final Set<String> SUBSTITUTE_TAG_KEYS =
            Set.of("display", "ench", "StoredEnchantments", "RepairCost");

    private static final String ENCH = "ench";
    private static final String STORED_ENCHANTMENTS = "StoredEnchantments";
    private static final String COMPONENTS = "components";
    private static final String ENCHANTMENTS_COMPONENT = "minecraft:enchantments";
    private static final String STORED_ENCHANTMENTS_COMPONENT = "minecraft:stored_enchantments";
    private static final String LEVELS = "levels";

    private static final String RUSTIC_FLUID_BOTTLE_ID = "rustic_hearth:fluid_bottle";
    private static final String RUSTIC_ELIXIR_ID = "rustic_hearth:elixir";
    private static final String RUSTIC_FLUID_COMPONENT = "rustic_hearth:fluid";
    private static final String RUSTIC_BOOZE_QUALITY_COMPONENT = "rustic_hearth:booze_quality";
    private static final String CUSTOM_DATA_COMPONENT = "minecraft:custom_data";
    private static final String FLUID = "Fluid";
    private static final String FLUID_NAME = "FluidName";
    private static final String FLUID_AMOUNT = "Amount";
    private static final String FLUID_TAG = "Tag";
    private static final String QUALITY = "Quality";
    private static final int DEFAULT_FLUID_AMOUNT = 1000;
    private static final String ELIXIR_EFFECTS = "ElixirEffects";
    private static final String EFFECT = "Effect";
    private static final String EFFECT_DURATION = "Duration";
    private static final String EFFECT_AMPLIFIER = "Amplifier";
    private static final String CUSTOM_EFFECTS = "custom_effects";
    private static final String EFFECT_DURATION_KEY = "duration";
    private static final String EFFECT_AMPLIFIER_KEY = "amplifier";
    private static final String RUSTIC_NAMESPACE = "rustic";
    private static final String RUSTIC_HEARTH_NAMESPACE = "rustic_hearth";

    
    private static final Map<String, String> RUSTIC_FLUID_NAMES = Map.ofEntries(
            Map.entry("ale", "ale"),
            Map.entry("cider", "cider"),
            Map.entry("mead", "mead"),
            Map.entry("wine", "wine"),
            Map.entry("ambrosia", "ambrosia"),
            Map.entry("honey", "honey"),
            Map.entry("ironwine", "iron_wine"),
            Map.entry("iron_wine", "iron_wine"),
            Map.entry("wildberrywine", "wildberry_wine"),
            Map.entry("wildberry_wine", "wildberry_wine"),
            Map.entry("grapejuice", "grape_juice"),
            Map.entry("grape_juice", "grape_juice"),
            Map.entry("applejuice", "apple_juice"),
            Map.entry("apple_juice", "apple_juice"),
            Map.entry("wildberryjuice", "wildberry_juice"),
            Map.entry("wildberry_juice", "wildberry_juice"),
            Map.entry("ironberryjuice", "ironberry_juice"),
            Map.entry("ironberry_juice", "ironberry_juice"),
            Map.entry("goldenapplejuice", "golden_apple_juice"),
            Map.entry("golden_apple_juice", "golden_apple_juice"),
            Map.entry("oliveoil", "olive_oil"),
            Map.entry("olive_oil", "olive_oil"),
            Map.entry("alewort", "ale_wort"),
            Map.entry("ale_wort", "ale_wort"),
            Map.entry("vantaoil", "vanta_oil"),
            Map.entry("vanta_oil", "vanta_oil"));

    
    private static final Map<String, String> RUSTIC_EFFECT_NAMES = Map.ofEntries(
            Map.entry("ironskin", "iron_skin"),
            Map.entry("iron_skin", "iron_skin"),
            Map.entry("feather", "feather"),
            Map.entry("blazingtrail", "blazing_trail"),
            Map.entry("blazing_trail", "blazing_trail"),
            Map.entry("shame", "shame"),
            Map.entry("fullmetal", "fullmetal"),
            Map.entry("firepower", "fire_power"),
            Map.entry("fire_power", "fire_power"),
            Map.entry("full", "full"),
            Map.entry("magicresistance", "magic_resistance"),
            Map.entry("magic_resistance", "magic_resistance"),
            Map.entry("witherward", "wither_ward"),
            Map.entry("wither_ward", "wither_ward"),
            Map.entry("undying", "undying"),
            Map.entry("tipsy", "tipsy"));

    private static final String BLOCK_ENTITY_TAG = "BlockEntityTag";
    private static final String PATTERNS = "Patterns";
    private static final String PATTERN = "Pattern";
    private static final String WRITTEN_BOOK_CONTENT_COMPONENT = "minecraft:written_book_content";
    private static final String PAGES = "pages";
    private static final String RAW = "raw";
    private static final String AUTHOR = "author";
    private static final String TITLE = "title";
    private static final String DEFAULT_AUTHOR = "Warhost";
    private static final String DEFAULT_TITLE = "Written Book";
    private static final String POTION_CONTENTS_COMPONENT = "minecraft:potion_contents";
    private static final String POTION = "potion";
    private static final String ATTRIBUTE_MODIFIERS_COMPONENT = "minecraft:attribute_modifiers";
    private static final String MODIFIERS = "modifiers";
    private static final String TYPE = "type";
    private static final String BANNER_PATTERNS_COMPONENT = "minecraft:banner_patterns";
    private static final String REACH_DISTANCE = "generic.reachDistance";
    private static final String BLOCK_INTERACTION_RANGE = "minecraft:player.block_interaction_range";

    
    private static final Set<Integer> VANILLA_LEGACY_ENCHANTMENT_IDS = Set.of(
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
            16, 17, 18, 19, 20, 21, 22,
            32, 33, 34, 35,
            48, 49, 50, 51,
            61, 62, 70, 71);

    
    private static final Set<String> FIXED_POSITION_LISTS = Set.of("ArmorItems", "HandItems", "Inventory");

    private static final int CACHE_LIMIT = 50000;

    private static final LongAdder CONVERTED = new LongAdder();
    private static final Map<String, LongAdder> REMAPPED_BY_NAMESPACE = new ConcurrentHashMap<>();
    private static final Map<String, LongAdder> SUBSTITUTED_BY_NAMESPACE = new ConcurrentHashMap<>();
    private static final Map<String, LongAdder> REMOVED_BY_NAMESPACE = new ConcurrentHashMap<>();
    private static final Map<String, LongAdder> DROPPED_BY_NAMESPACE = new ConcurrentHashMap<>();
    private static final Map<String, LongAdder> DROPPED_BY_ID = new ConcurrentHashMap<>();
    private static final Map<String, LongAdder> REMOVED_ENCHANTMENTS_BY_ID = new ConcurrentHashMap<>();
    private static final Map<String, LongAdder> DROPPED_CONTENTS_BY_ID = new ConcurrentHashMap<>();
    private static final Set<String> MISSING_SUBSTITUTE_TARGETS = ConcurrentHashMap.newKeySet();
    private static final Set<String> UNKNOWN_RUSTIC_CONTENTS = ConcurrentHashMap.newKeySet();
    
    private static final Map<String, Optional<CompoundTag>> CACHE = new ConcurrentHashMap<>();

    
    public static boolean isLegacyStack(@Nullable CompoundTag tag) {
        return tag != null
                && tag.contains(ID, Tag.TAG_STRING)
                && tag.contains(COUNT, Tag.TAG_ANY_NUMERIC)
                && !tag.contains(COUNT_CURRENT);
    }

    
    public static Optional<CompoundTag> upgradeStack(@Nullable CompoundTag legacy, HolderLookup.Provider registries) {
        if (!isLegacyStack(legacy)) {
            return Optional.ofNullable(legacy).map(CompoundTag::copy);
        }
        CompoundTag source = legacy.copy();
        String originalId = source.getString(ID);
        applyLegacyItemMetadata(source, originalId);
        String namespace = namespaceOf(originalId);
        String remappedId = remapId(originalId, source);
        if (!remappedId.equals(originalId) && isRegisteredItem(remappedId, registries)) {
            source.putString(ID, remappedId);
            increment(REMAPPED_BY_NAMESPACE, namespace);
        }

        String effectiveId = source.getString(ID);
        if (!isRegisteredItem(effectiveId, registries)) {
            ResourceLocation effectiveKey = ResourceLocation.tryParse(effectiveId);
            String target = effectiveKey == null ? null : ItemEquivalences.substitute(effectiveKey);
            if (ItemEquivalences.REMOVE.equals(target)) {
                increment(REMOVED_BY_NAMESPACE, namespaceOf(effectiveId));
                return Optional.empty();
            }
            if (target != null) {
                if (isRegisteredItem(target, registries)) {
                    applySubstitute(source, target);
                    increment(SUBSTITUTED_BY_NAMESPACE, namespaceOf(effectiveId));
                } else if (MISSING_SUBSTITUTE_TARGETS.add(effectiveId + " -> " + target)) {
                    LOGGER.warn("Item substitute target {} for {} is not registered; dropping the stack",
                            target, effectiveId);
                }
            }
        }

        dropUnsupportedEnchantments(source, registries);
        dropUnsupportedBannerPatterns(source);

        String cacheKey = source.toString();
        Optional<CompoundTag> cached = CACHE.get(cacheKey);
        if (cached != null) {
            if (cached.isEmpty()) {
                return dropStack(originalId, source);
            }
            CONVERTED.increment();
            return cached.map(CompoundTag::copy);
        }

        Tag fixed;
        try {
            int currentVersion = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
            Dynamic<Tag> dynamic = DataFixers.getDataFixer().update(References.ITEM_STACK,
                    new Dynamic<>(NbtOps.INSTANCE, source), LEGACY_DATA_VERSION, currentVersion);
            fixed = dynamic.getValue();
        } catch (Exception e) {
            LOGGER.debug("DataFixer failed for legacy stack {}: {}", originalId, e.toString());
            CACHE.put(cacheKey, Optional.empty());
            return dropStack(originalId, source);
        }
        if (!(fixed instanceof CompoundTag upgraded) || !upgraded.contains(ID, Tag.TAG_STRING)) {
            CACHE.put(cacheKey, Optional.empty());
            return dropStack(originalId, source);
        }
        String fixedId = upgraded.getString(ID);
        if (!isRegisteredItem(fixedId, registries)) {
            CACHE.put(cacheKey, Optional.empty());
            return dropStack(originalId, upgraded);
        }
        sanitizeEnchantmentComponents(upgraded, registries);
        sanitizeItemComponents(upgraded, registries);
        convertRusticContents(source, upgraded, registries);
        trimCache();
        CACHE.put(cacheKey, Optional.of(upgraded.copy()));
        CONVERTED.increment();
        return Optional.of(upgraded);
    }

    
    @Nullable
    public static Tag upgradeTree(@Nullable Tag tag, HolderLookup.Provider registries) {
        return upgradeTree(tag, registries, "");
    }

    @Nullable
    private static Tag upgradeTree(@Nullable Tag tag, HolderLookup.Provider registries, String key) {
        if (tag == null) {
            return null;
        }
        if (tag instanceof CompoundTag compound) {
            if (isLegacyStack(compound)) {
                return upgradeStack(compound, registries).orElse(null);
            }
            CompoundTag result = new CompoundTag();
            for (String childKey : compound.getAllKeys()) {
                Tag child = compound.get(childKey);
                if (child == null) {
                    continue;
                }
                Tag upgraded = upgradeTree(child, registries, childKey);
                if (upgraded != null) {
                    result.put(childKey, upgraded);
                }
            }
            return result;
        }
        if (tag instanceof ListTag list) {
            ListTag result = new ListTag();
            for (Tag child : list) {
                Tag upgraded = upgradeTree(child, registries, key);
                if (upgraded != null) {
                    result.add(upgraded);
                } else if (FIXED_POSITION_LISTS.contains(key)) {
                    result.add(new CompoundTag());
                }
            }
            return result;
        }
        return tag.copy();
    }

    
    @Nullable
    public static CompoundTag upgradeCompound(@Nullable CompoundTag tag, HolderLookup.Provider registries) {
        if (tag == null) {
            return null;
        }
        Tag upgraded = upgradeTree(tag, registries);
        return upgraded instanceof CompoundTag compound ? compound : null;
    }

    
    private static Optional<CompoundTag> dropStack(String legacyId, CompoundTag converted) {
        increment(DROPPED_BY_NAMESPACE, namespaceOf(legacyId));
        increment(DROPPED_BY_ID, legacyId);
        return Optional.empty();
    }

    private static void applySubstitute(CompoundTag source, String target) {
        source.putString(ID, target);
        source.remove(DAMAGE);
        if (source.contains(TAG, Tag.TAG_COMPOUND)) {
            CompoundTag tag = source.getCompound(TAG);
            CompoundTag kept = new CompoundTag();
            for (String key : tag.getAllKeys()) {
                if (SUBSTITUTE_TAG_KEYS.contains(key)) {
                    kept.put(key, tag.get(key));
                }
            }
            if (kept.isEmpty()) {
                source.remove(TAG);
            } else {
                source.put(TAG, kept);
            }
        }
    }

    /**
     * Copies the 1.12 damage-based metadata of AW items into their custom data before the DataFixer
     * drops Damage. The original id is used on purpose: the stack is renamed to warhost: afterwards.
     */
    private static void applyLegacyItemMetadata(CompoundTag source, String originalId) {
        if (!source.contains(DAMAGE, Tag.TAG_ANY_NUMERIC)) {
            return;
        }
        int damage = source.getInt(DAMAGE);
        if (VEHICLE_SPAWNER_ID.equals(originalId)) {
            CompoundTag tag = source.contains(TAG, Tag.TAG_COMPOUND) ? source.getCompound(TAG) : new CompoundTag();
            CompoundTag spawnData = tag.contains(SPAWN_DATA, Tag.TAG_COMPOUND)
                    ? tag.getCompound(SPAWN_DATA) : new CompoundTag();
            if (!spawnData.contains(VEHICLE_TYPE, Tag.TAG_ANY_NUMERIC)) {
                spawnData.putInt(VEHICLE_TYPE, damage);
            }
            tag.put(SPAWN_DATA, spawnData);
            source.put(TAG, tag);
        } else if (BACKPACK_ID.equals(originalId)) {
            CompoundTag tag = source.contains(TAG, Tag.TAG_COMPOUND) ? source.getCompound(TAG) : new CompoundTag();
            tag.putInt(BACKPACK_SIZE, Math.max(0, Math.min(3, damage)));
            source.put(TAG, tag);
        }
    }

    private static void dropUnsupportedEnchantments(CompoundTag source, HolderLookup.Provider registries) {
        if (!source.contains(TAG, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag tag = source.getCompound(TAG);
        filterEnchantmentList(tag, ENCH, registries);
        filterEnchantmentList(tag, STORED_ENCHANTMENTS, registries);
        if (tag.isEmpty()) {
            source.remove(TAG);
        }
    }

    private static void filterEnchantmentList(CompoundTag tag, String key, HolderLookup.Provider registries) {
        if (!tag.contains(key, Tag.TAG_LIST)) {
            return;
        }
        ListTag list = tag.getList(key, Tag.TAG_COMPOUND);
        ListTag kept = new ListTag();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (isSupportedLegacyEnchantment(entry, registries)) {
                kept.add(entry);
            } else {
                increment(REMOVED_ENCHANTMENTS_BY_ID, legacyEnchantmentId(entry));
            }
        }
        if (kept.isEmpty()) {
            tag.remove(key);
        } else {
            tag.put(key, kept);
        }
    }

    private static boolean isSupportedLegacyEnchantment(CompoundTag entry, HolderLookup.Provider registries) {
        Tag idTag = entry.get("id");
        if (idTag == null) {
            return false;
        }
        if (idTag.getId() == Tag.TAG_SHORT || idTag.getId() == Tag.TAG_INT) {
            return VANILLA_LEGACY_ENCHANTMENT_IDS.contains(((NumericTag) idTag).getAsInt());
        }
        if (idTag.getId() == Tag.TAG_STRING) {
            return isRegisteredEnchantment(idTag.getAsString(), registries);
        }
        return false;
    }

    private static String legacyEnchantmentId(CompoundTag entry) {
        Tag idTag = entry.get("id");
        if (idTag == null) {
            return "unknown";
        }
        if (idTag.getId() == Tag.TAG_SHORT || idTag.getId() == Tag.TAG_INT) {
            return String.valueOf(((NumericTag) idTag).getAsInt());
        }
        return idTag.getAsString();
    }

    private static boolean isRegisteredEnchantment(String id, HolderLookup.Provider registries) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location != null && registries.lookupOrThrow(Registries.ENCHANTMENT)
                .get(net.minecraft.resources.ResourceKey.create(Registries.ENCHANTMENT, location)).isPresent();
    }

    private static void sanitizeEnchantmentComponents(CompoundTag upgraded, HolderLookup.Provider registries) {
        if (!upgraded.contains(COMPONENTS, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag components = upgraded.getCompound(COMPONENTS);
        for (String componentKey : List.of(ENCHANTMENTS_COMPONENT, STORED_ENCHANTMENTS_COMPONENT)) {
            if (!components.contains(componentKey, Tag.TAG_COMPOUND)) {
                continue;
            }
            CompoundTag component = components.getCompound(componentKey);
            if (!component.contains(LEVELS, Tag.TAG_COMPOUND)) {
                continue;
            }
            CompoundTag levels = component.getCompound(LEVELS);
            List<String> unsupported = new ArrayList<>();
            for (String enchantment : levels.getAllKeys()) {
                if (enchantment == null || !isRegisteredEnchantment(enchantment, registries)) {
                    unsupported.add(enchantment);
                }
            }
            for (String enchantment : unsupported) {
                levels.remove(enchantment);
            }
            if (levels.isEmpty()) {
                components.remove(componentKey);
            }
        }
        if (components.isEmpty()) {
            upgraded.remove(COMPONENTS);
        }
    }

    private static void sanitizeItemComponents(CompoundTag upgraded, HolderLookup.Provider registries) {
        if (!upgraded.contains(COMPONENTS, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag components = upgraded.getCompound(COMPONENTS);
        sanitizeWrittenBookContent(components);
        dropUnsupportedPotionContents(components, registries);
        sanitizeAttributeModifiers(components, registries);
        sanitizeBannerPatterns(components, registries);
        if (components.isEmpty()) {
            upgraded.remove(COMPONENTS);
        }
    }

    private static void sanitizeWrittenBookContent(CompoundTag components) {
        if (!components.contains(WRITTEN_BOOK_CONTENT_COMPONENT, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag content = components.getCompound(WRITTEN_BOOK_CONTENT_COMPONENT);
        if (content.getString(AUTHOR).isBlank()) {
            content.putString(AUTHOR, DEFAULT_AUTHOR);
        }
        if (!content.contains(TITLE, Tag.TAG_COMPOUND)) {
            CompoundTag title = new CompoundTag();
            title.putString(RAW, DEFAULT_TITLE);
            content.put(TITLE, title);
        }
        sanitizeTextJson(content);
    }

    private static void sanitizeTextJson(Tag tag) {
        if (tag instanceof CompoundTag compound) {
            if ("reset".equalsIgnoreCase(compound.getString("color"))) {
                compound.remove("color");
            }
            if (compound.contains(RAW, Tag.TAG_STRING)) {
                compound.putString(RAW, stripResetColor(compound.getString(RAW)));
            }
            for (String key : compound.getAllKeys()) {
                Tag child = compound.get(key);
                if (child != null) {
                    sanitizeTextJson(child);
                }
            }
        } else if (tag instanceof ListTag list) {
            for (Tag child : list) {
                sanitizeTextJson(child);
            }
        }
    }

    private static String stripResetColor(String json) {
        if (json.indexOf("reset") < 0) {
            return json;
        }
        return json.replaceAll(",\\s*\"color\"\\s*:\\s*\"reset\"", "")
                .replaceAll("\"color\"\\s*:\\s*\"reset\"\\s*,", "")
                .replaceAll("\"color\"\\s*:\\s*\"reset\"", "");
    }

    private static void dropUnsupportedPotionContents(CompoundTag components, HolderLookup.Provider registries) {
        if (!components.contains(POTION_CONTENTS_COMPONENT, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag contents = components.getCompound(POTION_CONTENTS_COMPONENT);
        if (!contents.contains(POTION, Tag.TAG_STRING)) {
            return;
        }
        ResourceLocation potion = ResourceLocation.tryParse(contents.getString(POTION));
        if (potion == null || registries.lookupOrThrow(Registries.POTION)
                .get(net.minecraft.resources.ResourceKey.create(Registries.POTION, potion)).isEmpty()) {
            components.remove(POTION_CONTENTS_COMPONENT);
        }
    }

    private static void sanitizeAttributeModifiers(CompoundTag components, HolderLookup.Provider registries) {
        if (!components.contains(ATTRIBUTE_MODIFIERS_COMPONENT, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag attributeModifiers = components.getCompound(ATTRIBUTE_MODIFIERS_COMPONENT);
        if (!attributeModifiers.contains(MODIFIERS, Tag.TAG_LIST)) {
            return;
        }
        ListTag modifiers = attributeModifiers.getList(MODIFIERS, Tag.TAG_COMPOUND);
        ListTag kept = new ListTag();
        for (int i = 0; i < modifiers.size(); i++) {
            CompoundTag modifier = modifiers.getCompound(i);
            String type = modifier.getString(TYPE);
            if (REACH_DISTANCE.equals(type)) {
                modifier.putString(TYPE, BLOCK_INTERACTION_RANGE);
                type = BLOCK_INTERACTION_RANGE;
            }
            if (isRegisteredAttribute(type, registries)) {
                kept.add(modifier);
            } else {
                LOGGER.debug("Dropping unsupported attribute modifier type {}", type);
            }
        }
        if (kept.isEmpty()) {
            components.remove(ATTRIBUTE_MODIFIERS_COMPONENT);
        } else {
            attributeModifiers.put(MODIFIERS, kept);
        }
    }

    private static boolean isRegisteredAttribute(String id, HolderLookup.Provider registries) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location != null && registries.lookupOrThrow(Registries.ATTRIBUTE)
                .get(net.minecraft.resources.ResourceKey.create(Registries.ATTRIBUTE, location)).isPresent();
    }

    private static void sanitizeBannerPatterns(CompoundTag components, HolderLookup.Provider registries) {
        if (!components.contains(BANNER_PATTERNS_COMPONENT, Tag.TAG_LIST)) {
            return;
        }
        ListTag layers = components.getList(BANNER_PATTERNS_COMPONENT, Tag.TAG_COMPOUND);
        ListTag kept = new ListTag();
        for (int i = 0; i < layers.size(); i++) {
            CompoundTag layer = layers.getCompound(i);
            ResourceLocation pattern = ResourceLocation.tryParse(layer.getString(PATTERN));
            if (pattern != null && registries.lookupOrThrow(Registries.BANNER_PATTERN)
                    .get(net.minecraft.resources.ResourceKey.create(Registries.BANNER_PATTERN, pattern))
                    .isPresent()) {
                kept.add(layer);
            } else {
                LOGGER.debug("Dropping unsupported banner pattern {}", layer.getString(PATTERN));
            }
        }
        if (kept.isEmpty()) {
            components.remove(BANNER_PATTERNS_COMPONENT);
        } else {
            components.put(BANNER_PATTERNS_COMPONENT, kept);
        }
    }

    /**
     * Converts the 1.12 NBT of Rustic's fluid bottles and elixirs into the Rustic Hearth 1.21 data
     * components. Only raw ids are used, Rustic Hearth classes are never referenced.
     */
    private static void convertRusticContents(CompoundTag source, CompoundTag upgraded,
                                              HolderLookup.Provider registries) {
        String itemId = upgraded.getString(ID);
        boolean fluidBottle = RUSTIC_FLUID_BOTTLE_ID.equals(itemId);
        if (!fluidBottle && !RUSTIC_ELIXIR_ID.equals(itemId)) {
            return;
        }
        if (!source.contains(TAG, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag legacyTag = source.getCompound(TAG);
        if (fluidBottle) {
            CompoundTag fluid = convertRusticFluid(legacyTag, itemId, registries);
            if (fluid != null) {
                putComponent(upgraded, RUSTIC_FLUID_COMPONENT, fluid);
                removeCustomDataKeys(upgraded, FLUID);
            }
        } else if (legacyTag.contains(ELIXIR_EFFECTS, Tag.TAG_LIST)) {
            ListTag effects = convertRusticElixirEffects(
                    legacyTag.getList(ELIXIR_EFFECTS, Tag.TAG_COMPOUND), itemId, registries);
            if (!effects.isEmpty()) {
                CompoundTag contents = new CompoundTag();
                contents.put(CUSTOM_EFFECTS, effects);
                putComponent(upgraded, POTION_CONTENTS_COMPONENT, contents);
                removeCustomDataKeys(upgraded, ELIXIR_EFFECTS);
            }
        }
    }

    @Nullable
    private static CompoundTag convertRusticFluid(CompoundTag legacyTag, String itemId,
                                                  HolderLookup.Provider registries) {
        if (!legacyTag.contains(FLUID, Tag.TAG_COMPOUND)) {
            return null;
        }
        CompoundTag legacyFluid = legacyTag.getCompound(FLUID);
        String legacyName = legacyFluid.getString(FLUID_NAME);
        String path = RUSTIC_FLUID_NAMES.get(legacyName);
        String fluidId = path == null ? null : RUSTIC_HEARTH_NAMESPACE + ":" + path;
        if (fluidId == null || !isRegisteredFluid(fluidId, registries)) {
            warnUnknownRusticContents(itemId + ":fluid:" + legacyName,
                    "Dropping unknown legacy fluid {} of {}; keeping the item without contents",
                    legacyName, itemId);
            increment(DROPPED_CONTENTS_BY_ID, itemId);
            return null;
        }
        int amount = legacyFluid.contains(FLUID_AMOUNT, Tag.TAG_ANY_NUMERIC)
                ? legacyFluid.getInt(FLUID_AMOUNT) : DEFAULT_FLUID_AMOUNT;
        CompoundTag fluid = new CompoundTag();
        fluid.putString(ID, fluidId);
        fluid.putInt(FLUID_AMOUNT_KEY, Math.max(amount, 1));

        CompoundTag legacyData = legacyFluid.getCompound(FLUID_TAG);
        if (legacyData.contains(QUALITY, Tag.TAG_ANY_NUMERIC)) {
            float quality = Math.max(0F, Math.min(1F, legacyData.getFloat(QUALITY)));
            CompoundTag components = new CompoundTag();
            components.putFloat(RUSTIC_BOOZE_QUALITY_COMPONENT, quality);
            fluid.put(COMPONENTS, components);
        }
        return fluid;
    }

    private static ListTag convertRusticElixirEffects(ListTag legacyEffects, String itemId,
                                                      HolderLookup.Provider registries) {
        ListTag effects = new ListTag();
        for (int i = 0; i < legacyEffects.size(); i++) {
            CompoundTag legacyEffect = legacyEffects.getCompound(i);
            String legacyId = legacyEffect.getString(EFFECT);
            String effectId = remapRusticEffectId(legacyId);
            if (effectId == null || !isRegisteredEffect(effectId, registries)) {
                warnUnknownRusticContents(itemId + ":effect:" + legacyId,
                        "Dropping unknown legacy elixir effect {} of {}",
                        legacyId, itemId);
                increment(DROPPED_CONTENTS_BY_ID, itemId);
                continue;
            }
            CompoundTag effect = new CompoundTag();
            effect.putString(ID, effectId);
            effect.putInt(EFFECT_DURATION_KEY, legacyEffect.contains(EFFECT_DURATION, Tag.TAG_ANY_NUMERIC)
                    ? legacyEffect.getInt(EFFECT_DURATION) : 0);
            effect.putInt(EFFECT_AMPLIFIER_KEY, legacyEffect.contains(EFFECT_AMPLIFIER, Tag.TAG_ANY_NUMERIC)
                    ? legacyEffect.getInt(EFFECT_AMPLIFIER) : 0);
            effects.add(effect);
        }
        return effects;
    }

    @Nullable
    private static String remapRusticEffectId(@Nullable String legacyId) {
        if (legacyId == null || legacyId.isEmpty()) {
            return null;
        }
        int separator = legacyId.indexOf(':');
        String namespace = separator < 0 ? "minecraft" : legacyId.substring(0, separator);
        String path = separator < 0 ? legacyId : legacyId.substring(separator + 1);
        if (path.isEmpty()) {
            return null;
        }
        if (RUSTIC_NAMESPACE.equals(namespace)) {
            return RUSTIC_HEARTH_NAMESPACE + ":" + RUSTIC_EFFECT_NAMES.getOrDefault(path, path);
        }
        return legacyId;
    }

    private static void putComponent(CompoundTag stack, String componentId, CompoundTag value) {
        CompoundTag components = stack.contains(COMPONENTS, Tag.TAG_COMPOUND)
                ? stack.getCompound(COMPONENTS) : new CompoundTag();
        components.put(componentId, value);
        stack.put(COMPONENTS, components);
    }

    private static void removeCustomDataKeys(CompoundTag stack, String key) {
        if (!stack.contains(COMPONENTS, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag components = stack.getCompound(COMPONENTS);
        if (!components.contains(CUSTOM_DATA_COMPONENT, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag customData = components.getCompound(CUSTOM_DATA_COMPONENT);
        customData.remove(key);
        if (customData.isEmpty()) {
            components.remove(CUSTOM_DATA_COMPONENT);
        }
        if (components.isEmpty()) {
            stack.remove(COMPONENTS);
        }
    }

    private static void warnUnknownRusticContents(String key, String message, Object first, Object second) {
        if (UNKNOWN_RUSTIC_CONTENTS.add(key)) {
            LOGGER.warn(message, first, second);
        }
    }

    private static boolean isRegisteredFluid(String id, HolderLookup.Provider registries) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location != null && registries.lookupOrThrow(Registries.FLUID)
                .get(net.minecraft.resources.ResourceKey.create(Registries.FLUID, location)).isPresent();
    }

    private static boolean isRegisteredEffect(String id, HolderLookup.Provider registries) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location != null && registries.lookupOrThrow(Registries.MOB_EFFECT)
                .get(net.minecraft.resources.ResourceKey.create(Registries.MOB_EFFECT, location)).isPresent();
    }

    private static void dropUnsupportedBannerPatterns(CompoundTag source) {
        if (!source.contains(TAG, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag tag = source.getCompound(TAG);
        if (!tag.contains(BLOCK_ENTITY_TAG, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag blockEntityTag = tag.getCompound(BLOCK_ENTITY_TAG);
        if (!blockEntityTag.contains(PATTERNS, Tag.TAG_LIST)) {
            return;
        }
        ListTag patterns = blockEntityTag.getList(PATTERNS, Tag.TAG_COMPOUND);
        ListTag kept = new ListTag();
        for (int i = 0; i < patterns.size(); i++) {
            CompoundTag pattern = patterns.getCompound(i);
            String id = pattern.getString(PATTERN);
            if (isVanillaLegacyBannerPattern(id)) {
                kept.add(pattern);
            }
        }
        if (kept.isEmpty()) {
            blockEntityTag.remove(PATTERNS);
        } else {
            blockEntityTag.put(PATTERNS, kept);
        }
    }

    private static boolean isVanillaLegacyBannerPattern(String pattern) {
        if (pattern.isEmpty()) {
            return true;
        }
        int colon = pattern.indexOf(':');
        int dot = pattern.indexOf('.');
        if (colon >= 0) {
            return "minecraft".equals(pattern.substring(0, colon));
        }
        if (dot >= 0) {
            return "minecraft".equals(pattern.substring(0, dot));
        }
        return true;
    }

    private static String remapId(String id, CompoundTag legacy) {
        int separator = id.indexOf(':');
        String namespace = separator < 0 ? "minecraft" : id.substring(0, separator);
        String path = separator < 0 ? id : id.substring(separator + 1);
        if (path.isEmpty()) {
            return id;
        }
        if (namespace.startsWith("ancientwarfare")) {
            return "warhost:" + path;
        }
        switch (namespace) {
            case "rustic":
                return remapRustic(path, legacy);
            case "simplytea":
                return "steeped:" + path;
            case "eplus":
                return "enchanters_bench:" + path;
            case "primitivemobs":
                return "primitive_menagerie:" + path;
            case "thesummoner":
                return "soulbound_summoner:" + path;
            default:
                return id;
        }
    }

    private static String remapRustic(String path, CompoundTag legacy) {
        int meta = legacy.contains(DAMAGE, Tag.TAG_ANY_NUMERIC) ? legacy.getShort(DAMAGE) & 0xFFFF : 0;
        switch (path) {
            case "book":
                return "rustic_hearth:almanac";
            case "sapling_apple":
                return "rustic_hearth:apple_sapling";
            case "leaves_apple":
                return "rustic_hearth:apple_leaves";
            case "chair_big_oak":
                return "rustic_hearth:chair_dark_oak";
            case "table_big_oak":
                return "rustic_hearth:table_dark_oak";
            case "log":
                return "rustic_hearth:" + rusticWood(meta & 3) + "_log";
            case "planks":
                return "rustic_hearth:" + rusticWood(meta & 1) + "_planks";
            case "leaves":
                return "rustic_hearth:" + rusticWood(meta & 3) + "_leaves";
            case "sapling":
                return "rustic_hearth:" + rusticWood(meta & 7) + "_sapling";
            default:
                return "rustic_hearth:" + path;
        }
    }

    private static String rusticWood(int variant) {
        return variant == 1 ? "ironwood" : "olive";
    }

    private static boolean isRegisteredItem(String id, HolderLookup.Provider registries) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location != null && registries.lookupOrThrow(Registries.ITEM)
                .get(net.minecraft.resources.ResourceKey.create(Registries.ITEM, location)).isPresent();
    }

    private static String namespaceOf(String id) {
        int separator = id.indexOf(':');
        return separator < 0 ? "minecraft" : id.substring(0, separator);
    }

    private static void increment(Map<String, LongAdder> map, String key) {
        map.computeIfAbsent(key, ignored -> new LongAdder()).increment();
    }

    public static void resetCounters() {
        CONVERTED.reset();
        REMAPPED_BY_NAMESPACE.clear();
        SUBSTITUTED_BY_NAMESPACE.clear();
        REMOVED_BY_NAMESPACE.clear();
        DROPPED_BY_NAMESPACE.clear();
        DROPPED_BY_ID.clear();
        REMOVED_ENCHANTMENTS_BY_ID.clear();
        DROPPED_CONTENTS_BY_ID.clear();
        UNKNOWN_RUSTIC_CONTENTS.clear();
        CACHE.clear();
    }

    private static void trimCache() {
        if (CACHE.size() >= CACHE_LIMIT) {
            CACHE.clear();
        }
    }

    public static long getConvertedCount() {
        return CONVERTED.sum();
    }

    public static Map<String, Long> getRemappedByNamespace() {
        return snapshot(REMAPPED_BY_NAMESPACE);
    }

    public static Map<String, Long> getSubstitutedByNamespace() {
        return snapshot(SUBSTITUTED_BY_NAMESPACE);
    }

    public static Map<String, Long> getRemovedByNamespace() {
        return snapshot(REMOVED_BY_NAMESPACE);
    }

    public static Map<String, Long> getDroppedByNamespace() {
        return snapshot(DROPPED_BY_NAMESPACE);
    }

    public static Map<String, Long> getDroppedById() {
        return snapshot(DROPPED_BY_ID);
    }

    public static Map<String, Long> getRemovedEnchantmentsById() {
        return snapshot(REMOVED_ENCHANTMENTS_BY_ID);
    }

    public static Map<String, Long> getDroppedContentsById() {
        return snapshot(DROPPED_CONTENTS_BY_ID);
    }

    private static Map<String, Long> snapshot(Map<String, LongAdder> source) {
        Map<String, Long> result = new LinkedHashMap<>();
        source.forEach((key, value) -> result.put(key, value.sum()));
        return result;
    }

    
    public static void logCompactSummary(String label) {
        long converted = getConvertedCount();
        long remapped = sum(getRemappedByNamespace());
        long substituted = sum(getSubstitutedByNamespace());
        long removed = sum(getRemovedByNamespace());
        long dropped = sum(getDroppedByNamespace());
        long enchantmentsRemoved = sum(getRemovedEnchantmentsById());
        long contentsDropped = sum(getDroppedContentsById());
        if (converted != 0 || remapped != 0 || substituted != 0 || removed != 0 || dropped != 0
                || enchantmentsRemoved != 0 || contentsDropped != 0) {
            LOGGER.debug("Legacy item stacks {}: converted={}, remapped={}, substituted={}, removed={}, "
                            + "dropped={}, enchantmentsRemoved={}, contentsDropped={}",
                    label, converted, remapped, substituted, removed, dropped, enchantmentsRemoved,
                    contentsDropped);
        }
    }

    
    public static void logSummary(String label) {
        long converted = getConvertedCount();
        long remapped = sum(getRemappedByNamespace());
        long substituted = sum(getSubstitutedByNamespace());
        long removed = sum(getRemovedByNamespace());
        long dropped = sum(getDroppedByNamespace());
        long enchantmentsRemoved = sum(getRemovedEnchantmentsById());
        long contentsDropped = sum(getDroppedContentsById());
        if (converted == 0 && remapped == 0 && substituted == 0 && removed == 0 && dropped == 0
                && enchantmentsRemoved == 0 && contentsDropped == 0) {
            return;
        }
        LOGGER.debug("Legacy item stacks {}: converted={}, remapped={}, substituted={}, removed={}, "
                        + "dropped={}, enchantmentsRemoved={}, contentsDropped={}",
                label, converted, remapped, substituted, removed, dropped, enchantmentsRemoved,
                contentsDropped);
        if (!getRemappedByNamespace().isEmpty()) {
            LOGGER.debug("Legacy item stacks {} remapped by namespace: {}", label, getRemappedByNamespace());
        }
        if (!getSubstitutedByNamespace().isEmpty()) {
            LOGGER.debug("Legacy item stacks {} substituted by namespace: {}", label, getSubstitutedByNamespace());
        }
        if (!getRemovedByNamespace().isEmpty()) {
            LOGGER.debug("Legacy item stacks {} removed by namespace: {}", label, getRemovedByNamespace());
        }
        if (!getDroppedByNamespace().isEmpty()) {
            LOGGER.debug("Legacy item stacks {} dropped by namespace: {}", label, getDroppedByNamespace());
            List<Map.Entry<String, Long>> top = getDroppedById().entrySet().stream()
                    .sorted(Comparator.<Map.Entry<String, Long>>comparingLong(Map.Entry::getValue)
                            .reversed().thenComparing(Map.Entry::getKey))
                    .limit(30)
                    .toList();
            LOGGER.debug("Legacy item stacks {} dropped top ids: {}", label, top);
        }
        if (!getRemovedEnchantmentsById().isEmpty()) {
            LOGGER.debug("Legacy item stacks {} removed enchantments by id: {}",
                    label, getRemovedEnchantmentsById());
        }
        if (!getDroppedContentsById().isEmpty()) {
            LOGGER.debug("Legacy item stacks {} dropped contents by id: {}",
                    label, getDroppedContentsById());
        }
    }

    private static long sum(Map<String, Long> map) {
        return map.values().stream().mapToLong(Long::longValue).sum();
    }

    private LegacyItemStacks() {
    }
}
