package com.skd.warhost.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.skd.warhost.core.entity.compat.IEntityWithComplexSpawn;
import com.skd.warhost.core.network.PacketSpawnData;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.entity.faction.NpcFactionMounted;
import com.skd.warhost.npc.init.AWNPCEntities;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.init.AWVehicleEntities;
import net.fabricmc.fabric.impl.networking.AbstractChanneledNetworkAddon;
import net.fabricmc.fabric.impl.networking.server.ServerNetworkingImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class NpcFixesGameTest {
    @GameTest(template = "warhost:empty")
    public static void npcNamesUseExpectedKeysAndExistingTranslations(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        JsonObject lang;
        try (InputStream stream = NpcFixesGameTest.class.getResourceAsStream("/assets/warhost/lang/en_us.json")) {
            if (stream == null) {
                helper.fail("Could not load /assets/warhost/lang/en_us.json from the mod resources");
                return;
            }
            lang = JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
                    .getAsJsonObject();
        } catch (Exception e) {
            helper.fail("Could not read en_us.json: " + e);
            return;
        }

        Map<String, EntityType<? extends NpcBase>> types = new LinkedHashMap<>();
        types.put("npc_faction", AWNPCEntities.NPC_FACTION.get());
        for (AWNPCEntities.NpcDeclaration declaration : AWNPCEntities.getNpcMap().values()) {
            if (NpcFaction.class.isAssignableFrom(declaration.getEntityClass())) {
                types.put(declaration.getNpcType(), declaration.getEntityType());
            }
        }
        List<String> failures = new ArrayList<>();
        for (Map.Entry<String, EntityType<? extends NpcBase>> entry : types.entrySet()) {
            NpcBase created = entry.getValue().create(level);
            if (!(created instanceof NpcFaction npc)) {
                failures.add(entry.getKey() + " did not create an NpcFaction");
                continue;
            }
            npc.setCanDespawn();
            String typeName = npc.getNpcType();
            String key = translatableKey(npc.getName());
            String expectedKey = "entity.warhost.faction." + typeName + ".name";
            if (key == null) {
                failures.add(entry.getKey() + " name is not translatable: " + npc.getName());
            } else {
                if (key.contains("..")) {
                    failures.add(entry.getKey() + " produced a double-dot key: " + key);
                }
                if (!key.equals(expectedKey)) {
                    failures.add(entry.getKey() + " produced key " + key + " instead of " + expectedKey);
                }
                // npc_faction is the abstract base type: it is never spawned and has no name on any loader.
                if (entry.getValue() != AWNPCEntities.NPC_FACTION.get()
                        && (!lang.has(key) || lang.get(key).isJsonNull())) {
                    failures.add("en_us.json is missing " + key + " for " + entry.getKey());
                }
            }

            npc.setFactionNameAndDefaults("empire");
            String factionKey = translatableKey(npc.getName());
            String expectedFactionKey = "entity.warhost.empire." + npc.getNpcType() + ".name";
            if (factionKey == null || !factionKey.equals(expectedFactionKey) || !factionKey.contains("empire")) {
                failures.add(entry.getKey() + " with faction empire produced " + factionKey
                        + " instead of " + expectedFactionKey);
            }

            npc.setCustomName(Component.literal("Custom " + entry.getKey()));
            String custom = npc.getName().getString();
            if (!custom.equals("Custom " + entry.getKey())) {
                failures.add(entry.getKey() + " with custom name returned " + custom);
            }
        }
        if (!failures.isEmpty()) {
            helper.fail("NPC name checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty")
    public static void mountedNpcHorseLivesDefaultsAndRoundTrips(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        EntityType<? extends NpcBase> type = AWNPCEntities.NPC_FACTION_CAVALRY.get();
        NpcFactionMounted noKey = (NpcFactionMounted) type.create(level);
        if (noKey == null) {
            helper.fail("Could not create NpcFactionMounted");
            return;
        }
        noKey.readAdditionalSaveData(new CompoundTag());
        if (!noKey.isHorseAlive()) {
            helper.fail("NpcFactionMounted without horseLives tag reported horse dead, expected alive");
            return;
        }

        NpcFactionMounted falseTag = (NpcFactionMounted) type.create(level);
        CompoundTag deadTag = new CompoundTag();
        deadTag.putBoolean("horseLives", false);
        falseTag.readAdditionalSaveData(deadTag);
        if (falseTag.isHorseAlive()) {
            helper.fail("NpcFactionMounted with horseLives=false reported horse alive, expected dead");
            return;
        }

        NpcFactionMounted alive = (NpcFactionMounted) type.create(level);
        CompoundTag savedAlive = new CompoundTag();
        alive.addAdditionalSaveData(savedAlive);
        NpcFactionMounted loadedAlive = (NpcFactionMounted) type.create(level);
        loadedAlive.readAdditionalSaveData(savedAlive);
        if (!loadedAlive.isHorseAlive()) {
            helper.fail("NpcFactionMounted alive flag did not survive save/load; expected true, got false");
            return;
        }

        NpcFactionMounted killed = (NpcFactionMounted) type.create(level);
        killed.setHorseKilled();
        CompoundTag savedDead = new CompoundTag();
        killed.addAdditionalSaveData(savedDead);
        NpcFactionMounted loadedDead = (NpcFactionMounted) type.create(level);
        loadedDead.readAdditionalSaveData(savedDead);
        if (loadedDead.isHorseAlive()) {
            helper.fail("NpcFactionMounted dead horse flag did not survive save/load; expected false, got true");
            return;
        }
        noKey.discard();
        falseTag.discard();
        alive.discard();
        loadedAlive.discard();
        killed.discard();
        loadedDead.discard();
        helper.succeed();
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 100)
    public static void mountedNpcsUseEntityTypeRidingOffsetOnHorse(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        EntityType<Horse> horseType = EntityType.HORSE;
        Horse horse = horseType.create(level);
        if (horse == null) {
            helper.fail("Could not create a horse");
            return;
        }
        horse.setTamed(true);
        horse.equipSaddle(new ItemStack(Items.SADDLE), SoundSource.PLAYERS);
        if (!horse.isSaddled()) {
            helper.fail("Horse is not saddled after saddle()");
            horse.discard();
            return;
        }
        horse.setNoAi(true);
        horse.setNoGravity(true);
        BlockPos origin = helper.absolutePos(new BlockPos(1, 1, 1));
        horse.moveTo(origin.getX() + 0.5D, origin.getY() + 2.0D, origin.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(horse);

        Map<String, EntityType<? extends NpcBase>> types = new LinkedHashMap<>();
        types.put("npc_faction", AWNPCEntities.NPC_FACTION.get());
        for (AWNPCEntities.NpcDeclaration declaration : AWNPCEntities.getNpcMap().values()) {
            types.put(declaration.getNpcType(), declaration.getEntityType());
        }
        List<String> failures = new ArrayList<>();
        net.minecraft.world.entity.decoration.ArmorStand baselineStand =
                EntityType.ARMOR_STAND.create(level);
        try {
            if (baselineStand == null) {
                helper.fail("Could not create armor stand baseline passenger");
                return;
            }
            baselineStand.setNoGravity(true);
            baselineStand.moveTo(horse.getX(), horse.getY(), horse.getZ(), 0.0F, 0.0F);
            baselineStand.startRiding(horse, true);
            horse.tick();
            baselineStand.rideTick();
            double horsePassengerAttachmentY = baselineStand.getY();
            baselineStand.stopRiding();
            baselineStand.discard();
            for (Map.Entry<String, EntityType<? extends NpcBase>> entry : types.entrySet()) {
                NpcBase created = entry.getValue().create(level);
                if (created == null) {
                    failures.add(entry.getKey() + ": could not create entity");
                    continue;
                }
                created.setNoAi(true);
                created.setNoGravity(true);
                created.moveTo(horse.getX(), horse.getY(), horse.getZ(), 0.0F, 0.0F);
                created.startRiding(horse, true);
                horse.tick();
                created.rideTick();
                double expected = expectedRidingOffset(created.getType());
                double actual = created.getY() - horsePassengerAttachmentY;
                if (!Double.isFinite(expected)) {
                    failures.add(entry.getKey() + ": entity type has no configured attachment point");
                } else if (Math.abs(actual - expected) > 0.0001D) {
                    failures.add(entry.getKey() + ": npc.y - horsePassengerAttachmentY = " + actual
                            + " but entity type attachment offset = " + expected);
                }
                created.stopRiding();
                created.discard();
            }
        } finally {
            for (net.minecraft.world.entity.Entity passenger : new ArrayList<>(horse.getPassengers())) {
                passenger.stopRiding();
                passenger.discard();
            }
            if (baselineStand != null && !baselineStand.isRemoved()) {
                baselineStand.discard();
            }
            horse.discard();
        }
        if (!failures.isEmpty()) {
            helper.fail("Riding offset checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "warhost:empty", timeoutTicks = 100)
    public static void trackingComplexSpawnEntitySendsSpawnData(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        TestPlayers test = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        VehicleBase vehicle = null;
        try {
            test.drainOutboundMessages();
            vehicle = AWVehicleEntities.VEHICLE.get().create(level);
            if (vehicle == null) {
                helper.fail("Could not create VehicleBase");
                return;
            }
            if (!(vehicle instanceof IEntityWithComplexSpawn)) {
                helper.fail("VehicleBase does not implement IEntityWithComplexSpawn");
                return;
            }
            vehicle.moveTo(pos.getX() + 2.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(vehicle);
            int vehicleId = vehicle.getId();
            TestPlayers trackedPlayer = test;
            VehicleBase trackedVehicle = vehicle;
            // The embedded connection never acknowledges chunks, so the tracker would not pair it by itself:
            // use the vanilla pairing call. It does not announce its channels either, so do it here.
            declareSpawnDataChannel(test.player());
            new ServerEntity(level, vehicle, 1, false, packet -> { }).addPairing(test.player());
            helper.runAfterDelay(1, () -> {
                List<String> seen = new ArrayList<>();
                boolean found = false;
                boolean spawned = false;
                String inspectionError = null;
                try {
                    try {
                        Field entityId = PacketSpawnData.class.getDeclaredField("entityId");
                        entityId.setAccessible(true);
                        List<Object> messages = new ArrayList<>();
                        for (Object message : trackedPlayer.outboundMessages()) {
                            if (message instanceof ClientboundBundlePacket bundle) {
                                bundle.subPackets().forEach(messages::add);
                            } else {
                                messages.add(message);
                            }
                        }
                        for (Object message : messages) {
                            Object payload = message;
                            if (message instanceof ClientboundAddEntityPacket add && add.getId() == vehicleId) {
                                spawned = true;
                            }
                            if (message instanceof ClientboundCustomPayloadPacket packet) {
                                payload = packet.payload();
                            }
                            if (payload instanceof PacketSpawnData spawnData) {
                                int id = entityId.getInt(spawnData);
                                seen.add("PacketSpawnData(id=" + id + ")");
                                if (id == vehicleId) {
                                    if (!spawned) {
                                        inspectionError = "PacketSpawnData was sent before the entity's own spawn packet";
                                    }
                                    found = true;
                                }
                            } else if (payload instanceof CustomPacketPayload custom) {
                                seen.add(custom.getClass().getName() + "(" + custom.type().id() + ")");
                            } else {
                                seen.add(String.valueOf(message.getClass().getName()));
                            }
                        }
                    } catch (ReflectiveOperationException e) {
                        inspectionError = "Could not inspect PacketSpawnData entityId: " + e;
                    }
                } finally {
                    trackedPlayer.remove();
                    trackedVehicle.discard();
                }
                if (inspectionError != null) {
                    helper.fail(inspectionError);
                    return;
                }
                if (!found) {
                    helper.fail("No PacketSpawnData for tracked vehicle id " + vehicleId
                            + " was sent to player; outbound payloads observed: " + seen);
                    return;
                }
                helper.succeed();
            });
        } catch (RuntimeException e) {
            if (test.player() != null) {
                test.remove();
            }
            if (vehicle != null) {
                vehicle.discard();
            }
            throw e;
        }
    }

    private static void declareSpawnDataChannel(ServerPlayer player) {
        try {
            Field channels = AbstractChanneledNetworkAddon.class.getDeclaredField("sendableChannels");
            channels.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<ResourceLocation> sendable =
                    (Set<ResourceLocation>) channels.get(ServerNetworkingImpl.getAddon(player.connection));
            sendable.add(PacketSpawnData.TYPE.id());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not declare the spawn data channel: " + e, e);
        }
    }

    private static String translatableKey(Component component) {
        if (component.getContents() instanceof TranslatableContents contents) {
            return contents.getKey();
        }
        return null;
    }

    private static double expectedRidingOffset(EntityType<?> type) {
        EntityAttachments attachments = type.getDimensions().attachments();
        Vec3 vehicle = attachments.get(EntityAttachment.VEHICLE, 0, 1.0F);
        if (vehicle != null && Math.abs(vehicle.y) > 1.0E-6D) {
            // The rider's own VEHICLE attachment is subtracted from the mount's passenger point.
            return -vehicle.y;
        }
        Vec3 passenger = attachments.get(EntityAttachment.PASSENGER, 0, 1.0F);
        if (passenger != null && Math.abs(passenger.y) > 1.0E-6D) {
            return passenger.y;
        }
        return Double.NaN;
    }

    public NpcFixesGameTest() {
    }
}
