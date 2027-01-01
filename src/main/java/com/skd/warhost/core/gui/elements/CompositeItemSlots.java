package com.skd.warhost.core.gui.elements;

import com.skd.warhost.core.gui.GuiContainerBase;
import com.skd.warhost.core.interfaces.ITooltipRenderer;
import com.skd.warhost.core.util.RenderTools;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class CompositeItemSlots extends CompositeScrolled {

    private final List<ItemSlot> itemSlots = new ArrayList<>();
    ITooltipRenderer render;

    public CompositeItemSlots(GuiContainerBase<?> gui, int topLeftX, int topLeftY, int width, int height, ITooltipRenderer render) {
        super(gui, topLeftX, topLeftY, width, height);
        this.render = render;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!isMouseOverElement(mouseX, mouseY)) {
            mouseX = Integer.MIN_VALUE;
            mouseY = Integer.MIN_VALUE;
        }
        //render background before setting viewport so that it is not cropped
        RenderTools.renderQuarteredTexture(guiGraphics, backgroundTextureLocation, 256, 256, 0, 0, 256, 240, renderX, renderY, width, height);
        setViewport(guiGraphics);
        for (GuiElement element : this.elements) {
            if (element.renderY > renderY + height || element.renderY + element.height < renderY
                    || element.renderX > renderX + width || element.renderX + element.width < renderX) {
                continue;
            }
            if (element instanceof ItemSlot) {
                itemSlots.add((ItemSlot) element);
            } else {
                element.render(guiGraphics, mouseX, mouseY, partialTick);
            }
        }

        for (ItemSlot slot : itemSlots) {
            renderSlotBackground(guiGraphics, slot);
        }
        for (ItemSlot slot : itemSlots) {
            renderItemStack(guiGraphics, slot);
        }
        for (ItemSlot slot : itemSlots) {
            renderOverlay(guiGraphics, slot);
        }
        for (ItemSlot slot : itemSlots) {
            renderSlotHighlight(guiGraphics, slot, mouseX, mouseY);
        }
        //reset renderabled and render-viewport
        itemSlots.clear();
        popViewport(guiGraphics);

        scrollbar.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private void renderSlotBackground(GuiGraphics guiGraphics, ItemSlot slot) {
        if (slot.visible && slot.renderSlotBackground) {
            RenderTools.renderQuarteredTexture(guiGraphics, widgetTexture1, 256, 256, 152, 120, 18, 18, slot.renderX, slot.renderY, slot.width, slot.height);
        }
    }

    private void renderSlotHighlight(GuiGraphics guiGraphics, ItemSlot slot, int mouseX, int mouseY) {
        ItemStack stack = slot.getStack();
        if (stack.isEmpty() || !slot.visible) {
            return;
        }
        if (slot.highlightOnMouseOver && slot.isMouseOverElement(mouseX, mouseY)) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0, 0, 200);// above the item and its overlay
            guiGraphics.fill(slot.renderX, slot.renderY, slot.renderX + slot.width, slot.renderY + slot.height, 0x80ffffff);
            guiGraphics.pose().popPose();
            if (slot.renderTooltip && !slot.getStack().isEmpty() && render != null) {
                if (slot.tooltip != null) {
                    this.render.handleElementTooltipRender(slot.tooltip, mouseX, mouseY);
                } else {
                    this.render.handleItemStackTooltipRender(slot.getStack(), mouseX, mouseY);
                }
            }
        }
    }

    private void renderOverlay(GuiGraphics guiGraphics, ItemSlot slot) {
        ItemStack stack = slot.getStack();
        if (stack.isEmpty() || !slot.visible) {
            return;
        }
        Font font = ItemSlot.getFont(stack);
        guiGraphics.renderItemDecorations(font, stack, slot.renderX + 1, slot.renderY + 1, "");// "" = no vanilla count; durability bar only
        if (slot.renderItemQuantity && slot.getStack().getCount() > 1) {
            slot.renderStackSize(guiGraphics, slot.renderX + 1, slot.renderY + 1, stack.getCount(), font);
        }
    }

    private void renderItemStack(GuiGraphics guiGraphics, ItemSlot slot) {
        ItemStack stack = slot.getStack();
        if (stack.isEmpty() || !slot.visible) {
            return;
        }
        guiGraphics.renderItem(stack, slot.renderX + 1, slot.renderY + 1);
    }

}
