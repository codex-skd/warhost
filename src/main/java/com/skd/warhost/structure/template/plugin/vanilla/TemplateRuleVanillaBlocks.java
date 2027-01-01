package com.skd.warhost.structure.template.plugin.vanilla;

import com.skd.warhost.structure.api.IStructureBuilder;
import com.skd.warhost.structure.api.TemplateRuleBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import com.skd.warhost.core.util.BlockTools;

public class TemplateRuleVanillaBlocks extends TemplateRuleBlock {
    public static final String PLUGIN_NAME = "vanillaBlocks";
    private int buildPass = 0;

    public TemplateRuleVanillaBlocks(BlockState state, int turns) {
        super(state, turns);
    }

    public TemplateRuleVanillaBlocks() {
        super();
    }

    @Override
    public void handlePlacement(Level level, IStructureBuilder builder, int turns, BlockPos pos) {
        builder.placeBlock(pos, getRotatedState(turns), buildPass);
    }

    @Override
    public boolean shouldPlaceOnBuildPass(Level level, int turns, BlockPos pos, int buildPass) {
        return buildPass == this.buildPass;
    }

    @Override
    public void parseRule(CompoundTag tag) {
        super.parseRule(tag);
    }

    @Override
    public String getPluginName() {
        return PLUGIN_NAME;
    }
}
