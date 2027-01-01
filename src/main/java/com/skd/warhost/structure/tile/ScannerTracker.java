package com.skd.warhost.structure.tile;

import com.skd.warhost.structure.config.AWStructureStatics;
import com.skd.warhost.structure.item.ItemStructureScanner;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Tracks structure scanner blocks by template name (1.12 ScannerTracker). */
public final class ScannerTracker {
    private ScannerTracker() {
    }

    private static final Map<String, ScannerPos> SCANNER_POSITIONS = new HashMap<>();

    public record ScannerPos(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, BlockPos pos) {
    }

    public static void registerScanner(TileStructureScanner scanner) {
        ItemStack scannerStack = scanner.getScannerInventory().getStackInSlot(0);
        String name = ItemStructureScanner.getStructureName(scannerStack);
        if (!name.isEmpty() && !SCANNER_POSITIONS.containsKey(name) && scanner.getLevel() != null) {
            SCANNER_POSITIONS.put(name, new ScannerPos(scanner.getLevel().dimension(), scanner.getBlockPos()));
        }
    }

    public static Set<String> getTrackedScannerNames() {
        return SCANNER_POSITIONS.keySet();
    }

    public static ScannerPos getScannerPosByName(String name) {
        return SCANNER_POSITIONS.get(name);
    }

    public static void teleportAboveScannerBlock(net.minecraft.server.level.ServerPlayer player, ScannerPos scannerPos) {
        if (player.serverLevel().dimension() == scannerPos.dimension()) {
            BlockPos above = scannerPos.pos().above();
            player.teleportTo(player.serverLevel(), above.getX() + 0.5D, above.getY(), above.getZ() + 0.5D, player.getYRot(), player.getXRot());
        }
    }

    /** Exports every tracked scanner, optionally reloading its validation settings first. */
    public static void reexportAll(net.minecraft.world.entity.player.Player player, boolean reloadMainSettings) {
        if (player.level().isClientSide() || !(player.level() instanceof ServerLevel currentLevel)) {
            return;
        }
        int current = 0;
        for (ScannerPos scannerPos : new java.util.ArrayList<>(SCANNER_POSITIONS.values())) {
            current++;
            ServerLevel level = player.getServer() == null ? null : player.getServer().getLevel(scannerPos.dimension());
            if (level == null) {
                continue;
            }
            BlockEntity blockEntity = level.getBlockEntity(scannerPos.pos());
            if (blockEntity instanceof TileStructureScanner scanner) {
                if (reloadMainSettings) {
                    scanner.reloadMainSettings();
                }
                scanner.export();
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        current + " of " + SCANNER_POSITIONS.size() + " templates exported"), true);
            }
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("Scanner re-export finished"), false);
        if (currentLevel == null) {
            return;
        }
    }
}
