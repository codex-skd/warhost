package com.skd.warhost.automation.mailbox;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Mailbox {
    private static final Map<BlockPos, List<String>> INBOXES = new HashMap<>();

    public static void send(Level level, BlockPos from, BlockPos to, String message) {
        if (level == null || level.isClientSide() || to == null) return;
        INBOXES.computeIfAbsent(to.immutable(), k -> new ArrayList<>()).add(message == null ? "" : message);
    }

    public static List<String> receive(Level level, BlockPos pos) {
        if (level == null || level.isClientSide() || pos == null) return List.of();
        List<String> msgs = INBOXES.remove(pos.immutable());
        return msgs == null ? List.of() : msgs;
    }

    public static int pendingCount(BlockPos pos) {
        List<String> msgs = INBOXES.get(pos == null ? null : pos.immutable());
        return msgs == null ? 0 : msgs.size();
    }

    private Mailbox() {
    }
}
