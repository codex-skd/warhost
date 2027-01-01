package com.skd.warhost.structure.template;

import com.mojang.logging.LogUtils;
import com.skd.warhost.core.owner.Owner;
import com.skd.warhost.core.util.BlockTools;
import com.skd.warhost.structure.api.TemplateRuleEntityBase;
import com.skd.warhost.structure.builder.TemplateTileData;
import com.skd.warhost.structure.entity.EntityGate;
import com.skd.warhost.structure.gates.types.Gate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;

import java.util.Optional;

/**
 * Gate placement rule ported from the 1.12 awGate plugin. The rule position is the packed BlockPos
 * stored in the rule data; pos1/pos2 are offsets from that position and the orientation is a 1.12
 * EnumFacing ordinal.
 */
public class TemplateRuleGates extends TemplateRuleEntityBase {
    public static final String PLUGIN_NAME = "awGate";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Direction[] FACINGS_1_12 = {
            Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };
    private static final Direction[] HORIZONTALS = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    private int ruleNumber = -1;
    private String owner = "";
    private String gateType = "";
    private byte orientation;
    private BlockPos pos1 = BlockPos.ZERO;
    private BlockPos pos2 = BlockPos.ZERO;
    private boolean placementWarningLogged;

    public TemplateRuleGates() {
    }

    public void parseFromText(String data) {
        Optional<CompoundTag> parsed = TemplateTileData.extractCompound(data, "JSON");
        if (parsed.isEmpty()) {
            return;
        }
        CompoundTag tag = parsed.get();
        if (tag.contains("owner", Tag.TAG_STRING)) {
            owner = tag.getString("owner");
        }
        if (tag.contains("gateType", Tag.TAG_STRING)) {
            gateType = tag.getString("gateType");
        }
        if (tag.contains("orientation", Tag.TAG_ANY_NUMERIC)) {
            orientation = tag.getByte("orientation");
        }
        pos1 = readOffset(tag.getCompound("pos1"));
        pos2 = readOffset(tag.getCompound("pos2"));
        if (tag.contains("position", Tag.TAG_ANY_NUMERIC)) {
            setPosition(fromLegacyLong(tag.getLong("position")));
        }
    }

    private static BlockPos readOffset(CompoundTag tag) {
        if (tag == null || !tag.contains("x", Tag.TAG_ANY_NUMERIC)
                || !tag.contains("y", Tag.TAG_ANY_NUMERIC) || !tag.contains("z", Tag.TAG_ANY_NUMERIC)) {
            return BlockPos.ZERO;
        }
        return new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
    }

    @Override
    public void handlePlacement(Level level, int turns, BlockPos pos) {
        if (!(level instanceof ServerLevel) || gateType.isEmpty() || pos == null) {
            return;
        }
        BlockPos p1 = BlockTools.rotateAroundOrigin(pos1, turns).offset(pos);
        BlockPos p2 = BlockTools.rotateAroundOrigin(pos2, turns).offset(pos);
        BlockPos min = BlockTools.getMin(p1, p2);
        BlockPos max = BlockTools.getMax(p1, p2);
        for (BlockPos cell : BlockPos.betweenClosed(min, max)) {
            level.setBlock(cell, Blocks.AIR.defaultBlockState(), 2);
        }

        int facingsIndex = orientation >= 0 && orientation < FACINGS_1_12.length ? orientation : 3;
        Direction legacyFacing = FACINGS_1_12[facingsIndex];
        int horizontalIndex = -1;
        for (int i = 0; i < HORIZONTALS.length; i++) {
            if (HORIZONTALS[i] == legacyFacing) {
                horizontalIndex = i;
                break;
            }
        }
        if (horizontalIndex < 0) {
            horizontalIndex = 0;
        }
        Direction facing = HORIZONTALS[Math.floorMod(horizontalIndex + turns, HORIZONTALS.length)];
        Owner gateOwner = owner.isEmpty() ? Owner.EMPTY : new Owner(level, owner);

        Optional<EntityGate> gate = Gate.constructGate(level, p1, p2, Gate.getGateByName(gateType), facing, gateOwner);
        if (gate.isEmpty()) {
            if (!placementWarningLogged) {
                placementWarningLogged = true;
                LOGGER.warn("Could not create gate for type {} at {} (cuboid not air)", gateType, pos);
            }
            return;
        }
        level.addFreshEntity(gate.get());
    }

    public BlockPos getPos1() {
        return pos1;
    }

    public BlockPos getPos2() {
        return pos2;
    }

    public String getGateType() {
        return gateType;
    }

    @Override
    public int getRuleNumber() {
        return ruleNumber;
    }

    @Override
    public void setRuleNumber(int number) {
        this.ruleNumber = number;
    }

    @Override
    public String getPluginName() {
        return PLUGIN_NAME;
    }
}
