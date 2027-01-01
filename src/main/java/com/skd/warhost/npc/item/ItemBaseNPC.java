package com.skd.warhost.npc.item;

import com.skd.warhost.core.item.ItemBaseCore;

/**
 * Base item of the NPC module (1.12 ItemBaseNPC). Client model registration is done by the
 * 1.21 item-model JSON files instead of the old ModelLoaderHelper.
 */
public abstract class ItemBaseNPC extends ItemBaseCore {
    protected ItemBaseNPC(Properties properties) {
        super(properties);
    }
}
