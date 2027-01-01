package com.skd.warhost.core.item;

import com.skd.warhost.core.owner.IOwnable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public class ItemBlockOwned extends ItemBlockBase {
    public ItemBlockOwned(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        InteractionResult result = super.place(context);
        if (result.consumesAction()) {
            Player player = context.getPlayer();
            BlockPos pos = context.getClickedPos();
            if (player != null && context.getLevel().getBlockEntity(pos) instanceof IOwnable ownable) {
                ownable.setOwner(player);
            }
        }
        return result;
    }
}
