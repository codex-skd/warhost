package com.skd.warhost.core.inventory.compat;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class PlayerInvWrapper extends CombinedInvWrapper {
    public PlayerInvWrapper(Inventory inv) {
        super(main(inv), armor(inv), offhand(inv));
    }

    private static IItemHandlerModifiable main(Inventory inv) {
        return new PlayerMainInvWrapper(inv);
    }

    private static IItemHandlerModifiable armor(Inventory inv) {
        int minSlot = inv.items.size();
        int maxSlot = minSlot + inv.armor.size();
        return new RangedWrapper(new InvWrapper(inv), minSlot, maxSlot) {
            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (stack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                EquipmentSlot equipmentSlot = inv.player.getEquipmentSlotForItem(stack);
                if (equipmentSlot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR
                        || equipmentSlot.getIndex() != slot) {
                    return stack;
                }
                return super.insertItem(slot, stack, simulate);
            }
        };
    }

    private static IItemHandlerModifiable offhand(Inventory inv) {
        int minSlot = inv.items.size() + inv.armor.size();
        int maxSlot = minSlot + inv.offhand.size();
        return new RangedWrapper(new InvWrapper(inv), minSlot, maxSlot);
    }
}
