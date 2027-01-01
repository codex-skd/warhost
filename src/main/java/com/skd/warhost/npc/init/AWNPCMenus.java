package com.skd.warhost.npc.init;

import com.skd.warhost.core.container.ContainerBase;
import com.skd.warhost.npc.container.ContainerCombatOrder;
import com.skd.warhost.npc.container.ContainerNpcBard;
import com.skd.warhost.npc.container.ContainerNpcCreativeControls;
import com.skd.warhost.npc.container.ContainerNpcFactionBard;
import com.skd.warhost.npc.container.ContainerNpcFactionTradeSetup;
import com.skd.warhost.npc.container.ContainerNpcFactionTradeView;
import com.skd.warhost.npc.container.ContainerNpcInventory;
import com.skd.warhost.npc.container.ContainerNpcPlayerOwnedTrade;
import com.skd.warhost.npc.container.ContainerRoutingOrder;
import com.skd.warhost.npc.container.ContainerTownHall;
import com.skd.warhost.npc.container.ContainerTradeOrder;
import com.skd.warhost.npc.container.ContainerUpkeepOrder;
import com.skd.warhost.npc.container.ContainerWorkOrder;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.NpcBard;
import com.skd.warhost.npc.entity.NpcTrader;
import com.skd.warhost.npc.entity.faction.NpcFactionBard;
import com.skd.warhost.npc.entity.faction.NpcFactionTrader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Menu types and the server-side opener shared by NPC entities, items and the town hall. */
public final class AWNPCMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "warhost");

    public static final int GUI_NPC_INVENTORY = 0;
    public static final int GUI_NPC_CREATIVE = 1;
    public static final int GUI_NPC_BARD = 2;
    public static final int GUI_NPC_FACTION_BARD = 3;
    public static final int GUI_NPC_PLAYER_OWNED_TRADE = 4;
    public static final int GUI_NPC_FACTION_TRADE_VIEW = 5;
    public static final int GUI_NPC_FACTION_TRADE_SETUP = 6;

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerNpcInventory>> NPC_INVENTORY =
            MENUS.register("npc_inventory", () -> IMenuTypeExtension.create(ContainerNpcInventory::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerNpcCreativeControls>> NPC_CREATIVE =
            MENUS.register("npc_creative", () -> IMenuTypeExtension.create(ContainerNpcCreativeControls::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerNpcBard>> NPC_BARD =
            MENUS.register("npc_bard", () -> IMenuTypeExtension.create(ContainerNpcBard::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerNpcFactionBard>> NPC_FACTION_BARD =
            MENUS.register("npc_faction_bard", () -> IMenuTypeExtension.create(ContainerNpcFactionBard::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerNpcPlayerOwnedTrade>> NPC_PLAYER_OWNED_TRADE =
            MENUS.register("npc_player_owned_trade", () -> IMenuTypeExtension.create(ContainerNpcPlayerOwnedTrade::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerNpcFactionTradeView>> NPC_FACTION_TRADE_VIEW =
            MENUS.register("npc_faction_trade_view", () -> IMenuTypeExtension.create(ContainerNpcFactionTradeView::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerNpcFactionTradeSetup>> NPC_FACTION_TRADE_SETUP =
            MENUS.register("npc_faction_trade_setup", () -> IMenuTypeExtension.create(ContainerNpcFactionTradeSetup::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerWorkOrder>> WORK_ORDER =
            MENUS.register("work_order", () -> IMenuTypeExtension.create((id, inv, buf) -> new ContainerWorkOrder(id, inv)));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerUpkeepOrder>> UPKEEP_ORDER =
            MENUS.register("upkeep_order", () -> IMenuTypeExtension.create((id, inv, buf) -> new ContainerUpkeepOrder(id, inv)));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerCombatOrder>> COMBAT_ORDER =
            MENUS.register("combat_order", () -> IMenuTypeExtension.create((id, inv, buf) -> new ContainerCombatOrder(id, inv)));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerRoutingOrder>> ROUTING_ORDER =
            MENUS.register("routing_order", () -> IMenuTypeExtension.create((id, inv, buf) -> new ContainerRoutingOrder(id, inv)));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerTradeOrder>> TRADE_ORDER =
            MENUS.register("trade_order", () -> IMenuTypeExtension.create((id, inv, buf) -> new ContainerTradeOrder(id, inv)));
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerTownHall>> TOWN_HALL =
            MENUS.register("town_hall", () -> IMenuTypeExtension.create(ContainerTownHall::new));

    private AWNPCMenus() {
    }

    /** Client-side request to open a NPC menu; the server validates and opens it. */
    public static void requestNpcGui(Player player, NpcBase npc, int guiId) {
        if (player.level().isClientSide()) {
            com.skd.warhost.core.network.NetworkHandler.sendToServer(
                    new com.skd.warhost.npc.network.PacketNpcGui(npc.getId(), guiId));
        }
    }

    public static void openNpc(Player player, NpcBase npc, int guiId) {
        if (player.level().isClientSide()) {
            return;
        }
        switch (guiId) {
            case GUI_NPC_CREATIVE -> openEntityMenu(player, npc, new SimpleMenuProvider(
                    (id, inv, p) -> new ContainerNpcCreativeControls(id, inv, npc.getId()), npc.getDisplayName()));
            case GUI_NPC_BARD -> {
                if (npc instanceof NpcBard) {
                    openEntityMenu(player, npc, new SimpleMenuProvider(
                            (id, inv, p) -> new ContainerNpcBard(id, inv, npc.getId()), npc.getDisplayName()));
                }
            }
            case GUI_NPC_FACTION_BARD -> {
                if (npc instanceof NpcFactionBard) {
                    openEntityMenu(player, npc, new SimpleMenuProvider(
                            (id, inv, p) -> new ContainerNpcFactionBard(id, inv, npc.getId()), npc.getDisplayName()));
                }
            }
            case GUI_NPC_PLAYER_OWNED_TRADE -> {
                if (npc instanceof NpcTrader) {
                    openEntityMenu(player, npc, new SimpleMenuProvider(
                            (id, inv, p) -> new ContainerNpcPlayerOwnedTrade(id, inv, npc.getId()), npc.getDisplayName()));
                }
            }
            case GUI_NPC_FACTION_TRADE_VIEW -> {
                if (npc instanceof NpcFactionTrader) {
                    openEntityMenu(player, npc, new SimpleMenuProvider(
                            (id, inv, p) -> new ContainerNpcFactionTradeView(id, inv, npc.getId()), npc.getDisplayName()));
                }
            }
            case GUI_NPC_FACTION_TRADE_SETUP -> {
                if (npc instanceof NpcFactionTrader) {
                    openEntityMenu(player, npc, new SimpleMenuProvider(
                            (id, inv, p) -> new ContainerNpcFactionTradeSetup(id, inv, npc.getId()), npc.getDisplayName()));
                }
            }
            case GUI_NPC_INVENTORY -> openEntityMenu(player, npc, new SimpleMenuProvider(
                    (id, inv, p) -> new ContainerNpcInventory(id, inv, npc.getId()), npc.getDisplayName()));
            default -> {
            }
        }
    }

    private static void openEntityMenu(Player player, NpcBase npc, SimpleMenuProvider provider) {
        player.openMenu(provider, buffer -> buffer.writeVarInt(npc.getId()));
        if (player.containerMenu instanceof ContainerBase container) {
            container.sendInitData();
        }
    }

    public static void openTownHall(Player player, BlockPos pos) {
        if (player.level().isClientSide()) {
            return;
        }
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new ContainerTownHall(id, inv, pos),
                Component.translatable("block.warhost.town_hall")), buffer -> buffer.writeBlockPos(pos));
        if (player.containerMenu instanceof ContainerBase container) {
            container.sendInitData();
        }
    }

    public static void openItemOrder(Player player, MenuType<?> type, Component title) {
        if (player.level().isClientSide()) {
            return;
        }
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> {
            if (type == WORK_ORDER.get()) {
                return new ContainerWorkOrder(id, inv);
            } else if (type == UPKEEP_ORDER.get()) {
                return new ContainerUpkeepOrder(id, inv);
            } else if (type == COMBAT_ORDER.get()) {
                return new ContainerCombatOrder(id, inv);
            } else if (type == ROUTING_ORDER.get()) {
                return new ContainerRoutingOrder(id, inv);
            }
            return new ContainerTradeOrder(id, inv);
        }, title));
        if (player.containerMenu instanceof ContainerBase container) {
            container.sendInitData();
        }
    }
}
