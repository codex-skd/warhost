package com.skd.warhost.core.chunk.compat;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;

public final class ChunkTickets {
    private static final List<TicketController> CONTROLLERS = new ArrayList<>();
    private static boolean initialized;
    private static boolean serverStarted;

    private ChunkTickets() {
    }

    public static void register(TicketController controller) {
        CONTROLLERS.add(controller);
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        // SERVER_STARTED runs after world creation, so validation can safely load chunks;
        // ServerWorldEvents.LOAD fires mid-creation and only handles levels added later.
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            for (ServerLevel level : server.getAllLevels()) {
                for (TicketController controller : CONTROLLERS) {
                    loadController(controller, level);
                }
            }
            serverStarted = true;
        });
        ServerWorldEvents.LOAD.register((server, level) -> {
            if (!serverStarted) {
                return;
            }
            for (TicketController controller : CONTROLLERS) {
                loadController(controller, level);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> serverStarted = false);
    }

    static void forceChunk(TicketController controller, ServerLevel level, BlockPos owner, ChunkPos pos,
                           boolean add, boolean ticking) {
        TicketSavedData data = getData(controller, level);
        if (add) {
            data.addTicket(controller.getTicketType(), level, owner, pos, ticking);
        } else {
            data.removeTicket(controller.getTicketType(), level, owner, pos);
        }
    }

    private static void loadController(TicketController controller, ServerLevel level) {
        TicketSavedData data = getData(controller, level);
        controller.getCallback().validate(level, new TicketHelper(data));
        data.applyAll(level, controller.getTicketType());
        data.setDirty();
    }

    private static TicketSavedData getData(TicketController controller, ServerLevel level) {
        String name = "warhost_tickets_" + controller.getId().getNamespace() + "_" + controller.getId().getPath();
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TicketSavedData::new, TicketSavedData::load, null), name);
    }
}
