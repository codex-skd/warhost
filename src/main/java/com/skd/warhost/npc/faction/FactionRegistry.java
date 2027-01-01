package com.skd.warhost.npc.faction;

import java.util.HashMap;
import java.util.Map;

public final class FactionRegistry {
    private static final Map<String, Faction> FACTIONS = new HashMap<>();

    public static void register(Faction faction) {
        FACTIONS.put(faction.id, faction);
    }

    public static Faction get(String id) {
        return FACTIONS.get(id);
    }

    public static boolean areEnemies(String a, String b) {
        Faction fa = get(a);
        Faction fb = get(b);
        if (fa == null || fb == null) return false;
        return fa.isEnemy(fb);
    }

    private FactionRegistry() {
    }
}
