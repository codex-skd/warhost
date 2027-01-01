package com.skd.warhost.core.gui.manual.elements;

import com.skd.warhost.core.gui.GuiManual;
import com.skd.warhost.core.gui.manual.IElementWrapperCreator;
import com.skd.warhost.core.manual.HeadingElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;

import java.util.List;

public class HeadingElementWrapper extends BaseElementWrapper<HeadingElement> {
    private static final int TOP_PADDING = 3;
    private static final int BOTTOM_PADDING = 3;

    public HeadingElementWrapper(GuiManual gui, int topLeftY, int width, int height, HeadingElement element) {
        super(gui, 0, topLeftY, width, height, element);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        ChatFormatting prefix = getElement().getLevel() == 1 ? ChatFormatting.BOLD : ChatFormatting.UNDERLINE;
        guiGraphics.drawWordWrap(Minecraft.getInstance().font,
                FormattedText.of(prefix + getElement().getText() + ChatFormatting.RESET),
                renderX, renderY + TOP_PADDING, width, 0x000000);
    }

    @Override
    public int getHeight() {
        return super.getHeight() + TOP_PADDING + BOTTOM_PADDING;
    }

    @Override
    public boolean shouldKeepWithNext() {
        return true;
    }

    public static class Creator implements IElementWrapperCreator<HeadingElement> {
        @Override
        public List<BaseElementWrapper<HeadingElement>> construct(GuiManual gui, int topLeftY, int width,
                                                                   int remainingPageHeight, int emptyPageHeight, HeadingElement element) {
            int textHeight = Minecraft.getInstance().font.wordWrapHeight(element.getText(), width);
            return List.<BaseElementWrapper<HeadingElement>>of(new HeadingElementWrapper(gui, topLeftY, width, textHeight + TOP_PADDING + BOTTOM_PADDING, element));
        }
    }
}
