package com.skd.warhost.npc.ai.faction;

import com.skd.warhost.npc.ai.NpcAIMedicBase;
import com.skd.warhost.npc.entity.faction.NpcFaction;
import com.skd.warhost.npc.entity.faction.attributes.AdditionalAttributes;

public class NpcAIFactionPriest extends NpcAIMedicBase<NpcFaction> {

    public NpcAIFactionPriest(NpcFaction npc) {
        super(npc);
    }

    @Override
    protected boolean isProperSubtype() {
        return true;
    }

    @Override
    protected float getAmountToHealEachTry() {
        return npc.getAdditionalAttributeValue(AdditionalAttributes.HEAL_PER_TRY).orElse(0f);
    }
}
