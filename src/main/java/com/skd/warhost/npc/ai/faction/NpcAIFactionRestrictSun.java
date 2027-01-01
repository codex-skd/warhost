package com.skd.warhost.npc.ai.faction;

import com.skd.warhost.npc.entity.faction.NpcFaction;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;

public class NpcAIFactionRestrictSun extends RestrictSunGoal {
    private final NpcFaction npc;

    public NpcAIFactionRestrictSun(NpcFaction npc) {
        super(npc);
        this.npc = npc;
    }

    @Override
    public boolean canUse() {
        return npc.burnsInSun() && super.canUse();
    }
}
