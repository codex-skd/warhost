package com.skd.warhost.npc.faction;

public final class FactionDefaults {
    public static void registerAll() {
        Faction player = new Faction("player");
        Faction bandit = new Faction("bandit");
        Faction orc = new Faction("orc");
        Faction undead = new Faction("undead");
        Faction elf = new Faction("elf");
        Faction dwarf = new Faction("dwarf");
        bandit.addEnemy("player");
        orc.addEnemy("player");
        orc.addEnemy("elf");
        orc.addEnemy("dwarf");
        undead.addEnemy("player");
        undead.addEnemy("elf");
        undead.addEnemy("dwarf");
        elf.addEnemy("orc");
        elf.addEnemy("undead");
        dwarf.addEnemy("orc");
        dwarf.addEnemy("undead");
        FactionRegistry.register(player);
        FactionRegistry.register(bandit);
        FactionRegistry.register(orc);
        FactionRegistry.register(undead);
        FactionRegistry.register(elf);
        FactionRegistry.register(dwarf);
    }

    private FactionDefaults() {
    }
}
