package com.skd.warhost.structure.render.statue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Registry of the statue display names/models (1.12 StatueEntityRegistry). */
public final class StatueEntityRegistry {
    private static final Map<String, IStatueModel> MODELS = new LinkedHashMap<>();

    static {
        MODELS.put("Biped", new BipedStatueModel(null));
        MODELS.put("Guardian", new GuardianStatueModel(null));
        MODELS.put("Vex", new VexStatueModel(null));
        MODELS.put("Zombie", new BipedStatueModel(null));
        MODELS.put("Skeleton", new BipedStatueModel(null));
    }

    public static IStatueModel getStatueEntity(String name) {
        return MODELS.getOrDefault(name, MODELS.get("Biped"));
    }

    public static List<String> getStatueEntityNames() {
        List<String> names = new ArrayList<>(MODELS.keySet());
        names.sort(Comparator.naturalOrder());
        return names;
    }

    private StatueEntityRegistry() {
    }
}
