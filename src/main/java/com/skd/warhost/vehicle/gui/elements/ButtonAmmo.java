package com.skd.warhost.vehicle.gui.elements;

import com.skd.warhost.core.gui.elements.Button;
import com.skd.warhost.vehicle.entity.VehicleBase;
import com.skd.warhost.vehicle.missiles.IAmmo;
import com.skd.warhost.vehicle.registry.AmmoRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.ItemStack;

public class ButtonAmmo extends Button {
    private final IAmmo ammo;
    private final ItemStack stack;
    private final VehicleBase vehicle;

    public ButtonAmmo(int topLeftX, int topLeftY, int width, int height, IAmmo ammo, VehicleBase vehicle) {
        super(topLeftX, topLeftY, width, height, "");
        this.ammo = ammo;
        this.stack = ammo == null ? ItemStack.EMPTY : new ItemStack(AmmoRegistry.getItemForAmmo(ammo));
        this.vehicle = vehicle;
        if (ammo != null) {
            setText(I18n.get("item." + ammo.getRegistryName().getPath() + ".name"));
        }
    }

    @Override
    protected void onPressed() {
        vehicle.ammoHelper.handleClientAmmoSelection(ammo.getRegistryName());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if (visible && this.ammo != null) {
            String quantity = String.valueOf(vehicle.ammoHelper.getCountOf(ammo));
            if (!stack.isEmpty()) {
                guiGraphics.renderItem(stack, renderX + 3, renderY + 3);
            }
            int quantityRenderX = renderX + this.width - 10 - Minecraft.getInstance().font.width(quantity);
            guiGraphics.drawString(Minecraft.getInstance().font, quantity, quantityRenderX, renderY + textY, 0xffffffff, true);
        }
    }
}
