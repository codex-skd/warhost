package com.skd.warhost.core.interfaces;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public interface IInteractableTile {
    boolean onBlockClicked(Player player, @Nullable InteractionHand hand);
}
