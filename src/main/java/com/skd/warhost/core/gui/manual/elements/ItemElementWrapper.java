package com.skd.warhost.core.gui.manual.elements;

import com.skd.warhost.core.gui.GuiManual;
import com.skd.warhost.core.gui.manual.IElementWrapperCreator;
import com.skd.warhost.core.manual.ItemElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ItemElementWrapper extends BaseElementWrapper<ItemElement> {
    private static final int HEIGHT = 18;
    private static final int WIDTH = 18;
    private static final int PADDING_BETWEEN = 2;
    private static final int BOTTOM_PADDING = 2;

    public ItemElementWrapper(GuiManual gui, int topLeftY, int width, int height, ItemElement element) {
        super(gui, 0, topLeftY, width, height, element);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        ItemStack[] stacks = getElement().getItemStacks();
        for (int i = 0; i < Math.min(stacks.length, 9); i++) {
            guiGraphics.renderItem(stacks[i], renderX + i * (WIDTH + PADDING_BETWEEN), renderY);
        }
    }

    public static class Creator implements IElementWrapperCreator<ItemElement> {
        @Override
        public List<BaseElementWrapper<ItemElement>> construct(GuiManual gui, int topLeftY, int width,
                                                                int remainingPageHeight, int emptyPageHeight, ItemElement element) {
            return List.<BaseElementWrapper<ItemElement>>of(new ItemElementWrapper(gui, remainingPageHeight < HEIGHT ? 0 : topLeftY,
                    width, HEIGHT + BOTTOM_PADDING, element));
        }
    }
}
