package com.skd.warhost.gametest;

import com.skd.warhost.structure.api.TemplateRuleEntityBase;
import com.skd.warhost.structure.builder.TemplateTileData;
import com.skd.warhost.structure.loader.TemplateLoader;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.util.ItemEquivalences;
import com.skd.warhost.structure.util.LegacyItemStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class LegacyItemStacksGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("warhost-legacy-stacks-test");

    
    private static final Set<String> ALLOWED_MISSING_FOREIGN = Set.of(
            "eplus:decorative_book", "simplytea:cup_tea_chamomile");

    @GameTest(template = "empty")
    public static void flattensVanillaMetadataAndCounts(GameTestHelper helper) {
        checkStack(helper, upgraded(helper, "{id:\"minecraft:wool\",Count:3b,Damage:14s}"), "minecraft:red_wool", 3);
        checkStack(helper, upgraded(helper, "{id:\"minecraft:wool\",Count:64b,Damage:14s}"), "minecraft:red_wool", 64);
        checkStack(helper, upgraded(helper, "{id:\"minecraft:dye\",Count:1b,Damage:4s}"), "minecraft:lapis_lazuli", 1);
        checkStack(helper, upgraded(helper, "{id:\"minecraft:coal\",Count:1b,Damage:1s}"), "minecraft:charcoal", 1);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void upgradesLegacyTagToComponents(GameTestHelper helper) {
        ItemStack sword = upgraded(helper, "{id:\"minecraft:iron_sword\",Count:1b,Damage:50s}");
        Integer damage = sword.get(DataComponents.DAMAGE);
        if (damage == null || damage != 50) {
            helper.fail("Iron sword damage component was " + damage + " instead of 50");
            return;
        }
        ItemStack enchanted = upgraded(helper,
                "{id:\"minecraft:iron_sword\",Count:1b,Damage:0s,tag:{ench:[{id:16s,lvl:2s}]}}");
        ItemEnchantments enchantments = enchanted.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null || enchantments.getLevel(helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS)) != 2) {
            helper.fail("Sharpness level was " + enchantments + " instead of 2");
            return;
        }
        ItemStack potion = upgraded(helper,
                "{id:\"minecraft:potion\",Count:1b,Damage:0s,tag:{Potion:\"minecraft:healing\"}}");
        PotionContents contents = potion.get(DataComponents.POTION_CONTENTS);
        if (contents == null || contents.potion().isEmpty()
                || !ResourceLocation.parse("minecraft:healing").equals(
                        contents.potion().get().unwrapKey().orElseThrow().location())) {
            helper.fail("Potion contents were " + contents + " instead of healing");
            return;
        }
        ItemStack named = upgraded(helper,
                "{id:\"minecraft:iron_sword\",Count:1b,Damage:0s,tag:{display:{Name:\"Old name\"}}}");
        if (named.get(DataComponents.CUSTOM_NAME) == null
                || !"Old name".equals(named.get(DataComponents.CUSTOM_NAME).getString())) {
            helper.fail("Display name was lost: " + named.getComponents());
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void dropsUnknownEnchantmentsBeforeUpgrading(GameTestHelper helper) {
        ItemStack sword = upgraded(helper,
                "{id:\"minecraft:iron_sword\",Count:1b,Damage:0s,tag:{ench:[{id:34s,lvl:1s},{id:102s,lvl:1s}]}}");
        checkStack(helper, sword, "minecraft:iron_sword", 1);
        ItemEnchantments enchantments = sword.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null || enchantments.size() != 1
                || enchantments.getLevel(helper.getLevel().registryAccess()
                        .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING)) != 1) {
            helper.fail("Iron sword enchantments were " + enchantments + " instead of unbreaking 1 only");
            return;
        }

        ItemStack book = upgraded(helper,
                "{id:\"minecraft:enchanted_book\",Count:1b,Damage:0s,"
                        + "tag:{StoredEnchantments:[{id:102s,lvl:1s}]}}");
        checkStack(helper, book, "minecraft:enchanted_book", 1);
        ItemEnchantments stored = book.get(DataComponents.STORED_ENCHANTMENTS);
        if (stored != null && !stored.isEmpty()) {
            helper.fail("Enchanted book kept stored enchantments " + stored);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void remapsOwnAndSiblingNamespaces(GameTestHelper helper) {
        if (SiblingMods.skipUnlessLoaded(helper, "rustic_hearth")) return;
        checkStack(helper, upgraded(helper, "{id:\"ancientwarfarenpc:iron_spear\",Count:1b,Damage:0s}"),
                "warhost:iron_spear", 1);
        checkStack(helper, upgraded(helper, "{id:\"ancientwarfarenpc:coin\",Count:20b,Damage:0s}"),
                "warhost:coin", 20);
        checkStack(helper, upgraded(helper, "{id:\"rustic:grapes\",Count:1b,Damage:0s}"),
                "rustic_hearth:grapes", 1);
        checkStack(helper, upgraded(helper, "{id:\"rustic:book\",Count:1b,Damage:0s}"),
                "rustic_hearth:almanac", 1);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void keepsRusticFluidBottleContents(GameTestHelper helper) {
        if (SiblingMods.skipUnlessLoaded(helper, "rustic_hearth")) return;
        CompoundTag ale = upgradedRaw(helper, "{id:\"rustic:fluid_bottle\",Count:1b,Damage:0s,"
                + "tag:{Fluid:{FluidName:\"ale\",Amount:1000,Tag:{Quality:0.75f}}}}");
        checkRawStack(helper, ale, "rustic_hearth:fluid_bottle", 1);
        CompoundTag fluid = fluidComponent(helper, ale, "rustic_hearth:fluid");
        checkFluid(helper, fluid, "rustic_hearth:ale", 1000);
        CompoundTag patch = fluid.getCompound("components");
        if (!patch.contains("rustic_hearth:booze_quality", Tag.TAG_ANY_NUMERIC)
                || Math.abs(patch.getFloat("rustic_hearth:booze_quality") - 0.75F) > 0.0001F) {
            helper.fail("Ale quality was " + patch + " instead of 0.75");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void keepsRusticFluidBottleAmountAndCount(GameTestHelper helper) {
        if (SiblingMods.skipUnlessLoaded(helper, "rustic_hearth")) return;
        CompoundTag oil = upgradedRaw(helper, "{id:\"rustic:fluid_bottle\",Count:8b,Damage:0s,"
                + "tag:{Fluid:{FluidName:\"oliveoil\",Amount:1000}}}");
        checkRawStack(helper, oil, "rustic_hearth:fluid_bottle", 8);
        CompoundTag fluid = fluidComponent(helper, oil, "rustic_hearth:fluid");
        checkFluid(helper, fluid, "rustic_hearth:olive_oil", 1000);
        if (fluid.contains("components")) {
            helper.fail("Olive oil bottle kept a component patch: " + fluid);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void keepsRusticElixirEffects(GameTestHelper helper) {
        if (SiblingMods.skipUnlessLoaded(helper, "rustic_hearth")) return;
        CompoundTag instant = upgradedRaw(helper, "{id:\"rustic:elixir\",Count:1b,Damage:0s,"
                + "tag:{ElixirEffects:[{Effect:\"minecraft:instant_health\",Duration:1,Amplifier:0}]}}");
        checkRawStack(helper, instant, "rustic_hearth:elixir", 1);
        checkElixirEffect(helper, instant, "minecraft:instant_health", 1, 0);

        CompoundTag ironskin = upgradedRaw(helper, "{id:\"rustic:elixir\",Count:1b,Damage:0s,"
                + "tag:{ElixirEffects:[{Effect:\"rustic:ironskin\",Duration:3600,Amplifier:0}]}}");
        checkRawStack(helper, ironskin, "rustic_hearth:elixir", 1);
        checkElixirEffect(helper, ironskin, "rustic_hearth:iron_skin", 3600, 0);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void dropsUnknownAndLeavesConvertedStacksUntouched(GameTestHelper helper) {
        if (LegacyItemStacks.upgradeStack(parse(helper, "{id:\"foo:bar\",Count:1b,Damage:0s}"),
                helper.getLevel().registryAccess()).isPresent()) {
            helper.fail("Unregistered id foo:bar was not dropped");
            return;
        }
        CompoundTag converted = parse(helper, "{id:\"minecraft:red_wool\",count:7}");
        Optional<CompoundTag> result = LegacyItemStacks.upgradeStack(converted, helper.getLevel().registryAccess());
        if (result.isEmpty() || !converted.equals(result.get())) {
            helper.fail("Already-converted stack was modified: " + result);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void fillsVanillaChestFromLegacyItems(GameTestHelper helper) {
        String ruleData = "JSON:{blockState:{blockName:\"minecraft:chest\"},"
                + "teData:{id:\"minecraft:chest\",Items:["
                + "{Slot:0b,id:\"minecraft:wool\",Count:3b,Damage:14s},"
                + "{Slot:2b,id:\"ancientwarfarenpc:coin\",Count:20b,Damage:0s},"
                + "{Slot:31b,id:\"foo:bar\",Count:1b,Damage:0s}]}}";
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockState state = Blocks.CHEST.defaultBlockState();
        helper.getLevel().setBlock(pos, state, 3);
        TemplateTileData.apply(helper.getLevel(), pos, state, ruleData);

        BlockEntity blockEntity = helper.getLevel().getBlockEntity(pos);
        if (!(blockEntity instanceof Container container)) {
            helper.fail("Chest block entity was not created at " + pos);
            return;
        }
        checkStack(helper, container.getItem(0), "minecraft:red_wool", 3);
        checkStack(helper, container.getItem(2), "warhost:coin", 20);
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            if (slot != 0 && slot != 2 && !container.getItem(slot).isEmpty()) {
                helper.fail("Unexpected stack in chest slot " + slot + ": " + container.getItem(slot));
                return;
            }
        }
        helper.succeed();
    }

    
    @GameTest(template = "empty")
    public static void substitutesUnportedItems(GameTestHelper helper) {
        checkStack(helper, upgraded(helper, "{id:\"spartanweaponry:halberd_iron\",Count:1b,Damage:0s}"),
                "warhost:iron_halberd", 1);
        checkStack(helper, upgraded(helper, "{id:\"iceandfire:silver_ingot\",Count:12b,Damage:0s}"),
                "minecraft:iron_ingot", 12);
        checkStack(helper, upgraded(helper, "{id:\"usefulbackpacks:backpack\",Count:1b,Damage:0s}"),
                "warhost:backpack", 1);

        ItemStack knife = upgraded(helper,
                "{id:\"dungeontactics:iron_knife\",Count:1b,Damage:30s,tag:{ench:[{id:16s,lvl:3s}],"
                        + "display:{Name:\"Knife\"},SomeModKey:1b}}");
        checkStack(helper, knife, "minecraft:iron_sword", 1);
        Integer damage = knife.get(DataComponents.DAMAGE);
        if (damage != null && damage != 0) {
            helper.fail("Substituted knife kept damage " + damage);
            return;
        }
        ItemEnchantments enchantments = knife.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null || enchantments.getLevel(helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS)) != 3) {
            helper.fail("Substituted knife sharpness was " + enchantments + " instead of 3");
            return;
        }
        if (knife.get(DataComponents.CUSTOM_NAME) == null
                || !"Knife".equals(knife.get(DataComponents.CUSTOM_NAME).getString())) {
            helper.fail("Substituted knife lost its custom name: " + knife.getComponents());
            return;
        }
        if (knife.get(DataComponents.CUSTOM_DATA) != null) {
            helper.fail("Substituted knife kept foreign custom data: " + knife.get(DataComponents.CUSTOM_DATA));
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void removesUnportedItems(GameTestHelper helper) {
        LegacyItemStacks.resetCounters();
        if (LegacyItemStacks.upgradeStack(parse(helper, "{id:\"ebwizardry:spell_book\",Count:1b,Damage:0s}"),
                helper.getLevel().registryAccess()).isPresent()) {
            helper.fail("ebwizardry:spell_book was not removed");
            return;
        }
        if (LegacyItemStacks.upgradeStack(parse(helper, "{id:\"comforts:sleeping_bag\",Count:1b,Damage:0s}"),
                helper.getLevel().registryAccess()).isPresent()) {
            helper.fail("comforts:sleeping_bag was not removed");
            return;
        }
        if (LegacyItemStacks.upgradeStack(parse(helper, "{id:\"foo:bar\",Count:1b,Damage:0s}"),
                helper.getLevel().registryAccess()).isPresent()) {
            helper.fail("Unregistered id foo:bar was not dropped");
            return;
        }
        Long removedEbWizardry = LegacyItemStacks.getRemovedByNamespace().get("ebwizardry");
        Long removedComforts = LegacyItemStacks.getRemovedByNamespace().get("comforts");
        if (removedEbWizardry == null || removedEbWizardry != 1L
                || removedComforts == null || removedComforts != 1L) {
            helper.fail("Removed counters were " + LegacyItemStacks.getRemovedByNamespace());
            return;
        }
        if (LegacyItemStacks.getDroppedById().containsKey("ebwizardry:spell_book")
                || LegacyItemStacks.getDroppedById().containsKey("comforts:sleeping_bag")) {
            helper.fail("Removed stacks were also counted as dropped: " + LegacyItemStacks.getDroppedById());
            return;
        }
        Long droppedFoo = LegacyItemStacks.getDroppedById().get("foo:bar");
        if (droppedFoo == null || droppedFoo != 1L) {
            helper.fail("foo:bar was not counted as dropped: " + LegacyItemStacks.getDroppedById());
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void everySubstituteTargetIsRegistered(GameTestHelper helper) {
        List<String> bad = new ArrayList<>();
        for (Map.Entry<ResourceLocation, String> entry : new TreeMap<>(ItemEquivalences.entries()).entrySet()) {
            String target = entry.getValue();
            if (ItemEquivalences.REMOVE.equals(target)) {
                continue;
            }
            ResourceLocation location = ResourceLocation.tryParse(target);
            if (location == null || !BuiltInRegistries.ITEM.containsKey(location)) {
                bad.add(entry.getKey() + " -> " + target);
            }
        }
        if (!bad.isEmpty()) {
            helper.fail("Item substitute targets are not registered: " + bad);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 2400)
    public static void upgradesEveryTemplate(GameTestHelper helper) {
        if (SiblingMods.skipUnlessLoaded(helper, "rustic_hearth", "primitive_menagerie")) return;
        LegacyItemStacks.resetCounters();
        long startNanos = System.nanoTime();
        List<String> resources;
        try {
            resources = FullPackConversionGameTest.listTemplates("/assets/warhost/template");
        } catch (Exception e) {
            helper.fail("Could not enumerate templates: " + e);
            return;
        }
        resources.sort(Comparator.naturalOrder());

        int parsed = 0;
        int failed = 0;
        long rules = 0L;
        List<CompoundTag> upgradedStacks = new ArrayList<>();
        for (String resource : resources) {
            try (var in = LegacyItemStacksGameTest.class.getResourceAsStream(resource)) {
                if (in == null) {
                    failed++;
                    continue;
                }
                StructureTemplate template = TemplateLoader.load(in, resource);
                if (template == null) {
                    failed++;
                    continue;
                }
                parsed++;
                for (String ruleData : template.getBlockRuleData().values()) {
                    Optional<CompoundTag> teData = TemplateTileData.extractCompound(ruleData, "teData");
                    if (teData.isPresent()) {
                        collectItemStackCompounds(
                                LegacyItemStacks.upgradeTree(teData.get(), helper.getLevel().registryAccess()),
                                upgradedStacks);
                    }
                    rules++;
                }
                for (TemplateRuleEntityBase rule : template.getEntityRules()) {
                    CompoundTag entityData = rule.getEntityData();
                    if (entityData != null) {
                        collectItemStackCompounds(
                                LegacyItemStacks.upgradeTree(entityData, helper.getLevel().registryAccess()),
                                upgradedStacks);
                    }
                    rules++;
                }
            } catch (Exception e) {
                failed++;
                LOGGER.warn("Could not upgrade template {}: {}", resource, e.toString());
            }
        }

        List<String> unparseable = new ArrayList<>();
        int unparseableTotal = 0;
        for (CompoundTag stack : upgradedStacks) {
            if (ItemStack.parse(helper.getLevel().registryAccess(), stack).isEmpty()) {
                unparseableTotal++;
                if (unparseable.size() < 20) {
                    unparseable.add(stack.getString("id"));
                }
            }
        }

        long elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000L;
        Map<String, Long> remapped = LegacyItemStacks.getRemappedByNamespace();
        Map<String, Long> substituted = LegacyItemStacks.getSubstitutedByNamespace();
        Map<String, Long> removed = LegacyItemStacks.getRemovedByNamespace();
        Map<String, Long> droppedByNamespace = LegacyItemStacks.getDroppedByNamespace();
        Map<String, Long> droppedById = LegacyItemStacks.getDroppedById();
        Map<String, Long> enchantmentsRemoved = LegacyItemStacks.getRemovedEnchantmentsById();
        List<Map.Entry<String, Long>> topDropped = droppedById.entrySet().stream()
                .sorted(Comparator.<Map.Entry<String, Long>>comparingLong(Map.Entry::getValue)
                        .reversed().thenComparing(Map.Entry::getKey))
                .limit(30)
                .toList();
        long remappedTotal = sum(remapped);
        long substitutedTotal = sum(substituted);
        long removedTotal = sum(removed);
        long droppedTotal = sum(droppedByNamespace);
        long enchantmentsRemovedTotal = sum(enchantmentsRemoved);
        LOGGER.info("Legacy item dry run: templates={}, failed={}, rules={}, stacksConverted={}, "
                        + "stacksRemapped={}, stacksSubstituted={}, stacksRemoved={}, stacksDropped={}, "
                        + "enchantmentsRemoved={}, elapsedMs={}",
                parsed, failed, rules, LegacyItemStacks.getConvertedCount(), remappedTotal,
                substitutedTotal, removedTotal, droppedTotal, enchantmentsRemovedTotal, elapsedMillis);
        LOGGER.info("Legacy item dry run remapped by namespace: {}", remapped);
        LOGGER.info("Legacy item dry run substituted by namespace: {}", substituted);
        LOGGER.info("Legacy item dry run removed by namespace: {}", removed);
        LOGGER.info("Legacy item dry run dropped by namespace: {}", droppedByNamespace);
        LOGGER.info("Legacy item dry run dropped top ids: {}", topDropped);
        LOGGER.info("Legacy item dry run allowed-missing foreign ids: {}",
                ALLOWED_MISSING_FOREIGN.stream().filter(droppedById::containsKey).sorted().toList());
        LOGGER.info("Legacy item dry run removed enchantments by id: {}", enchantmentsRemoved);
        LegacyItemStacks.logSummary("dry run");

        if (unparseableTotal > 0) {
            helper.fail("Upgraded stacks failed to parse (" + unparseableTotal + "): " + unparseable);
            return;
        }

        List<String> tableEntryDropped = droppedById.keySet().stream()
                .filter(id -> {
                    ResourceLocation location = ResourceLocation.tryParse(id);
                    String target = location == null ? null : ItemEquivalences.substitute(location);
                    return target != null && !ItemEquivalences.REMOVE.equals(target)
                            && BuiltInRegistries.ITEM.containsKey(ResourceLocation.tryParse(target));
                })
                .sorted()
                .toList();
        if (!tableEntryDropped.isEmpty()) {
            helper.fail("Legacy stacks with a registered substitute target were dropped: " + tableEntryDropped);
            return;
        }

        List<String> unexpectedMinecraft = new ArrayList<>();
        for (Map.Entry<String, Long> entry : new TreeMap<>(droppedById).entrySet()) {
            if (entry.getKey().startsWith("minecraft:")) {
                for (long i = 0; i < entry.getValue() && unexpectedMinecraft.size() < 20; i++) {
                    unexpectedMinecraft.add(entry.getKey());
                }
            }
        }
        if (!unexpectedMinecraft.isEmpty()) {
            helper.fail("minecraft: legacy stacks were dropped: " + unexpectedMinecraft);
            return;
        }
        List<String> unexpectedForeign = droppedById.keySet().stream()
                .filter(id -> id.startsWith("ancientwarfare") || id.startsWith("rustic:")
                        || id.startsWith("primitivemobs:") || id.startsWith("thesummoner:")
                        || id.startsWith("simplytea:") || id.startsWith("eplus:"))
                .filter(id -> !ALLOWED_MISSING_FOREIGN.contains(id))
                .sorted()
                .toList();
        if (!unexpectedForeign.isEmpty()) {
            helper.fail("Foreign legacy stacks were dropped: " + unexpectedForeign);
            return;
        }
        if (parsed < 1000 || failed > 0) {
            helper.fail("Dry run parsed " + parsed + " templates, failed " + failed);
            return;
        }
        helper.succeed();
    }

    private static void collectItemStackCompounds(Tag tag, List<CompoundTag> out) {
        if (tag instanceof CompoundTag compound) {
            if (compound.contains("id", Tag.TAG_STRING)
                    && (compound.contains("count", Tag.TAG_ANY_NUMERIC)
                            || compound.contains("Count", Tag.TAG_ANY_NUMERIC))) {
                if (!"minecraft:air".equals(compound.getString("id"))) {
                    out.add(compound);
                }
                return;
            }
            for (String key : compound.getAllKeys()) {
                Tag child = compound.get(key);
                if (child != null) {
                    collectItemStackCompounds(child, out);
                }
            }
            return;
        }
        if (tag instanceof net.minecraft.nbt.ListTag list) {
            for (Tag child : list) {
                collectItemStackCompounds(child, out);
            }
        }
    }

    private static CompoundTag upgradedRaw(GameTestHelper helper, String value) {
        Optional<CompoundTag> result = LegacyItemStacks.upgradeStack(parse(helper, value),
                helper.getLevel().registryAccess());
        if (result.isEmpty()) {
            helper.fail("Stack was dropped: " + value);
            return new CompoundTag();
        }
        return result.get();
    }

    private static void checkRawStack(GameTestHelper helper, CompoundTag stack, String expectedId,
                                      int expectedCount) {
        String actualId = stack.getString("id");
        int actualCount = stack.contains("count", Tag.TAG_ANY_NUMERIC)
                ? stack.getInt("count") : stack.getInt("Count");
        if (!expectedId.equals(actualId) || actualCount != expectedCount) {
            helper.fail("Expected " + expectedId + " x" + expectedCount
                    + " but got " + actualId + " x" + actualCount);
        }
    }

    private static CompoundTag fluidComponent(GameTestHelper helper, CompoundTag stack, String componentId) {
        if (!stack.contains("components", Tag.TAG_COMPOUND)
                || !stack.getCompound("components").contains(componentId, Tag.TAG_COMPOUND)) {
            helper.fail("Missing component " + componentId + " in " + stack);
            return new CompoundTag();
        }
        return stack.getCompound("components").getCompound(componentId);
    }

    private static void checkFluid(GameTestHelper helper, CompoundTag fluidTag, String expectedId,
                                   int expectedAmount) {
        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, helper.getLevel().registryAccess());
        Optional<SimpleFluidContent> decoded = SimpleFluidContent.CODEC.parse(ops, fluidTag).result();
        if (decoded.isEmpty()) {
            helper.fail("Fluid " + fluidTag + " did not match SimpleFluidContent.CODEC");
            return;
        }
        FluidStack fluid = decoded.get().copy();
        String actualId = String.valueOf(BuiltInRegistries.FLUID.getKey(fluid.getFluid()));
        if (!expectedId.equals(actualId) || fluid.getAmount() != expectedAmount) {
            helper.fail("Expected fluid " + expectedId + " x" + expectedAmount
                    + " but got " + actualId + " x" + fluid.getAmount());
        }
    }

    private static void checkElixirEffect(GameTestHelper helper, CompoundTag stack, String expectedId,
                                          int expectedDuration, int expectedAmplifier) {
        ItemStack item = ItemStack.parseOptional(helper.getLevel().registryAccess(), stack);
        PotionContents contents = item.get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            helper.fail("Elixir has no potion_contents: " + stack);
            return;
        }
        List<MobEffectInstance> effects = contents.customEffects();
        if (effects.size() != 1) {
            helper.fail("Elixir custom effects were " + effects + " instead of a single effect");
            return;
        }
        MobEffectInstance effect = effects.get(0);
        String actualId = String.valueOf(effect.getEffect().unwrapKey()
                .map(key -> key.location()).orElse(null));
        if (!expectedId.equals(actualId) || effect.getDuration() != expectedDuration
                || effect.getAmplifier() != expectedAmplifier) {
            helper.fail("Expected effect " + expectedId + " duration " + expectedDuration
                    + " amplifier " + expectedAmplifier + " but got " + actualId + " duration "
                    + effect.getDuration() + " amplifier " + effect.getAmplifier());
        }
    }

    private static CompoundTag parse(GameTestHelper helper, String value) {
        try {
            return TagParser.parseTag(value);
        } catch (Exception e) {
            helper.fail("Could not parse " + value + ": " + e);
            return new CompoundTag();
        }
    }

    private static ItemStack upgraded(GameTestHelper helper, String value) {
        Optional<CompoundTag> result = LegacyItemStacks.upgradeStack(parse(helper, value), helper.getLevel().registryAccess());
        if (result.isEmpty()) {
            helper.fail("Stack was dropped: " + value);
            return ItemStack.EMPTY;
        }
        ItemStack stack = ItemStack.parseOptional(helper.getLevel().registryAccess(), result.get());
        if (stack.isEmpty()) {
            helper.fail("Upgraded stack is empty: " + value);
        }
        return stack;
    }

    private static void checkStack(GameTestHelper helper, ItemStack stack, String expectedId, int expectedCount) {
        String actualId = String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if (!expectedId.equals(actualId) || stack.getCount() != expectedCount) {
            helper.fail("Expected " + expectedId + " x" + expectedCount + " but got " + actualId + " x" + stack.getCount());
        }
    }

    private static long sum(Map<String, Long> map) {
        return map.values().stream().mapToLong(Long::longValue).sum();
    }

    private LegacyItemStacksGameTest() {
    }
}
