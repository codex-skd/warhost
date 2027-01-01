package com.skd.warhost.structure.gamedata;

import com.skd.warhost.structure.template.build.StructureBB;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

public class TownEntry {
    private StructureBB bb;
    private boolean preventNaturalHostileSpawns;
    private TownMap townMap;
    private boolean isConquered = false;

    public TownEntry(StructureBB bb, boolean preventNaturalHostileSpawns) {
        this.bb = bb;
        this.preventNaturalHostileSpawns = preventNaturalHostileSpawns;
    }

    public TownEntry setTownMap(TownMap townMap) {
        this.townMap = townMap;
        return this;
    }

    public void setConquered() {
        isConquered = true;
        preventNaturalHostileSpawns = false;
        if (townMap != null) {
            townMap.setDirty();
        }
    }

    public static TownEntry deserializeNBT(CompoundTag tag) {
        CompoundTag bbTag = tag.getCompound("bb");
        BlockPos min = BlockPos.of(bbTag.getLong("min"));
        BlockPos max = BlockPos.of(bbTag.getLong("max"));
        return new TownEntry(new StructureBB(min, max), tag.getBoolean("preventNaturalHostileSpawns"));
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        CompoundTag bbTag = new CompoundTag();
        bbTag.putLong("min", bb.min.asLong());
        bbTag.putLong("max", bb.max.asLong());
        tag.put("bb", bbTag);
        tag.putBoolean("preventNaturalHostileSpawns", preventNaturalHostileSpawns);
        return tag;
    }

    public boolean shouldPreventNaturalHostileSpawns() {
        return preventNaturalHostileSpawns;
    }

    public StructureBB getBB() {
        return bb;
    }

    public boolean getConquered() {
        return isConquered;
    }
}
