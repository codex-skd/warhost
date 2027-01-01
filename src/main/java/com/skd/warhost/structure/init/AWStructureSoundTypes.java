package com.skd.warhost.structure.init;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;

public final class AWStructureSoundTypes {
    public static SoundType urn() {
        return new SoundType(1.0F, 1.0F, AWStructureSounds.URN_BREAK.get(), SoundEvents.STONE_STEP,
                SoundEvents.STONE_PLACE, SoundEvents.STONE_HIT, SoundEvents.STONE_FALL);
    }

    public static SoundType coinStack() {
        return new SoundType(1.0F, 1.3F, AWStructureSounds.COIN_STACK_BREAK.get(), AWStructureSounds.COIN_STACK_INTERACT.get(),
                AWStructureSounds.COIN_STACK_INTERACT.get(), AWStructureSounds.COIN_STACK_INTERACT.get(), AWStructureSounds.COIN_STACK_BREAK.get());
    }

    private AWStructureSoundTypes() {
    }
}
