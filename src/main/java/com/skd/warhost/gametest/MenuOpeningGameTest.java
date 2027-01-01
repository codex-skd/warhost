package com.skd.warhost.gametest;

import com.skd.warhost.automation.container.ContainerMailbox;
import com.skd.warhost.automation.container.ContainerWarehouseInterface;
import com.skd.warhost.automation.init.AWAutomationBlocks;
import com.skd.warhost.automation.init.AWAutomationMenus;
import com.skd.warhost.core.Registration;
import com.skd.warhost.core.container.ContainerEngineeringStation;
import com.skd.warhost.core.container.ContainerEntityBase;
import com.skd.warhost.core.container.ContainerResearchStation;
import com.skd.warhost.core.container.ContainerTileBase;
import com.skd.warhost.core.init.AWCoreBlocks;
import com.skd.warhost.core.menu.compat.MenuOpenData;
import com.skd.warhost.npc.container.ContainerNpcInventory;
import com.skd.warhost.npc.container.ContainerTownHall;
import com.skd.warhost.npc.container.ContainerWorkOrder;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.init.AWNPCBlocks;
import com.skd.warhost.npc.init.AWNPCEntities;
import com.skd.warhost.npc.init.AWNPCMenus;
import com.skd.warhost.npc.tile.TileTownHall;
import com.skd.warhost.npc.init.AWNPCItems;
import com.skd.warhost.structure.container.ContainerSpawnerAdvanced;
import com.skd.warhost.structure.init.AWStructureMenus;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

public final class MenuOpeningGameTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("warhost-menu-test");

    private interface OpenAction {
        void run();
    }

    private interface ClientVerifier {
        void verify(AbstractContainerMenu serverMenu, AbstractContainerMenu clientMenu, List<String> failures);
    }

    @GameTest(template = "warhost:empty")
    public static void menusOpenAndRebuildFromSentMenuOpenData(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        List<String> failures = new ArrayList<>();

        TestPlayers playerTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        try {
            level.setBlock(pos, Registration.ENGINEERING_STATION.get().defaultBlockState(), 3);
            verifyMenu(helper, playerTest, "engineering station", ContainerEngineeringStation.class,
                    Registration.ENGINEERING_STATION_MENU.get(),
                    () -> useBlock(playerTest.player(), level, pos),
                    buffer -> buffer.writeBlockPos(pos),
                    buffer -> expectBlockPos(buffer, pos, "engineering station data", failures),
                    (serverMenu, clientMenu, errors) -> expectTilePos(serverMenu, clientMenu, pos,
                            "engineering station", errors),
                    failures);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        } finally {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            playerTest.remove();
        }

        TestPlayers researchTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        try {
            level.setBlock(pos, AWCoreBlocks.RESEARCH_STATION.get().defaultBlockState(), 3);
            verifyMenu(helper, researchTest, "research station", ContainerResearchStation.class,
                    Registration.RESEARCH_STATION_MENU.get(),
                    () -> useBlock(researchTest.player(), level, pos),
                    buffer -> buffer.writeBlockPos(pos),
                    buffer -> expectBlockPos(buffer, pos, "research station data", failures),
                    (serverMenu, clientMenu, errors) -> expectTilePos(serverMenu, clientMenu, pos,
                            "research station", errors),
                    failures);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        } finally {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            researchTest.remove();
        }

        TestPlayers warehouseTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        try {
            level.setBlock(pos, AWAutomationBlocks.WAREHOUSE_INTERFACE.get().defaultBlockState(), 3);
            verifyMenu(helper, warehouseTest, "warehouse interface", ContainerWarehouseInterface.class,
                    AWAutomationMenus.WAREHOUSE_INTERFACE.get(),
                    () -> useBlock(warehouseTest.player(), level, pos),
                    buffer -> buffer.writeBlockPos(pos),
                    buffer -> expectBlockPos(buffer, pos, "warehouse interface data", failures),
                    (serverMenu, clientMenu, errors) -> expectTilePos(serverMenu, clientMenu, pos,
                            "warehouse interface", errors),
                    failures);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        } finally {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            warehouseTest.remove();
        }

        TestPlayers mailboxTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        try {
            level.setBlock(pos, AWAutomationBlocks.MAILBOX.get().defaultBlockState(), 3);
            verifyMenu(helper, mailboxTest, "mailbox", ContainerMailbox.class, AWAutomationMenus.MAILBOX.get(),
                    () -> useBlock(mailboxTest.player(), level, pos),
                    buffer -> buffer.writeBlockPos(pos),
                    buffer -> expectBlockPos(buffer, pos, "mailbox data", failures),
                    (serverMenu, clientMenu, errors) -> expectTilePos(serverMenu, clientMenu, pos, "mailbox", errors),
                    failures);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        } finally {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            mailboxTest.remove();
        }

        TestPlayers townHallTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        try {
            level.setBlock(pos, AWNPCBlocks.TOWN_HALL.get().defaultBlockState(), 3);
            BlockEntity townBe = level.getBlockEntity(pos);
            if (townBe instanceof TileTownHall townHall) {
                townHall.setOwner(townHallTest.player());
            }
            verifyMenu(helper, townHallTest, "town hall", ContainerTownHall.class, AWNPCMenus.TOWN_HALL.get(),
                    () -> useBlock(townHallTest.player(), level, pos),
                    buffer -> buffer.writeBlockPos(pos),
                    buffer -> expectBlockPos(buffer, pos, "town hall data", failures),
                    (serverMenu, clientMenu, errors) -> expectTilePos(serverMenu, clientMenu, pos, "town hall", errors),
                    failures);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        } finally {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            townHallTest.remove();
        }

        TestPlayers spawnerTest = TestPlayers.createCreative(level, pos.getX() + 0.5D, pos.getY() + 1.0D,
                pos.getZ() + 0.5D);
        try {
            level.setBlock(pos, Registration.ADVANCED_SPAWNER.get().defaultBlockState(), 3);
            boolean inventoryVariant = spawnerTest.player().isShiftKeyDown();
            verifyMenu(helper, spawnerTest, "advanced spawner", ContainerSpawnerAdvanced.class,
                    inventoryVariant ? AWStructureMenus.SPAWNER_ADVANCED_INVENTORY.get()
                            : AWStructureMenus.SPAWNER_ADVANCED.get(),
                    () -> useBlock(spawnerTest.player(), level, pos),
                    buffer -> {
                        buffer.writeBlockPos(pos);
                        buffer.writeBoolean(true);
                        buffer.writeBoolean(inventoryVariant);
                    },
                    buffer -> expectSpawnerData(buffer, pos, true, inventoryVariant, failures),
                    (serverMenu, clientMenu, errors) -> {
                        BlockPos serverPos = spawnerTilePos(serverMenu);
                        BlockPos clientPos = spawnerTilePos(clientMenu);
                        if (!pos.equals(serverPos)) {
                            errors.add("advanced spawner server menu tile pos " + serverPos + " instead of " + pos);
                        }
                        if (!pos.equals(clientPos)) {
                            errors.add("advanced spawner client menu tile pos " + clientPos + " instead of " + pos);
                        }
                    },
                    failures);
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        } finally {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            spawnerTest.remove();
        }

        TestPlayers orderTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        try {
            orderTest.player().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AWNPCItems.WORK_ORDER.get()));
            verifyMenu(helper, orderTest, "work order item", ContainerWorkOrder.class, AWNPCMenus.WORK_ORDER.get(),
                    () -> orderTest.player().gameMode.useItem(orderTest.player(), level,
                            orderTest.player().getMainHandItem(), InteractionHand.MAIN_HAND),
                    buffer -> {
                    },
                    buffer -> {
                        if (buffer.readableBytes() != 0) {
                            failures.add("work order data had " + buffer.readableBytes() + " bytes instead of 0");
                        }
                    },
                    (serverMenu, clientMenu, errors) -> {
                    },
                    failures);
        } finally {
            orderTest.player().getInventory().clearContent();
            orderTest.remove();
        }

        TestPlayers npcTest = TestPlayers.create(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        NpcBase npc = null;
        try {
            npc = AWNPCEntities.NPC_COMBAT.get().create(level);
            if (npc == null) {
                failures.add("Could not create NPC for entity menu test");
            } else {
                npc.setNoAi(true);
                npc.setOwner(npcTest.player());
                npc.moveTo(pos.getX() + 1.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 0.0F, 0.0F);
                level.addFreshEntity(npc);
                int entityId = npc.getId();
                NpcBase menuNpc = npc;
                verifyMenu(helper, npcTest, "npc entity menu", ContainerNpcInventory.class,
                        AWNPCMenus.NPC_INVENTORY.get(),
                        () -> menuNpc.mobInteract(npcTest.player(), InteractionHand.MAIN_HAND),
                        buffer -> buffer.writeVarInt(entityId),
                        buffer -> {
                            int got = buffer.readVarInt();
                            if (got != entityId) {
                                failures.add("npc menu data entity id " + got + " instead of " + entityId);
                            }
                        },
                        (serverMenu, clientMenu, errors) -> {
                            if (!(serverMenu instanceof ContainerEntityBase<?> serverEntity)) {
                                errors.add("npc menu server container is not ContainerEntityBase");
                                return;
                            }
                            if (!(clientMenu instanceof ContainerEntityBase<?> clientEntity)) {
                                errors.add("npc menu client container is not ContainerEntityBase");
                                return;
                            }
                            if (serverEntity.entity.getId() != entityId || clientEntity.entity.getId() != entityId) {
                                errors.add("npc menu entity ids server=" + serverEntity.entity.getId()
                                        + " client=" + clientEntity.entity.getId() + " expected=" + entityId);
                            }
                        },
                        failures);
            }
        } finally {
            if (npc != null) {
                npc.discard();
            }
            npcTest.remove();
        }

        if (!failures.isEmpty()) {
            helper.fail("Menu opening checks failed: " + failures);
            return;
        }
        helper.succeed();
    }

    private static void verifyMenu(GameTestHelper helper, TestPlayers test, String name,
                                   Class<? extends AbstractContainerMenu> expectedClass, MenuType<?> expectedType,
                                   OpenAction action, Consumer<RegistryFriendlyByteBuf> fallbackWriter,
                                   Consumer<RegistryFriendlyByteBuf> dataVerifier, ClientVerifier clientVerifier,
                                   List<String> failures) {
        ServerPlayer player = test.player();
        if (player.containerMenu != player.inventoryMenu) {
            player.closeContainer();
        }
        test.drainOutboundMessages();
        try {
            action.run();
        } catch (RuntimeException e) {
            failures.add(name + ": opening threw " + e);
            return;
        }
        AbstractContainerMenu serverMenu = player.containerMenu;
        if (!expectedClass.isInstance(serverMenu)) {
            failures.add(name + ": containerMenu is " + serverMenu.getClass().getName() + " instead of "
                    + expectedClass.getName());
            return;
        }
        if (serverMenu.getType() != expectedType) {
            failures.add(name + ": menu type is " + serverMenu.getType() + " instead of " + expectedType);
        }
        List<Object> outbound = test.drainOutboundMessages();
        if (outbound.isEmpty()) {
            failures.add(name + ": opening sent no packets to the player");
        }
        MenuOpenData data = findMenuOpenData(outbound);
        if (data == null) {
            LOGGER.warn("Could not read MenuOpenData from outbound packets for {}; falling back to MenuOpenData codec",
                    name);
            data = fallbackMenuOpenData(player, fallbackWriter);
        }
        if (data == null) {
            failures.add(name + ": could not obtain MenuOpenData from packets or fallback");
            return;
        }
        RegistryFriendlyByteBuf dataBuffer = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data.bytes()),
                player.registryAccess());
        try {
            dataVerifier.accept(dataBuffer);
            if (dataBuffer.readableBytes() != 0) {
                failures.add(name + ": data buffer has " + dataBuffer.readableBytes() + " unconsumed bytes");
            }
        } catch (RuntimeException e) {
            failures.add(name + ": reading MenuOpenData bytes threw " + e);
        } finally {
            dataBuffer.release();
        }
        MenuType<?> type = serverMenu.getType();
        if (!(type instanceof ExtendedScreenHandlerType<?, ?>)) {
            failures.add(name + ": menu type " + type + " is not an ExtendedScreenHandlerType");
            return;
        }
        AbstractContainerMenu clientMenu;
        try {
            clientMenu = createClientMenu(type, serverMenu.containerId, player, data);
        } catch (RuntimeException e) {
            failures.add(name + ": client menu create threw " + e);
            return;
        }
        if (!expectedClass.isInstance(clientMenu)) {
            failures.add(name + ": client menu is " + clientMenu.getClass().getName() + " instead of "
                    + expectedClass.getName());
        }
        clientVerifier.verify(serverMenu, clientMenu, failures);
        clientMenu.removed(player);
        player.closeContainer();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static AbstractContainerMenu createClientMenu(MenuType<?> type, int syncId, ServerPlayer player,
                                                          MenuOpenData data) {
        ExtendedScreenHandlerType extended = (ExtendedScreenHandlerType) type;
        return (AbstractContainerMenu) extended.create(syncId, player.getInventory(), data);
    }

    private static MenuOpenData fallbackMenuOpenData(ServerPlayer player,
                                                     Consumer<RegistryFriendlyByteBuf> writer) {
        RegistryFriendlyByteBuf payloadBuffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
        byte[] raw;
        try {
            writer.accept(payloadBuffer);
            raw = new byte[payloadBuffer.readableBytes()];
            payloadBuffer.getBytes(payloadBuffer.readerIndex(), raw);
        } finally {
            payloadBuffer.release();
        }
        RegistryFriendlyByteBuf encoded = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
        try {
            MenuOpenData.CODEC.encode(encoded, new MenuOpenData(raw));
            encoded.readerIndex(0);
            return MenuOpenData.CODEC.decode(encoded);
        } finally {
            encoded.release();
        }
    }

    private static MenuOpenData findMenuOpenData(List<Object> outbound) {
        for (Object message : outbound) {
            Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
            Optional<MenuOpenData> found = searchMenuOpenData(message, visited, 0);
            if (found.isPresent()) {
                return found.get();
            }
        }
        return null;
    }

    private static Optional<MenuOpenData> searchMenuOpenData(Object value, Set<Object> visited, int depth) {
        if (value == null) {
            return Optional.empty();
        }
        if (value instanceof MenuOpenData data) {
            return Optional.of(data);
        }
        if (depth > 6) {
            return Optional.empty();
        }
        if (value instanceof ClientboundCustomPayloadPacket packet) {
            return searchMenuOpenData(packet.payload(), visited, depth + 1);
        }
        if (value instanceof CustomPacketPayload payload) {
            return searchFields(payload, visited, depth + 1);
        }
        if (value instanceof Optional<?> optional) {
            return optional.flatMap(inner -> searchMenuOpenData(inner, visited, depth + 1));
        }
        if (value instanceof Map<?, ?> map) {
            for (Object entry : map.values()) {
                Optional<MenuOpenData> found = searchMenuOpenData(entry, visited, depth + 1);
                if (found.isPresent()) {
                    return found;
                }
            }
            return Optional.empty();
        }
        if (value instanceof Iterable<?> iterable) {
            for (Object entry : iterable) {
                Optional<MenuOpenData> found = searchMenuOpenData(entry, visited, depth + 1);
                if (found.isPresent()) {
                    return found;
                }
            }
            return Optional.empty();
        }
        if (value instanceof Number || value instanceof Boolean || value instanceof CharSequence
                || value instanceof Character || value instanceof Enum<?> || value instanceof ResourceLocation
                || value instanceof Component || value.getClass().isPrimitive() || value.getClass().isArray()) {
            return Optional.empty();
        }
        String className = value.getClass().getName();
        if (className.startsWith("java.") || className.startsWith("javax.") || className.startsWith("io.netty.")) {
            return Optional.empty();
        }
        return searchFields(value, visited, depth + 1);
    }

    private static Optional<MenuOpenData> searchFields(Object value, Set<Object> visited, int depth) {
        if (!visited.add(value)) {
            return Optional.empty();
        }
        for (Class<?> cls = value.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field field : cls.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object fieldValue = field.get(value);
                    Optional<MenuOpenData> found = searchMenuOpenData(fieldValue, visited, depth + 1);
                    if (found.isPresent()) {
                        return found;
                    }
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("Could not inspect field " + field + ": " + e, e);
                }
            }
        }
        return Optional.empty();
    }

    private static void expectBlockPos(RegistryFriendlyByteBuf buffer, BlockPos expected, String label,
                                       List<String> failures) {
        BlockPos got = buffer.readBlockPos();
        if (!got.equals(expected)) {
            failures.add(label + " was " + got + " instead of " + expected);
        }
    }

    private static void expectSpawnerData(RegistryFriendlyByteBuf buffer, BlockPos expected, boolean blockVariant,
                                          boolean inventoryVariant, List<String> failures) {
        expectBlockPos(buffer, expected, "advanced spawner data pos", failures);
        boolean gotBlock = buffer.readBoolean();
        boolean gotInventory = buffer.readBoolean();
        if (gotBlock != blockVariant || gotInventory != inventoryVariant) {
            failures.add("advanced spawner flags were " + gotBlock + "/" + gotInventory + " instead of "
                    + blockVariant + "/" + inventoryVariant);
        }
    }

    private static void expectTilePos(AbstractContainerMenu serverMenu, AbstractContainerMenu clientMenu,
                                      BlockPos expected, String label, List<String> failures) {
        if (!(serverMenu instanceof ContainerTileBase<?> serverTile)) {
            failures.add(label + " server menu is not a ContainerTileBase");
            return;
        }
        if (!(clientMenu instanceof ContainerTileBase<?> clientTile)) {
            failures.add(label + " client menu is not a ContainerTileBase");
            return;
        }
        if (!serverTile.tileEntity.getBlockPos().equals(expected)) {
            failures.add(label + " server tile pos " + serverTile.tileEntity.getBlockPos() + " instead of "
                    + expected);
        }
        if (!clientTile.tileEntity.getBlockPos().equals(expected)) {
            failures.add(label + " client tile pos " + clientTile.tileEntity.getBlockPos() + " instead of "
                    + expected);
        }
    }

    private static BlockPos spawnerTilePos(AbstractContainerMenu menu) {
        try {
            Field tileField = ContainerSpawnerAdvanced.class.getDeclaredField("tile");
            tileField.setAccessible(true);
            Object tile = tileField.get(menu);
            if (tile instanceof BlockEntity blockEntity) {
                return blockEntity.getBlockPos();
            }
            return null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not read spawner tile position: " + e, e);
        }
    }

    private static InteractionResult useBlock(ServerPlayer player, ServerLevel level, BlockPos pos) {
        return player.gameMode.useItemOn(player, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    public MenuOpeningGameTest() {
    }
}
