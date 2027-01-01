package com.skd.warhost.structure.template;

import com.mojang.logging.LogUtils;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.structure.tile.LegacySpawnerEntityIds;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * NPC placement rule ported from the 1.12 awNpc plugin. Template mobIDs are
 * {@code ancientwarfarenpc:faction.X}; the path is already the warhost NPC declaration key, so no
 * type/subtype split is needed for names such as faction.civilian.male or faction.soldier.elite.
 */
public class TemplateRuleEntityNpc extends TemplateRuleEntity {
    public static final String PLUGIN_NAME = "AWNpc";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<String> UNKNOWN_IDS_LOGGED = ConcurrentHashMap.newKeySet();

    @Override
    protected Entity createEntity(Level level) {
        if (registryName == null) {
            setFailureReason("skip: no mobID");
            return null;
        }
        LegacySpawnerEntityIds.Result resolved = LegacySpawnerEntityIds.resolve(registryName);
        if (!resolved.isNpc()) {
            setFailureReason("skip: unknown NPC mobID " + registryName);
            logUnknown(registryName.toString());
            return null;
        }
        NpcBase npc = LegacySpawnerEntityIds.createNpc(level, resolved, tag);
        if (npc == null) {
            setFailureReason("skip: unknown NPC type " + registryName);
            logUnknown(registryName.toString());
        }
        return npc;
    }

    private static void logUnknown(String id) {
        if (UNKNOWN_IDS_LOGGED.add(id)) {
            LOGGER.debug("No warhost NPC declaration for {}; rule skipped during structure creation", id);
        }
    }

    @Override
    protected void updateEntityOnPlacement(Level level, Entity entity, int turns, BlockPos pos) {
        super.updateEntityOnPlacement(level, entity, turns, pos);
        if (entity instanceof NpcBase npc) {
            npc.setHomeAreaAtCurrentPosition();
        }
    }

    @Override
    public String getPluginName() {
        return PLUGIN_NAME;
    }
}
