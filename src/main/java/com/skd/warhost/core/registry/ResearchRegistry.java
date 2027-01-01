package com.skd.warhost.core.registry;

import com.skd.warhost.core.research.ResearchGoal;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ResearchRegistry {
    private static final Map<String, ResearchGoal> GOALS = new HashMap<>();

    public static void register(ResearchGoal goal) {
        GOALS.put(goal.getId(), goal);
    }

    public static ResearchGoal get(String id) {
        return GOALS.get(id);
    }

    public static ResearchGoal getResearch(String id) {
        return GOALS.get(id);
    }

    public static boolean researchExists(String id) {
        return GOALS.containsKey(id);
    }

    public static Collection<ResearchGoal> getAll() {
        return List.copyOf(GOALS.values());
    }

    public static Collection<ResearchGoal> getAllResearchGoals() {
        return List.copyOf(GOALS.values());
    }

    public static void clear() {
        GOALS.clear();
    }

    private ResearchRegistry() {
    }
}
