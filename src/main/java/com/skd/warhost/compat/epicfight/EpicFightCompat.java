package com.skd.warhost.compat.epicfight;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * Entry point for the optional Epic Fight compatibility.
 *
 * <p>This class deliberately imports no Epic Fight classes: it is always safe to load.
 * The classes that do import Epic Fight are only referenced after the mod-presence check,
 * so a game without Epic Fight never resolves them.</p>
 */
public final class EpicFightCompat {
    private static final Logger LOG = LogUtils.getLogger();
    private static final String EPIC_FIGHT_MOD_ID = "epicfight";

    public static void init(IEventBus modEventBus) {
        if (!ModList.get().isLoaded(EPIC_FIGHT_MOD_ID)) {
            return;
        }

        LOG.info("Epic Fight compatibility enabled for Warhost faction NPCs");
        EpicFightRegistrations.init(modEventBus);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            com.skd.warhost.compat.epicfight.client.EpicFightClientRegistrations.init();
        }
    }

    private EpicFightCompat() {
    }
}
