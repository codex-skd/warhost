package com.skd.warhost.structure.item;

import com.skd.warhost.structure.template.StructureTemplate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ItemStructureBuilderWorldGen extends ItemStructureBuilder {
    public ItemStructureBuilderWorldGen(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(net.minecraft.network.chat.Component.literal("WorldGen builder"));
    }

    @Override
    protected void buildStructure(Player player, BlockPos buildPos, Direction facing, StructureTemplate template) {
        com.skd.warhost.structure.template.build.StructureBB bb = new com.skd.warhost.structure.template.build.StructureBB(
                buildPos, facing, template.getSize(), template.getOffset());
        // StructureBuilderWorldGen already wraps the build with the validation pre/post hooks.
        new com.skd.warhost.structure.builder.StructureBuilderWorldGen(player.level(), template, facing, buildPos, bb).instantConstruction();
    }
}
