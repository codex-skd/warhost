package com.skd.warhost.npc.container;

import com.skd.warhost.npc.skin.NpcSkinSettings;

/** Screen-side hook for containers that edit a NPC skin (1.12 ISkinSettingsContainer). */
public interface ISkinSettingsContainer {
    void handleNpcSkinUpdate();

    NpcSkinSettings getSkinSettings();

    void setSkinSettings(NpcSkinSettings skinSettings);
}
