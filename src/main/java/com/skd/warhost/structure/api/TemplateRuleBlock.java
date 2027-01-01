package com.skd.warhost.structure.api;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TemplateRuleBlock implements TemplateRule {
    protected BlockState state;
    protected int turns;

    protected TemplateRuleBlock() {
    }

    protected TemplateRuleBlock(BlockState state, int turns) {
        this.state = state;
        this.turns = turns;
    }

    public abstract void handlePlacement(Level level, IStructureBuilder builder, int turns, BlockPos pos);

    public abstract boolean shouldPlaceOnBuildPass(Level level, int turns, BlockPos pos, int buildPass);

    @Override
    public void parseRule(CompoundTag tag) {
        // subclasses parse
    }

    @Override
    public void writeRuleData(CompoundTag tag) {
        // subclasses write
    }

    @Override
    public int getRuleNumber() {
        return 0;
    }

    @Override
    public void setRuleNumber(int n) {
    }

    @Override
    public boolean placeInSurvival() {
        return placeInSurvival(state);
    }

    /** Non-air blocks that have an item form (or are fluids) are built in survival, as in 1.12. */
    public static boolean placeInSurvival(BlockState state) {
        if (state == null || state.isAir()) {
            return false;
        }
        return state.getBlock().asItem() != net.minecraft.world.item.Items.AIR
                || state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock;
    }

    public BlockState getState() {
        return state;
    }

    public BlockState getRotatedState(int turns) {
        return com.skd.warhost.core.util.BlockTools.rotateFacing(state, turns);
    }
}
