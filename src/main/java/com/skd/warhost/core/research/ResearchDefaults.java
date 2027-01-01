package com.skd.warhost.core.research;

import com.skd.warhost.core.registry.ResearchRegistry;

import java.util.Set;

public final class ResearchDefaults {
    public static void registerAll() {
        ResearchRegistry.register(new ResearchGoal("basic_tools"));
        ResearchRegistry.register(new ResearchGoal("farming", Set.of("basic_tools"), 200));
        ResearchRegistry.register(new ResearchGoal("construction", Set.of("basic_tools"), 300));
        ResearchRegistry.register(new ResearchGoal("engineering", Set.of("construction"), 500));
        ResearchRegistry.register(new ResearchGoal("military", Set.of("basic_tools"), 400));
    }

    private ResearchDefaults() {
    }
}
