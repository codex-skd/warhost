package com.skd.warhost.core.owner;

import net.minecraft.world.entity.player.Player;

public interface IOwnable {
    void setOwner(Player player);

    void setOwner(Owner owner);

    Owner getOwner();

    boolean isOwner(Player player);
}
