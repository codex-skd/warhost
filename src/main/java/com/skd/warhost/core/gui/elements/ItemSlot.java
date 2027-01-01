package com.skd.warhost.core.gui.elements;

import com.skd.warhost.core.gui.GuiContainerBase.ActivationEvent;
import com.skd.warhost.core.gui.Listener;
import com.skd.warhost.core.interfaces.ITooltipRenderer;
import com.skd.warhost.core.util.RenderTools;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class ItemSlot extends GuiElement {

    private ItemStack item = ItemStack.EMPTY;
    protected ITooltipRenderer render;
    protected boolean highlightOnMouseOver = true;
    protected boolean renderItemQuantity = true;
    protected boolean renderSlotBackground = true;
    protected boolean renderLabel = false;

    public ItemSlot(int topLeftX, int topLeftY, ItemStack item, ITooltipRenderer render) {
        super(topLeftX - 1, topLeftY - 1, 18, 18);
        this.item = item;
        this.render = render;
        Listener listener = new Listener(Listener.MOUSE_DOWN) {
            @Override
            public boolean onEvent(GuiElement widget, ActivationEvent evt) {
                if (widget.isMouseOverElement(evt.mx, evt.my)) {
                    ItemStack stack = Minecraft.getInstance().player.containerMenu.getCarried();
                    onSlotClicked(stack, evt.mButton == 1);
                }
                return true;
            }
        };
        addNewListener(listener);
    }

    public void setRenderLabel(boolean val) {
        this.renderLabel = val;
    }

    public void setItem(ItemStack item) {
        this.item = item;
    }

    public ItemSlot setRenderTooltip(boolean val) {
        this.renderTooltip = val;
        return this;
    }

    public ItemSlot setRenderItemQuantity(boolean val) {
        this.renderItemQuantity = val;
        return this;
    }

    public ItemSlot setHighlightOnMouseOver(boolean val) {
        this.highlightOnMouseOver = val;
        return this;
    }

    public ItemSlot setRenderSlotBackground(boolean val) {
        this.renderSlotBackground = val;
        return this;
    }

    public ItemStack getStack() {
        return item;
    }

    static Font getFont(ItemStack stack) {
        Font font = IClientItemExtensions.of(stack).getFont(stack, IClientItemExtensions.FontContext.ITEM_COUNT);
        return font == null ? Minecraft.getInstance().font : font;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (visible) {
            if (renderSlotBackground) {
                RenderTools.renderQuarteredTexture(guiGraphics, widgetTexture1, 256, 256, 152, 120, 18, 18, renderX, renderY, width, height);
            }
            if (!this.item.isEmpty()) {
                Font font = getFont(item);
                guiGraphics.renderItem(item, renderX + 1, renderY + 1);
                guiGraphics.renderItemDecorations(font, item, renderX + 1, renderY + 1, "");// "" = no vanilla count; durability bar only
                if (renderItemQuantity && item.getCount() > 1) {
                    renderStackSize(guiGraphics, renderX + 1, renderY + 1, item.getCount(), font);
                }
                if (renderLabel) {
                    int x = renderX + 18;
                    int y = renderY + 3;
                    guiGraphics.drawString(font, item.getHoverName(), x, y, 0xffffffff, true);
                }
            }
            if (isMouseOverElement(mouseX, mouseY)) {
                if (highlightOnMouseOver) {
                    /*
                     *  TODO -- find proper alpha for blend..it is close now, but probably not an exact match for vanilla
                     *  highlighting
                     */
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate(0, 0, 200);
                    guiGraphics.fill(renderX + 1, renderY + 1, renderX + width - 1, renderY + height - 1, 0x8cffffff);
                    guiGraphics.pose().popPose();
                }
                if (renderTooltip && this.render != null) {
                    if (this.tooltip != null) {
                        this.render.handleElementTooltipRender(tooltip, mouseX, mouseY);
                    } else if (!this.item.isEmpty()) {
                        this.render.handleItemStackTooltipRender(item, mouseX, mouseY);
                    }
                }
            }
        }
    }

    public void renderStackSize(GuiGraphics guiGraphics, int renderX, int renderY, int stackSize, Font fr) {
        guiGraphics.pose().pushPose();
        float ox = renderX + 16, oy = renderY + 8;
        guiGraphics.pose().translate(ox + 0.5f, oy + 0.5f, 200);// above the item
        String s1 = String.valueOf(stackSize);
        float w = fr.width(s1);
        float scale = stackSize > 99 ? 0.5f : 1.f;
        int oy1 = stackSize > 99 ? 6 : 0;
        guiGraphics.pose().scale(scale, scale, scale);
        guiGraphics.drawString(fr, s1, -(int) w, oy1, 16777215, true);
        guiGraphics.pose().popPose();
    }

    public void onSlotClicked(ItemStack stack, boolean rightClicked) {
    }

}
