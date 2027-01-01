package com.skd.warhost.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.entity.faction.NpcFactionArcherElite;
import com.skd.warhost.npc.entity.faction.NpcFactionSoldier;
import com.skd.warhost.structure.builder.TemplateTileData;
import com.skd.warhost.structure.loader.TemplateLoader;
import com.skd.warhost.structure.tile.EntityEquivalences;
import com.skd.warhost.structure.tile.LegacySpawnerEntityIds;
import com.skd.warhost.structure.tile.LegacySpawnerEntityIds.Outcome;
import com.skd.warhost.structure.tile.SpawnerSettings;
import com.skd.warhost.structure.template.StructureTemplate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class SpawnerEntityIdsGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("warhost-spawner-ids-test");
    private static final String TEMPLATE_ROOT = "/assets/warhost/template";

    private static final String ENTITY_ID = "entityId";
    private static final String CUSTOM_TAG = "customTag";
    private static final String HOSTILE = "hostile";
    private static final String REMAINING = "remainingSpawnCount";
    private static final String SPAWN_GROUPS = "spawnGroups";
    private static final String SETTINGS_LIST = "settingsList";
    private static final String SPAWNER_SETTINGS = "spawnerSettings";

    private static final String EQUIVALENCES_RESOURCE = "/data/warhost/entity_equivalences_1_12.json";

    private static final ResourceLocation ZOMBIE = ResourceLocation.withDefaultNamespace("zombie");
    private static final ResourceLocation VINDICATOR = ResourceLocation.withDefaultNamespace("vindicator");
    private static final ResourceLocation SPIDER = ResourceLocation.withDefaultNamespace("spider");
    private static final ResourceLocation COW = ResourceLocation.withDefaultNamespace("cow");
    private static final ResourceLocation PIG = ResourceLocation.withDefaultNamespace("pig");
    private static final ResourceLocation MAPPED_SKELETON_WARRIOR =
            ResourceLocation.fromNamespaceAndPath("primitive_menagerie", "skeleton_warrior");
    private static final ResourceLocation MAPPED_SUMMONER =
            ResourceLocation.fromNamespaceAndPath("soulbound_summoner", "summoner");

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void resolvesLegacySpawnerIds(GameTestHelper helper) {
        if (SiblingMods.skipUnlessLoaded(helper, "primitive_menagerie")) return;
        SpawnerSettings.EntitySpawnSettings soldier = readSpawn("ancientwarfarenpc:faction.soldier", true, "empire");
        Entity soldierEntity = SpawnerSettings.createEntity(helper.getLevel(), soldier.getEntityId(), soldier.getCustomTag());
        if (!(soldierEntity instanceof NpcFactionSoldier)) {
            helper.fail("faction.soldier did not create an NpcFactionSoldier: " + soldierEntity);
            return;
        }
        String faction = ((NpcFaction) soldierEntity).getFaction();
        LOGGER.info("spawner faction.soldier -> {} faction={}", soldierEntity.getType(), faction);
        if (!"empire".equals(faction)) {
            helper.fail("faction.soldier had faction " + faction + " instead of empire");
            return;
        }
        if (!assertNotPig(helper, soldierEntity, "faction.soldier")) return;

        SpawnerSettings.EntitySpawnSettings archer = readSpawn("ancientwarfarenpc:faction.archer.elite", true, "empire");
        Entity archerEntity = SpawnerSettings.createEntity(helper.getLevel(), archer.getEntityId(), archer.getCustomTag());
        if (!(archerEntity instanceof NpcFactionArcherElite)) {
            helper.fail("faction.archer.elite did not create an NpcFactionArcherElite: " + archerEntity);
            return;
        }
        LOGGER.info("spawner faction.archer.elite -> {} faction={}", archerEntity.getType(),
                ((NpcFaction) archerEntity).getFaction());
        if (!assertNotPig(helper, archerEntity, "faction.archer.elite")) return;

        SpawnerSettings.EntitySpawnSettings illager = readSpawn("minecraft:vindication_illager", true, null);
        LOGGER.info("spawner minecraft:vindication_illager -> stored id {}", illager.getEntityId());
        if (!VINDICATOR.equals(illager.getEntityId())) {
            helper.fail("vindication_illager was not renamed to vindicator: " + illager.getEntityId());
            return;
        }
        Entity vindicator = SpawnerSettings.createEntity(helper.getLevel(), illager.getEntityId(), illager.getCustomTag());
        if (vindicator == null || vindicator.getType() != EntityType.VINDICATOR) {
            helper.fail("Renamed id did not create a vindicator: " + vindicator);
            return;
        }
        if (!assertNotPig(helper, vindicator, "vindication_illager")) return;

        SpawnerSettings.EntitySpawnSettings skeletonWarrior = readSpawn("primitivemobs:skeleton_warrior", true, null);
        LOGGER.info("spawner primitivemobs:skeleton_warrior -> stored id {}", skeletonWarrior.getEntityId());
        if (!MAPPED_SKELETON_WARRIOR.equals(skeletonWarrior.getEntityId())) {
            helper.fail("skeleton_warrior was not mapped to primitive_menagerie: " + skeletonWarrior.getEntityId());
            return;
        }
        Entity skeleton = SpawnerSettings.createEntity(helper.getLevel(), skeletonWarrior.getEntityId(), skeletonWarrior.getCustomTag());
        LOGGER.info("spawner primitivemobs:skeleton_warrior -> {}", skeleton == null ? "null" : skeleton.getType());
        if (skeleton == null || !MAPPED_SKELETON_WARRIOR.equals(BuiltInRegistries.ENTITY_TYPE.getKey(skeleton.getType()))) {
            helper.fail("Mapped spawner id did not create a skeleton_warrior: " + skeleton);
            return;
        }
        if (!assertNotPig(helper, skeleton, "skeleton_warrior")) return;

        SpawnerSettings.EntitySpawnSettings summoner = readSpawn("thesummoner:summoner", true, null);
        LOGGER.info("spawner thesummoner:summoner -> stored id {}", summoner.getEntityId());
        if (!MAPPED_SUMMONER.equals(summoner.getEntityId())) {
            helper.fail("summoner was not mapped to soulbound_summoner: " + summoner.getEntityId());
            return;
        }
        Entity summonerEntity = SpawnerSettings.createEntity(helper.getLevel(), summoner.getEntityId(), summoner.getCustomTag());
        LOGGER.info("spawner thesummoner:summoner -> {}", summonerEntity == null ? "null" : summonerEntity.getType());
        if (summonerEntity == null || !MAPPED_SUMMONER.equals(BuiltInRegistries.ENTITY_TYPE.getKey(summonerEntity.getType()))) {
            helper.fail("Mapped spawner id did not create a summoner: " + summonerEntity);
            return;
        }
        if (!assertNotPig(helper, summonerEntity, "summoner")) return;

        SpawnerSettings.EntitySpawnSettings unknownHostile = readSpawn("grimoireofgaia:torch_bearer", true, null);
        LOGGER.info("spawner unknown hostile -> stored id {}, remaining {}", unknownHostile.getEntityId(), unknownHostile.getSpawnTotal());
        if (!ZOMBIE.equals(unknownHostile.getEntityId())) {
            helper.fail("Unknown hostile id did not fall back to zombie: " + unknownHostile.getEntityId());
            return;
        }
        Entity zombie = SpawnerSettings.createEntity(helper.getLevel(), unknownHostile.getEntityId(), unknownHostile.getCustomTag());
        if (!(zombie instanceof Zombie)) {
            helper.fail("Unknown hostile fallback did not create a zombie: " + zombie);
            return;
        }
        if (!assertNotPig(helper, zombie, "unknown hostile")) return;

        SpawnerSettings.EntitySpawnSettings unknownFriendly = readSpawn("mocreatures:hellcat", false, null);
        LOGGER.info("spawner unknown non-hostile -> stored id {}, remaining {}", unknownFriendly.getEntityId(), unknownFriendly.getSpawnTotal());
        if (unknownFriendly.getSpawnTotal() != 0) {
            helper.fail("Unknown non-hostile entry was not disabled: remaining=" + unknownFriendly.getSpawnTotal());
            return;
        }

        SpawnerSettings.EntitySpawnSettings pig = readSpawn("minecraft:pig", false, null);
        Entity pigEntity = SpawnerSettings.createEntity(helper.getLevel(), pig.getEntityId(), pig.getCustomTag());
        if (!(pigEntity instanceof Pig)) {
            helper.fail("A real minecraft:pig entry did not create a pig: " + pigEntity);
            return;
        }
        LOGGER.info("spawner minecraft:pig -> {}", pigEntity.getType());
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void resolvesSubstitutedSpawnerIds(GameTestHelper helper) {
        assertSubstituted(helper, "betteranimalsplus:crab", true, SPIDER, "crab");
        assertSubstituted(helper, "grimoireofgaia:goblin_feral", true, VINDICATOR, "goblin_feral");
        assertSubstituted(helper, "zawa:americanbison", false, COW, "americanbison");

        SpawnerSettings.EntitySpawnSettings removed = readSpawn("reptilemod:largecroc", true, null);
        LOGGER.info("spawner reptilemod:largecroc -> stored id {}, remaining {}",
                removed.getEntityId(), removed.getSpawnTotal());
        if (removed.getSpawnTotal() != 0) {
            helper.fail("Removed hostile entry was not disabled: remaining=" + removed.getSpawnTotal());
            return;
        }
        if (SpawnerSettings.createEntity(helper.getLevel(), removed.getEntityId(), removed.getCustomTag()) != null) {
            helper.fail("Removed entry still created an entity: " + removed.getEntityId());
            return;
        }

        SpawnerSettings.EntitySpawnSettings unknownHostile = readSpawn("mocreatures:horsemob", true, null);
        LOGGER.info("spawner unlisted mocreatures:horsemob -> stored id {}, remaining {}",
                unknownHostile.getEntityId(), unknownHostile.getSpawnTotal());
        if (!ZOMBIE.equals(unknownHostile.getEntityId())) {
            helper.fail("Unlisted hostile id did not fall back to zombie: " + unknownHostile.getEntityId());
            return;
        }
        Entity zombie = SpawnerSettings.createEntity(helper.getLevel(), unknownHostile.getEntityId(), null);
        if (!(zombie instanceof Zombie)) {
            helper.fail("Unlisted hostile fallback did not create a zombie: " + zombie);
            return;
        }
        helper.succeed();
    }

    private static void assertSubstituted(GameTestHelper helper, String id, boolean hostile,
                                          ResourceLocation expected, String label) {
        SpawnerSettings.EntitySpawnSettings spawn = readSpawn(id, hostile, null);
        LOGGER.info("spawner {} ({}) -> stored id {}, remaining {}", id,
                hostile ? "hostile" : "non-hostile", spawn.getEntityId(), spawn.getSpawnTotal());
        if (!expected.equals(spawn.getEntityId())) {
            helper.fail(label + " was not stored as " + expected + ": " + spawn.getEntityId());
            return;
        }
        if (spawn.getSpawnTotal() <= 0) {
            helper.fail(label + " was disabled even though it has a substitute");
            return;
        }
        Entity entity = SpawnerSettings.createEntity(helper.getLevel(), spawn.getEntityId(), spawn.getCustomTag());
        ResourceLocation actual = entity == null ? null : BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        LOGGER.info("spawner {} -> {}", id, actual);
        if (!expected.equals(actual)) {
            helper.fail(label + " created " + actual + " instead of " + expected);
        }
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void allSubstituteTargetsAreRegistered(GameTestHelper helper) {
        List<String> bad = new ArrayList<>();
        int checked = 0;
        try (InputStream in = SpawnerEntityIdsGameTest.class.getResourceAsStream(EQUIVALENCES_RESOURCE)) {
            if (in == null) {
                helper.fail("Missing " + EQUIVALENCES_RESOURCE);
                return;
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            JsonObject substitute = root.getAsJsonObject("substitute");
            for (Map.Entry<String, JsonElement> entry : substitute.entrySet()) {
                String target = entry.getValue().getAsString();
                if (EntityEquivalences.REMOVE.equals(target)) continue;
                checked++;
                ResourceLocation targetId = ResourceLocation.tryParse(target);
                if (targetId == null || !BuiltInRegistries.ENTITY_TYPE.containsKey(targetId)) {
                    bad.add(entry.getKey() + " -> " + target);
                }
            }
        } catch (Exception e) {
            helper.fail("Could not read " + EQUIVALENCES_RESOURCE + ": " + e);
            return;
        }
        LOGGER.info("Entity substitute targets checked={}, unregistered={}", checked, bad);
        if (!bad.isEmpty()) {
            helper.fail("Unregistered entity substitute targets: " + bad);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 1200)
    public static void dryRunAllTemplateSpawners(GameTestHelper helper) {
        if (SiblingMods.skipUnlessLoaded(helper, "primitive_menagerie")) return;
        Map<String, Integer> outcomes = new TreeMap<>();
        Map<String, Integer> fallbacksByNamespace = new TreeMap<>();
        int[] pigViolations = {0};
        int[] npcFailures = {0};
        int[] mappedFailures = {0};
        int[] legacyModFallbacks = {0};
        int[] tableFallbacks = {0};
        int[] substitutedFailures = {0};
        int total = 0;

        for (String resource : listTemplates()) {
            StructureTemplate template;
            try (InputStream in = SpawnerEntityIdsGameTest.class.getResourceAsStream(resource)) {
                if (in == null) continue;
                template = TemplateLoader.load(in, resource);
            } catch (Exception e) {
                helper.fail("Could not parse " + resource + ": " + e);
                return;
            }
            if (template == null) continue;
            for (String ruleData : template.getBlockRuleData().values()) {
                Optional<CompoundTag> extracted = TemplateTileData.extractTileData(ruleData);
                if (extracted.isEmpty()) continue;
                CompoundTag spawnerData = extracted.get();
                if (spawnerData.contains(SPAWNER_SETTINGS, Tag.TAG_COMPOUND)) {
                    spawnerData = spawnerData.getCompound(SPAWNER_SETTINGS);
                }
                ListTag groups = spawnerData.getList(SPAWN_GROUPS, Tag.TAG_COMPOUND);
                for (Tag groupTag : groups) {
                    ListTag settings = ((CompoundTag) groupTag).getList(SETTINGS_LIST, Tag.TAG_COMPOUND);
                    for (Tag settingsTag : settings) {
                        CompoundTag setting = (CompoundTag) settingsTag;
                        ResourceLocation id = ResourceLocation.tryParse(setting.getString(ENTITY_ID));
                        if (id == null) {
                            outcomes.merge("unparseable", 1, Integer::sum);
                            continue;
                        }
                        total++;
                        boolean hostile = !setting.contains(HOSTILE) || setting.getBoolean(HOSTILE);
                        CompoundTag customTag = setting.contains(CUSTOM_TAG, Tag.TAG_COMPOUND)
                                ? setting.getCompound(CUSTOM_TAG) : null;
                        LegacySpawnerEntityIds.Result result = LegacySpawnerEntityIds.resolve(id);
                        if (EntityEquivalences.hasEntry(id) && result.isUnknown()) {
                            tableFallbacks[0]++;
                        }
                        ResourceLocation createId = (result.isSubstituted()
                                || result.outcome() == Outcome.RENAMED_VANILLA
                                || result.outcome() == Outcome.MAPPED_MOD)
                                ? result.resolvedId() : id;
                        Entity created = SpawnerSettings.createEntity(helper.getLevel(), createId, customTag);

                        if (result.isNpc()) {
                            outcomes.merge(created instanceof NpcBase ? "AW2 NPC ok" : "failed (NPC)", 1, Integer::sum);
                            if (!(created instanceof NpcBase)) {
                                npcFailures[0]++;
                                LOGGER.warn("Dry run NPC failed: {} -> {}", id, created);
                            }
                        } else if (result.outcome() == LegacySpawnerEntityIds.Outcome.RENAMED_VANILLA) {
                            outcomes.merge(created != null ? "renamed" : "failed (renamed)", 1, Integer::sum);
                        } else if (result.outcome() == LegacySpawnerEntityIds.Outcome.MAPPED_MOD) {
                            outcomes.merge(created != null ? "mapped mod" : "failed (mapped mod)", 1, Integer::sum);
                            if (created == null) mappedFailures[0]++;
                        } else if (result.outcome() == Outcome.REGISTERED) {
                            outcomes.merge(created != null ? "vanilla ok" : "failed (registered)", 1, Integer::sum);
                        } else if (result.isSubstituted()) {
                            outcomes.merge(created != null ? "substituted" : "failed (substituted)", 1, Integer::sum);
                            if (created == null) substitutedFailures[0]++;
                        } else if (result.isRemoved()) {
                            outcomes.merge("removed", 1, Integer::sum);
                        } else if (hostile) {
                            outcomes.merge("fallback zombie", 1, Integer::sum);
                            fallbacksByNamespace.merge(id.getNamespace(), 1, Integer::sum);
                            if (isLegacyModNamespace(id)) legacyModFallbacks[0]++;
                            created = SpawnerSettings.createEntity(helper.getLevel(), ZOMBIE, customTag);
                        } else {
                            outcomes.merge("disabled", 1, Integer::sum);
                            fallbacksByNamespace.merge(id.getNamespace(), 1, Integer::sum);
                            if (isLegacyModNamespace(id)) legacyModFallbacks[0]++;
                        }

                        if (created instanceof Pig && !createId.equals(PIG)) {
                            pigViolations[0]++;
                            LOGGER.warn("Dry run pig violation: {} -> {}", id, created.getType());
                        }
                    }
                }
            }
        }

        LOGGER.info("Spawner dry run total entries: {}", total);
        LOGGER.info("Spawner dry run outcomes: {}", outcomes);
        LOGGER.info("Spawner dry run fallback namespaces: {}", fallbacksByNamespace);
        LOGGER.info("Spawner dry run mapped mod failures: {}, legacy mod fallbacks: {}",
                mappedFailures[0], legacyModFallbacks[0]);
        LOGGER.info("Spawner dry run table fallbacks/unknown: {}, substituted failures: {}",
                tableFallbacks[0], substitutedFailures[0]);
        if (tableFallbacks[0] > 0) {
            helper.fail(tableFallbacks[0] + " table spawner ids fell back to zombie or were skipped as unknown");
            return;
        }
        if (substitutedFailures[0] > 0) {
            helper.fail(substitutedFailures[0] + " substituted spawner ids failed to create an entity");
            return;
        }
        if (mappedFailures[0] > 0) {
            helper.fail(mappedFailures[0] + " mapped mod spawner entries failed to create an entity");
            return;
        }
        if (legacyModFallbacks[0] > 0) {
            helper.fail(legacyModFallbacks[0] + " primitivemobs/thesummoner spawner entries fell back instead of resolving");
            return;
        }
        if (pigViolations[0] > 0) {
            helper.fail(pigViolations[0] + " non-pig spawner entries produced pigs");
            return;
        }
        if (npcFailures[0] > 0) {
            helper.fail(npcFailures[0] + " AW2 NPC spawner entries failed to create");
            return;
        }
        helper.succeed();
    }

    private static SpawnerSettings.EntitySpawnSettings readSpawn(String id, boolean hostile, String faction) {
        SpawnerSettings settings = new SpawnerSettings();
        SpawnerSettings.EntitySpawnGroup group = new SpawnerSettings.EntitySpawnGroup(settings);
        SpawnerSettings.EntitySpawnSettings spawn = new SpawnerSettings.EntitySpawnSettings(group);
        CompoundTag tag = new CompoundTag();
        tag.putString(ENTITY_ID, id);
        tag.putBoolean(HOSTILE, hostile);
        tag.putInt(REMAINING, 1);
        if (faction != null) {
            CompoundTag custom = new CompoundTag();
            custom.putString("factionName", faction);
            tag.put(CUSTOM_TAG, custom);
        }
        spawn.readFromNBT(tag);
        return spawn;
    }

    private static boolean isLegacyModNamespace(ResourceLocation id) {
        return "primitivemobs".equals(id.getNamespace()) || "thesummoner".equals(id.getNamespace());
    }

    private static boolean assertNotPig(GameTestHelper helper, Entity entity, String label) {
        if (entity instanceof Pig) {
            helper.fail(label + " produced a pig");
            return false;
        }
        return true;
    }

    private static List<String> listTemplates() {
        try {
            return FullPackConversionGameTest.listTemplates(TEMPLATE_ROOT);
        } catch (Exception e) {
            LOGGER.warn("Could not enumerate templates under {}", TEMPLATE_ROOT, e);
            return List.of();
        }
    }

    private SpawnerEntityIdsGameTest() {
    }
}
