package com.skd.warhost.gametest;

import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.builder.StructureBuilder;
import com.skd.warhost.structure.converter.BlockStateConverter;
import com.skd.warhost.structure.entity.EntityGate;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.structure.api.TemplateRuleEntityBase;
import com.skd.warhost.npc.entity.faction.NpcFactionTrader;
import com.skd.warhost.structure.init.AWStructureBlocks;
import com.skd.warhost.structure.loader.TemplateLoader;
import com.skd.warhost.structure.tile.EntityEquivalences;
import com.skd.warhost.structure.tile.LegacySpawnerEntityIds;
import com.skd.warhost.structure.template.StructurePluginManager;
import com.skd.warhost.structure.template.StructureTemplate;
import com.skd.warhost.structure.template.StructureTemplateManager;
import com.skd.warhost.structure.template.TemplateRuleEntity;
import com.skd.warhost.structure.template.TemplateRuleEntityNpc;
import com.skd.warhost.structure.template.TemplateRuleGates;
import com.skd.warhost.structure.template.TemplateRuleVehicle;
import com.skd.warhost.vehicle.entity.IVehicleType;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.entity.types.VehicleType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@GameTestHolder("warhost")
public final class TemplateRuleRegistryGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("warhost-rule-registry-test");
    private static final String TEMPLATE_ROOT = "/assets/warhost/template";
    private static final String GATE_TEMPLATE =
            "/assets/warhost/template/MohawkyPack1.12.2V72/towns/wall/old/wall_cobble_gate.aws";
    private static final String GATE_TEMPLATE_NAME = "wall_cobble_gate";

    @GameTest(template = "warhost:empty", timeoutTicks = 1200)
    public static void countsRulePluginsAcrossPack(GameTestHelper helper) {
        Map<String, Integer> counts = new TreeMap<>();
        for (String resource : listTemplates()) {
            try (InputStream in = TemplateRuleRegistryGameTest.class.getResourceAsStream(resource)) {
                if (in == null) continue;
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (!line.startsWith("plugin=")) continue;
                        String name = line.substring("plugin=".length()).trim();
                        counts.merge(name, 1, Integer::sum);
                    }
                }
            } catch (Exception e) {
                helper.fail("Could not read rule plugins from " + resource + ": " + e);
                return;
            }
        }

        int awGate = counts.getOrDefault(TemplateRuleGates.PLUGIN_NAME, 0);
        int npc = counts.getOrDefault("AWNpc", 0);
        int vehicle = counts.getOrDefault("AWVehicle", 0);
        LOGGER.info("Rule plugins: awGate={}, AWNpc={}, AWVehicle={}, distinctPlugins={}",
                awGate, npc, vehicle, counts.size());
        LOGGER.info("Rule plugin counts: {}", counts);

        if (StructurePluginManager.INSTANCE.createEntityRule(TemplateRuleGates.PLUGIN_NAME, 0,
                "JSON:{owner:\"\",orientation:2b,pos1:{x:0,y:0,z:0},pos2:{x:1,y:1,z:0},position:0L,gateType:\"gate.verticalIron\"}").isEmpty()) {
            helper.fail("awGate is not registered in the entity rule registry");
            return;
        }
        if (awGate != 266) {
            helper.fail("Expected 266 awGate rules across the pack, found " + awGate);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 400)
    public static void mapsLegacyModEntityRuleIds(GameTestHelper helper) {
        if (SiblingMods.skipUnlessLoaded(helper, "primitive_menagerie")) return;
        if (!assertMappedEntityRule(helper, "primitivemobs:skeleton_warrior",
                "primitive_menagerie", "skeleton_warrior")) return;
        if (!assertMappedEntityRule(helper, "thesummoner:summoner",
                "soulbound_summoner", "summoner")) return;
        helper.succeed();
    }

    private static boolean assertMappedEntityRule(GameTestHelper helper, String legacyId,
                                                  String modId, String path) {
        ResourceLocation mapped = ResourceLocation.fromNamespaceAndPath(modId, path);
        TemplateRuleEntity rule = new TemplateRuleEntity();
        rule.parseFromText("mobID:\"" + legacyId + "\"");
        Entity entity = rule.createLoadedEntity(helper.getLevel(), 0, new BlockPos(2, 100, 2));
        LOGGER.info("entity rule {} -> {} ({})", legacyId,
                entity == null ? "null" : entity.getType(), rule.getFailureReason());
        if (entity == null) {
            helper.fail("entity rule " + legacyId + " was skipped: " + rule.getFailureReason());
            return false;
        }
        if (!mapped.equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))) {
            helper.fail("entity rule " + legacyId + " created " + entity.getType() + " instead of " + mapped);
            return false;
        }
        return true;
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 400)
    public static void createsSubstitutedEntityRules(GameTestHelper helper) {
        assertSubstitutedEntityRule(helper, "betteranimalsplus:crab", "minecraft:spider");
        assertSubstitutedEntityRule(helper, "grimoireofgaia:goblin_feral", "minecraft:vindicator");
        assertSubstitutedEntityRule(helper, "zawa:americanbison", "minecraft:cow");

        TemplateRuleEntity removed = new TemplateRuleEntity();
        removed.parseFromText("mobID:\"reptilemod:largecroc\"");
        Entity removedEntity = removed.createLoadedEntity(helper.getLevel(), 0, new BlockPos(2, 100, 2));
        LOGGER.info("entity rule reptilemod:largecroc -> {} ({})", removedEntity, removed.getFailureReason());
        if (removedEntity != null) {
            helper.fail("Removed entity rule still created an entity: " + removedEntity.getType());
            return;
        }

        TemplateRuleEntity crab = new TemplateRuleEntity();
        crab.parseFromText("JSON:{mobID:\"betteranimalsplus:crab\",entityData:{CustomName:\"Test Crab\","
                + "PersistenceRequired:1b,crabShellSize:3.0f}}");
        Entity filtered = crab.createLoadedEntity(helper.getLevel(), 0, new BlockPos(2, 100, 2));
        if (filtered == null) {
            helper.fail("Substituted entity rule with NBT was skipped: " + crab.getFailureReason());
            return;
        }
        CompoundTag saved = new CompoundTag();
        filtered.saveWithoutId(saved);
        LOGGER.info("entity rule substituted crab -> {} keys={}", filtered.getType(), saved.getAllKeys());
        if (saved.contains("crabShellSize")) {
            helper.fail("Source-mod NBT key leaked onto the substituted entity");
            return;
        }
        if (!saved.getBoolean("PersistenceRequired")) {
            helper.fail("PersistenceRequired was not kept on the substituted entity");
            return;
        }
        helper.succeed();
    }

    private static void assertSubstitutedEntityRule(GameTestHelper helper, String legacyId, String expectedId) {
        ResourceLocation expected = ResourceLocation.tryParse(expectedId);
        TemplateRuleEntity rule = new TemplateRuleEntity();
        rule.parseFromText("mobID:\"" + legacyId + "\"");
        Entity entity = rule.createLoadedEntity(helper.getLevel(), 0, new BlockPos(2, 100, 2));
        ResourceLocation actual = entity == null ? null : BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        LOGGER.info("entity rule {} -> {} ({})", legacyId, actual, rule.getFailureReason());
        if (!expected.equals(actual)) {
            helper.fail("entity rule " + legacyId + " created " + actual + " instead of " + expected);
        }
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 1200)
    public static void dryRunPlainEntityRulesAcrossPack(GameTestHelper helper) {
        if (SiblingMods.skipUnlessLoaded(helper, "primitive_menagerie")) return;
        Map<String, int[]> tallyByNamespace = new TreeMap<>();
        Map<String, Integer> skipReasons = new TreeMap<>();
        Map<String, Integer> outcomes = new TreeMap<>();
        int legacyModSkipped = 0;
        int[] tableSkipped = {0};
        int[] tableSubstitutedCreated = {0};
        for (String resource : listTemplates()) {
            StructureTemplate template;
            try (InputStream in = TemplateRuleRegistryGameTest.class.getResourceAsStream(resource)) {
                if (in == null) continue;
                template = TemplateLoader.load(in, resource);
            } catch (Exception e) {
                helper.fail("Could not parse " + resource + ": " + e);
                return;
            }
            if (template == null || template.getTemplateData() == null) continue;
            for (var entityRule : template.getEntityRules()) {
                if (!(entityRule instanceof TemplateRuleEntity rule)) continue;
                if (rule instanceof TemplateRuleVehicle || rule instanceof TemplateRuleEntityNpc) continue;
                String namespace = rule.registryName == null ? "no mobID" : rule.registryName.getNamespace();
                int[] tally = tallyByNamespace.computeIfAbsent(namespace, key -> new int[2]);
                LegacySpawnerEntityIds.Result result = rule.registryName == null ? null
                        : LegacySpawnerEntityIds.resolve(rule.registryName);
                outcomes.merge(result == null ? "no mobID" : result.outcome().name(), 1, Integer::sum);
                boolean tableId = rule.registryName != null && EntityEquivalences.hasEntry(rule.registryName);
                Entity entity = rule.createLoadedEntity(helper.getLevel(), 0, new BlockPos(2, 100, 2));
                if (entity == null) {
                    tally[1]++;
                    skipReasons.merge(namespace + ": " + rule.getFailureReason(), 1, Integer::sum);
                    if ("primitivemobs".equals(namespace) || "thesummoner".equals(namespace)) {
                        legacyModSkipped++;
                    }
                    if (tableId && result != null && (result.isSubstituted() || result.isUnknown())) {
                        tableSkipped[0]++;
                        LOGGER.warn("Substituted entity rule was skipped: {} -> {}", rule.registryName,
                                rule.getFailureReason());
                    }
                } else {
                    tally[0]++;
                    if (tableId && result != null && result.isSubstituted()) tableSubstitutedCreated[0]++;
                }
            }
        }
        for (Map.Entry<String, int[]> entry : tallyByNamespace.entrySet()) {
            LOGGER.info("plugin=entity dry run {}: created={}, skipped={}",
                    entry.getKey(), entry.getValue()[0], entry.getValue()[1]);
        }
        LOGGER.info("plugin=entity dry run outcomes: {}", outcomes);
        LOGGER.info("plugin=entity dry run skip reasons: {}", skipReasons);
        LOGGER.info("plugin=entity dry run legacy mod skipped (primitivemobs/thesummoner): {}", legacyModSkipped);
        LOGGER.info("plugin=entity dry run table skipped/fallbacks: {}, substituted created: {}",
                tableSkipped[0], tableSubstitutedCreated[0]);
        if (tableSkipped[0] > 0) {
            helper.fail(tableSkipped[0] + " table entity rules were skipped as unknown or failed to create");
            return;
        }
        if (legacyModSkipped > 0) {
            helper.fail(legacyModSkipped + " primitivemobs/thesummoner entity rules were skipped");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 400, batch = "warhost_gates_turns0")
    public static void placesGatesWithTurns0(GameTestHelper helper) {
        assertGatePlacement(helper, 0);
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 400, batch = "warhost_gates_turns1")
    public static void placesGatesWithTurns1(GameTestHelper helper) {
        assertGatePlacement(helper, 1);
    }

    private static void assertGatePlacement(GameTestHelper helper, int turns) {
        StructureTemplateManager.loadFromResource(GATE_TEMPLATE);
        StructureTemplate template = StructureTemplateManager.get(GATE_TEMPLATE_NAME);
        if (template == null || template.getTemplateData() == null) {
            helper.fail("Could not load gate template " + GATE_TEMPLATE);
            return;
        }
        int gateRules = 0;
        for (var rule : template.getEntityRules()) {
            if (rule instanceof TemplateRuleGates) gateRules++;
        }
        if (gateRules == 0) {
            helper.fail("No awGate rules were parsed from " + GATE_TEMPLATE);
            return;
        }

        int expectedGates = gateRules;
        BlockPos origin = helper.absolutePos(new BlockPos(2, 230, 2));
        AABB area = structureArea(origin, template, turns);
        StructureBuilder.build(helper.getLevel(), origin, template, turns);

        helper.succeedWhen(() -> {
            List<EntityGate> gates = helper.getLevel()
                    .getEntitiesOfClass(EntityGate.class, area.inflate(2.0))
                    .stream()
                    .filter(g -> area.inflate(2.0).contains(new Vec3(g.getX(), g.getY(), g.getZ())))
                    .toList();
            LOGGER.info("Gate placement turns={}: rules={}, entities={}", turns, expectedGates, gates.size());
            helper.assertTrue(gates.size() == expectedGates,
                    "Expected " + expectedGates + " gates after building with turns=" + turns + ", found " + gates.size());
            for (EntityGate gate : gates) {
                BlockPos min = BlockTools.getMin(gate.pos1, gate.pos2);
                BlockPos max = BlockTools.getMax(gate.pos1, gate.pos2);
                boolean hasProxy = false;
                for (BlockPos cell : BlockPos.betweenClosed(min, max)) {
                    if (helper.getLevel().getBlockState(cell).is(AWStructureBlocks.GATE_PROXY.get())) {
                        hasProxy = true;
                        break;
                    }
                }
                helper.assertTrue(hasProxy, "Gate bounds " + min + ".." + max + " contain no warhost:gate_proxy block");
            }
            gates.forEach(Entity::discard);
        });
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 1200)
    public static void countsUncoveredGateProxies(GameTestHelper helper) {
        long totalProxyCells = 0;
        long uncovered = 0;
        for (String resource : listTemplates()) {
            StructureTemplate template;
            try (InputStream in = TemplateRuleRegistryGameTest.class.getResourceAsStream(resource)) {
                if (in == null) continue;
                template = TemplateLoader.load(in, resource);
            } catch (Exception e) {
                helper.fail("Could not parse " + resource + ": " + e);
                return;
            }
            if (template == null || template.getTemplateData() == null) continue;
            int sx = template.sizeX;
            int sy = template.sizeY;
            int sz = template.sizeZ;
            java.util.List<long[]> cuboids = new java.util.ArrayList<>();
            for (var rule : template.getEntityRules()) {
                if (!(rule instanceof TemplateRuleGates gate)) continue;
                BlockPos rulePos = gate.getPosition();
                if (rulePos == null) continue;
                BlockPos p1 = rulePos.offset(gate.getPos1());
                BlockPos p2 = rulePos.offset(gate.getPos2());
                BlockPos min = BlockTools.getMin(p1, p2);
                BlockPos max = BlockTools.getMax(p1, p2);
                cuboids.add(new long[]{min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ()});
            }
            int layer = sx * sz;
            short[] data = template.getTemplateData();
            for (int idx = 0; idx < data.length && idx < sx * sy * sz; idx++) {
                if (data[idx] == 0) continue;
                String blockName = template.getBlockRules().get((int) data[idx]);
                if (blockName == null || !blockName.endsWith(":gate_proxy")) continue;
                totalProxyCells++;
                int y = idx / layer;
                int z = (idx % layer) / sx;
                int x = idx % sx;
                boolean covered = false;
                for (long[] c : cuboids) {
                    if (x >= c[0] && x <= c[3] && y >= c[1] && y <= c[4] && z >= c[2] && z <= c[5]) {
                        covered = true;
                        break;
                    }
                }
                if (!covered) uncovered++;
            }
        }

        boolean convertsToAir = BlockStateConverter.convert("ancientwarfarestructure:gate_proxy", Map.of()).isAir();
        LOGGER.info("Gate proxy cells: total={}, uncoveredByAwGateCuboid={}, convertedToAir={}",
                totalProxyCells, uncovered, convertsToAir);
        if (uncovered > 0 && !convertsToAir) {
            helper.fail(uncovered + " gate_proxy cells are outside every awGate cuboid and would be placed as ghost blocks");
            return;
        }
        helper.succeed();
    }

    private static final String VEHICLE_TEMPLATE =
            "/assets/warhost/template/MohawkyPack1.12.2V72/towns/wall/Sarkonid Walls/SarkonidGenTownWallTower.aws";
    private static final String VEHICLE_TEMPLATE_NAME = "SarkonidGenTownWallTower";
    private static final String TRADER_TEMPLATE =
            "/assets/warhost/template/MohawkyPack1.12.2V72/towns/town structures/Empire/EmpireTownGenBlacksmithSmall.aws";
    private static final String TRADER_TEMPLATE_NAME = "EmpireTownGenBlacksmithSmall";

    @GameTest(template = "warhost:empty", timeoutTicks = 400)
    public static void legacyPositionDecoderUses112Layout(GameTestHelper helper) {
        BlockPos decoded = TemplateRuleEntityBase.fromLegacyLong(3300078387225L);
        LOGGER.info("Legacy position 3300078387225L decodes to {} (1.21 BlockPos.of gives {})",
                decoded, BlockPos.of(3300078387225L));
        if (!decoded.equals(new BlockPos(12, 23, 25))) {
            helper.fail("Expected (12, 23, 25) from legacy long, got " + decoded);
            return;
        }
        if (TemplateRuleEntityBase.toLegacyLong(decoded) != 3300078387225L) {
            helper.fail("Legacy position round-trip failed for " + decoded);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 400)
    public static void everyTemplateVehicleTypeResolves(GameTestHelper helper) {
        int[] ids = {5, 10, 9, 4, 17, 1, 16, 14, 0, 8, 11, 12};
        Map<Integer, String> resolution = new TreeMap<>();
        for (int id : ids) {
            IVehicleType type = VehicleType.getVehicleType(id);
            resolution.put(id, type == null ? "MISSING" : type.isEnabled()
                    ? type.getClass().getSimpleName() : "DISABLED");
        }
        LOGGER.info("Template vehType resolution: {}", resolution);
        for (Map.Entry<Integer, String> entry : resolution.entrySet()) {
            if (!"MISSING".equals(entry.getValue()) && !"DISABLED".equals(entry.getValue())) continue;
            helper.fail("vehType " + entry.getKey() + " does not resolve to an enabled type: " + entry.getValue());
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 600, batch = "warhost_vehicle_turns0")
    public static void placesVehicleWithTurns0(GameTestHelper helper) {
        assertVehiclePlacement(helper, 0);
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 600, batch = "warhost_vehicle_turns1")
    public static void placesVehicleWithTurns1(GameTestHelper helper) {
        assertVehiclePlacement(helper, 1);
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 600)
    public static void placesTraderWithTurns0(GameTestHelper helper) {
        assertTraderPlacement(helper, 0);
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 600)
    public static void placesTraderWithTurns1(GameTestHelper helper) {
        assertTraderPlacement(helper, 1);
    }

    private static void assertVehiclePlacement(GameTestHelper helper, int turns) {
        StructureTemplate template = loadTemplate(VEHICLE_TEMPLATE, VEHICLE_TEMPLATE_NAME, helper);
        if (template == null) return;
        int rules = 0;
        TemplateRuleVehicle rule = null;
        for (var entityRule : template.getEntityRules()) {
            if (entityRule instanceof TemplateRuleVehicle vehicleRule) {
                rules++;
                rule = vehicleRule;
            }
        }
        if (rules == 0 || rule == null) {
            helper.fail("No AWVehicle rule parsed from " + VEHICLE_TEMPLATE);
            return;
        }
        int expectedRules = rules;
        int expectedType = rule.getEntityData() == null ? -1 : rule.getEntityData().getInt("vehType");
        int expectedMaterial = rule.getEntityData() == null ? -1 : rule.getEntityData().getInt("matLvl");
        BlockPos origin = helper.absolutePos(new BlockPos(2, 230, 2));
        AABB area = structureArea(origin, template, turns);
        StructureBuilder.build(helper.getLevel(), origin, template, turns);

        helper.succeedWhen(() -> {
            List<VehicleBase> vehicles = helper.getLevel()
                    .getEntitiesOfClass(VehicleBase.class, area.inflate(32))
                    .stream()
                    .filter(v -> area.inflate(1.0).contains(new Vec3(v.getX(), v.getY(), v.getZ())))
                    .toList();
            LOGGER.info("Vehicle placement turns={}: rules={}, entities={}", turns, expectedRules, vehicles.size());
            helper.assertTrue(vehicles.size() == expectedRules,
                    "Expected " + expectedRules + " vehicles with turns=" + turns + ", found " + vehicles.size());
            VehicleBase vehicle = vehicles.get(0);
            LOGGER.info("Placed vehicle: vehType={}, matLvl={}, yaw={}, turret={}",
                    vehicle.vehicleType.getGlobalVehicleType(), vehicle.vehicleMaterialLevel,
                    vehicle.getYRot(), vehicle.localTurretRotation);
            helper.assertTrue(vehicle.vehicleType.getGlobalVehicleType() == expectedType
                            && vehicle.vehicleMaterialLevel == expectedMaterial,
                    "Vehicle type/material mismatch: expected " + expectedType + "/" + expectedMaterial
                            + ", got " + vehicle.vehicleType.getGlobalVehicleType() + "/" + vehicle.vehicleMaterialLevel);
            helper.assertTrue(area.inflate(1.0).contains(new Vec3(vehicle.getX(), vehicle.getY(), vehicle.getZ())),
                    "Vehicle is outside the structure bounds: " + vehicle.position());
            vehicles.forEach(Entity::discard);
        });
    }

    private static void assertTraderPlacement(GameTestHelper helper, int turns) {
        StructureTemplate template = loadTemplate(TRADER_TEMPLATE, TRADER_TEMPLATE_NAME, helper);
        if (template == null) return;
        int rules = 0;
        TemplateRuleEntityNpc rule = null;
        for (var entityRule : template.getEntityRules()) {
            if (entityRule instanceof TemplateRuleEntityNpc npcRule && npcRule.registryName != null
                    && npcRule.registryName.getPath().equals("faction.trader")) {
                rules++;
                rule = npcRule;
            }
        }
        if (rules == 0 || rule == null) {
            helper.fail("No AWNpc faction.trader rule parsed from " + TRADER_TEMPLATE);
            return;
        }
        BlockPos origin = helper.absolutePos(new BlockPos(2, 230, 2));
        StructureBuilder.build(helper.getLevel(), origin, template, turns);
        AABB area = structureArea(origin, template, turns);
        List<NpcFactionTrader> nearby = helper.getLevel().getEntitiesOfClass(NpcFactionTrader.class, area.inflate(32));
        List<NpcFactionTrader> traders = nearby.stream()
                .filter(t -> area.inflate(1.0).contains(new Vec3(t.getX(), t.getY(), t.getZ()))).toList();
        LOGGER.info("Trader placement turns={}: rules={}, entities={}", turns, rules, traders.size());
        if (traders.size() != rules) {
            helper.fail("Expected " + rules + " traders with turns=" + turns + ", found " + traders.size());
            return;
        }
        String expectedFaction = rule.getEntityData() == null ? "" : rule.getEntityData().getString("factionName");
        for (NpcFactionTrader trader : traders) {
            LOGGER.info("Placed trader: type={}, faction={}, yaw={}",
                    trader.getType().getDescriptionId(), trader.getFaction(), trader.getYRot());
            if (!expectedFaction.equals(trader.getFaction())) {
                helper.fail("Expected faction " + expectedFaction + ", got " + trader.getFaction());
                return;
            }
            if (!area.inflate(1.0).contains(new Vec3(trader.getX(), trader.getY(), trader.getZ()))) {
                helper.fail("Trader is outside the structure bounds: " + trader.position());
                return;
            }
        }
        traders.forEach(Entity::discard);
        helper.succeed();
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 1200)
    public static void dryRunNpcAndVehicleRules(GameTestHelper helper) {
        Map<String, Integer> produced = new TreeMap<>();
        Map<String, Integer> failures = new TreeMap<>();
        Map<String, Integer> mobIds = new TreeMap<>();
        Set<String> sanitizedKeys = new java.util.TreeSet<>();
        Map<String, Integer> equipmentLoaded = new TreeMap<>();
        int[] attributesRemoved = {0};
        String[] equipmentSample = {""};
        for (String resource : listTemplates()) {
            StructureTemplate template;
            try (InputStream in = TemplateRuleRegistryGameTest.class.getResourceAsStream(resource)) {
                if (in == null) continue;
                template = TemplateLoader.load(in, resource);
            } catch (Exception e) {
                helper.fail("Could not parse " + resource + ": " + e);
                return;
            }
            if (template == null || template.getTemplateData() == null) continue;
            for (var entityRule : template.getEntityRules()) {
                if (!(entityRule instanceof TemplateRuleEntity rule)) continue;
                String plugin = rule instanceof TemplateRuleVehicle ? "AWVehicle"
                        : rule instanceof TemplateRuleEntityNpc ? "AWNpc" : null;
                if (plugin == null) continue;
                if (rule.registryName != null) {
                    mobIds.merge(plugin + ":" + rule.registryName, 1, Integer::sum);
                }
                Entity entity = rule.createLoadedEntity(helper.getLevel(), 0, new BlockPos(2, 100, 2));
                if (entity == null) {
                    failures.merge(plugin + ": " + rule.getFailureReason(), 1, Integer::sum);
                } else {
                    produced.merge(plugin, 1, Integer::sum);
                    CompoundTag original = rule.getEntityData();
                    if (original != null) {
                        CompoundTag clean = TemplateRuleEntityBase.sanitizeEntityData(original, entity);
                        for (String key : original.getAllKeys()) {
                            if (!clean.contains(key)) sanitizedKeys.add(key);
                        }
                        if (original.contains("Attributes", net.minecraft.nbt.Tag.TAG_LIST)
                                && clean.contains("Attributes", net.minecraft.nbt.Tag.TAG_LIST)) {
                            attributesRemoved[0] += original.getList("Attributes", net.minecraft.nbt.Tag.TAG_COMPOUND).size()
                                    - clean.getList("Attributes", net.minecraft.nbt.Tag.TAG_COMPOUND).size();
                        }
                    }
                    if (entity instanceof NpcBase npc) {
                        var held = npc.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                        if (!held.isEmpty()) {
                            equipmentLoaded.merge(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                    .getKey(held.getItem()).toString(), 1, Integer::sum);
                        }
                        if (equipmentSample[0].isEmpty()) {
                            equipmentSample[0] = rule.registryName + " mainhand="
                                    + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(held.getItem())
                                    + " count=" + held.getCount();
                        }
                    }
                }
            }
        }
        LOGGER.info("Dry run produced entities: {}", produced);
        LOGGER.info("Dry run failures by reason: {}", failures);
        LOGGER.info("Dry run mobIDs: {}", mobIds);
        LOGGER.info("Dry run sanitized entityData keys: {}, attribute entries removed: {}",
                sanitizedKeys, attributesRemoved[0]);
        LOGGER.info("Dry run 1.12 equipment loaded (mainhand id -> count): {}", equipmentLoaded);
        LOGGER.info("Dry run 1.12 equipment sample: {}", equipmentSample[0]);
        helper.succeed();
    }

    private static StructureTemplate loadTemplate(String resource, String name, GameTestHelper helper) {
        StructureTemplateManager.loadFromResource(resource);
        StructureTemplate template = StructureTemplateManager.get(name);
        if (template == null || template.getTemplateData() == null) {
            helper.fail("Could not load template " + resource);
            return null;
        }
        return template;
    }

    private static AABB structureArea(BlockPos origin, StructureTemplate template, int turns) {
        boolean swapped = (turns & 1) != 0;
        int sizeX = swapped ? template.sizeZ : template.sizeX;
        int sizeZ = swapped ? template.sizeX : template.sizeZ;
        BlockPos min = origin.offset(-template.offsetX, -template.offsetY, -template.offsetZ);
        BlockPos max = min.offset(sizeX - 1, template.sizeY - 1, sizeZ - 1);
        return new AABB(Vec3.atLowerCornerOf(min),
                new Vec3(max.getX() + 1, max.getY() + 1, max.getZ() + 1));
    }

    private static List<String> listTemplates() {
        try {
            return FullPackConversionGameTest.listTemplates(TEMPLATE_ROOT);
        } catch (Exception e) {
            LOGGER.warn("Could not enumerate templates under {}", TEMPLATE_ROOT, e);
            return List.of();
        }
    }

    private TemplateRuleRegistryGameTest() {
    }
}
