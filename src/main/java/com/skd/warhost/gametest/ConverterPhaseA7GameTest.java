package com.skd.warhost.gametest;

import com.skd.warhost.core.item.ItemBackpack;
import com.skd.warhost.npc.entity.NpcWorker;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.structure.template.TemplateRuleEntity;
import com.skd.warhost.structure.tile.LegacySpawnerEntityIds;
import com.skd.warhost.structure.tile.SpawnerSettings;
import com.skd.warhost.structure.util.LegacyItemStacks;
import com.skd.warhost.vehicle.item.VehicleItemData;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

@GameTestHolder("warhost")
@PrefixGameTestTemplate(false)
public final class ConverterPhaseA7GameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("warhost-phase-a7-test");

    private static final ResourceLocation NPC_WORKER =
            ResourceLocation.fromNamespaceAndPath("ancientwarfarenpc", "aw_npc_worker");

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void resolvesAwNpcWorkerAsWorkerNpc(GameTestHelper helper) {
        LegacySpawnerEntityIds.Result resolved = LegacySpawnerEntityIds.resolve(NPC_WORKER);
        LOGGER.info("aw_npc_worker resolved to outcome={}, npcType={}", resolved.outcome(), resolved.npcType());
        if (!resolved.isNpc() || !"worker".equals(resolved.npcType())) {
            helper.fail("aw_npc_worker did not resolve to an NPC of type worker: " + resolved.outcome()
                    + "/" + resolved.npcType());
            return;
        }
        Entity entity = SpawnerSettings.createEntity(helper.getLevel(), resolved.storedId(), null);
        if (!(entity instanceof NpcWorker)) {
            helper.fail("aw_npc_worker did not create an NpcWorker: " + entity);
            return;
        }
        if (entity instanceof NpcFaction) {
            helper.fail("aw_npc_worker created a faction NPC instead of a plain worker");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void convertsVehicleSpawnerAndBackpackDamage(GameTestHelper helper) {
        LegacyItemStacks.resetCounters();
        ItemStack vehicleNine = upgraded(helper,
                "{id:\"ancientwarfarevehicle:spawner\",Count:1b,Damage:9s,tag:{spawnData:{level:2}}}");
        if (VehicleItemData.getVehicleType(vehicleNine) != 9 || VehicleItemData.getLevel(vehicleNine) != 2) {
            helper.fail("Vehicle spawner Damage 9 -> type " + VehicleItemData.getVehicleType(vehicleNine)
                    + ", level " + VehicleItemData.getLevel(vehicleNine));
            return;
        }
        // Same legacy tag, different Damage: the conversion cache must not collapse both stacks.
        ItemStack vehicleThree = upgraded(helper,
                "{id:\"ancientwarfarevehicle:spawner\",Count:1b,Damage:3s,tag:{spawnData:{level:2}}}");
        if (VehicleItemData.getVehicleType(vehicleThree) != 3) {
            helper.fail("Vehicle spawner Damage 3 was cached as type "
                    + VehicleItemData.getVehicleType(vehicleThree));
            return;
        }

        ItemStack backpack = upgraded(helper, "{id:\"ancientwarfare:backpack\",Count:1b,Damage:2s}");
        if (ItemBackpack.getSize(backpack) != 2) {
            helper.fail("Backpack Damage 2 -> size " + ItemBackpack.getSize(backpack));
            return;
        }
        ItemStack largeBackpack = upgraded(helper, "{id:\"ancientwarfare:backpack\",Count:1b,Damage:7s}");
        if (ItemBackpack.getSize(largeBackpack) != 3) {
            helper.fail("Backpack Damage 7 was not clamped to 3: " + ItemBackpack.getSize(largeBackpack));
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void upgradesLegacyPaintingData(GameTestHelper helper) {
        CompoundTag painting = parse(helper, "{id:\"minecraft:painting\",Motive:\"Kebab\",Facing:2b,"
                + "TileX:1,TileY:2,TileZ:3}");
        CompoundTag fixed = TemplateRuleEntity.upgradeEntityData(painting, helper.getLevel().registryAccess(),
                ResourceLocation.withDefaultNamespace("painting"));
        LOGGER.info("Upgraded painting data: {}", fixed);
        if (!"minecraft:kebab".equals(fixed.getString("variant"))) {
            helper.fail("Painting Motive was not upgraded to variant minecraft:kebab: " + fixed);
            return;
        }
        if (!fixed.contains("facing")) {
            helper.fail("Painting facing was not present after the entity fixer: " + fixed);
            return;
        }

        CompoundTag untouched = TemplateRuleEntity.upgradeEntityData(painting.copy(),
                helper.getLevel().registryAccess(), NPC_WORKER);
        if (!"Kebab".equals(untouched.getString("Motive")) || untouched.contains("variant")) {
            helper.fail("Non-vanilla entity data was passed through the vanilla fixer: " + untouched);
            return;
        }
        helper.succeed();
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
        Optional<CompoundTag> result = LegacyItemStacks.upgradeStack(parse(helper, value),
                helper.getLevel().registryAccess());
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

    private ConverterPhaseA7GameTest() {
    }
}
