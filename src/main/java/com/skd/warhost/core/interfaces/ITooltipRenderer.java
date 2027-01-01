package com.skd.warhost.core.interfaces;

import com.skd.warhost.core.gui.elements.Tooltip;
import net.minecraft.world.item.ItemStack;

public interface ITooltipRenderer {
    void handleItemStackTooltipRender(ItemStack itemStack, int mouseX, int mouseY);

    void handleElementTooltipRender(Tooltip tooltip, int mouseX, int mouseY);
}
