package com.skd.warhost.npc.ai.owned;

import com.skd.warhost.npc.ai.NpcAIRideHorse;
import com.skd.warhost.npc.entity.NpcPlayerOwned;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

public class NpcAIPlayerOwnedRideHorse extends NpcAIRideHorse<NpcPlayerOwned> {
    private boolean saddled = false;

    public NpcAIPlayerOwnedRideHorse(NpcPlayerOwned npc) {
        super(npc, 1.0);
    }

    @Override
    public void tick() {
        if (horse != npc.getVehicle() && horse != null) {
            onDismountHorse();
            horse = null;
        }
    }

    @Override
    public void stop() {
        if (horse != null) {
            onDismountHorse();
        }
        horse = null;
    }

    @Override
    protected void onMountHorse() {
        if (horse instanceof AbstractHorse abstractHorse) {
            saddled = abstractHorse.isSaddled();
        }
        super.onMountHorse();
    }

    @Override
    protected void onDismountHorse() {
        super.onDismountHorse();
        // 1.21 has no public unsaddle API; the saddle stays equipped after dismount.
    }
}
