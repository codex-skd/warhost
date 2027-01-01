package com.skd.warhost.npc.ai.faction;

import com.skd.warhost.npc.ai.owned.NpcAIPlayerOwnedCommander;
import com.skd.warhost.npc.entity.NpcBase;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.entity.faction.NpcFactionLeader;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Locale;

public class NpcAIFactionCommander extends NpcAIPlayerOwnedCommander {

    public NpcAIFactionCommander(NpcFaction npc) {
        super(npc);
        if (npc.getNpcType().toLowerCase(Locale.ENGLISH).endsWith(".elite")) {
            effect = new MobEffectInstance(effect.getEffect(), effect.getDuration(), 1);
        }
    }

    @Override
    protected boolean isNotCommander(NpcBase npc) {
        return !(npc instanceof NpcFactionLeader);
    }

    @Override
    protected boolean canBeCommanded(NpcBase npc) {
        return npc instanceof NpcFaction faction && faction.getFaction().equals(((NpcFaction) this.npc).getFaction());
    }
}
