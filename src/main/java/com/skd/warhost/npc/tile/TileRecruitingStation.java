package com.skd.warhost.npc.tile;

import com.skd.warhost.core.interfaces.IInteractableTile;
import com.skd.warhost.core.tile.TileOwned;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** 1.12 TileRecruitingStation placeholder; recruitment UI is not part of A4c. */
public class TileRecruitingStation extends TileOwned implements IInteractableTile {
    public TileRecruitingStation(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean onBlockClicked(Player player, @Nullable InteractionHand hand) {
        // The original body was an empty TODO; the recruiting station has no UI in AW2.
        return false;
    }
}
