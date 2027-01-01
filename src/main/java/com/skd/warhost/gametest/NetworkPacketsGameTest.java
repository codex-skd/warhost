package com.skd.warhost.gametest;

import com.skd.warhost.automation.network.PacketAutomationGui;
import com.skd.warhost.core.input.IItemKeyInterface.ItemAltFunction;
import com.skd.warhost.core.network.PacketBlockEvent;
import com.skd.warhost.core.network.PacketEntity;
import com.skd.warhost.core.network.PacketGui;
import com.skd.warhost.core.network.PacketItemInteraction;
import com.skd.warhost.core.network.PacketItemMouseScroll;
import com.skd.warhost.core.network.PacketManualReload;
import com.skd.warhost.core.network.PacketResearchInit;
import com.skd.warhost.core.network.PacketResearchStart;
import com.skd.warhost.core.network.PacketResearchUpdate;
import com.skd.warhost.core.network.PacketSpawnData;
import com.skd.warhost.core.research.ResearchData;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.faction.FactionEntry;
import com.skd.warhost.npc.init.AWNPCEntities;
import com.skd.warhost.npc.network.PacketExtendedReachAttack;
import com.skd.warhost.npc.network.PacketFactionUpdate;
import com.skd.warhost.npc.network.PacketNpcCommand;
import com.skd.warhost.npc.network.PacketNpcGui;
import com.skd.warhost.npc.network.PacketTeamMembershipUpdate;
import com.skd.warhost.npc.network.PacketTeamStandingUpdate;
import com.skd.warhost.npc.network.PacketTeamStandingsUpdate;
import com.skd.warhost.npc.npc_command.NpcCommand;
import com.skd.warhost.npc.registry.FactionRegistry;
import com.skd.warhost.structure.gamedata.StructureEntry;
import com.skd.warhost.structure.network.PacketHighlightBlock;
import com.skd.warhost.structure.network.PacketShowBoundingBoxes;
import com.skd.warhost.structure.network.PacketSoundBlockPlayerSpecValues;
import com.skd.warhost.structure.network.PacketStructure;
import com.skd.warhost.structure.network.PacketStructureEntry;
import com.skd.warhost.structure.network.PacketStructureRemove;
import com.skd.warhost.structure.template.build.StructureBB;
import com.skd.warhost.structure.tile.TileSoundBlock;
import com.skd.warhost.structure.util.BlockHighlightInfo;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.init.AWVehicleEntities;
import com.skd.warhost.vehicle.network.PacketAimUpdate;
import com.skd.warhost.vehicle.network.PacketAmmoSelect;
import com.skd.warhost.vehicle.network.PacketAmmoUpdate;
import com.skd.warhost.vehicle.network.PacketFireUpdate;
import com.skd.warhost.vehicle.network.PacketPackCommand;
import com.skd.warhost.vehicle.network.PacketSingleAmmoUpdate;
import com.skd.warhost.vehicle.network.PacketTurretAnglesUpdate;
import com.skd.warhost.vehicle.network.PacketUpgradeUpdate;
import com.skd.warhost.vehicle.network.PacketVehicleInput;
import com.skd.warhost.vehicle.network.PacketVehicleMove;
import com.skd.warhost.vehicle.upgrades.VehicleUpgradeSpeed;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.impl.networking.PayloadTypeRegistryImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class NetworkPacketsGameTest {
    private static final ResourceLocation TEST_TEAM =
            ResourceLocation.fromNamespaceAndPath("warhost", "test_team");

    @FunctionalInterface
    private interface PayloadFactory {
        CustomPacketPayload create(Fixture fixture);
    }

    private static final class Fixture {
        final VehicleBase vehicle;
        final NpcBase npc;

        Fixture(VehicleBase vehicle, NpcBase npc) {
            this.vehicle = vehicle;
            this.npc = npc;
        }
    }

    private static final class PacketCase {
        final CustomPacketPayload.Type<?> type;
        final boolean toClient;
        final boolean toServer;
        final Class<? extends CustomPacketPayload> packetClass;
        final PayloadFactory factory;

        PacketCase(CustomPacketPayload.Type<?> type, boolean toClient, boolean toServer,
                   Class<? extends CustomPacketPayload> packetClass, PayloadFactory factory) {
            this.type = type;
            this.toClient = toClient;
            this.toServer = toServer;
            this.packetClass = packetClass;
            this.factory = factory;
        }
    }

    private static PacketCase s2c(CustomPacketPayload.Type<?> type,
                                  Class<? extends CustomPacketPayload> packetClass, PayloadFactory factory) {
        return new PacketCase(type, true, false, packetClass, factory);
    }

    private static PacketCase c2s(CustomPacketPayload.Type<?> type,
                                  Class<? extends CustomPacketPayload> packetClass, PayloadFactory factory) {
        return new PacketCase(type, false, true, packetClass, factory);
    }

    private static PacketCase both(CustomPacketPayload.Type<?> type,
                                   Class<? extends CustomPacketPayload> packetClass, PayloadFactory factory) {
        return new PacketCase(type, true, true, packetClass, factory);
    }

    private static List<PacketCase> cases() {
        List<PacketCase> cases = new ArrayList<>();
        cases.add(s2c(PacketManualReload.TYPE, PacketManualReload.class,
                fixture -> new PacketManualReload()));
        cases.add(s2c(PacketResearchInit.TYPE, PacketResearchInit.class, fixture -> {
            ResearchData data = new ResearchData();
            data.onPlayerLogin("TestPlayer");
            data.addResearchTo("TestPlayer", "warhost:test_goal");
            return new PacketResearchInit(data);
        }));
        cases.add(s2c(PacketResearchStart.TYPE, PacketResearchStart.class,
                fixture -> new PacketResearchStart("TestPlayer", "warhost:test_goal", true)));
        cases.add(s2c(PacketStructure.TYPE, PacketStructure.class, fixture -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("name", "test_structure");
            tag.putInt("sizeX", 3);
            tag.putInt("sizeY", 4);
            tag.putInt("sizeZ", 5);
            tag.putBoolean("valid", true);
            return new PacketStructure(tag);
        }));
        cases.add(s2c(PacketStructureEntry.TYPE, PacketStructureEntry.class, fixture -> {
            StructureBB bb = new StructureBB(new BlockPos(10, 64, -20), new BlockPos(15, 70, -14));
            StructureEntry entry = new StructureEntry(bb, "test_structure", 42, 0, -1);
            return new PacketStructureEntry(4, 12, -7, entry);
        }));
        cases.add(s2c(PacketStructureRemove.TYPE, PacketStructureRemove.class,
                fixture -> new PacketStructureRemove("test_structure")));
        cases.add(s2c(PacketShowBoundingBoxes.TYPE, PacketShowBoundingBoxes.class,
                fixture -> new PacketShowBoundingBoxes(true)));
        cases.add(s2c(PacketHighlightBlock.TYPE, PacketHighlightBlock.class,
                fixture -> new PacketHighlightBlock(new BlockHighlightInfo(new BlockPos(4, 65, -8), 0xff00ff00, 200))));
        cases.add(s2c(PacketFactionUpdate.TYPE, PacketFactionUpdate.class, fixture -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("type", "faction_update");
            tag.putString("factionName", "test_faction");
            tag.putInt("standing", 42);
            return new PacketFactionUpdate(tag);
        }));
        cases.add(s2c(PacketTeamMembershipUpdate.TYPE, PacketTeamMembershipUpdate.class,
                fixture -> new PacketTeamMembershipUpdate(TEST_TEAM, "TestPlayer",
                        PacketTeamMembershipUpdate.Action.ADD)));
        cases.add(s2c(PacketTeamStandingUpdate.TYPE, PacketTeamStandingUpdate.class,
                fixture -> new PacketTeamStandingUpdate(TEST_TEAM, "TestFaction", 25)));
        cases.add(s2c(PacketTeamStandingsUpdate.TYPE, PacketTeamStandingsUpdate.class, fixture -> {
            FactionEntry entry = new FactionEntry();
            for (String name : FactionRegistry.getFactionNames()) {
                if (FactionRegistry.getFaction(name).getStandingSettings().canPlayerStandingChange()) {
                    entry.setStandingFor(name, 1337);
                    break;
                }
            }
            return new PacketTeamStandingsUpdate(TEST_TEAM, entry);
        }));
        cases.add(s2c(PacketAmmoUpdate.TYPE, PacketAmmoUpdate.class, fixture -> {
            CompoundTag ammo = new CompoundTag();
            ammo.putString("selected", "warhost:test_ammo");
            ammo.putInt("count", 17);
            return new PacketAmmoUpdate(fixture.vehicle, ammo);
        }));
        cases.add(s2c(PacketSingleAmmoUpdate.TYPE, PacketSingleAmmoUpdate.class,
                fixture -> new PacketSingleAmmoUpdate(fixture.vehicle, "warhost:test_ammo", 17)));
        cases.add(s2c(PacketTurretAnglesUpdate.TYPE, PacketTurretAnglesUpdate.class,
                fixture -> new PacketTurretAnglesUpdate(fixture.vehicle, 12.5F, -33.25F)));
        cases.add(s2c(PacketUpgradeUpdate.TYPE, PacketUpgradeUpdate.class,
                fixture -> new PacketUpgradeUpdate(fixture.vehicle)));
        cases.add(s2c(PacketVehicleMove.TYPE, PacketVehicleMove.class,
                fixture -> new PacketVehicleMove(fixture.vehicle,
                        1.5D, 70.25D, -3.75D, true, 0.6F, 90.5F, -12.25F)));

        cases.add(c2s(PacketSoundBlockPlayerSpecValues.TYPE, PacketSoundBlockPlayerSpecValues.class, fixture -> {
            TileSoundBlock.PersistentValues values = new TileSoundBlock.PersistentValues();
            CompoundTag tag = new CompoundTag();
            tag.putLong("lastTimePlayerNear", 123456789L);
            tag.putBoolean("stopped", true);
            tag.putInt("numberOfTimesRepeated", 3);
            values.deserializeNBT(tag);
            return new PacketSoundBlockPlayerSpecValues(new BlockPos(7, 65, -9), values);
        }));
        cases.add(c2s(PacketNpcCommand.TYPE, PacketNpcCommand.class,
                fixture -> new PacketNpcCommand(NpcCommand.CommandType.GUARD, fixture.npc.getId())));
        cases.add(c2s(PacketNpcGui.TYPE, PacketNpcGui.class,
                fixture -> new PacketNpcGui(fixture.npc.getId(), 5)));
        cases.add(c2s(PacketAutomationGui.TYPE, PacketAutomationGui.class,
                fixture -> new PacketAutomationGui(new BlockPos(8, 64, -10), "worksite_bounds")));
        cases.add(c2s(PacketAimUpdate.TYPE, PacketAimUpdate.class,
                fixture -> new PacketAimUpdate(fixture.vehicle,
                        Optional.of(12.5F), Optional.of(-45.5F), Optional.of(1.25F))));
        cases.add(c2s(PacketAmmoSelect.TYPE, PacketAmmoSelect.class,
                fixture -> new PacketAmmoSelect(fixture.vehicle, "warhost:test_ammo")));
        cases.add(c2s(PacketFireUpdate.TYPE, PacketFireUpdate.class,
                fixture -> new PacketFireUpdate(fixture.vehicle)));
        cases.add(c2s(PacketPackCommand.TYPE, PacketPackCommand.class,
                fixture -> new PacketPackCommand(fixture.vehicle)));
        cases.add(c2s(PacketVehicleInput.TYPE, PacketVehicleInput.class, fixture -> {
            PacketVehicleInput input = new PacketVehicleInput(fixture.vehicle);
            input.setForwardInput((byte) 1);
            input.setTurnInput((byte) -2);
            input.setPowerInput((byte) 3);
            input.setRotationInput((byte) -1);
            return input;
        }));

        cases.add(both(PacketResearchUpdate.TYPE, PacketResearchUpdate.class,
                fixture -> new PacketResearchUpdate("TestPlayer", "warhost:test_goal", true, true)));
        cases.add(both(PacketGui.TYPE, PacketGui.class, fixture -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("type", "test_gui");
            tag.putInt("value", 7);
            return new PacketGui(tag);
        }));
        cases.add(both(PacketEntity.TYPE, PacketEntity.class, fixture -> {
            PacketEntity packet = new PacketEntity(fixture.npc);
            packet.packetData.putString("name", "test_npc");
            packet.packetData.putInt("level", 3);
            return packet;
        }));
        cases.add(s2c(PacketBlockEvent.TYPE, PacketBlockEvent.class,
                fixture -> new PacketBlockEvent(new BlockPos(3, 64, -5), Blocks.STONE, (short) 2, (short) 1)));
        cases.add(s2c(PacketSpawnData.TYPE, PacketSpawnData.class,
                fixture -> new PacketSpawnData(fixture.npc.getId(), new byte[]{1, 2, 3, -4, 127})));
        cases.add(c2s(PacketItemInteraction.TYPE, PacketItemInteraction.class,
                fixture -> new PacketItemInteraction(ItemAltFunction.ALT_FUNCTION_3)));
        cases.add(c2s(PacketItemMouseScroll.TYPE, PacketItemMouseScroll.class,
                fixture -> new PacketItemMouseScroll(true)));
        cases.add(c2s(PacketExtendedReachAttack.TYPE, PacketExtendedReachAttack.class,
                fixture -> new PacketExtendedReachAttack(fixture.npc.getId())));
        return cases;
    }

    private static Fixture createFixture(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        VehicleBase vehicle = AWVehicleEntities.VEHICLE.get().create(level);
        if (vehicle == null) {
            throw new IllegalStateException("Could not create VehicleBase in the test level");
        }
        BlockPos vehiclePos = helper.absolutePos(new BlockPos(2, 2, 2));
        vehicle.moveTo(vehiclePos.getX() + 0.5, vehiclePos.getY(), vehiclePos.getZ() + 0.5, 90.0F, 10.0F);
        level.addFreshEntity(vehicle);
        vehicle.upgradeHelper.getUpgrades().add(new VehicleUpgradeSpeed());

        NpcBase npc = AWNPCEntities.NPC_FACTION.get().create(level);
        if (npc == null) {
            vehicle.discard();
            throw new IllegalStateException("Could not create NpcBase in the test level");
        }
        BlockPos npcPos = helper.absolutePos(new BlockPos(3, 2, 3));
        npc.moveTo(npcPos.getX() + 0.5, npcPos.getY(), npcPos.getZ() + 0.5, 45.0F, 0.0F);
        level.addFreshEntity(npc);
        return new Fixture(vehicle, npc);
    }

    private static void discardFixture(Fixture fixture) {
        fixture.vehicle.discard();
        fixture.npc.discard();
    }

    @GameTest(template = "warhost:empty")
    public static void s2cPacketsSurviveTheRealCodec(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        Fixture fixture;
        try {
            fixture = createFixture(helper);
        } catch (Exception e) {
            helper.fail("Could not create test fixture: " + e);
            return;
        }
        try {
            for (PacketCase packetCase : cases()) {
                if (!packetCase.toClient) {
                    continue;
                }
                try {
                    CustomPacketPayload payload = packetCase.factory.create(fixture);
                    verifyClientbound(helper, payload);
                } catch (Exception e) {
                    failures.add(describeFailure(packetCase, e));
                }
            }
        } finally {
            discardFixture(fixture);
        }
        failIfAny(helper, "S2C packets did not round-trip through the real codec", failures);
    }

    @GameTest(template = "warhost:empty")
    public static void c2sPacketsSurviveTheRealCodec(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        Fixture fixture;
        try {
            fixture = createFixture(helper);
        } catch (Exception e) {
            helper.fail("Could not create test fixture: " + e);
            return;
        }
        try {
            for (PacketCase packetCase : cases()) {
                if (!packetCase.toServer) {
                    continue;
                }
                try {
                    CustomPacketPayload payload = packetCase.factory.create(fixture);
                    verifyServerbound(helper, payload);
                } catch (Exception e) {
                    failures.add(describeFailure(packetCase, e));
                }
            }
        } finally {
            discardFixture(fixture);
        }
        failIfAny(helper, "C2S packets did not round-trip through the real codec", failures);
    }

    @GameTest(template = "warhost:empty")
    public static void c2sPacketsHaveServerReceivers(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        Set<ResourceLocation> receivers = ServerPlayNetworking.getGlobalReceivers();
        for (PacketCase packetCase : cases()) {
            if (!packetCase.toServer) {
                continue;
            }
            try {
                ResourceLocation id = packetCase.type.id();
                if (!receivers.contains(id)) {
                    failures.add(packetCase.packetClass.getName() + " [" + id + "] has no server receiver");
                }
            } catch (Exception e) {
                failures.add(describeFailure(packetCase, e));
            }
        }
        failIfAny(helper, "C2S packets are missing server receivers", failures);
    }

    @GameTest(template = "warhost:empty")
    public static void packetsAreRegisteredOnlyInTheirDirection(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        for (PacketCase packetCase : cases()) {
            try {
                ResourceLocation id = packetCase.type.id();
                boolean inS2c = PayloadTypeRegistryImpl.PLAY_S2C.get(id) != null;
                boolean inC2s = PayloadTypeRegistryImpl.PLAY_C2S.get(id) != null;
                if (packetCase.toClient && !inS2c) {
                    failures.add(packetCase.packetClass.getName() + " [" + id + "] missing from PLAY_S2C");
                }
                if (packetCase.toServer && !inC2s) {
                    failures.add(packetCase.packetClass.getName() + " [" + id + "] missing from PLAY_C2S");
                }
                if (!packetCase.toClient && inS2c) {
                    failures.add(packetCase.packetClass.getName() + " [" + id + "] unexpectedly present in PLAY_S2C");
                }
                if (!packetCase.toServer && inC2s) {
                    failures.add(packetCase.packetClass.getName() + " [" + id + "] unexpectedly present in PLAY_C2S");
                }
            } catch (Exception e) {
                failures.add(describeFailure(packetCase, e));
            }
        }
        failIfAny(helper, "Packet types were registered in the wrong direction", failures);
    }

    private static void verifyClientbound(GameTestHelper helper, CustomPacketPayload payload) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        RegistryFriendlyByteBuf reencoded = null;
        try {
            ClientboundCustomPayloadPacket.GAMEPLAY_STREAM_CODEC.encode(buffer,
                    new ClientboundCustomPayloadPacket(payload));
            byte[] first = new byte[buffer.writerIndex()];
            buffer.getBytes(0, first);
            ClientboundCustomPayloadPacket decoded = ClientboundCustomPayloadPacket.GAMEPLAY_STREAM_CODEC.decode(buffer);
            if (buffer.readableBytes() != 0) {
                throw new IllegalStateException("Decode left " + buffer.readableBytes() + " unread byte(s)");
            }
            CustomPacketPayload decodedPayload = decoded.payload();
            if (decodedPayload.getClass() != payload.getClass()) {
                throw new IllegalStateException("Decoded " + decodedPayload.getClass().getName()
                        + " instead of " + payload.getClass().getName());
            }
            reencoded = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            ClientboundCustomPayloadPacket.GAMEPLAY_STREAM_CODEC.encode(reencoded, decoded);
            byte[] second = new byte[reencoded.writerIndex()];
            reencoded.getBytes(0, second);
            if (!Arrays.equals(first, second)) {
                throw new IllegalStateException("Re-encoded bytes differ (" + first.length + " vs " + second.length + ")");
            }
        } finally {
            if (reencoded != null) {
                reencoded.release();
            }
            buffer.release();
        }
    }

    private static void verifyServerbound(GameTestHelper helper, CustomPacketPayload payload) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        RegistryFriendlyByteBuf reencoded = null;
        try {
            ServerboundCustomPayloadPacket.STREAM_CODEC.encode(buffer,
                    new ServerboundCustomPayloadPacket(payload));
            byte[] first = new byte[buffer.writerIndex()];
            buffer.getBytes(0, first);
            ServerboundCustomPayloadPacket decoded = ServerboundCustomPayloadPacket.STREAM_CODEC.decode(buffer);
            if (buffer.readableBytes() != 0) {
                throw new IllegalStateException("Decode left " + buffer.readableBytes() + " unread byte(s)");
            }
            CustomPacketPayload decodedPayload = decoded.payload();
            if (decodedPayload.getClass() != payload.getClass()) {
                throw new IllegalStateException("Decoded " + decodedPayload.getClass().getName()
                        + " instead of " + payload.getClass().getName());
            }
            reencoded = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            ServerboundCustomPayloadPacket.STREAM_CODEC.encode(reencoded, decoded);
            byte[] second = new byte[reencoded.writerIndex()];
            reencoded.getBytes(0, second);
            if (!Arrays.equals(first, second)) {
                throw new IllegalStateException("Re-encoded bytes differ (" + first.length + " vs " + second.length + ")");
            }
        } finally {
            if (reencoded != null) {
                reencoded.release();
            }
            buffer.release();
        }
    }

    private static String describeFailure(PacketCase packetCase, Throwable throwable) {
        return packetCase.packetClass.getName() + " [" + packetCase.type.id() + "] "
                + throwable.getClass().getSimpleName() + ": " + throwable.getMessage();
    }

    private static void failIfAny(GameTestHelper helper, String summary, List<String> failures) {
        if (!failures.isEmpty()) {
            helper.fail(summary + " (" + failures.size() + " failure(s)):\n" + String.join("\n", failures));
            return;
        }
        helper.succeed();
    }

    public NetworkPacketsGameTest() {
    }
}
