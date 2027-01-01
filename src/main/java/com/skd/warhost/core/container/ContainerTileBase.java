package com.skd.warhost.core.container;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ContainerTileBase<T extends BlockEntity> extends ContainerBase {
    public final T tileEntity;

    protected ContainerTileBase(MenuType<?> menuType, Inventory inventory, int containerId, BlockPos pos, ContainerLevelAccess access, Block block) {
        super(menuType, inventory.player, containerId, access, block);
        @SuppressWarnings("unchecked")
        T tile = (T) inventory.player.level().getBlockEntity(pos);
        if (tile == null) {
            throw new IllegalArgumentException("Tile is null");
        }
        this.tileEntity = tile;
    }

    protected ContainerTileBase(MenuType<?> menuType, Player player, int containerId, BlockPos pos, ContainerLevelAccess access, Block block) {
        this(menuType, player.getInventory(), containerId, pos, access, block);
    }

    @Override
    public boolean stillValid(Player player) {
        return tileEntity.getLevel() != null
                && net.minecraft.world.phys.Vec3.atCenterOf(tileEntity.getBlockPos()).distanceToSqr(player.position()) <= 64.0D
                && super.stillValid(player);
    }
}
