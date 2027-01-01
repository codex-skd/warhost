package com.skd.warhost.npc.faction;

import java.util.HashSet;
import java.util.Set;

public final class Faction {
    public final String id;
    private final Set<String> enemies = new HashSet<>();
    private final Set<String> allies = new HashSet<>();

    public Faction(String id) {
        this.id = id;
    }

    public void addEnemy(String other) {
        enemies.add(other);
    }

    public void addAlly(String other) {
        allies.add(other);
    }

    public boolean isEnemy(Faction other) {
        return enemies.contains(other.id);
    }

    public boolean isAlly(Faction other) {
        return allies.contains(other.id);
    }
}
