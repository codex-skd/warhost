package com.skd.warhost.core.input;

import com.skd.warhost.core.network.NetworkHandler;
import com.skd.warhost.core.network.PacketItemInteraction;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

class ItemInputCallback implements IInputCallback {
    private final IItemKeyInterface.ItemAltFunction altFunction;

    ItemInputCallback(IItemKeyInterface.ItemAltFunction altFunction) {
        this.altFunction = altFunction;
    }

    @Override
    public void onKeyPressed() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null || minecraft.player == null) {
            return;
        }
        if (!runAction(minecraft, InteractionHand.MAIN_HAND)) {
            runAction(minecraft, InteractionHand.OFF_HAND);
        }
    }

    private boolean runAction(Minecraft minecraft, InteractionHand hand) {
        ItemStack stack = minecraft.player.getItemInHand(hand);
        if (stack.getItem() instanceof IItemKeyInterface keyInterface && keyInterface.onKeyActionClient(minecraft.player, stack, altFunction)) {
            NetworkHandler.sendToServer(new PacketItemInteraction(altFunction));
            return true;
        }
        return false;
    }
}
